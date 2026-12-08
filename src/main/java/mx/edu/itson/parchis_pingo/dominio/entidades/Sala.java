package mx.edu.itson.parchis_pingo.dominio.entidades;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoSala;

/**
 * Sala de juego identificada por un código. Reúne de 2 a 4 jugadores.
 */
public class Sala {

    public static final String[] COLORES = {"Rojo", "Azul", "Amarillo", "Verde"};

    private String codigoSala;
    private int capacidad;
    private EstadoSala estado;
    private final List<Jugador> jugadores = new ArrayList<>();
    private final ConfiguracionPartida configuracion;
    private final LocalDateTime fechaCreacion;
    private final List<SolicitudUnirse> solicitudes = new ArrayList<>();
    private SolicitudInicio solicitudInicio;
    private Partida partida;

    public Sala(ConfiguracionPartida configuracion) {
        this.configuracion = configuracion;
        this.codigoSala = configuracion.getCodigoSala();
        this.capacidad = configuracion.getNumJugadores();
        this.estado = EstadoSala.ESPERANDO;
        this.fechaCreacion = LocalDateTime.now();
    }

    /** CU4: el código coincide con el de esta sala. */
    public boolean validarCodigo(String codigo) {
        return codigo != null && codigo.trim().equalsIgnoreCase(codigoSala);
    }

    public synchronized boolean estaLlena() { return jugadores.size() >= capacidad; }

    public synchronized boolean agregarJugador(Jugador jugador) {
        if (estaLlena() || estado == EstadoSala.EN_JUEGO) {
            return false;
        }
        if (!jugador.esHost() && !colorDisponible(jugador.getColor())) {
            jugador.setColor(siguienteColorLibre());
        }
        return jugadores.add(jugador);
    }

    public synchronized boolean removerJugador(String idJugador) {
        return jugadores.removeIf(j -> j.getIdJugador().equals(idJugador));
    }

    public synchronized List<Jugador> getJugadores() { return new ArrayList<>(jugadores); }

    public synchronized boolean estanTodosListos() {
        return !jugadores.isEmpty() && jugadores.stream().allMatch(Jugador::isListo);
    }

    /** CU5 (isReadyToStart): al menos 2 jugadores y todos listos. */
    public boolean estaListaParaIniciar() { return jugadores.size() >= 2 && estanTodosListos(); }

    /** CU5 (createStartRequest). */
    public SolicitudInicio crearSolicitudInicio(int timeoutSegundos) {
        solicitudInicio = new SolicitudInicio(timeoutSegundos, getJugadores());
        estado = EstadoSala.INICIO_SOLICITADO;
        return solicitudInicio;
    }

    /** CU3: la sala pasa a estado de juego. */
    public void iniciarPartida() { estado = EstadoSala.EN_JUEGO; }

    public synchronized boolean colorDisponible(String color) {
        return jugadores.stream().noneMatch(j -> j.getColor().equals(color));
    }

    public synchronized String siguienteColorLibre() {
        for (String c : COLORES) {
            if (colorDisponible(c)) {
                return c;
            }
        }
        return COLORES[0];
    }

    public synchronized long contarListos() { return jugadores.stream().filter(Jugador::isListo).count(); }

    public String getCodigoSala() { return codigoSala; }
    public int getCapacidad() { return capacidad; }
    public EstadoSala getEstado() { return estado; }
    public void setEstado(EstadoSala estado) { this.estado = estado; }
    public ConfiguracionPartida getConfiguracion() { return configuracion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public List<SolicitudUnirse> getSolicitudes() { return solicitudes; }
    public SolicitudInicio getSolicitudInicio() { return solicitudInicio; }
    public void setSolicitudInicio(SolicitudInicio solicitudInicio) { this.solicitudInicio = solicitudInicio; }
    public Partida getPartida() { return partida; }
    public void setPartida(Partida partida) { this.partida = partida; }
}
