package mx.edu.itson.parchis_pingo.dominio.entidades;

import mx.edu.itson.parchis_pingo.dominio.enums.EstadoRespuesta;

/** CU5 (PlayerResponse): respuesta de un jugador a la solicitud de inicio. */
public class RespuestaJugador {

    private final String idJugador;
    private EstadoRespuesta estado = EstadoRespuesta.RESPONDIENDO;

    public RespuestaJugador(String idJugador) { this.idJugador = idJugador; }

    public String getIdJugador() { return idJugador; }
    public EstadoRespuesta getEstado() { return estado; }
    public void setEstado(EstadoRespuesta estado) { this.estado = estado; }
}
