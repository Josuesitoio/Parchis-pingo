package mx.edu.itson.parchis_pingo.dominio.entidades;

import java.util.ArrayList;
import java.util.List;

/**
 * Tablero central: 52 casillas del recorrido común (cruz de 15x15) más un
 * pasillo de llegada de 5 casillas por color y la meta.
 *
 * <p>El recorrido se juega en sentido horario: Rojo (casilla 1), Verde (14),
 * Amarillo (27) y Azul (40). Cada color sale de su casilla de salida y, tras
 * recorrer 51 casillas, entra a su pasillo.</p>
 */
public class Tablero {

    public static final int TOTAL_CASILLAS = 52;
    public static final int CASILLAS_PASILLO = 5;
    /** Último progreso dentro del recorrido común (casilla de entrada al pasillo). */
    public static final int ULTIMO_PROGRESO_RECORRIDO = 50;
    /** Progreso que representa la meta. */
    public static final int PROGRESO_META = ULTIMO_PROGRESO_RECORRIDO + CASILLAS_PASILLO + 1;
    /** Colores en el orden en que se recorre el tablero (sentido horario). */
    public static final String[] COLORES_HORARIO = {"Rojo", "Verde", "Amarillo", "Azul"};

    private static final int CASILLAS_POR_COLOR = TOTAL_CASILLAS / 4;
    /** Distancia entre la salida de un color y el seguro que le sigue. */
    private static final int DISTANCIA_SEGURO = 8;

    private final List<Casilla> casillas = new ArrayList<>();

    public Tablero() {
        for (int i = 1; i <= TOTAL_CASILLAS; i++) {
            String tipo = Casilla.NORMAL;
            if (esSalida(i)) {
                tipo = Casilla.SALIDA;
            } else if (esSeguro(i)) {
                tipo = Casilla.SEGURO;
            }
            casillas.add(new Casilla(i, tipo));
        }
    }

    /** Posición del color en el sentido horario (Rojo 0, Verde 1, Amarillo 2, Azul 3). */
    public static int indiceColor(String color) {
        for (int i = 0; i < COLORES_HORARIO.length; i++) {
            if (COLORES_HORARIO[i].equalsIgnoreCase(color)) {
                return i;
            }
        }
        return 0;
    }

    /** Casilla absoluta (1..52) donde sale cada color. */
    public static int casillaSalida(String color) {
        return indiceColor(color) * CASILLAS_POR_COLOR + 1;
    }

    /** Convierte el progreso de una ficha (0..50) a la casilla absoluta (1..52). */
    public static int casillaAbsoluta(String color, int progreso) {
        return ((casillaSalida(color) - 1 + progreso) % TOTAL_CASILLAS) + 1;
    }

    public static boolean esSalida(int casilla) {
        return (casilla - 1) % CASILLAS_POR_COLOR == 0;
    }

    /** Las salidas y la casilla 8 posiciones después de cada salida son seguras. */
    public static boolean esSeguro(int casilla) {
        return esSalida(casilla) || (casilla - 1) % CASILLAS_POR_COLOR == DISTANCIA_SEGURO;
    }

    /** CU6: casilla del recorrido común (1..52); null fuera del recorrido. */
    public Casilla getCasilla(int posicion) {
        return posicion >= 1 && posicion <= TOTAL_CASILLAS ? casillas.get(posicion - 1) : null;
    }

    /** CU6: recoloca las fichas del recorrido común en sus casillas. */
    public void actualizarPosiciones(List<Jugador> jugadores) {
        casillas.forEach(Casilla::vaciar);
        for (Jugador j : jugadores) {
            for (Ficha f : j.getFichas()) {
                if (f.estaEnRecorrido()) {
                    getCasilla(f.getPosicion()).agregarFicha(f);
                }
            }
        }
    }

    public List<Casilla> getCasillas() { return casillas; }
}
