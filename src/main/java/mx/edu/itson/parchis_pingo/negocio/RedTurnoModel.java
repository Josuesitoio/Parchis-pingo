package mx.edu.itson.parchis_pingo.negocio;

import java.util.ArrayList;
import java.util.List;
import mx.edu.itson.parchis_pingo.dominio.entidades.Ficha;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.ResultadoMovimiento;
import mx.edu.itson.parchis_pingo.dominio.entidades.Tablero;
import mx.edu.itson.parchis_pingo.datos.red.ClienteRed;

/**
 * CU6 Ejercer Turno en red: la misma interfaz que {@link ServidorTurnoModel},
 * pero cada operación es un comando que viaja por el socket al servidor, que
 * es quien aplica las reglas. Así el TurnoController y el TableroView no
 * cambian: solo se les da este modelo en lugar del local.
 */
public class RedTurnoModel implements ITurnoModel {

    private final ClienteRed red;
    /** Dado de demostración: valor que se pedirá en el siguiente LANZAR (0 = aleatorio). */
    private int siguienteTiro;

    // Las vistas se redibujan varias veces por jugada; mientras la partida no
    // cambie (mismo número de eventos) se reutiliza la última respuesta.
    private int eventosMovibles = -1;
    private String claveMovibles;
    private String idsMovibles;
    private int eventosExtra = -1;
    private boolean ultimoExtra;

    public RedTurnoModel(ClienteRed red) {
        this.red = red;
    }

    /** LANZAR → OK LANZAR 5 */
    @Override
    public int lanzarDado() {
        int demo = siguienteTiro;          // el servidor solo lo respeta si arrancó en modo demo
        siguienteTiro = 0;
        return Integer.parseInt(red.pedir(demo > 0 ? "LANZAR " + demo : "LANZAR"));
    }

    /** MOVIBLES 5 → OK MOVIBLES 1 3 */
    @Override
    public List<Ficha> obtenerFichasMovibles(Jugador jugador, int valor) {
        List<Ficha> movibles = new ArrayList<>();
        String clave = jugador.getIdJugador() + " " + valor;
        int eventos = red.getPartida().getTotalEventos();
        if (eventos != eventosMovibles || !clave.equals(claveMovibles)) {
            idsMovibles = red.pedir("MOVIBLES " + valor);
            eventosMovibles = eventos;
            claveMovibles = clave;
        }
        String ids = idsMovibles;
        for (String id : ids.isBlank() ? new String[0] : ids.split(" ")) {
            Ficha f = red.getFicha(jugador, Integer.parseInt(id));
            if (f != null) {
                movibles.add(f);
            }
        }
        return movibles;
    }

    /** MOVER 2 5 → OK MOVER captura bloqueo meta extra desde */
    @Override
    public ResultadoMovimiento moverFicha(Ficha ficha, int valor) {
        if (ficha == null) {
            throw new IllegalStateException("Esa ficha no es tuya.");
        }
        String[] r = red.pedir("MOVER " + ficha.getIdFicha() + " " + valor).split(" ");
        return new ResultadoMovimiento(true, r[0].equals("1"), r[1].equals("1"), r[2].equals("1"),
                r[3].equals("1"), ficha, Integer.parseInt(r[4]), null);
    }

    /** GANADOR → OK GANADOR SI */
    @Override
    public boolean verificarGanador(Jugador jugador) {
        return red.pedir("GANADOR").equals("SI");
    }

    /** PASAR → OK PASAR idDelSiguiente */
    @Override
    public Jugador pasarTurno() {
        return red.getJugador(red.pedir("PASAR"));
    }

    @Override
    public Tablero getTablero() {
        return red.getPartida().getTablero();
    }

    /** EXTRA → OK EXTRA NO */
    @Override
    public void fijarSiguienteTiro(int valor) { siguienteTiro = valor; }

    @Override
    public boolean tieneTiroExtra() {
        int eventos = red.getPartida().getTotalEventos();
        if (eventos != eventosExtra) {
            ultimoExtra = red.pedir("EXTRA").equals("SI");
            eventosExtra = eventos;
        }
        return ultimoExtra;
    }
}
