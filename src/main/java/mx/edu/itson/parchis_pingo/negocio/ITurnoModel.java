package mx.edu.itson.parchis_pingo.negocio;

import java.util.List;
import mx.edu.itson.parchis_pingo.dominio.entidades.Ficha;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.ResultadoMovimiento;
import mx.edu.itson.parchis_pingo.dominio.entidades.Tablero;

/**
 * CU6 Ejercer Turno. Las operaciones lanzan {@link IllegalStateException} con
 * un mensaje para el usuario cuando la acción no está permitida.
 */
public interface ITurnoModel {

    /** El jugador en turno lanza el dado. */
    int lanzarDado();

    /** Fichas del jugador que pueden usar el tiro pendiente con ese valor. */
    List<Ficha> obtenerFichasMovibles(Jugador jugador, int valor);

    /** Mueve la ficha aplicando capturas, bloqueos, meta y tiro extra. */
    ResultadoMovimiento moverFicha(Ficha ficha, int valor);

    /** Si el jugador metió todas sus fichas, termina la partida. */
    boolean verificarGanador(Jugador jugador);

    /** El turno pasa al siguiente jugador en sentido horario. */
    Jugador pasarTurno();

    Tablero getTablero();

    /** El jugador en turno puede volver a lanzar (sacó 6 sin llegar a tres seguidos). */
    boolean tieneTiroExtra();

    /** Demostración: el siguiente lanzamiento dará este valor (0 = aleatorio). */
    void fijarSiguienteTiro(int valor);
}
