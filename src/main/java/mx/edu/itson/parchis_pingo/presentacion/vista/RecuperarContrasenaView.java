package mx.edu.itson.parchis_pingo.presentacion.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** CU2 (flujo de recuperación): pide el correo para enviar un código. */
public class RecuperarContrasenaView extends JPanel {

    private final JButton btnRegresar = Estilo.botonRegresar();
    private final JTextField txtEmailRecuperacion = Estilo.campo();
    private final JButton btnEnviarCodigo = Estilo.botonPrimario("Enviar código");
    private final JLabel lblMensaje = Estilo.mensaje();

    public RecuperarContrasenaView() {
        super(new BorderLayout());
        JPanel c = Estilo.columna();
        JPanel enc = Estilo.fila(FlowLayout.LEFT);
        enc.add(btnRegresar);
        enc.add(Estilo.titulo("Recuperar contraseña"));
        c.add(enc);
        c.add(Estilo.espacio(10));
        c.add(Estilo.textoSuave("Te enviaremos un código para restablecer tu contraseña."));
        Estilo.agregarCampo(c, "Correo electrónico", txtEmailRecuperacion);
        c.add(Estilo.espacio(18));
        c.add(btnEnviarCodigo);
        c.add(lblMensaje);
        add(c, BorderLayout.CENTER);
    }

    public String getEmailRecuperacion() { return txtEmailRecuperacion.getText().trim(); }

    public void mostrarMensaje(String mensaje) { Estilo.ponerMensaje(lblMensaje, mensaje); }

    public void limpiar() {
        txtEmailRecuperacion.setText("");
        lblMensaje.setText(" ");
    }

    public void addEnviarCodigoListener(ActionListener listener) { btnEnviarCodigo.addActionListener(listener); }

    public void addRegresarListener(ActionListener listener) { btnRegresar.addActionListener(listener); }
}
