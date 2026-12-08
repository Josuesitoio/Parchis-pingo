package mx.edu.itson.parchis_pingo.presentacion.vista;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;
import mx.edu.itson.parchis_pingo.presentacion.controlador.IniciarPartidaController;
import mx.edu.itson.parchis_pingo.presentacion.controlador.InicioController;
import mx.edu.itson.parchis_pingo.presentacion.controlador.SolicitarInicioController;
import mx.edu.itson.parchis_pingo.presentacion.controlador.TurnoController;
import mx.edu.itson.parchis_pingo.presentacion.controlador.UnirsePartidaController;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;
import mx.edu.itson.parchis_pingo.dominio.entidades.Usuario;
import mx.edu.itson.parchis_pingo.negocio.ISincronizacionModel;

/**
 * Ventana de UN jugador (simula una computadora). Muestra una vista a la vez
 * y guarda la sesión: el usuario, su jugador y la sala en la que está.
 * Es infraestructura de la capa Vista; no aparece en el diagrama de clases.
 */
public class VentanaJuego extends JFrame {

    private static final int ANCHO = 450;
    private static final int ALTO = 780;

    private Usuario usuario;
    private Jugador jugadorLocal;
    private Sala sala;
    /** Valor fijo del dado para demostraciones (0 = aleatorio). */
    private int valorDadoDemo;

    private InicioController inicioController;
    private UnirsePartidaController unirsePartidaController;
    private SolicitarInicioController solicitarInicioController;
    private IniciarPartidaController iniciarPartidaController;
    private TurnoController turnoController;

    private final List<Runnable> alCerrar = new ArrayList<>();
    private final ISincronizacionModel sincronizacion;

    public VentanaJuego(int numero, Runnable abrirOtraVentana, ISincronizacionModel sincronizacion) {
        super("Parchís Pin-Go  -  Ventana de jugador " + numero);
        this.sincronizacion = sincronizacion;
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setSize(ANCHO, ALTO);
        setLocation(40 + (numero - 1) * 470 % 1400, 30);
        crearMenu(abrirOtraVentana);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                alCerrar.forEach(Runnable::run);
            }
        });
    }

    private void crearMenu(Runnable abrirOtraVentana) {
        JMenuBar barra = new JMenuBar();
        JMenu simulacion = new JMenu("Simulación");
        JMenuItem otra = new JMenuItem("Abrir otra ventana de jugador (otra computadora)");
        otra.addActionListener(e -> abrirOtraVentana.run());
        JCheckBoxMenuItem falla = new JCheckBoxMenuItem("Simular falla de red");
        falla.setSelected(!sincronizacion.hayConexion());
        falla.addActionListener(e -> sincronizacion.simularFallaDeRed(falla.isSelected()));
        simulacion.addMenuListener(new javax.swing.event.MenuListener() {
            public void menuSelected(javax.swing.event.MenuEvent e) { falla.setSelected(!sincronizacion.hayConexion()); }
            public void menuDeselected(javax.swing.event.MenuEvent e) { }
            public void menuCanceled(javax.swing.event.MenuEvent e) { }
        });
        simulacion.add(otra);
        simulacion.addSeparator();
        simulacion.add(falla);
        simulacion.addSeparator();
        simulacion.add(crearMenuDadoDemo());
        barra.add(simulacion);
        setJMenuBar(barra);
    }

    /** CU6 (demostración): fija el valor de los siguientes tiros de esta ventana. */
    private JMenu crearMenuDadoDemo() {
        JMenu menu = new JMenu("Dado de demostración (CU6)");
        ButtonGroup grupo = new ButtonGroup();
        for (int v = 0; v <= 6; v++) {
            final int valor = v;
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(v == 0 ? "Aleatorio" : "Siempre " + v);
            item.setSelected(v == 0);
            item.addActionListener(e -> valorDadoDemo = valor);
            grupo.add(item);
            menu.add(item);
        }
        return menu;
    }

    /** Muestra una vista en la ventana. El tablero usa una ventana más ancha. */
    public void mostrar(JComponent vista) {
        if (vista instanceof TableroView) {
            setContentPane(vista);
            setSize(1120, ALTO);
        } else {
            JScrollPane scroll = new JScrollPane(vista);
            scroll.setBorder(null);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            setContentPane(scroll);
            setSize(ANCHO, ALTO);
        }
        revalidate();
        repaint();
    }

    /** Entra a la sala de espera (después de crearla en CU1 o unirse en CU4). */
    public void entrarSala(Sala sala, Jugador jugador) {
        this.sala = sala;
        this.jugadorLocal = jugador;
        solicitarInicioController.iniciar(sala, jugador);
    }

    /** Juego en red: guarda la sala y el jugador de esta computadora (copias que manda el servidor). */
    public void setSesionRed(Sala sala, Jugador jugador) {
        this.sala = sala;
        this.jugadorLocal = jugador;
    }

    public void salirDeSala() {
        this.sala = null;
        this.jugadorLocal = null;
    }

    public void alCerrar(Runnable r) { alCerrar.add(r); }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Jugador getJugadorLocal() { return jugadorLocal; }
    public Sala getSala() { return sala; }
    public int getValorDadoDemo() { return valorDadoDemo; }

    public InicioController getInicioController() { return inicioController; }
    public UnirsePartidaController getUnirsePartidaController() { return unirsePartidaController; }
    public SolicitarInicioController getSolicitarInicioController() { return solicitarInicioController; }
    public IniciarPartidaController getIniciarPartidaController() { return iniciarPartidaController; }
    public TurnoController getTurnoController() { return turnoController; }

    public void setControladores(InicioController inicio, UnirsePartidaController unirse,
                                 SolicitarInicioController solicitar, IniciarPartidaController iniciar,
                                 TurnoController turno) {
        this.inicioController = inicio;
        this.unirsePartidaController = unirse;
        this.solicitarInicioController = solicitar;
        this.iniciarPartidaController = iniciar;
        this.turnoController = turno;
    }
}
