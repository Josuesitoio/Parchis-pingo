package mx.edu.itson.parchis_pingo.dominio.entidades;

/**
 * CU1 Configurar Partida. Datos que el Host Admin elige al crear la sala.
 */
public class ConfiguracionPartida {

    private int numJugadores;
    private String colorInicial;
    private String modoJuego;
    private boolean reglasBarrera;
    private boolean reglasCaptura;
    private double apuesta;
    private String codigoSala;

    public ConfiguracionPartida(int numJugadores, String colorInicial, String modoJuego,
                                boolean reglasBarrera, boolean reglasCaptura, double apuesta) {
        this.numJugadores = numJugadores;
        this.colorInicial = colorInicial;
        this.modoJuego = modoJuego;
        this.reglasBarrera = reglasBarrera;
        this.reglasCaptura = reglasCaptura;
        this.apuesta = apuesta;
    }

    public int getNumJugadores() { return numJugadores; }
    public String getColorInicial() { return colorInicial; }
    public String getModoJuego() { return modoJuego; }
    public boolean isReglasBarrera() { return reglasBarrera; }
    public boolean isReglasCaptura() { return reglasCaptura; }
    public double getApuesta() { return apuesta; }
    public String getCodigoSala() { return codigoSala; }
    public void setCodigoSala(String codigoSala) { this.codigoSala = codigoSala; }
}
