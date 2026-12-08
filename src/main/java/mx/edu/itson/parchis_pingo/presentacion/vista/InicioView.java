package mx.edu.itson.parchis_pingo.presentacion.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import mx.edu.itson.parchis_pingo.dominio.entidades.Usuario;

/** CU1 / CU4: menú principal (Crear Partida / Unirse a Partida). */
public class InicioView extends JPanel {

    private final JButton btnCrearPartida = Estilo.botonPrimario("+  Crear Partida");
    private final JButton btnUnirsePartida = Estilo.botonSecundario("Unirse a Partida");
    private final JButton btnJugarEnRed = Estilo.boton("Jugar en red (sockets)", new Color(0x7c, 0x3a, 0xed));
    private final JButton btnCerrarSesion = Estilo.botonSecundario("Salir");
    private final JLabel lblUsuario = Estilo.texto(" ");
    private final JLabel lblMensaje = Estilo.mensaje();

    public InicioView() {
        super(new BorderLayout());
        JPanel c = Estilo.columna();
        c.add(Estilo.espacio(40));
        c.add(Estilo.logo());
        c.add(Estilo.espacio(40));
        JPanel icono = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int x = getWidth() / 2 - 40;
                g2.setColor(Estilo.TARJETA_2);
                g2.fillRoundRect(x, 0, 80, 80, 18, 18);
                g2.setColor(Color.WHITE);
                int[][] p = {{20, 20}, {52, 20}, {36, 36}, {20, 52}, {52, 52}};
                for (int[] q : p) {
                    g2.fillOval(x + q[0], q[1], 9, 9);
                }
            }
        };
        icono.setOpaque(false);
        icono.setPreferredSize(new Dimension(80, 84));
        icono.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        icono.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.add(icono);
        JLabel sub = Estilo.textoSuave("MULTIJUGADOR EN LÍNEA");
        JPanel fs = Estilo.fila(FlowLayout.CENTER);
        fs.add(sub);
        fs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        c.add(fs);
        c.add(Estilo.espacio(110));
        c.add(btnCrearPartida);
        c.add(Estilo.espacio(10));
        c.add(btnUnirsePartida);
        c.add(Estilo.espacio(10));
        c.add(btnJugarEnRed);
        c.add(lblMensaje);
        c.add(Estilo.espacio(30));
        JPanel pie = Estilo.tarjeta();
        pie.setLayout(new BorderLayout());
        pie.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        pie.add(lblUsuario, BorderLayout.CENTER);
        btnCerrarSesion.setMaximumSize(new Dimension(80, 34));
        pie.add(btnCerrarSesion, BorderLayout.EAST);
        c.add(pie);
        add(c, BorderLayout.CENTER);
    }

    /** Muestra el menú con los datos del usuario que inició sesión. */
    public void mostrarMenu(Usuario usuario) {
        lblUsuario.setIcon(Estilo.avatar(usuario.getAvatar(), Estilo.AZUL, 32));
        lblUsuario.setIconTextGap(10);
        lblUsuario.setText("<html><span style='color:#9ca3af;font-size:9px'>Conectado como</span><br><b>"
                + usuario.getNombreUsuario() + "</b></html>");
        lblMensaje.setText(" ");
    }

    public void mostrarMensaje(String mensaje) { Estilo.ponerMensaje(lblMensaje, mensaje); }

    public void addCrearPartidaListener(ActionListener listener) { btnCrearPartida.addActionListener(listener); }

    public void addUnirsePartidaListener(ActionListener listener) { btnUnirsePartida.addActionListener(listener); }

    public void addCerrarSesionListener(ActionListener listener) { btnCerrarSesion.addActionListener(listener); }

    public void addJugarEnRedListener(ActionListener listener) { btnJugarEnRed.addActionListener(listener); }
}
