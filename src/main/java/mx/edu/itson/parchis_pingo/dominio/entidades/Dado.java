package mx.edu.itson.parchis_pingo.dominio.entidades;

import java.util.Random;

/** Dado virtual de 6 caras. */
public class Dado {

    private static final Random RANDOM = new Random();
    private int valorActual;
    /** Valor del siguiente tiro en modo demostración (0 = aleatorio). */
    private int valorForzado;

    public int lanzar() {
        valorActual = valorForzado > 0 ? valorForzado : RANDOM.nextInt(6) + 1;
        valorForzado = 0;
        return valorActual;
    }

    /** Modo demostración: el siguiente lanzamiento dará este valor (1..6). */
    public void forzarSiguiente(int valor) {
        valorForzado = valor >= 1 && valor <= 6 ? valor : 0;
    }

    public int getValorActual() { return valorActual; }
    public int getValorForzado() { return valorForzado; }
}
