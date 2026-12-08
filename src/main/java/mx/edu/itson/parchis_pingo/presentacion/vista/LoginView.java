package mx.edu.itson.parchis_pingo.presentacion.vista;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import java.awt.event.MouseListener;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** CU2: inicio de sesión. */
public class LoginView extends JPanel {

    private final JTextField txtEmail = Estilo.campo();
    private final JPasswordField txtPassword = Estilo.campoPassword();
    private final JButton btnIniciarSesion = Estilo.botonPrimario("Iniciar sesión");
    private final JLabel lblOlvidasteContrasena = Estilo.textoSuave("<html><u>¿Olvidaste tu contraseña?</u></html>");
    private final JButton btnIrRegistro = Estilo.botonSecundario("Crear cuenta nueva");
    private final JLabel lblMensaje = Estilo.mensaje();

    public LoginView() {
        super(new BorderLayout());
        JPanel c = Estilo.columna();
        c.add(Estilo.espacio(40));
        c.add(Estilo.logo());
        c.add(Estilo.espacio(30));
        c.add(Estilo.titulo("Iniciar sesión"));
        Estilo.agregarCampo(c, "Correo electrónico", txtEmail);
        Estilo.agregarCampo(c, "Contraseña", txtPassword);
        c.add(Estilo.espacio(16));
        c.add(btnIniciarSesion);
        c.add(Estilo.espacio(10));
        lblOlvidasteContrasena.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel f = Estilo.fila(FlowLayout.RIGHT);
        f.add(lblOlvidasteContrasena);
        f.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 24));
        c.add(f);
        c.add(lblMensaje);
        c.add(Estilo.espacio(18));
        c.add(Estilo.textoSuave("¿Aún no tienes cuenta?"));
        c.add(Estilo.espacio(6));
        c.add(btnIrRegistro);
        c.add(Estilo.espacio(24));
        c.add(Estilo.textoSuave("Cuentas de prueba: ana@itson.mx, beto@itson.mx,"));
        c.add(Estilo.textoSuave("carla@itson.mx, dani@itson.mx  (contraseña 1234)"));
        add(c, BorderLayout.CENTER);
        txtEmail.addActionListener(e -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(e -> btnIniciarSesion.doClick());
    }

    public String getEmail() { return txtEmail.getText().trim(); }

    public String getPassword() { return new String(txtPassword.getPassword()); }

    public void setEmail(String email) { txtEmail.setText(email); }

    public void mostrarEstadoValidando() {
        Estilo.ponerMensaje(lblMensaje, "Validando credenciales...");
        lblMensaje.paintImmediately(lblMensaje.getVisibleRect());
    }

    public void mostrarMensaje(String mensaje) { Estilo.ponerMensaje(lblMensaje, mensaje); }

    public void limpiar() {
        txtPassword.setText("");
        lblMensaje.setText(" ");
    }

    public void addLoginListener(ActionListener listener) { btnIniciarSesion.addActionListener(listener); }

    public void addRecuperarListener(MouseListener listener) { lblOlvidasteContrasena.addMouseListener(listener); }

    public void addIrRegistroListener(ActionListener listener) { btnIrRegistro.addActionListener(listener); }
}
