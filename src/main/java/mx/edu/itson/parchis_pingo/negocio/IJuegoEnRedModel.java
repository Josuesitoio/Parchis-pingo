package mx.edu.itson.parchis_pingo.negocio;

import java.io.IOException;
import java.util.function.Consumer;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.dominio.entidades.Usuario;

/**
 * Juego en red por sockets: conectarse al ServidorParchis, crear o unirse a
 * una sala y, cuando inicia, obtener el modelo de turno que juega por la red.
 * Las operaciones lanzan IllegalStateException con el mensaje del servidor.
 */
public interface IJuegoEnRedModel {

    void conectar(String ip, int puerto, Usuario usuario) throws IOException;

    /** Regresa el código de la sala creada. */
    String crearSala(int capacidad, String color);

    void unirse(String codigoSala, String color);

    void cambiarListo();

    void iniciarPartida();

    void salir();

    void cerrar();

    boolean estaConectado();

    Sala getSala();

    Jugador getJugadorLocal();

    /** CU6 por la red: ITurnoModel que manda cada acción al servidor. */
    ITurnoModel crearTurnoModel();

    void setAlCambiarSala(Consumer<Sala> alCambiarSala);

    void setAlIniciarPartida(Consumer<Partida> alIniciarPartida);

    void setAlDesconectarse(Runnable alDesconectarse);
}
