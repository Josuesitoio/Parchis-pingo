package mx.edu.itson.parchis_pingo.presentacion.vista;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** CU5 (ConfirmStartView): el anfitrión confirma que quiere solicitar el inicio. */
public class ConfirmarInicioView extends JDialog {

    private final JLabel lblListos = Estilo.texto(" ");
    private final JButton btnSolicitarInicio = Estilo.boton("Solicitar inicio", Estilo.VERDE);
    private final JButton btnCancelar = Estilo.botonSecundario("Cancelar");

    public ConfirmarInicioView(JFrame owner) {
        super(owner, "Solicitar inicio de juego", false);
        JPanel c = Estilo.columna();
        c.add(Estilo.titulo("¿Iniciar la partida?"));
        c.add(Estilo.espacio(10));
        c.add(lblListos);
        c.add(Estilo.espacio(6));
        c.add(Estilo.textoSuave("Se pedirá a cada participante que confirme que está listo."));
        c.add(Estilo.espacio(16));
        JPanel b = new JPanel(new GridLayout(1, 2, 8, 0));
        b.setOpaque(false);
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.add(btnCancelar);
        b.add(btnSolicitarInicio);
        c.add(b);
        setContentPane(c);
        setSize(400, 230);
    }

    public void mostrarConfirmacion(int listos, int total) {
        lblListos.setText("<html><b>" + listos + " de " + total + "</b> jugadores están listos.</html>");
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    public void cerrar() { setVisible(false); }

    public void addSolicitarInicioListener(ActionListener listener) { btnSolicitarInicio.addActionListener(listener); }

    public void addConfirmarListener(ActionListener listener) { addSolicitarInicioListener(listener); }

    public void addCancelarListener(ActionListener listener) { btnCancelar.addActionListener(listener); }
}
