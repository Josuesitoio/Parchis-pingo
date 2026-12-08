package mx.edu.itson.parchis_pingo.presentacion.controlador;

import mx.edu.itson.parchis_pingo.negocio.IInicioModel;
import mx.edu.itson.parchis_pingo.dominio.entidades.ConfiguracionPartida;
import mx.edu.itson.parchis_pingo.dominio.entidades.JugadorAdmin;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.presentacion.vista.ConfigurarPartidaView;
import mx.edu.itson.parchis_pingo.presentacion.vista.InicioView;
import mx.edu.itson.parchis_pingo.presentacion.vista.VentanaJuego;

/** CU1 Configurar Partida (menú de inicio y creación de la sala). */
public class InicioController {

    private final InicioView inicioView;
    private final ConfigurarPartidaView configurarView;
    private final IInicioModel inicioModel;
    private final VentanaJuego ventana;
    private Runnable cerrarSesion = () -> { };

    public InicioController(InicioView inicioView, ConfigurarPartidaView configurarView,
                            IInicioModel inicioModel, VentanaJuego ventana) {
        this.inicioView = inicioView;
        this.configurarView = configurarView;
        this.inicioModel = inicioModel;
        this.ventana = ventana;
        inicioView.addCrearPartidaListener(e -> manejarMenuInicio());
        inicioView.addUnirsePartidaListener(e -> ventana.getUnirsePartidaController().iniciar());
        inicioView.addCerrarSesionListener(e -> cerrarSesion.run());
        configurarView.addCrearSalaListener(e -> manejarConfiguracionPartida());
        configurarView.addRegresarListener(e -> iniciar());
    }

    public void setCerrarSesion(Runnable cerrarSesion) { this.cerrarSesion = cerrarSesion; }

    public void iniciar() {
        inicioView.mostrarMenu(ventana.getUsuario());
        ventana.mostrar(inicioView);
    }

    /** Clic en "Crear Partida": se muestra la vista de configuración. */
    private void manejarMenuInicio() {
        configurarView.reiniciar();
        ventana.mostrar(configurarView);
    }

    /** Clic en "Crear Sala": genera el código y registra la sala. */
    private void manejarConfiguracionPartida() {
        ConfiguracionPartida config = configurarView.getDatosConfiguracion();
        if (config == null) {
            return;
        }
        if (!inicioModel.verificarConexion()) {
            manejarErrorConexion();
            return;
        }
        String codigoSala = inicioModel.generarCodigoSala();
        config.setCodigoSala(codigoSala);
        boolean creada = inicioModel.crearSala(config);
        if (!creada) {
            configurarView.mostrarMensaje("No fue posible crear la sala.");
            return;
        }
        configurarView.mostrarMensaje("Sala creada. Código: " + codigoSala);
        Sala sala = inicioModel.obtenerSala(codigoSala);
        JugadorAdmin anfitrion = new JugadorAdmin(ventana.getUsuario(), config.getColorInicial());
        sala.agregarJugador(anfitrion);
        ventana.entrarSala(sala, anfitrion);
    }

    private void manejarErrorConexion() {
        configurarView.mostrarMensaje("Error de conexión, intente de nuevo.");
    }
}
