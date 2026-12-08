package mx.edu.itson.parchis_pingo.negocio;

import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import mx.edu.itson.parchis_pingo.datos.red.ClienteRed;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.dominio.entidades.Usuario;

/** Juego en red sobre el {@link ClienteRed} (capa de datos: el socket). */
public class RedJuegoModel implements IJuegoEnRedModel {

    private final Executor entregaEventos;
    private ClienteRed cliente;
    private Consumer<Sala> alCambiarSala = s -> { };
    private Consumer<Partida> alIniciarPartida = p -> { };
    private Runnable alDesconectarse = () -> { };

    /** @param entregaEventos hilo donde se avisan los cambios (en Swing: el de la ventana). */
    public RedJuegoModel(Executor entregaEventos) {
        this.entregaEventos = entregaEventos;
    }

    @Override
    public void conectar(String ip, int puerto, Usuario usuario) throws IOException {
        cerrar();
        ClienteRed nuevo = new ClienteRed(entregaEventos);
        nuevo.setAlCambiarSala(alCambiarSala);
        nuevo.setAlIniciarPartida(alIniciarPartida);
        nuevo.setAlDesconectarse(alDesconectarse);
        nuevo.conectar(ip, puerto, usuario);
        cliente = nuevo;
    }

    @Override
    public String crearSala(int capacidad, String color) { return red().pedir("CREAR " + capacidad + " " + color); }

    @Override
    public void unirse(String codigoSala, String color) { red().pedir("UNIRSE " + codigoSala + " " + color); }

    @Override
    public void cambiarListo() { red().pedir("LISTO"); }

    @Override
    public void iniciarPartida() { red().pedir("INICIAR"); }

    @Override
    public void salir() {
        if (estaConectado()) {
            red().pedir("SALIR");
        }
    }

    @Override
    public void cerrar() {
        if (cliente != null) {
            cliente.cerrar();
            cliente = null;
        }
    }

    @Override
    public boolean estaConectado() { return cliente != null && cliente.estaConectado(); }

    @Override
    public Sala getSala() { return cliente == null ? null : cliente.getSala(); }

    @Override
    public Jugador getJugadorLocal() { return cliente == null ? null : cliente.getJugadorLocal(); }

    @Override
    public ITurnoModel crearTurnoModel() { return new RedTurnoModel(red()); }

    @Override
    public void setAlCambiarSala(Consumer<Sala> alCambiarSala) { this.alCambiarSala = alCambiarSala; }

    @Override
    public void setAlIniciarPartida(Consumer<Partida> alIniciarPartida) { this.alIniciarPartida = alIniciarPartida; }

    @Override
    public void setAlDesconectarse(Runnable alDesconectarse) { this.alDesconectarse = alDesconectarse; }

    private ClienteRed red() {
        if (cliente == null) {
            throw new IllegalStateException("No hay conexion con el servidor.");
        }
        return cliente;
    }
}
