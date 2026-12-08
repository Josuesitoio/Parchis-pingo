package mx.edu.itson.parchis_pingo.presentacion.vista;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import mx.edu.itson.parchis_pingo.dominio.entidades.ConfiguracionPartida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;

/** CU1 Configurar Partida (pantalla "configurar-partida" de Figma). */
public class ConfigurarPartidaView extends JPanel {

    private final JButton btnRegresar = Estilo.botonRegresar();
    private final JComboBox<Integer> cbNumJugadores = new JComboBox<>(new Integer[]{2, 3, 4});
    private final JPanel pnlColorInicial = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
    private final ButtonGroup grupoColor = new ButtonGroup();
    private final JToggleButton btnModoClasico = Estilo.toggle("Clásico");
    private final JToggleButton btnModoRapido = Estilo.toggle("Rápido");
    private final JCheckBox chkBarreras = Estilo.check("Barreras");
    private final JCheckBox chkCapturaCasa = Estilo.check("Captura en casa");
    private final JTextField txtMontoApuesta = Estilo.campo();
    private final JButton btnCrearSala = Estilo.botonPrimario("Crear Sala");
    private final JLabel lblMensaje = Estilo.mensaje();

    public ConfigurarPartidaView() {
        super(new BorderLayout());
        JPanel c = Estilo.columna();
        JPanel enc = Estilo.fila(FlowLayout.LEFT);
        enc.add(btnRegresar);
        enc.add(Estilo.titulo("Configurar Partida"));
        c.add(enc);

        c.add(Estilo.seccion("Número de jugadores"));
        cbNumJugadores.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        cbNumJugadores.setAlignmentX(Component.LEFT_ALIGNMENT);
        Estilo.estilizarCombo(cbNumJugadores);
        c.add(cbNumJugadores);

        c.add(Estilo.seccion("Color inicial"));
        pnlColorInicial.setOpaque(false);
        pnlColorInicial.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlColorInicial.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        for (String color : Sala.COLORES) {
            JToggleButton b = botonColor(color);
            grupoColor.add(b);
            pnlColorInicial.add(b);
        }
        ((JToggleButton) pnlColorInicial.getComponent(0)).setSelected(true);
        c.add(pnlColorInicial);

        c.add(Estilo.seccion("Modo de juego"));
        ButtonGroup modo = new ButtonGroup();
        modo.add(btnModoClasico);
        modo.add(btnModoRapido);
        btnModoClasico.setSelected(true);
        JPanel pModo = new JPanel(new GridLayout(1, 2, 0, 0));
        pModo.setOpaque(false);
        pModo.setAlignmentX(Component.LEFT_ALIGNMENT);
        pModo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        pModo.add(btnModoClasico);
        pModo.add(btnModoRapido);
        c.add(pModo);

        c.add(Estilo.seccion("Reglas especiales"));
        JPanel reglas = Estilo.tarjeta();
        reglas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        reglas.add(chkBarreras);
        reglas.add(Estilo.espacio(6));
        reglas.add(chkCapturaCasa);
        reglas.add(Estilo.espacio(10));
        reglas.add(Estilo.textoSuave("Apuesta  ($)"));
        reglas.add(Estilo.espacio(4));
        txtMontoApuesta.setToolTipText("Ingresa un monto (opcional)");
        reglas.add(txtMontoApuesta);
        chkBarreras.setSelected(true);
        c.add(reglas);

        c.add(Estilo.espacio(24));
        c.add(btnCrearSala);
        c.add(lblMensaje);
        add(c, BorderLayout.CENTER);
    }

    private JToggleButton botonColor(String nombre) {
        Color color = Estilo.colorDe(nombre);
        JToggleButton b = new JToggleButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(5, 5, 32, 32);
                if (isSelected()) {
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(3f));
                    g2.drawOval(2, 2, 38, 38);
                }
            }
        };
        b.setActionCommand(nombre);
        b.setToolTipText(nombre);
        b.setPreferredSize(new Dimension(42, 42));
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /**
     * Regresa la configuración capturada, o null si el monto de apuesta no es
     * válido (en ese caso muestra el mensaje).
     */
    public ConfiguracionPartida getDatosConfiguracion() {
        double apuesta = 0;
        String monto = txtMontoApuesta.getText().trim();
        if (!monto.isEmpty()) {
            try {
                apuesta = Double.parseDouble(monto);
                if (apuesta < 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                mostrarMensaje("Error: el monto de apuesta debe ser un número positivo.");
                return null;
            }
        }
        String color = grupoColor.getSelection() == null ? "Rojo" : grupoColor.getSelection().getActionCommand();
        String modo = btnModoRapido.isSelected() ? "Rápido" : "Clásico";
        return new ConfiguracionPartida((Integer) cbNumJugadores.getSelectedItem(), color, modo,
                chkBarreras.isSelected(), chkCapturaCasa.isSelected(), apuesta);
    }

    public void mostrarMensaje(String mensaje) { Estilo.ponerMensaje(lblMensaje, mensaje); }

    public void reiniciar() { lblMensaje.setText(" "); }

    public void addCrearSalaListener(ActionListener listener) { btnCrearSala.addActionListener(listener); }

    public void addRegresarListener(ActionListener listener) { btnRegresar.addActionListener(listener); }
}
