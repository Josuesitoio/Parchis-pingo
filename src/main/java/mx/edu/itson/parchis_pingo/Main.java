package mx.edu.itson.parchis_pingo;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import mx.edu.itson.parchis_pingo.presentacion.controlador.AuthController;
import mx.edu.itson.parchis_pingo.presentacion.controlador.IniciarPartidaController;
import mx.edu.itson.parchis_pingo.presentacion.controlador.InicioController;
import mx.edu.itson.parchis_pingo.presentacion.controlador.RedController;
import mx.edu.itson.parchis_pingo.presentacion.controlador.SolicitarInicioController;
import mx.edu.itson.parchis_pingo.presentacion.controlador.TurnoController;
import mx.edu.itson.parchis_pingo.presentacion.controlador.UnirsePartidaController;
import mx.edu.itson.parchis_pingo.negocio.FireBaseAuthModel;
import mx.edu.itson.parchis_pingo.negocio.IAuthModel;
import mx.edu.itson.parchis_pingo.negocio.IInicioModel;
import mx.edu.itson.parchis_pingo.negocio.IJuegoEnRedModel;
import mx.edu.itson.parchis_pingo.negocio.IPartidaModel;
import mx.edu.itson.parchis_pingo.negocio.ISincronizacionModel;
import mx.edu.itson.parchis_pingo.negocio.RedJuegoModel;
import mx.edu.itson.parchis_pingo.negocio.ServidorSincronizacionModel;
import mx.edu.itson.parchis_pingo.negocio.RedInicioModel;
import mx.edu.itson.parchis_pingo.negocio.ServidorPartidaModel;
import mx.edu.itson.parchis_pingo.datos.Connection;
import mx.edu.itson.parchis_pingo.presentacion.vista.ConfigurarPartidaView;
import mx.edu.itson.parchis_pingo.presentacion.vista.ConfirmarInicioView;
import mx.edu.itson.parchis_pingo.presentacion.vista.EstadoSolicitudInicioView;
import mx.edu.itson.parchis_pingo.presentacion.vista.Estilo;
import mx.edu.itson.parchis_pingo.presentacion.vista.IngresarCodigoView;
import mx.edu.itson.parchis_pingo.presentacion.vista.InicioView;
import mx.edu.itson.parchis_pingo.presentacion.vista.JugarEnRedView;
import mx.edu.itson.parchis_pingo.presentacion.vista.LoginView;
import mx.edu.itson.parchis_pingo.presentacion.vista.RecuperarContrasenaView;
import mx.edu.itson.parchis_pingo.presentacion.vista.RegistroView;
import mx.edu.itson.parchis_pingo.presentacion.vista.RestablecerContrasenaView;
import mx.edu.itson.parchis_pingo.presentacion.vista.SalaEsperaView;
import mx.edu.itson.parchis_pingo.presentacion.vista.SalaIncompletaView;
import mx.edu.itson.parchis_pingo.presentacion.vista.TableroView;
import mx.edu.itson.parchis_pingo.presentacion.vista.VentanaJuego;

/**
 * Punto de entrada de la versión de escritorio. Es el único lugar que conoce
 * las tres capas: crea la de datos, le pasa sus objetos a la de negocio y a la
 * presentación solo le entrega las interfaces de negocio.
 *
 * Cada "ventana de jugador" arma su propia presentación, igual que si fuera
 * otra computadora. Todas comparten la Connection simulada.
 * Argumento opcional: el número de ventanas a abrir al inicio (ej. 2).
 */
public class Main {

    private static int ventanas = 0;

    public static void main(String[] args) {
        int iniciales = 1;
        if (args.length > 0) {
            try {
                iniciales = Math.max(1, Math.min(4, Integer.parseInt(args[0])));
            } catch (NumberFormatException ignored) {
                iniciales = 1;
            }
        }
        final int n = iniciales;
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // se usa el look and feel por defecto
            }
            Estilo.aplicarTema();
            for (int i = 0; i < n; i++) {
                abrirVentanaJugador();
            }
        });
    }

    /** Arma el MVC completo de un jugador y muestra su ventana. */
    public static VentanaJuego abrirVentanaJugador() {
        ventanas++;
        // ---- Capa de datos ----
        Connection conexion = Connection.getInstancia();
        conexion.setEntregaEventos(SwingUtilities::invokeLater);   // los avisos llegan en el hilo de Swing

        // ---- Capa de negocio (la presentación solo conoce sus interfaces) ----
        IAuthModel authModel = new FireBaseAuthModel(conexion);
        IInicioModel inicioModel = new RedInicioModel(conexion);
        IPartidaModel partidaModel = new ServidorPartidaModel(conexion);
        ISincronizacionModel sincronizacion = new ServidorSincronizacionModel(conexion);
        IJuegoEnRedModel redModel = new RedJuegoModel(SwingUtilities::invokeLater);

        // ---- Capa de presentación: vistas ----
        VentanaJuego ventana = new VentanaJuego(ventanas, Main::abrirVentanaJugador, sincronizacion);

        LoginView loginView = new LoginView();
        RegistroView registroView = new RegistroView();
        RecuperarContrasenaView recuperarView = new RecuperarContrasenaView();
        RestablecerContrasenaView restablecerView = new RestablecerContrasenaView();
        InicioView inicioView = new InicioView();
        ConfigurarPartidaView configurarView = new ConfigurarPartidaView();
        IngresarCodigoView ingresarCodigoView = new IngresarCodigoView();
        SalaEsperaView salaEsperaView = new SalaEsperaView();
        TableroView tableroView = new TableroView();
        ConfirmarInicioView confirmarView = new ConfirmarInicioView(ventana);
        EstadoSolicitudInicioView estadoView = new EstadoSolicitudInicioView(ventana);
        SalaIncompletaView incompletaView = new SalaIncompletaView(ventana);

        // ---- Capa de presentación: controladores ----
        AuthController authController = new AuthController(loginView, registroView, recuperarView,
                restablecerView, authModel, ventana);
        InicioController inicioController = new InicioController(inicioView, configurarView, inicioModel, ventana);
        UnirsePartidaController unirseController = new UnirsePartidaController(ingresarCodigoView, salaEsperaView,
                partidaModel, sincronizacion, ventana);
        SolicitarInicioController solicitarController = new SolicitarInicioController(salaEsperaView, confirmarView,
                estadoView, incompletaView, partidaModel, sincronizacion, ventana);
        IniciarPartidaController iniciarController = new IniciarPartidaController(salaEsperaView, tableroView,
                partidaModel, ventana);
        TurnoController turnoController = new TurnoController(tableroView, sincronizacion, ventana);
        // Juego en red por sockets: su propia pantalla y su propia sala de espera
        new RedController(inicioView, new JugarEnRedView(), new SalaEsperaView(), redModel, ventana);
        ventana.setControladores(inicioController, unirseController, solicitarController, iniciarController, turnoController);
        inicioController.setCerrarSesion(authController::iniciar);
        iniciarController.iniciar();
        turnoController.iniciar();

        authController.iniciar();
        ventana.setVisible(true);
        return ventana;
    }
}
