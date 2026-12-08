package mx.edu.itson.parchis_pingo.dominio.entidades;

import java.util.ArrayList;
import java.util.List;

/**
 * Reglas del parchís. En CU3 valida los requisitos para iniciar y en CU6
 * valida los movimientos sobre el tablero de la partida.
 *
 * <ul>
 *   <li>Se sale de la base con un 5. Al salir se come a la ficha rival que
 *       esté en la salida (si la captura está activa).</li>
 *   <li>Un 6 da tiro extra; al tercer 6 seguido se pierde el turno y la
 *       última ficha movida regresa a casa.</li>
 *   <li>Bloqueo (si está activo): dos fichas del mismo color en una casilla
 *       impiden el paso a todas las fichas; máximo 2 fichas por casilla.</li>
 *   <li>Captura (si está activa): caer en una casilla no segura con una sola
 *       ficha rival la regresa a su base.</li>
 *   <li>Para llegar a la meta se necesita el número exacto.</li>
 * </ul>
 */
public class ReglasJuego {

    public static final int VALOR_SALIDA = 5;
    public static final int VALOR_TIRO_EXTRA = 6;
    public static final int MAX_FICHAS_POR_CASILLA = 2;
    /** Progreso que indica que la ficha no puede moverse. */
    public static final int SIN_DESTINO = Integer.MIN_VALUE;

    private int maxTirosSeguidos = 3;
    /** Partida sobre la que se validan los movimientos (CU6); null en CU3. */
    private final Partida partida;

    public ReglasJuego() {
        this(null);
    }

    public ReglasJuego(Partida partida) {
        this.partida = partida;
    }

    // ---- CU3 Iniciar Partida ----

    public boolean validarRequisitosInicio(Sala sala) {
        return cumpleMinimoJugadores(sala) && !hayJugadorDesconectado(sala) && sala.estanTodosListos();
    }

    public boolean hayJugadorDesconectado(Sala sala) {
        return sala.getJugadores().stream().anyMatch(j -> !j.isConectado());
    }

    public boolean cumpleMinimoJugadores(Sala sala) { return sala.getJugadores().size() >= 2; }

    // ---- CU6 Ejercer Turno ----

    public int getMaxTirosSeguidos() { return maxTirosSeguidos; }

    /** Solo un 5 saca una ficha de la base. */
    public boolean puedeSalirDeBase(int valor) { return valor == VALOR_SALIDA; }

    /** La ficha puede moverse con el valor del dado. */
    public boolean validarMovimiento(Ficha ficha, int valor) {
        return calcularDestino(ficha, valor) != SIN_DESTINO;
    }

    /**
     * Progreso al que llegaría la ficha con el valor del dado.
     *
     * @return el progreso destino o {@link #SIN_DESTINO} si las reglas no lo permiten.
     */
    public int calcularDestino(Ficha ficha, int valor) {
        if (ficha == null || ficha.estaEnMeta() || valor < 1 || valor > 6) {
            return SIN_DESTINO;
        }
        Tablero tablero = partida.getTablero();
        String color = ficha.getColor();

        if (ficha.estaEnBase()) {
            boolean cabe = cabeEn(tablero.getCasilla(Tablero.casillaSalida(color)), ficha);
            return puedeSalirDeBase(valor) && cabe ? 0 : SIN_DESTINO;
        }

        int destino = ficha.getProgreso() + valor;
        if (destino > Tablero.PROGRESO_META) {
            return SIN_DESTINO; // Se necesita el número exacto para entrar a la meta.
        }
        if (partida.isReglasBarrera()) {
            int hasta = Math.min(destino, Tablero.ULTIMO_PROGRESO_RECORRIDO);
            for (int p = ficha.getProgreso() + 1; p <= hasta; p++) {
                if (tablero.getCasilla(Tablero.casillaAbsoluta(color, p)).estaBloqueada()) {
                    return SIN_DESTINO;
                }
            }
        }
        if (destino <= Tablero.ULTIMO_PROGRESO_RECORRIDO
                && !cabeEn(tablero.getCasilla(Tablero.casillaAbsoluta(color, destino)), ficha)) {
            return SIN_DESTINO;
        }
        return destino;
    }

    /** Casilla del recorrido común a la que llega la ficha (null si entra al pasillo o no puede moverse). */
    public Casilla casillaDestino(Ficha ficha, int valor) {
        int destino = calcularDestino(ficha, valor);
        if (destino == SIN_DESTINO || destino > Tablero.ULTIMO_PROGRESO_RECORRIDO) {
            return null;
        }
        return partida.getTablero().getCasilla(Tablero.casillaAbsoluta(ficha.getColor(), destino));
    }

    /** Al llegar al destino la ficha se come a una rival. */
    public boolean hayCaptura(Casilla destino, Ficha ficha) {
        return fichaCapturada(destino, ficha) != null;
    }

    /** Ficha rival que regresa a su base si la ficha llega al destino (o null). */
    public Ficha fichaCapturada(Casilla destino, Ficha ficha) {
        if (destino == null || ficha == null || !partida.isReglasCaptura()) {
            return null;
        }
        List<Ficha> otras = otrasFichas(destino, ficha);
        List<Ficha> rivales = new ArrayList<>(otras.stream().filter(f -> !f.getColor().equals(ficha.getColor())).toList());
        if (rivales.isEmpty()) {
            return null;
        }
        boolean saleDeBase = ficha.estaEnBase() && destino.getNumero() == Tablero.casillaSalida(ficha.getColor());
        if (saleDeBase) {
            return rivales.get(rivales.size() - 1);
        }
        return !destino.esSegura() && otras.size() == 1 ? rivales.get(0) : null;
    }

    /** Al llegar al destino la ficha queda junto a otra de su color formando un bloqueo. */
    public boolean formaBloqueo(Casilla destino, Ficha ficha) {
        if (destino == null || ficha == null || !partida.isReglasBarrera()) {
            return false;
        }
        List<Ficha> quedan = otrasFichas(destino, ficha);
        quedan.remove(fichaCapturada(destino, ficha));
        return quedan.size() == 1 && quedan.get(0).getColor().equals(ficha.getColor());
    }

    /** Sacar 6 concede otro tiro, salvo que ya lleve el máximo de tiros seguidos. */
    public boolean daTurnoExtra(int valor, int tirosSeguidos) {
        return valor == VALOR_TIRO_EXTRA && tirosSeguidos < maxTirosSeguidos;
    }

    /** Al tercer 6 seguido el jugador pierde el turno. */
    public boolean pierdeTurnoPorSeises(int tirosSeguidos) {
        return tirosSeguidos >= maxTirosSeguidos;
    }

    /** Con bloqueos activos caben 2 fichas por casilla; una casilla llena solo admite comer. */
    private boolean cabeEn(Casilla casilla, Ficha ficha) {
        if (casilla == null || !partida.isReglasBarrera()) {
            return true;
        }
        return otrasFichas(casilla, ficha).size() < MAX_FICHAS_POR_CASILLA || hayCaptura(casilla, ficha);
    }

    private List<Ficha> otrasFichas(Casilla casilla, Ficha ficha) {
        List<Ficha> otras = new ArrayList<>(casilla.getFichas());
        otras.remove(ficha);
        return otras;
    }
}
