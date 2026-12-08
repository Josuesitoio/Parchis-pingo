package mx.edu.itson.parchis_pingo.datos;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.dominio.entidades.Usuario;
import mx.edu.itson.parchis_pingo.dominio.eventos.EventoSala;
import mx.edu.itson.parchis_pingo.dominio.eventos.ServidorListener;

/**
 * Capa de DATOS: almacén en memoria de usuarios y salas, y avisos en tiempo
 * real a quien se suscriba a una sala (simula Firebase / el servidor).
 *
 * <p>Solo la usa la capa de negocio. No sabe nada de Swing: el hilo en el que
 * se entregan los avisos lo decide quien arma el programa
 * ({@link #setEntregaEventos}).</p>
 */
public final class Connection {

    private static final Connection INSTANCIA = new Connection();

    private volatile boolean conectado = true;
    private final Map<String, Usuario> usuarios = new ConcurrentHashMap<>();
    private final Map<String, Sala> salas = new ConcurrentHashMap<>();
    private final Map<String, String> codigosRecuperacion = new ConcurrentHashMap<>();
    private final Map<String, List<ServidorListener>> suscriptores = new ConcurrentHashMap<>();
    /** Dónde se ejecuta cada aviso (en Swing: el hilo de la ventana). Por defecto, en el mismo hilo. */
    private volatile Executor entregaEventos = Runnable::run;

    private Connection() {
        String[][] demo = {
            {"ana@itson.mx", "Ana", "Zorro"},
            {"beto@itson.mx", "Beto", "Buho"},
            {"carla@itson.mx", "Carla", "Gato"},
            {"dani@itson.mx", "Dani", "Panda"}};
        int id = 1;
        for (String[] d : demo) {
            usuarios.put(d[0], new Usuario("U" + id++, d[0], "1234", d[1], d[2]));
        }
    }

    public static Connection getInstancia() { return INSTANCIA; }

    public void setEntregaEventos(Executor entregaEventos) { this.entregaEventos = entregaEventos; }

    // ---- estado de la red (permite simular fallas) ----
    public boolean isConectado() { return conectado; }
    public void setConectado(boolean conectado) { this.conectado = conectado; }

    // ---- usuarios (Firebase Authentication simulado) ----
    public Usuario buscarUsuario(String email) { return email == null ? null : usuarios.get(email.trim().toLowerCase()); }
    public void guardarUsuario(Usuario u) { usuarios.put(u.getEmail().trim().toLowerCase(), u); }
    public int totalUsuarios() { return usuarios.size(); }
    public void guardarCodigoRecuperacion(String email, String codigo) { codigosRecuperacion.put(email.trim().toLowerCase(), codigo); }
    public String obtenerCodigoRecuperacion(String email) { return codigosRecuperacion.get(email.trim().toLowerCase()); }

    // ---- salas ----
    public void guardarSala(Sala sala) { salas.put(sala.getCodigoSala(), sala); }
    public Sala buscarSala(String codigo) { return codigo == null ? null : salas.get(codigo.trim().toUpperCase()); }
    public boolean existeSala(String codigo) { return buscarSala(codigo) != null; }

    // ---- notificaciones en tiempo real (simula WebSocket / listeners de Firebase) ----
    public void suscribir(String codigoSala, ServidorListener l) {
        suscriptores.computeIfAbsent(codigoSala, k -> new CopyOnWriteArrayList<>()).add(l);
    }

    public void desuscribir(String codigoSala, ServidorListener l) {
        List<ServidorListener> ls = suscriptores.get(codigoSala);
        if (ls != null) {
            ls.remove(l);
        }
    }

    public void notificar(EventoSala evento) {
        List<ServidorListener> ls = suscriptores.get(evento.getSala().getCodigoSala());
        if (ls == null) {
            return;
        }
        for (ServidorListener l : ls) {
            entregaEventos.execute(() -> l.eventoSala(evento));
        }
    }
}
