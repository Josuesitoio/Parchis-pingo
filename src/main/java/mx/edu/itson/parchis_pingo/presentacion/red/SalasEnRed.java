package mx.edu.itson.parchis_pingo.presentacion.red;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lista de jugadores conectados por sala, compartida por todos los hilos.
 *
 * <p>Como varios hilos la usan al mismo tiempo (uno por jugador), todos sus
 * métodos son {@code synchronized}: solo un hilo a la vez puede agregar,
 * quitar o recorrer la lista. Esto es la "sincronización" que el manual
 * menciona para un chat en el que todos ven los mensajes de todos.</p>
 */
public final class SalasEnRed {

    private static final Map<String, List<AtiendeJugador>> JUGADORES = new HashMap<>();

    private SalasEnRed() { }

    public static synchronized void agregar(String codigoSala, AtiendeJugador jugador) {
        JUGADORES.computeIfAbsent(codigoSala, k -> new ArrayList<>()).add(jugador);
    }

    public static synchronized void quitar(String codigoSala, AtiendeJugador jugador) {
        List<AtiendeJugador> lista = JUGADORES.get(codigoSala);
        if (lista != null) {
            lista.remove(jugador);
            if (lista.isEmpty()) {
                JUGADORES.remove(codigoSala);
            }
        }
    }

    /** Envía las líneas, en orden, a TODOS los jugadores conectados a la sala. */
    public static synchronized void difundir(String codigoSala, String... lineas) {
        for (AtiendeJugador jugador : JUGADORES.getOrDefault(codigoSala, List.of())) {
            for (String linea : lineas) {
                jugador.enviar(linea);
            }
        }
    }

    public static synchronized int conectados(String codigoSala) {
        return JUGADORES.getOrDefault(codigoSala, List.of()).size();
    }
}
