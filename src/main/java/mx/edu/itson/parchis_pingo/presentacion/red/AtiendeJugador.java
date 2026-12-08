package mx.edu.itson.parchis_pingo.presentacion.red;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import java.util.StringJoiner;
import java.util.concurrent.atomic.AtomicInteger;
import mx.edu.itson.parchis_pingo.negocio.IInicioModel;
import mx.edu.itson.parchis_pingo.negocio.IPartidaModel;
import mx.edu.itson.parchis_pingo.dominio.entidades.ConfiguracionPartida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Ficha;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.JugadorAdmin;
import mx.edu.itson.parchis_pingo.dominio.entidades.JugadorInvitado;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.ResultadoMovimiento;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.dominio.entidades.Tablero;
import mx.edu.itson.parchis_pingo.dominio.entidades.Usuario;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoSala;
import mx.edu.itson.parchis_pingo.dominio.eventos.EventoSala;
import mx.edu.itson.parchis_pingo.dominio.protocolo.Protocolo;

/**
 * Atiende a UN jugador conectado, con las reglas del {@link Protocolo}
 * (como AtiendeComandos del manual). Implementa Runnable: su run() es lo que
 * hace el hilo de este jugador.
 *
 * <p>Cada línea que llega es un comando. El servidor lo valida con el modelo
 * del juego (capa de negocio: IPartidaModel, ITurnoModel), avisa del cambio a
 * todos los jugadores de la sala y al final responde OK o ERROR a quien lo
 * pidió. Un comando incorrecto nunca tumba al hilo: se responde ERROR.</p>
 */
public class AtiendeJugador implements Runnable {

    private static final AtomicInteger CONTADOR = new AtomicInteger();

    private final Socket cliente;                 // el socket de ESTE jugador
    private final boolean modoDemo;
    private final IInicioModel inicioModel;       // capa de negocio: crear salas
    private final IPartidaModel partidaModel;     // capa de negocio: salas, partidas y turnos

    private PrintWriter salida;
    private Usuario usuario;
    private Jugador jugador;
    private Sala sala;

    public AtiendeJugador(Socket cliente, boolean modoDemo,
                          IInicioModel inicioModel, IPartidaModel partidaModel) {   // lo recibe del servidor
        this.cliente = cliente;
        this.modoDemo = modoDemo;
        this.inicioModel = inicioModel;
        this.partidaModel = partidaModel;
    }

    @Override
    public void run() {                                          // esto se ejecuta en el hilo nuevo
        String hilo = Thread.currentThread().getName();
        try {
            System.out.println(hilo + " atiende al jugador del puerto " + cliente.getPort());
            Scanner entrada = new Scanner(cliente.getInputStream(), StandardCharsets.UTF_8);
            salida = new PrintWriter(new OutputStreamWriter(cliente.getOutputStream(), StandardCharsets.UTF_8), true);

            while (entrada.hasNextLine()) {                      // mientras el jugador siga conectado
                String mensaje = entrada.nextLine();
                System.out.println(hilo + " - " + quien() + " pidio: " + mensaje);
                enviar(responder(mensaje));                      // la respuesta va al final
            }
            System.out.println(hilo + " termino con " + quien());
        } catch (IOException e) {                                // run() no puede usar "throws"
            System.out.println("Error con " + quien() + ": " + e.getMessage());
        } finally {
            salirDeSala();
            try {
                cliente.close();
            } catch (IOException ignorado) {
                // el socket ya estaba cerrado
            }
        }
    }

    /** Escribe una línea a este jugador. La usan su hilo y los de los demás (difusión). */
    public synchronized void enviar(String linea) {
        if (salida != null) {
            salida.println(linea);
        }
    }

    // ---- la lógica del proyecto va aquí ----

    private String responder(String mensaje) {
        String[] partes = mensaje.trim().split("\\s+");
        String comando = partes[0].toUpperCase();
        try {
            return switch (comando) {
                case "ENTRAR" -> entrar(partes);
                case "CREAR" -> crear(partes);
                case "UNIRSE" -> unirse(partes);
                case "LISTO" -> listo();
                case "INICIAR" -> iniciar();
                case "LANZAR" -> lanzar(partes);
                case "MOVIBLES" -> movibles(partes);
                case "MOVER" -> mover(partes);
                case "GANADOR" -> ganador();
                case "EXTRA" -> extra();
                case "PASAR" -> pasar();
                case "SALIR" -> salir();
                default -> "ERROR " + comando + " comando desconocido";
            };
        } catch (NumberFormatException e) {                      // un dato malo no debe tumbar al hilo
            return "ERROR " + comando + " numeros invalidos";
        } catch (IndexOutOfBoundsException e) {
            return "ERROR " + comando + " faltan datos";
        } catch (IllegalStateException e) {                      // una regla del juego no se cumple
            return "ERROR " + comando + " " + e.getMessage();
        }
    }

    // ---- CU2 / CU1 / CU4 / CU5: entrar, crear sala, unirse y estar listo ----

    private String entrar(String[] partes) {
        String nombre = partes[1].replace('_', ' ');
        String avatar = partes.length > 2 ? partes[2] : "Zorro";
        usuario = new Usuario("J" + CONTADOR.incrementAndGet(), partes[1] + "@red", "", nombre, avatar);
        return "OK ENTRAR " + usuario.getIdUsuario();
    }

    private String crear(String[] partes) {
        exigirUsuarioSinSala();
        int capacidad = Integer.parseInt(partes[1]);
        String color = validarColor(partes[2]);
        if (capacidad < 2 || capacidad > 4) {
            throw new IllegalStateException("La sala debe ser de 2 a 4 jugadores.");
        }
        ConfiguracionPartida config = new ConfiguracionPartida(capacidad, color, "Clasico", true, true, 0);
        config.setCodigoSala(inicioModel.generarCodigoSala());
        if (!inicioModel.crearSala(config)) {
            throw new IllegalStateException("Error de conexion, intente de nuevo.");
        }
        Sala nueva = inicioModel.obtenerSala(config.getCodigoSala());
        Jugador anfitrion = new JugadorAdmin(usuario, color);
        anfitrion.setListo(true);
        nueva.agregarJugador(anfitrion);
        entrarASala(nueva, anfitrion);
        return "OK CREAR " + nueva.getCodigoSala();
    }

    private String unirse(String[] partes) {
        exigirUsuarioSinSala();
        Sala buscada = partidaModel.obtenerSala(partes[1]);
        if (buscada == null) {
            throw new IllegalStateException("El codigo de sala no existe.");
        }
        Jugador invitado = new JugadorInvitado(usuario, validarColor(partes[2]));
        synchronized (buscada) {
            if (buscada.getEstado() == EstadoSala.EN_JUEGO) {
                throw new IllegalStateException("La partida ya inicio.");
            }
            if (!buscada.agregarJugador(invitado)) {
                throw new IllegalStateException("La sala ya esta llena.");
            }
        }
        entrarASala(buscada, invitado);
        return "OK UNIRSE " + buscada.getCodigoSala() + " " + invitado.getColor();
    }

    private String listo() {
        exigirSala();
        if (sala.getPartida() != null) {
            throw new IllegalStateException("La partida ya inicio.");
        }
        jugador.setListo(!jugador.isListo());
        SalasEnRed.difundir(sala.getCodigoSala(), Protocolo.sala(sala));
        return "OK LISTO " + (jugador.isListo() ? "SI" : "NO");
    }

    // ---- CU3: iniciar la partida ----

    private String iniciar() {
        exigirSala();
        if (!jugador.esHost()) {
            throw new IllegalStateException("Solo el anfitrion puede iniciar la partida.");
        }
        Partida partida;
        synchronized (sala) {
            if (sala.getPartida() != null) {
                throw new IllegalStateException("La partida ya inicio.");
            }
            String motivo = partidaModel.validarRequisitosInicio(sala);
            if (motivo != null) {
                throw new IllegalStateException(motivo);
            }
            partida = partidaModel.crearPartida(sala);
            partidaModel.sortearPrimerTurno(partida);
        }
        SalasEnRed.difundir(sala.getCodigoSala(), Protocolo.sala(sala), Protocolo.partida(partida),
                Protocolo.evento(EventoSala.Tipo.TURNO_CAMBIADO, ultimoEvento(partida)));
        return "OK INICIAR";
    }

    // ---- CU6: ejercer turno (cada comando es un método de ITurnoModel) ----

    private String lanzar(String[] partes) {
        Partida partida = partidaEnMiTurno();
        if (modoDemo && partes.length > 1) {
            partida.getDado().forzarSiguiente(Integer.parseInt(partes[1]));
        }
        int valor = partidaModel.crearTurnoModel(partida).lanzarDado();
        difundirPartida(partida, EventoSala.Tipo.DADO_LANZADO);
        return "OK LANZAR " + valor;
    }

    private String movibles(String[] partes) {
        Partida partida = partidaEnMiTurno();
        List<Ficha> fichas = partidaModel.crearTurnoModel(partida)
                .obtenerFichasMovibles(jugador, Integer.parseInt(partes[1]));
        StringJoiner ids = new StringJoiner(" ");
        fichas.forEach(f -> ids.add(String.valueOf(f.getIdFicha())));
        return ("OK MOVIBLES " + ids).trim();
    }

    private String mover(String[] partes) {
        Partida partida = partidaEnMiTurno();
        int idFicha = Integer.parseInt(partes[1]);
        int valor = Integer.parseInt(partes[2]);
        Ficha ficha = jugador.getFichas().stream().filter(f -> f.getIdFicha() == idFicha).findFirst().orElse(null);
        ResultadoMovimiento r = partidaModel.crearTurnoModel(partida).moverFicha(ficha, valor);
        difundirPartida(partida, EventoSala.Tipo.MOVIMIENTO_REALIZADO);
        return "OK MOVER " + bit(r.isHuboCaptura()) + " " + bit(r.isFormoBloqueo()) + " "
                + bit(r.isLlegoAMeta()) + " " + bit(r.isTurnoExtra()) + " " + r.getProgresoInicial();
    }

    private String ganador() {
        Partida partida = partidaEnMiTurno();
        boolean gano = partidaModel.crearTurnoModel(partida).verificarGanador(jugador);
        if (gano) {
            difundirPartida(partida, EventoSala.Tipo.PARTIDA_FINALIZADA);
        }
        return "OK GANADOR " + (gano ? "SI" : "NO");
    }

    private String extra() {
        Partida partida = partidaEnMiTurno();
        return "OK EXTRA " + (partidaModel.crearTurnoModel(partida).tieneTiroExtra() ? "SI" : "NO");
    }

    private String pasar() {
        Partida partida = partidaEnMiTurno();
        Jugador siguiente = partidaModel.crearTurnoModel(partida).pasarTurno();
        difundirPartida(partida, EventoSala.Tipo.TURNO_CAMBIADO);
        return "OK PASAR " + siguiente.getIdJugador();
    }

    private String salir() {
        salirDeSala();
        return "OK SALIR";
    }

    // ---- apoyo ----

    private void entrarASala(Sala nueva, Jugador quien) {
        sala = nueva;
        jugador = quien;
        SalasEnRed.agregar(sala.getCodigoSala(), this);
        SalasEnRed.difundir(sala.getCodigoSala(), Protocolo.sala(sala));
    }

    /** Al salir o desconectarse: si estaba jugando abandona la partida; si no, deja la sala. */
    private void salirDeSala() {
        if (sala == null) {
            return;
        }
        String codigo = sala.getCodigoSala();
        SalasEnRed.quitar(codigo, this);
        Partida partida = sala.getPartida();
        if (partida != null) {
            partidaModel.abandonarPartida(partida, jugador.getIdJugador());
            SalasEnRed.difundir(codigo, Protocolo.sala(sala), Protocolo.partida(partida),
                    Protocolo.evento(EventoSala.Tipo.TURNO_CAMBIADO, ultimoEvento(partida)));
        } else {
            sala.removerJugador(jugador.getIdJugador());
            SalasEnRed.difundir(codigo, Protocolo.sala(sala));
        }
        System.out.println(jugador.getNombreUsuario() + " salio de la sala " + codigo);
        sala = null;
        jugador = null;
    }

    /** Envía a todos el nuevo estado de la partida y, después, el aviso de lo que pasó. */
    private void difundirPartida(Partida partida, EventoSala.Tipo tipo) {
        SalasEnRed.difundir(sala.getCodigoSala(), Protocolo.partida(partida),
                Protocolo.evento(tipo, ultimoEvento(partida)));
    }

    private Partida partidaEnMiTurno() {
        exigirSala();
        Partida partida = sala.getPartida();
        if (partida == null || !partida.estaEnCurso()) {
            throw new IllegalStateException("No hay una partida en curso.");
        }
        Jugador enTurno = partida.getTurnoActual().getJugadorEnTurno();
        if (enTurno == null || !enTurno.getIdJugador().equals(jugador.getIdJugador())) {
            throw new IllegalStateException("No es tu turno.");
        }
        return partida;
    }

    private void exigirUsuarioSinSala() {
        if (usuario == null) {
            throw new IllegalStateException("Primero envia ENTRAR nombre avatar.");
        }
        if (sala != null) {
            throw new IllegalStateException("Ya estas en una sala.");
        }
    }

    private void exigirSala() {
        if (sala == null) {
            throw new IllegalStateException("No estas en ninguna sala.");
        }
    }

    private static String validarColor(String color) {
        for (String c : Tablero.COLORES_HORARIO) {
            if (c.equalsIgnoreCase(color)) {
                return c;
            }
        }
        throw new IllegalStateException("Color invalido: usa Rojo, Verde, Amarillo o Azul.");
    }

    private static String ultimoEvento(Partida partida) {
        List<String> eventos = partida.getEventos();
        return eventos.isEmpty() ? "" : eventos.get(eventos.size() - 1);
    }

    private String quien() {
        if (jugador != null) {
            return jugador.getNombreUsuario();
        }
        return usuario != null ? usuario.getNombreUsuario() : "el cliente del puerto " + cliente.getPort();
    }

    private static String bit(boolean valor) { return valor ? "1" : "0"; }
}
