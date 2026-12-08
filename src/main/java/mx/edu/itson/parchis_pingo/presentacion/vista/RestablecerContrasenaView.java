package mx.edu.itson.parchis_pingo.presentacion.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** CU2 (flujo de recuperación): captura el código y la nueva contraseña. */
public class RestablecerContrasenaView extends JPanel {

    private final JButton btnRegresar = Estilo.botonRegresar();
    private final JTextField txtCodigoAutenticacion = Estilo.campo();
    private final JPasswordField txtNuevaContrasena = Estilo.campoPassword();
    private final JPasswordField txtRepetirContrasena = Estilo.campoPassword();
    private final JButton btnIniciarSesion = Estilo.botonPrimario("Restablecer e iniciar sesión");
    private final JLabel lblMensaje = Estilo.mensaje();

    public RestablecerContrasenaView() {
        super(new BorderLayout());
        JPanel c = Estilo.columna();
        JPanel enc = Estilo.fila(FlowLayout.LEFT);
        enc.add(btnRegresar);
        enc.add(Estilo.titulo("Restablecer contraseña"));
        c.add(enc);
        c.add(lblMensaje);
        Estilo.agregarCampo(c, "Código de autenticación", txtCodigoAutenticacion);
        Estilo.agregarCampo(c, "Nueva contraseña", txtNuevaContrasena);
        Estilo.agregarCampo(c, "Repetir contraseña", txtRepetirContrasena);
        c.add(Estilo.espacio(18));
        c.add(btnIniciarSesion);
        add(c, BorderLayout.CENTER);
    }

    public String getNuevaContrasena() { return new String(txtNuevaContrasena.getPassword()); }

    public String getRepetirContrasena() { return new String(txtRepetirContrasena.getPassword()); }

    public String getCodigoAutenticacion() { return txtCodigoAutenticacion.getText().trim(); }

    public void mostrarMensaje(String mensaje) { Estilo.ponerMensaje(lblMensaje, mensaje); }

    public void limpiar() {
        txtCodigoAutenticacion.setText("");
        txtNuevaContrasena.setText("");
        txtRepetirContrasena.setText("");
    }

    public void addRestablecerListener(ActionListener listener) { btnIniciarSesion.addActionListener(listener); }

    public void addRegresarListener(ActionListener listener) { btnRegresar.addActionListener(listener); }
}
