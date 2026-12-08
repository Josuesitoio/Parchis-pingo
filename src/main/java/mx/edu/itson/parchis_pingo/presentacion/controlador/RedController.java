package mx.edu.itson.parchis_pingo.presentacion.controlador;

import java.io.IOException;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.negocio.IJuegoEnRedModel;
import mx.edu.itson.parchis_pingo.presentacion.vista.InicioView;
import mx.edu.itson.parchis_pingo.presentacion.vista.JugarEnRedView;
import mx.edu.itson.parchis_pingo.presentacion.vista.SalaEsperaView;
import mx.edu.itson.parchis_pingo.presentacion.vista.VentanaJuego;

/**
 * Juego en red por sockets: conecta esta ventana con el ServidorParchis, crea
 * o se une a una sala y, cuando el anfitrión inicia, entrega la partida al
 * CU6 (TurnoController) con el modelo de turno en red.
 */
public class RedController {

    private final JugarEnRedView redView;
    private final SalaEsperaView salaView;
    private final IJuegoEnRedModel redModel;
    private final VentanaJuego ventana;
    private boolean jugando;

    public RedController(InicioView inicioView, JugarEnRedView redView, SalaEsperaView salaView,
                         IJuegoEnRedModel redModel, VentanaJuego ventana) {
        this.redView = redView;
        this.salaView = salaView;
        this.redModel = redModel;
        this.ventana = ventana;
        redModel.setAlCambiarSala(this::mostrarSala);
        redModel.setAlIniciarPartida(this::iniciarPartida);
        redModel.setAlDesconectarse(this::conexionPerdida);
        inicioView.addJugarEnRedListener(e -> iniciar());
        redView.addRegresarListener(e -> regresarAlMenu());
        redView.addConectarListener(e -> conectar());
        redView.addCrearSalaListener(e -> crearSala());
        redView.addUnirseListener(e -> unirse());
        salaView.addToggleListoListener(e -> ejecutar(redModel::cambiarListo));
        salaView.addIniciarJuegoListener(e -> ejecutar(redModel::iniciarPartida));
        salaView.addSalirListener(e -> salirDeSala());
        ventana.alCerrar(this::cerrarConexion);
    }

    public void iniciar() {
        if (jugando) {
            cerrarConexion();          // venía de una partida terminada: se empieza con conexión nueva
        }
        redView.reiniciar();
        if (redModel.estaConectado()) {
            redView.mostrarConectado(true, redView.getIp() + ":" + redView.getPuerto());
        }
        ventana.mostrar(redView);
    }

    /** Si nadie escucha en esa IP y puerto: "Connection refused". */
    private void conectar() {
        cerrarConexion();
        int puerto;
        try {
            puerto = Integer.parseInt(redView.getPuerto());
        } catch (NumberFormatException e) {
            redView.mostrarMensaje("Error: el puerto debe ser un número.");
            return;
        }
        try {
            redModel.conectar(redView.getIp(), puerto, ventana.getUsuario());
            redView.mostrarConectado(true, redView.getIp() + ":" + puerto);
            redView.mostrarMensaje("Conectado. Crea una sala o únete con un código.");
        } catch (IOException | IllegalStateException e) {
            redView.mostrarConectado(false, null);
            redView.mostrarMensaje("Error de conexión: " + e.getMessage()
                    + ". Revisa que el servidor esté corriendo, la IP y el puerto.");
        }
    }

    private void crearSala() {
        try {
            String codigo = redModel.crearSala(redView.getCapacidad(), redView.getColor());
            salaView.mostrarMensaje("Sala creada. Comparte el código " + codigo + " con tus amigos.");
        } catch (IllegalStateException e) {
            redView.mostrarMensaje("No se pudo crear la sala: " + e.getMessage());
        }
    }

    private void unirse() {
        if (redView.getCodigo().isEmpty()) {
            redView.mostrarMensaje("No escribiste el código de la sala.");
            return;
        }
        try {
            redModel.unirse(redView.getCodigo(), redView.getColor());
            salaView.mostrarMensaje("Te uniste a la sala. Marca \"Estoy listo\".");
        } catch (IllegalStateException e) {
            redView.mostrarMensaje("No se pudo unir: " + e.getMessage());
        }
    }

    /** El servidor mandó la lista actualizada de jugadores de la sala. */
    private void mostrarSala(Sala sala) {
        Jugador local = redModel.getJugadorLocal();
        if (jugando || local == null
                || sala.getJugadores().stream().noneMatch(j -> j.getIdJugador().equals(local.getIdJugador()))) {
            return;
        }
        salaView.mostrarSala(sala, local);
        ventana.mostrar(salaView);
    }

    /** Llegó la partida: todas las ventanas pasan al tablero (CU3 → CU6). */
    private void iniciarPartida(Partida partida) {
        jugando = true;
        ventana.setSesionRed(redModel.getSala(), redModel.getJugadorLocal());
        ventana.getIniciarPartidaController().manejarPartidaIniciada(partida, redModel.crearTurnoModel());
    }

    private void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (IllegalStateException e) {
            salaView.mostrarMensaje("No se puede: " + e.getMessage());
        }
    }

    private void salirDeSala() {
        try {
            redModel.salir();
        } catch (IllegalStateException ignorado) {
            // de todos modos regresa
        }
        cerrarConexion();
        iniciar();
    }

    private void conexionPerdida() {
        boolean estabaJugando = jugando;
        cerrarConexion();
        ventana.salirDeSala();
        iniciar();
        redView.mostrarMensaje("Error: se perdió la conexión con el servidor"
                + (estabaJugando ? " y saliste de la partida." : "."));
    }

    private void regresarAlMenu() {
        cerrarConexion();
        ventana.getInicioController().iniciar();
    }

    private void cerrarConexion() {
        jugando = false;
        redModel.cerrar();
    }
}
