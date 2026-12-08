package mx.edu.itson.parchis_pingo.presentacion.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** CU4 Solicitar Unirse: captura el código de la sala. */
public class IngresarCodigoView extends JPanel {

    private final JButton btnRegresar = Estilo.botonRegresar();
    private final JTextField txtCodigoSala = Estilo.campo();
    private final JButton btnUnirse = Estilo.botonPrimario("Unirse");
    private final JLabel lblMensaje = Estilo.mensaje();

    public IngresarCodigoView() {
        super(new BorderLayout());
        JPanel c = Estilo.columna();
        JPanel enc = Estilo.fila(FlowLayout.LEFT);
        enc.add(btnRegresar);
        enc.add(Estilo.titulo("Unirse a Partida"));
        c.add(enc);
        c.add(Estilo.espacio(20));
        c.add(Estilo.textoSuave("Pide al anfitrión el código de su sala."));
        c.add(Estilo.seccion("Código de sala"));
        txtCodigoSala.setFont(Estilo.fuente(Font.BOLD, 22));
        txtCodigoSala.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 50));
        c.add(txtCodigoSala);
        c.add(Estilo.espacio(18));
        c.add(btnUnirse);
        c.add(lblMensaje);
        add(c, BorderLayout.CENTER);
        txtCodigoSala.addActionListener(e -> btnUnirse.doClick());
    }

    public void mostrarFormulario() {
        txtCodigoSala.setText("");
        lblMensaje.setText(" ");
        txtCodigoSala.requestFocusInWindow();
    }

    public String capturarCodigo() { return txtCodigoSala.getText().trim().toUpperCase(); }

    public void mostrarError(String mensaje) { Estilo.ponerMensaje(lblMensaje, mensaje); }

    public void addUnirseListener(ActionListener listener) { btnUnirse.addActionListener(listener); }

    public void addRegresarListener(ActionListener listener) { btnRegresar.addActionListener(listener); }
}
