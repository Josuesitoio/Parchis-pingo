package mx.edu.itson.parchis_pingo.presentacion.vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import mx.edu.itson.parchis_pingo.dominio.entidades.Usuario;

/** CU2: registro de un nuevo jugador (nombre de usuario, avatar, correo y contraseña). */
public class RegistroView extends JPanel {

    public static final String[] AVATARES = {"Zorro", "Buho", "Gato", "Panda", "Tigre", "Koala"};

    private final JButton btnRegresar = Estilo.botonRegresar();
    private final JTextField txtNombreUsuario = Estilo.campo();
    private final JComboBox<String> cbAvatar = new JComboBox<>(AVATARES);
    private final JTextField txtEmail = Estilo.campo();
    private final JPasswordField txtPassword = Estilo.campoPassword();
    private final JButton btnRegistrar = Estilo.botonPrimario("Registrarme");
    private final JLabel lblMensaje = Estilo.mensaje();

    public RegistroView() {
        super(new BorderLayout());
        JPanel c = Estilo.columna();
        JPanel enc = Estilo.fila(FlowLayout.LEFT);
        enc.add(btnRegresar);
        enc.add(Estilo.titulo("Registrarse como jugador"));
        c.add(enc);
        Estilo.agregarCampo(c, "Nombre de usuario", txtNombreUsuario);
        c.add(Estilo.seccion("Avatar"));
        cbAvatar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        cbAvatar.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbAvatar.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(l, v, i, s, f);
                lbl.setIcon(Estilo.avatar(String.valueOf(v), Estilo.AZUL, 26));
                lbl.setIconTextGap(10);
                lbl.setOpaque(true);
                lbl.setBackground(s && i >= 0 ? Estilo.AZUL : Estilo.TARJETA_2);
                lbl.setForeground(Estilo.TEXTO);
                return lbl;
            }
        });
        Estilo.estilizarCombo(cbAvatar);
        c.add(cbAvatar);
        Estilo.agregarCampo(c, "Correo electrónico", txtEmail);
        Estilo.agregarCampo(c, "Contraseña (mínimo 4 caracteres)", txtPassword);
        c.add(Estilo.espacio(18));
        c.add(btnRegistrar);
        c.add(lblMensaje);
        add(c, BorderLayout.CENTER);
    }

    /** Devuelve los datos capturados (el id lo asigna el modelo). */
    public Usuario getDatosRegistro() {
        return new Usuario(null, txtEmail.getText().trim().toLowerCase(), new String(txtPassword.getPassword()),
                txtNombreUsuario.getText().trim(), (String) cbAvatar.getSelectedItem());
    }

    public void mostrarMensaje(String mensaje) { Estilo.ponerMensaje(lblMensaje, mensaje); }

    public void limpiar() {
        txtNombreUsuario.setText("");
        txtEmail.setText("");
        txtPassword.setText("");
        lblMensaje.setText(" ");
    }

    public void addRegistroListener(ActionListener listener) { btnRegistrar.addActionListener(listener); }

    public void addRegresarListener(ActionListener listener) { btnRegresar.addActionListener(listener); }
}
