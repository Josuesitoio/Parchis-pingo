package mx.edu.itson.parchis_pingo.dominio.entidades;

import java.util.ArrayList;
import java.util.List;

/**
 * Casilla del recorrido común. Dos fichas del mismo color en la misma casilla
 * forman un bloqueo que ninguna ficha puede pasar (CU6).
 */
public class Casilla {

    public static final String NORMAL = "NORMAL";
    public static final String SALIDA = "SALIDA";
    public static final String SEGURO = "SEGURO";

    private int numero;
    private String tipo;
    private final List<Ficha> fichas = new ArrayList<>();

    public Casilla(int numero, String tipo) {
        this.numero = numero;
        this.tipo = tipo;
    }

    /** Dos (o más) fichas del mismo color ocupan la casilla. */
    public boolean estaBloqueada() {
        return fichas.size() >= 2 && fichas.stream().allMatch(f -> f.getColor().equals(fichas.get(0).getColor()));
    }

    /** En las salidas y seguros no se puede comer. */
    public boolean esSegura() { return !NORMAL.equals(tipo); }

    public void agregarFicha(Ficha ficha) {
        if (!fichas.contains(ficha)) {
            fichas.add(ficha);
        }
    }

    public void quitarFicha(Ficha ficha) { fichas.remove(ficha); }

    public void vaciar() { fichas.clear(); }

    public int getNumero() { return numero; }
    public String getTipo() { return tipo; }
    public List<Ficha> getFichas() { return fichas; }
}
