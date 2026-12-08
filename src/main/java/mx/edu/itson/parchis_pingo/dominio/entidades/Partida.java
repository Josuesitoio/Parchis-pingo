package mx.edu.itson.parchis_pingo.dominio.entidades;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoPartida;

/** Juego generado por la sala (CU3). Contiene el tablero, el dado y el turno. */
public class Partida {

    private static final int MAX_EVENTOS = 40;

    private String idPartida;
    private final String codigoSala;
    private EstadoPartida estado;
    private final List<Jugador> jugadores;
    private Turno turnoActual;
    private final Dado dado = new Dado();
    private final Tablero tablero = new Tablero();
    private final Map<String, Integer> resultadosSorteo = new LinkedHashMap<>();
    private final boolean reglasBarrera;
    private final boolean reglasCaptura;
    private Jugador ganador;
    private int ultimoValorDado;
    /** Cuántas veces se ha lanzado el dado (identifica cada tiro). */
    private int totalTiros;
    /** Bitácora de la partida (los últimos {@value #MAX_EVENTOS} eventos). */
    private final List<String> eventos = new ArrayList<>();
    /** Total de eventos registrados; los clientes lo usan para detectar cambios. */
    private int totalEventos;

    private Partida(Sala sala) {
        this.idPartida = UUID.randomUUID().toString().substring(0, 8);
        this.codigoSala = sala.getCodigoSala();
        this.estado = EstadoPartida.CREADA;
        this.jugadores = new ArrayList<>(sala.getJugadores());
        ConfiguracionPartida cfg = sala.getConfiguracion();
        this.reglasBarrera = cfg == null || cfg.isReglasBarrera();
        this.reglasCaptura = cfg == null || cfg.isReglasCaptura();
        // Todas las fichas empiezan en la base al iniciar la partida.
        for (Jugador j : jugadores) {
            j.setFichasEnMeta(0);
            j.getFichas().forEach(Ficha::regresarABase);
        }
    }

    /** Crea la partida a partir de la sala. */
    public static Partida crear(Sala sala) { return new Partida(sala); }

    public void iniciar() { estado = EstadoPartida.EN_CURSO; }

    public boolean estaEnCurso() { return estado == EstadoPartida.EN_CURSO; }

    public Turno getTurnoActual() { return turnoActual; }
    public void setTurnoActual(Turno turnoActual) { this.turnoActual = turnoActual; }

    /** CU6: el jugador en turno lanza el dado. */
    public int lanzarDado() {
        ultimoValorDado = dado.lanzar();
        totalTiros++;
        return ultimoValorDado;
    }

    /** CU6: pasa al siguiente jugador. */
    public Jugador siguienteTurno() { return turnoActual == null ? null : turnoActual.siguiente(); }

    /** CU6: termina la partida con un ganador. */
    public void finalizar(Jugador ganador) {
        this.ganador = ganador;
        this.estado = EstadoPartida.FINALIZADA;
        if (turnoActual != null) {
            turnoActual.setValorDado(0);
        }
        if (ganador != null) {
            agregarEvento("🏆 " + ganador.getNombreUsuario() + " ganó la partida.");
        }
    }

    /** Si un jugador abandona, sus fichas desaparecen y su turno se salta. */
    public void abandonarPartida(String idJugador) {
        if (estado != EstadoPartida.EN_CURSO) {
            return;
        }
        Jugador quienSale = null;
        for (Jugador j : jugadores) {
            if (j.getIdJugador().equals(idJugador) && j.isConectado()) {
                quienSale = j;
                j.setConectado(false);
                j.getFichas().clear();
            }
        }
        if (quienSale == null) {
            return;
        }
        agregarEvento("🚪 " + quienSale.getNombreUsuario() + " abandonó la partida.");
        tablero.actualizarPosiciones(jugadores);
        List<Jugador> conectados = jugadores.stream().filter(Jugador::isConectado).toList();
        if (conectados.size() <= 1) {
            finalizar(conectados.isEmpty() ? null : conectados.get(0));
            return;
        }
        if (turnoActual != null && turnoActual.getJugadorEnTurno() == quienSale) {
            Jugador siguiente = siguienteTurno();
            agregarEvento("👉 Turno de " + siguiente.getNombreUsuario() + ".");
        }
    }

    /**
     * Juego en red: el cliente copia el estado que le envió el servidor, que es
     * quien decide. Las fichas y el turno se copian aparte.
     */
    public synchronized void restaurar(EstadoPartida estado, Jugador ganador, int ultimoValorDado,
                                       int totalTiros, List<String> eventos, int totalEventos) {
        this.estado = estado;
        this.ganador = ganador;
        this.ultimoValorDado = ultimoValorDado;
        this.totalTiros = totalTiros;
        this.eventos.clear();
        this.eventos.addAll(eventos);
        this.totalEventos = totalEventos;
        tablero.actualizarPosiciones(jugadores);
    }

    public synchronized void agregarEvento(String evento) {
        eventos.add(evento);
        totalEventos++;
        while (eventos.size() > MAX_EVENTOS) {
            eventos.remove(0);
        }
    }

    public synchronized List<String> getEventos() { return new ArrayList<>(eventos); }
    public synchronized int getTotalEventos() { return totalEventos; }

    public String getIdPartida() { return idPartida; }
    public String getCodigoSala() { return codigoSala; }
    public EstadoPartida getEstado() { return estado; }
    public List<Jugador> getJugadores() { return jugadores; }
    public Dado getDado() { return dado; }
    public Tablero getTablero() { return tablero; }
    public Map<String, Integer> getResultadosSorteo() { return resultadosSorteo; }
    public boolean isReglasBarrera() { return reglasBarrera; }
    public boolean isReglasCaptura() { return reglasCaptura; }
    public Jugador getGanador() { return ganador; }
    public int getUltimoValorDado() { return ultimoValorDado; }
    public int getTotalTiros() { return totalTiros; }
}
