package mx.edu.itson.parchis_pingo.dominio.entidades;

import java.time.LocalDateTime;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoSolicitud;

/** CU4: petición de un invitado para entrar a una sala. */
public class SolicitudUnirse {

    private String codigoIngresado;
    private EstadoSolicitud estado;
    private LocalDateTime fechaHora;
    private final Jugador jugador;

    public SolicitudUnirse(String codigoIngresado, Jugador jugador) {
        this.codigoIngresado = codigoIngresado;
        this.jugador = jugador;
        this.estado = EstadoSolicitud.PENDIENTE;
        this.fechaHora = LocalDateTime.now();
    }

    public void aceptar() { estado = EstadoSolicitud.ACEPTADA; }
    public void rechazar() { estado = EstadoSolicitud.RECHAZADA; }

    public String getCodigoIngresado() { return codigoIngresado; }
    public EstadoSolicitud getEstado() { return estado; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public Jugador getJugador() { return jugador; }
}
