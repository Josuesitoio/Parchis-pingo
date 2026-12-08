package mx.edu.itson.parchis_pingo.presentacion.vista;

import java.awt.event.ActionListener;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoRespuesta;

/** CU5 (StartRequestStatusView): el anfitrión ve quién ha respondido y el tiempo restante. */
public class EstadoSolicitudInicioView extends JDialog {

    private final JLabel lblSegundosRestantes = Estilo.texto(" ");
    private final JLabel lblEstados = Estilo.texto(" ");
    private final JButton btnCancelarSolicitud = Estilo.botonSecundario("Cancelar solicitud");

    public EstadoSolicitudInicioView(JFrame owner) {
        super(owner, "Esperando respuestas", false);
        JPanel c = Estilo.columna();
        c.add(Estilo.titulo("Solicitud de inicio enviada"));
        c.add(Estilo.espacio(8));
        c.add(lblSegundosRestantes);
        c.add(Estilo.seccion("Respuestas"));
        JPanel t = Estilo.tarjeta();
        t.add(lblEstados);
        c.add(t);
        c.add(Estilo.espacio(14));
        c.add(btnCancelarSolicitud);
        setContentPane(c);
        setSize(400, 330);
    }

    public void mostrarEstadoSolicitud(int segundos) {
        lblSegundosRestantes.setText("<html>Tiempo restante: <b>" + segundos + " s</b></html>");
        if (!isVisible()) {
            setLocationRelativeTo(getOwner());
            setVisible(true);
        }
    }

    /** Recibe nombre del jugador y su respuesta. */
    public void actualizarEstadosJugadores(Map<String, EstadoRespuesta> estados) {
        StringBuilder sb = new StringBuilder("<html>");
        estados.forEach((nombre, e) -> {
            String color = e == EstadoRespuesta.LISTO ? "#22c55e" : e == EstadoRespuesta.NO_LISTO ? "#f87171" : "#9ca3af";
            String txt = e == EstadoRespuesta.LISTO ? "Listo" : e == EstadoRespuesta.NO_LISTO ? "No listo" : "Respondiendo...";
            sb.append(nombre).append(": <b style='color:").append(color).append("'>").append(txt).append("</b><br>");
        });
        lblEstados.setText(sb.append("</html>").toString());
    }

    public void actualizarEstado(Map<String, EstadoRespuesta> estados) {
        actualizarEstadosJugadores(estados);
    }

    public void cerrar() { setVisible(false); }

    public void addCancelarSolicitudListener(ActionListener listener) { btnCancelarSolicitud.addActionListener(listener); }

    public void addCancelarListener(ActionListener listener) { addCancelarSolicitudListener(listener); }
}
