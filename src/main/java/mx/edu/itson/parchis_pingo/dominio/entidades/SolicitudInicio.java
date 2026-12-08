package mx.edu.itson.parchis_pingo.dominio.entidades;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoRespuesta;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoSolicitud;

/**
 * CU5 Solicitar Inicio de Juego (StartRequest). La genera el Host Admin y
 * registra la respuesta de cada participante.
 */
public class SolicitudInicio {

    private final String idSolicitud;
    private final int timeoutSegundos;
    private EstadoSolicitud estado;
    private final LocalDateTime fechaCreacion;
    private final Map<String, RespuestaJugador> respuestas = new LinkedHashMap<>();

    public SolicitudInicio(int timeoutSegundos, List<Jugador> jugadores) {
        this.idSolicitud = UUID.randomUUID().toString().substring(0, 8);
        this.timeoutSegundos = timeoutSegundos;
        this.estado = EstadoSolicitud.PENDIENTE;
        this.fechaCreacion = LocalDateTime.now();
        for (Jugador j : jugadores) {
            respuestas.put(j.getIdJugador(), new RespuestaJugador(j.getIdJugador()));
        }
    }

    public synchronized void registrarRespuesta(String idJugador, EstadoRespuesta respuesta) {
        respuestas.computeIfAbsent(idJugador, RespuestaJugador::new).setEstado(respuesta);
    }

    public synchronized boolean estaTotalmenteAceptada() {
        return respuestas.values().stream().allMatch(r -> r.getEstado() == EstadoRespuesta.LISTO);
    }

    public synchronized boolean hayRechazo() {
        return respuestas.values().stream().anyMatch(r -> r.getEstado() == EstadoRespuesta.NO_LISTO);
    }

    public synchronized boolean huboRechazo() {
        return hayRechazo();
    }

    public boolean haExpirado() { return segundosRestantes() <= 0; }

    public boolean estaExpirada() { return haExpirado(); }

    public int segundosRestantes() {
        long pasados = Duration.between(fechaCreacion, LocalDateTime.now()).getSeconds();
        return (int) Math.max(0, timeoutSegundos - pasados);
    }

    public void cancelar() { estado = EstadoSolicitud.CANCELADA; }

    public void cancelarPorTimeout() { estado = EstadoSolicitud.EXPIRADA; }

    public void cancelarPorRechazo() { estado = EstadoSolicitud.RECHAZADA; }

    public synchronized Map<String, EstadoRespuesta> getEstados() {
        Map<String, EstadoRespuesta> m = new LinkedHashMap<>();
        respuestas.forEach((id, r) -> m.put(id, r.getEstado()));
        return m;
    }

    public synchronized List<String> getIdsNoListos() {
        List<String> ids = new ArrayList<>();
        respuestas.forEach((id, r) -> { if (r.getEstado() != EstadoRespuesta.LISTO) ids.add(id); });
        return ids;
    }

    public String getIdSolicitud() { return idSolicitud; }
    public int getTimeoutSegundos() { return timeoutSegundos; }
    public EstadoSolicitud getEstado() { return estado; }
    public void setEstado(EstadoSolicitud estado) { this.estado = estado; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
}
