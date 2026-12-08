package mx.edu.itson.parchis_pingo.presentacion.vista;

import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.enums.EstadoRespuesta;

/** CU5 (LobbyIncompleteView): avisa qué jugadores no confirmaron a tiempo. */
public class SalaIncompletaView extends JDialog {

    private final JLabel lblNoListos = Estilo.texto(" ");
    private final JButton btnVolver = Estilo.botonPrimario("Volver a la sala");

    public SalaIncompletaView(JFrame owner) {
        super(owner, "No se pudo iniciar", false);
        JPanel c = Estilo.columna();
        c.add(Estilo.titulo("No todos están listos"));
        c.add(Estilo.espacio(8));
        c.add(Estilo.textoSuave("La partida no puede iniciar. Jugadores pendientes:"));
        c.add(Estilo.espacio(8));
        c.add(lblNoListos);
        c.add(Estilo.espacio(16));
        c.add(btnVolver);
        setContentPane(c);
        setSize(380, 260);
    }

    public void mostrarAvisoIncompleto(List<Jugador> noListos) {
        StringBuilder sb = new StringBuilder("<html>");
        noListos.forEach(j -> sb.append("• ").append(j.getNombreUsuario()).append(" (").append(j.getColor()).append(")<br>"));
        lblNoListos.setText(sb.append("</html>").toString());
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    public void mostrar(Map<String, EstadoRespuesta> estados, int listos, int total) {
        StringBuilder sb = new StringBuilder("<html>");
        estados.forEach((nombre, resp) -> {
            if (resp != EstadoRespuesta.LISTO) {
                sb.append("• ").append(nombre).append(" (").append(resp == EstadoRespuesta.NO_LISTO ? "Rechazó" : "Sin respuesta").append(")<br>");
            }
        });
        lblNoListos.setText(sb.append("</html>").toString());
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    public void cerrar() { setVisible(false); }

    public void addVolverListener(ActionListener listener) { btnVolver.addActionListener(listener); }

    public void addAceptarListener(ActionListener listener) { addVolverListener(listener); }
}
