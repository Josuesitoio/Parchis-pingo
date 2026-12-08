package mx.edu.itson.parchis_pingo.datos.red;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.concurrent.Executor;
import mx.edu.itson.parchis_pingo.datos.Connection;
import mx.edu.itson.parchis_pingo.dominio.entidades.ConfiguracionPartida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Ficha;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.JugadorAdmin;
import mx.edu.itson.parchis_pingo.dominio.entidades.JugadorInvitado;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.dominio.entidades.Turno;
import mx.edu.itson.parchis_pingo.dominio.entidades.Usuario;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoPartida;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoSala;
import mx.edu.itson.parchis_pingo.dominio.eventos.EventoSala;
import mx.edu.itson.parchis_pingo.dominio.protocolo.Protocolo;

/**
 * Cliente TCP de un jugador (como Cliente2 del manual, pero sin teclado).
 *
 * <p>Usa dos hilos: el de la ventana envía comandos con {@link #pedir} y espera
 * su respuesta, y un hilo "lector" se queda en {@code hasNextLine()} recibiendo
 * todo lo que manda el servidor: respuestas (OK/ERROR) y avisos para todos
 * (SALA, PARTIDA, EVENTO). Con los avisos mantiene una copia local de la sala y
 * la partida, que es la que dibujan las vistas.</p>
 */
public class ClienteRed {

    private static final long ESPERA_RESPUESTA_MS = 5000;

    private Socket socket;
    private PrintWriter salida;
    private final BlockingQueue<String> respuestas = new LinkedBlockingQueue<>();
    private final Object candadoEnvio = new Object();

    // Copia local de lo que manda el servidor
    private final Map<String, Jugador> jugadores = new LinkedHashMap<>();
    private Sala sala;
    private Partida partida;
    private String idJugadorLocal;

    private Consumer<Sala> alCambiarSala = s -> { };
    private Consumer<Partida> alIniciarPartida = p -> { };
    private Runnable alDesconectarse = () -> { };
    private volatile boolean cerrando;
    /** Dónde se ejecutan los avisos (en Swing: el hilo de la ventana). Lo decide quien arma el programa. */
    private final Executor entregaEventos;

    public ClienteRed() {
        this(Runnable::run);
    }

    public ClienteRed(Executor entregaEventos) {
        this.entregaEventos = entregaEventos;
    }

    /** Se conecta al servidor (aquí ocurre el saludo de TCP) y se presenta con ENTRAR. */
    public void conectar(String ip, int puerto, Usuario usuario) throws IOException {
        socket = new Socket();
        socket.connect(new InetSocketAddress(ip, puerto), 3000);   // máximo 3 s para conectar
        salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        Scanner entrada = new Scanner(socket.getInputStream(), StandardCharsets.UTF_8);

        Thread lector = new Thread(() -> escuchar(entrada), "LectorServidor");
        lector.setDaemon(true);
        lector.start();

        idJugadorLocal = pedir("ENTRAR " + Protocolo.limpiar(usuario.getNombreUsuario()) + " "
                + Protocolo.limpiar(usuario.getAvatar()));
    }

    /**
     * Envía un comando y espera su respuesta. Regresa los datos que siguen a
     * "OK COMANDO" o lanza IllegalStateException con el mensaje del ERROR.
     */
    public String pedir(String comando) {
        // Candado propio: el hilo lector usa el del objeto y debe poder entregar la respuesta.
        synchronized (candadoEnvio) {
            return enviarYEsperar(comando);
        }
    }

    private String enviarYEsperar(String comando) {
        if (salida == null) {
            throw new IllegalStateException("No hay conexion con el servidor.");
        }
        String clave = comando.split(" ")[0];
        respuestas.clear();
        salida.println(comando);
        long limite = System.currentTimeMillis() + ESPERA_RESPUESTA_MS;
        try {
            while (true) {
                String r = respuestas.poll(Math.max(1, limite - System.currentTimeMillis()), TimeUnit.MILLISECONDS);
                if (r == null) {
                    throw new IllegalStateException("El servidor no respondio a " + clave + ".");
                }
                String[] partes = r.split(" ", 3);
                if (partes.length < 2 || !partes[1].equals(clave)) {
                    continue;                                 // respuesta de otro comando que llegó tarde
                }
                String datos = partes.length > 2 ? partes[2] : "";
                if (partes[0].equals("ERROR")) {
                    throw new IllegalStateException(datos);
                }
                return datos;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpio la espera del servidor.");
        }
    }

    public void cerrar() {
        cerrando = true;
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException ignorado) {
            // ya estaba cerrado
        }
    }

    // ---- hilo lector ----

    private void escuchar(Scanner entrada) {
        while (entrada.hasNextLine()) {                      // espera la siguiente línea del servidor
            String linea = entrada.nextLine();
            if (linea.startsWith("OK ") || linea.startsWith("ERROR ")) {
                respuestas.add(linea);
            } else if (linea.startsWith("SALA|")) {
                aplicarSala(linea.split("\\|", -1));
            } else if (linea.startsWith("PARTIDA|")) {
                aplicarPartida(linea.split("\\|", -1));
            } else if (linea.startsWith("EVENTO|")) {
                String[] p = linea.split("\\|", 3);
                avisarEvento(EventoSala.Tipo.valueOf(p[1]), p.length > 2 ? p[2] : "");
            }
        }
        if (!cerrando) {
            entregaEventos.execute(alDesconectarse);
        }
    }

    /** SALA|codigo|estado|capacidad|modo|barrera|captura|id,nombre,avatar,color,listo,conectado,host;... */
    private synchronized void aplicarSala(String[] c) {
        ConfiguracionPartida config = new ConfiguracionPartida(Integer.parseInt(c[3]), "Rojo",
                c[4].replace('_', ' '), c[5].equals("1"), c[6].equals("1"), 0);
        config.setCodigoSala(c[1]);
        Sala nueva = new Sala(config);
        for (String dato : c[7].isEmpty() ? new String[0] : c[7].split(";")) {
            String[] d = dato.split(",");
            Jugador j = jugadores.get(d[0]);
            if (j == null) {
                Usuario u = new Usuario(d[0], "", "", d[1].replace('_', ' '), d[2]);
                j = d[6].equals("1") ? new JugadorAdmin(u, d[3]) : new JugadorInvitado(u, d[3]);
                jugadores.put(d[0], j);
            } else if (!j.getColor().equals(d[3]) && partida == null) {
                j.setColor(d[3]);
            }
            j.setListo(d[4].equals("1"));
            j.setConectado(d[5].equals("1"));
            nueva.agregarJugador(j);
        }
        nueva.setEstado(EstadoSala.valueOf(c[2]));
        if (partida != null) {
            nueva.setPartida(partida);
        }
        sala = nueva;
        Sala copia = sala;
        entregaEventos.execute(() -> alCambiarSala.accept(copia));
    }

    /**
     * PARTIDA|estado|turno|idEnTurno|valorDado|seises|ultimoTiro|ultimoValor|tiros|idGanador|orden|
     *         id:meta:p1,p2,p3,p4;...|nombre=valor,...|totalEventos|eventos separados por tabulador
     */
    private synchronized void aplicarPartida(String[] c) {
        boolean nueva = partida == null;
        if (nueva) {
            partida = Partida.crear(sala);
            partida.setTurnoActual(new Turno());
            sala.setPartida(partida);
        }
        synchronized (partida) {
            for (String dato : c[11].isEmpty() ? new String[0] : c[11].split(";")) {
                String[] d = dato.split(":", -1);
                Jugador j = jugadores.get(d[0]);
                if (j == null) {
                    continue;
                }
                j.setFichasEnMeta(Integer.parseInt(d[1]));
                if (d[2].isEmpty()) {
                    j.getFichas().clear();                         // abandonó: sus fichas salen del tablero
                    continue;
                }
                String[] progresos = d[2].split(",");
                for (int i = 0; i < progresos.length && i < j.getFichas().size(); i++) {
                    j.getFichas().get(i).moverA(Integer.parseInt(progresos[i]));
                }
            }
            List<Jugador> orden = new ArrayList<>();
            for (String id : c[10].isEmpty() ? new String[0] : c[10].split(",")) {
                if (jugadores.containsKey(id)) {
                    orden.add(jugadores.get(id));
                }
            }
            partida.getTurnoActual().restaurar(Integer.parseInt(c[2]), jugadores.get(c[3]), orden,
                    Integer.parseInt(c[4]), Integer.parseInt(c[5]), Integer.parseInt(c[6]));
            partida.getResultadosSorteo().clear();
            for (String par : c[12].isEmpty() ? new String[0] : c[12].split(",")) {
                String[] nv = par.split("=");
                partida.getResultadosSorteo().put(nv[0].replace('_', ' '), Integer.parseInt(nv[1]));
            }
            List<String> eventos = c[14].isEmpty() ? List.of() : Arrays.asList(c[14].split("\t"));
            partida.restaurar(EstadoPartida.valueOf(c[1]), jugadores.get(c[9]), Integer.parseInt(c[7]),
                    Integer.parseInt(c[8]), eventos, Integer.parseInt(c[13]));
        }
        if (nueva) {
            Partida copia = partida;
            entregaEventos.execute(() -> alIniciarPartida.accept(copia));
        }
    }

    /** Publica el aviso en la conexión local para que el TurnoController redibuje (como en modo local). */
    private void avisarEvento(EventoSala.Tipo tipo, String texto) {
        Sala actual = sala;
        if (actual != null) {
            Connection.getInstancia().notificar(new EventoSala(tipo, actual, texto));
        }
    }

    // ---- consultas ----

    public Jugador getJugador(String id) { return jugadores.get(id); }
    public Jugador getJugadorLocal() { return jugadores.get(idJugadorLocal); }
    public String getIdJugadorLocal() { return idJugadorLocal; }
    public Sala getSala() { return sala; }
    public Partida getPartida() { return partida; }
    public boolean estaConectado() { return socket != null && socket.isConnected() && !socket.isClosed(); }

    /** Ficha de un jugador de la copia local, por su número. */
    public Ficha getFicha(Jugador jugador, int idFicha) {
        return jugador.getFichas().stream().filter(f -> f.getIdFicha() == idFicha).findFirst().orElse(null);
    }

    public void setAlCambiarSala(Consumer<Sala> alCambiarSala) { this.alCambiarSala = alCambiarSala; }
    public void setAlIniciarPartida(Consumer<Partida> alIniciarPartida) { this.alIniciarPartida = alIniciarPartida; }
    public void setAlDesconectarse(Runnable alDesconectarse) { this.alDesconectarse = alDesconectarse; }
}
