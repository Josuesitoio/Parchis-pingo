package mx.edu.itson.parchis_pingo.presentacion.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import mx.edu.itson.parchis_pingo.dominio.entidades.Tablero;
import mx.edu.itson.parchis_pingo.dominio.protocolo.Protocolo;

/**
 * Juego en red por sockets: conectarse al servidor (IP y puerto) y después
 * crear una sala o unirse a una con su código.
 */
public class JugarEnRedView extends JPanel {

    private final JButton btnRegresar = Estilo.botonRegresar();
    private final JTextField txtIp = Estilo.campo();
    private final JTextField txtPuerto = Estilo.campo();
    private final JButton btnConectar = Estilo.botonPrimario("Conectar al servidor");
    private final JLabel lblConexion = Estilo.textoSuave("Sin conectar");

    private final JComboBox<String> cbColor = new JComboBox<>(Tablero.COLORES_HORARIO);
    private final JComboBox<Integer> cbCapacidad = new JComboBox<>(new Integer[]{2, 3, 4});
    private final JButton btnCrearSala = Estilo.boton("Crear sala", Estilo.VERDE);
    private final JTextField txtCodigo = Estilo.campo();
    private final JButton btnUnirse = Estilo.botonSecundario("Unirse con el codigo");
    private final JPanel pnlSala = Estilo.columna();
    private final JLabel lblMensaje = Estilo.mensaje();

    public JugarEnRedView() {
        super(new BorderLayout());
        JPanel c = Estilo.columna();
        JPanel enc = Estilo.fila(FlowLayout.LEFT);
        enc.add(btnRegresar);
        enc.add(Estilo.titulo("Jugar en red"));
        c.add(enc);
        c.add(Estilo.textoSuave("<html><body style='width:270px'>Cada jugador abre el juego en su computadora y se conecta al mismo "
                + "servidor. Si el servidor está en esta computadora, usa <b>localhost</b>; si no, la IP que "
                + "muestra <b>ipconfig</b> en la computadora del servidor.</body></html>"));

        c.add(Estilo.seccion("1. Servidor"));
        txtIp.setText("localhost");
        txtPuerto.setText(String.valueOf(Protocolo.PUERTO));
        Estilo.agregarCampo(c, "IP del servidor", txtIp);
        Estilo.agregarCampo(c, "Puerto", txtPuerto);
        c.add(Estilo.espacio(8));
        c.add(btnConectar);
        c.add(Estilo.espacio(6));
        c.add(lblConexion);

        pnlSala.setBorder(null);
        pnlSala.setAlignmentX(LEFT_ALIGNMENT);
        pnlSala.add(Estilo.seccion("2. Sala"));
        Estilo.estilizarCombo(cbColor);
        Estilo.estilizarCombo(cbCapacidad);
        Estilo.agregarCampo(pnlSala, "Tu color", cbColor);
        Estilo.agregarCampo(pnlSala, "Jugadores (si creas la sala)", cbCapacidad);
        pnlSala.add(Estilo.espacio(8));
        pnlSala.add(btnCrearSala);
        pnlSala.add(Estilo.espacio(14));
        Estilo.agregarCampo(pnlSala, "Código de una sala existente", txtCodigo);
        pnlSala.add(Estilo.espacio(8));
        pnlSala.add(btnUnirse);
        pnlSala.setVisible(false);
        c.add(pnlSala);
        c.add(lblMensaje);
        add(c, BorderLayout.CENTER);
    }

    public void reiniciar() {
        mostrarConectado(false, null);
        txtCodigo.setText("");
        lblMensaje.setText(" ");
    }

    /** Muestra si hay conexión y habilita crear/unirse. */
    public void mostrarConectado(boolean conectado, String servidor) {
        lblConexion.setText("<html>" + (conectado ? "Conectado a&nbsp;<b>" + servidor + "</b>" : "Sin conectar") + "</html>");
        lblConexion.setForeground(conectado ? Estilo.VERDE : Estilo.TEXTO_SUAVE);
        btnConectar.setText(conectado ? "Reconectar" : "Conectar al servidor");
        pnlSala.setVisible(conectado);
        revalidate();
        repaint();
    }

    public void mostrarMensaje(String mensaje) {
        Estilo.ponerMensaje(lblMensaje, mensaje);
        // Más angosto que el de las otras vistas: aquí la columna tiene campos a todo lo ancho.
        lblMensaje.setText(lblMensaje.getText().replace("width:300px", "width:260px"));
    }

    public String getIp() { return txtIp.getText().trim(); }
    public String getPuerto() { return txtPuerto.getText().trim(); }
    public String getColor() { return (String) cbColor.getSelectedItem(); }
    public int getCapacidad() { return (Integer) cbCapacidad.getSelectedItem(); }
    public String getCodigo() { return txtCodigo.getText().trim().toUpperCase(); }

    public void addConectarListener(ActionListener l) { btnConectar.addActionListener(l); }
    public void addCrearSalaListener(ActionListener l) { btnCrearSala.addActionListener(l); }
    public void addUnirseListener(ActionListener l) { btnUnirse.addActionListener(l); }
    public void addRegresarListener(ActionListener l) { btnRegresar.addActionListener(l); }
}
