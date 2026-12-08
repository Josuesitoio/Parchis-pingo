package mx.edu.itson.parchis_pingo.dominio.entidades;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Turno de la partida. El orden se asigna en sentido horario (según el color
 * de cada jugador en el tablero) a partir del jugador que ganó el sorteo y se
 * mantiene durante toda la partida.
 */
public class Turno {

    private int numeroTurno;
    private Jugador jugadorEnTurno;
    private final List<Jugador> ordenJugadores = new ArrayList<>();
    /** Seises seguidos que lleva el jugador en turno. */
    private int tirosSeguidos;
    /** Valor del dado pendiente de usar (0 = el jugador debe lanzar). */
    private int valorDado;
    /** Último valor que sacó el jugador en turno (0 = todavía no lanza). */
    private int ultimoTiro;
    /** Última ficha que movió el jugador en este turno (castigo de tres seises). */
    private Ficha ultimaFichaMovida;

    /**
     * Recibe el valor que sacó cada jugador en el sorteo y deja como primer
     * turno al de mayor valor.
     */
    public void asignarPrimerTurno(Map<Jugador, Integer> resultados) {
        List<Jugador> enMesa = new ArrayList<>(resultados.keySet());
        Jugador ganador = enMesa.get(0);
        for (Jugador j : enMesa) {
            if (resultados.get(j) > resultados.get(ganador)) {
                ganador = j;
            }
        }
        enMesa.sort(Comparator.comparingInt(j -> Tablero.indiceColor(j.getColor())));
        int inicio = enMesa.indexOf(ganador);
        ordenJugadores.clear();
        for (int i = 0; i < enMesa.size(); i++) {
            ordenJugadores.add(enMesa.get((inicio + i) % enMesa.size()));
        }
        jugadorEnTurno = ganador;
        numeroTurno = 1;
        reiniciarTiradas();
    }

    public Jugador getJugadorEnTurno() { return jugadorEnTurno; }

    /** CU6: guarda el valor que sacó el jugador en turno y cuenta los seises seguidos. */
    public void registrarTiro(int valor) {
        valorDado = valor;
        ultimoTiro = valor;
        tirosSeguidos = valor == ReglasJuego.VALOR_TIRO_EXTRA ? tirosSeguidos + 1 : 0;
    }

    /** CU6: el turno pasa al siguiente jugador conectado en sentido horario. */
    public Jugador siguiente() {
        if (ordenJugadores.isEmpty()) {
            return null;
        }
        int i = ordenJugadores.indexOf(jugadorEnTurno);
        for (int k = 1; k <= ordenJugadores.size(); k++) {
            Jugador sig = ordenJugadores.get((i + k) % ordenJugadores.size());
            if (sig.isConectado()) {
                jugadorEnTurno = sig;
                break;
            }
        }
        numeroTurno++;
        reiniciarTiradas();
        return jugadorEnTurno;
    }

    /** Juego en red: el cliente copia el turno que le envió el servidor. */
    public void restaurar(int numeroTurno, Jugador jugadorEnTurno, List<Jugador> orden,
                          int valorDado, int tirosSeguidos, int ultimoTiro) {
        this.numeroTurno = numeroTurno;
        this.jugadorEnTurno = jugadorEnTurno;
        this.ordenJugadores.clear();
        this.ordenJugadores.addAll(orden);
        this.valorDado = valorDado;
        this.tirosSeguidos = tirosSeguidos;
        this.ultimoTiro = ultimoTiro;
    }

    private void reiniciarTiradas() {
        tirosSeguidos = 0;
        valorDado = 0;
        ultimoTiro = 0;
        ultimaFichaMovida = null;
    }

    /** El jugador en turno ya lanzó y debe elegir una ficha. */
    public boolean hayMovimientoPendiente() { return valorDado > 0; }

    public int getNumeroTurno() { return numeroTurno; }
    public List<Jugador> getOrdenJugadores() { return ordenJugadores; }
    public int getTirosSeguidos() { return tirosSeguidos; }
    public int getValorDado() { return valorDado; }
    public void setValorDado(int valorDado) { this.valorDado = valorDado; }
    public int getUltimoTiro() { return ultimoTiro; }
    public Ficha getUltimaFichaMovida() { return ultimaFichaMovida; }
    public void setUltimaFichaMovida(Ficha ultimaFichaMovida) { this.ultimaFichaMovida = ultimaFichaMovida; }
}
