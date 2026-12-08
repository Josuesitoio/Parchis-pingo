package mx.edu.itson.parchis_pingo.negocio;

import java.util.Map;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;

/** CU3 Iniciar Partida. */
public interface IPartidaModel {

    Sala obtenerSala(String codigoSala);

    /** Regresa null si se cumplen los requisitos; si no, el motivo. */
    String validarRequisitosInicio(Sala sala);

    Partida crearPartida(Sala sala);

    Map<Jugador, Integer> sortearPrimerTurno(Partida partida);

    void notificarInicio(Partida partida);

    /** El jugador sale de la partida: sus fichas se retiran y su turno se salta. */
    void abandonarPartida(Partida partida, String idJugador);

    /** CU6: modelo de turno para jugar esta partida. */
    ITurnoModel crearTurnoModel(Partida partida);
}
