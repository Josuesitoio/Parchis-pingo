package mx.edu.itson.parchis_pingo.dominio.entidades;

/**
 * Ficha de un jugador. Empieza en la base (posición 0).
 *
 * <p>El avance se guarda como {@code progreso}: el número de casillas que la
 * ficha ha recorrido desde la salida de su color.</p>
 * <ul>
 *   <li>{@code -1}: en la base (estado BASE).</li>
 *   <li>{@code 0..50}: en el recorrido común (estado RECORRIDO).</li>
 *   <li>{@code 51..55}: en el pasillo de llegada de su color (estado PASILLO).</li>
 *   <li>{@code 56}: en la meta (estado META).</li>
 * </ul>
 * <p>{@code posicion} es la casilla absoluta del tablero (1..52) mientras la
 * ficha está en el recorrido, 0 en la base y 52 + n en el pasillo/meta.</p>
 */
public class Ficha {

    public static final String BASE = "BASE";
    public static final String RECORRIDO = "RECORRIDO";
    public static final String PASILLO = "PASILLO";
    public static final String META = "META";

    private int idFicha;
    private String color;
    private String estado;
    private int posicion;
    private int progreso;

    public Ficha(int idFicha, String color) {
        this.idFicha = idFicha;
        this.color = color;
        regresarABase();
    }

    /** CU6: coloca la ficha en la casilla de salida de su color. */
    public void salirDeBase() {
        moverA(0);
    }

    /** CU6: avanza la ficha el número de casillas indicado (sin validar reglas). */
    public void avanzar(int casillas) {
        moverA(Math.min(progreso + casillas, Tablero.PROGRESO_META));
    }

    /** Coloca la ficha en el progreso indicado y recalcula estado y posición. */
    public void moverA(int nuevoProgreso) {
        progreso = nuevoProgreso;
        if (progreso < 0) {
            regresarABase();
        } else if (progreso <= Tablero.ULTIMO_PROGRESO_RECORRIDO) {
            estado = RECORRIDO;
            posicion = Tablero.casillaAbsoluta(color, progreso);
        } else if (progreso < Tablero.PROGRESO_META) {
            estado = PASILLO;
            posicion = Tablero.TOTAL_CASILLAS + (progreso - Tablero.ULTIMO_PROGRESO_RECORRIDO);
        } else {
            progreso = Tablero.PROGRESO_META;
            estado = META;
            posicion = Tablero.TOTAL_CASILLAS + (progreso - Tablero.ULTIMO_PROGRESO_RECORRIDO);
        }
    }

    /** CU6: la ficha fue capturada y regresa a su base. */
    public void regresarABase() {
        posicion = 0;
        progreso = -1;
        estado = BASE;
    }

    public boolean estaEnBase() { return BASE.equals(estado); }
    public boolean estaEnRecorrido() { return RECORRIDO.equals(estado); }
    public boolean estaEnPasillo() { return PASILLO.equals(estado); }
    public boolean estaEnMeta() { return META.equals(estado); }

    public int getIdFicha() { return idFicha; }
    public String getColor() { return color; }
    public String getEstado() { return estado; }
    public int getPosicion() { return posicion; }
    public int getProgreso() { return progreso; }
}
