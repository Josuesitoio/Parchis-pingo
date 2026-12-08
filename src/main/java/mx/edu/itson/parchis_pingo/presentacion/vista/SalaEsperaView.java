package mx.edu.itson.parchis_pingo.presentacion.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.Sala;

/**
 * Sala de espera (CU3, CU4 y CU5). Muestra el código, los jugadores y su
 * estado; el anfitrión ve el botón "Iniciar Juego".
 */
public class SalaEsperaView extends JPanel {

    private final JButton btnSalir = Estilo.botonRegresar();
    private final JLabel lblCodigoSala = new JLabel(" ");
    private final JLabel lblTituloJugadores = Estilo.seccion("Jugadores");
    private final DefaultListModel<String> modeloLista = new DefaultListModel<>();
    private final JList<String> lstJugadores = new JList<>(modeloLista);
    private final List<Jugador> jugadores = new ArrayList<>();
    private final JLabel lblEstadoSala = Estilo.mensaje();
    private final JLabel lblModo = Estilo.texto(" ");
    private final JButton btnListo = Estilo.botonSecundario("Estoy listo");
    private final JButton btnIniciarJuego = Estilo.boton("Iniciar Juego", Estilo.VERDE);
    private final JLabel lblAyuda = Estilo.textoSuave("Se necesitan al menos 2 jugadores listos para comenzar");

    private final JPanel pnlSolicitudInicio = Estilo.tarjeta();
    private final JButton btnEstoyListo = Estilo.boton("Estoy listo", Estilo.VERDE);
    private final JButton btnNoListo = Estilo.boton("No estoy listo", new Color(0x7f, 0x1d, 0x1d));

    private String idJugadorLocal;

    public SalaEsperaView() {
        super(new BorderLayout());
        JPanel c = Estilo.columna();
        JPanel enc = Estilo.fila(FlowLayout.LEFT);
        enc.add(btnSalir);
        enc.add(Estilo.titulo("Sala de Espera"));
        btnSalir.setToolTipText("Salir de la sala");
        c.add(enc);
        c.add(Estilo.espacio(12));

        lblCodigoSala.setOpaque(true);
        lblCodigoSala.setBackground(new Color(0x1e, 0x3a, 0x8a));
        lblCodigoSala.setForeground(Color.WHITE);
        lblCodigoSala.setFont(Estilo.fuente(Font.BOLD, 15));
        lblCodigoSala.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        JPanel fc = Estilo.fila(FlowLayout.CENTER);
        fc.add(lblCodigoSala);
        fc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        c.add(fc);
        JPanel fa = Estilo.fila(FlowLayout.CENTER);
        fa.add(Estilo.textoSuave("Comparte el código con tus amigos"));
        fa.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        c.add(fa);

        c.add(lblTituloJugadores);
        lstJugadores.setCellRenderer(new RenglonJugador());
        lstJugadores.setBackground(Estilo.FONDO);
        lstJugadores.setFixedCellHeight(56);
        lstJugadores.setAlignmentX(Component.LEFT_ALIGNMENT);
        lstJugadores.setFocusable(false);
        c.add(lstJugadores);

        pnlSolicitudInicio.setBackground(new Color(0x1e, 0x3a, 0x8a));
        pnlSolicitudInicio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        pnlSolicitudInicio.add(Estilo.texto("<html><b>El anfitrión solicitó iniciar la partida.</b><br>¿Estás listo para comenzar?</html>"));
        pnlSolicitudInicio.add(Estilo.espacio(8));
        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 0));
        botones.setOpaque(false);
        botones.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnEstoyListo.setActionCommand("LISTO");
        btnNoListo.setActionCommand("NO_LISTO");
        botones.add(btnEstoyListo);
        botones.add(btnNoListo);
        pnlSolicitudInicio.add(botones);
        pnlSolicitudInicio.setVisible(false);
        c.add(Estilo.espacio(8));
        c.add(pnlSolicitudInicio);

        c.add(lblEstadoSala);
        c.add(btnListo);
        c.add(Estilo.espacio(10));
        c.add(btnIniciarJuego);
        c.add(Estilo.espacio(6));
        JPanel fh = Estilo.fila(FlowLayout.CENTER);
        fh.add(lblAyuda);
        fh.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        c.add(fh);
        c.add(Estilo.espacio(14));
        JPanel info = Estilo.tarjeta();
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        info.add(lblModo);
        c.add(info);
        add(c, BorderLayout.CENTER);
    }

    /** CU4 (mostrarSala): pinta toda la sala para el jugador local. */
    public void mostrarSala(Sala sala, Jugador local) {
        this.idJugadorLocal = local.getIdJugador();
        lblCodigoSala.setText("Código: " + sala.getCodigoSala());
        lblModo.setText("<html>Modo de juego: <b>" + sala.getConfiguracion().getModoJuego() + "</b>"
                + "   ·   Barreras: " + (sala.getConfiguracion().isReglasBarrera() ? "Sí" : "No")
                + "<br>Captura en casa: " + (sala.getConfiguracion().isReglasCaptura() ? "Sí" : "No")
                + "   ·   Apuesta: $" + String.format("%.2f", sala.getConfiguracion().getApuesta()) + "</html>");
        btnIniciarJuego.setVisible(local.esHost());
        lblAyuda.setVisible(local.esHost());
        btnListo.setText(local.isListo() ? "Ya no estoy listo" : "Estoy listo");
        actualizarLista(sala.getJugadores(), sala.getCapacidad());
        habilitarIniciar(sala.getJugadores().size() >= 2);
    }

    /** CU4 (actualizarLista) / CU5 (updatePlayerList). */
    public void actualizarLista(List<Jugador> lista, int capacidad) {
        jugadores.clear();
        jugadores.addAll(lista);
        modeloLista.clear();
        for (int i = 0; i < capacidad; i++) {
            modeloLista.addElement(i < lista.size() ? lista.get(i).getNombreUsuario() : "Esperando jugador...");
        }
        lblTituloJugadores.setText(("Jugadores (" + lista.size() + "/" + capacidad + ")").toUpperCase());
        lstJugadores.setPreferredSize(new Dimension(300, 56 * capacidad));
        lstJugadores.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56 * capacidad));
        revalidate();
        repaint();
    }

    public String getCodigoSala() { return lblCodigoSala.getText().replace("Código: ", ""); }

    public void habilitarIniciar(boolean habilitar) { btnIniciarJuego.setEnabled(habilitar); }

    public void mostrarMensaje(String mensaje) { Estilo.ponerMensaje(lblEstadoSala, mensaje); }

    /** CU5: muestra u oculta la pregunta "¿Estás listo?" a los invitados. */
    public void mostrarSolicitudInicio(boolean visible) {
        pnlSolicitudInicio.setVisible(visible);
        revalidate();
        repaint();
    }

    public boolean isSolicitudInicioVisible() { return pnlSolicitudInicio.isVisible(); }

    public void addIniciarPartidaListener(ActionListener listener) { btnIniciarJuego.addActionListener(listener); }

    public void addIniciarJuegoListener(ActionListener listener) { addIniciarPartidaListener(listener); }

    public void addListoListener(ActionListener listener) { btnListo.addActionListener(listener); }

    public void addToggleListoListener(ActionListener listener) { addListoListener(listener); }

    public void addSalirListener(ActionListener listener) { btnSalir.addActionListener(listener); }

    public void addResponderSolicitudListener(ActionListener listener) {
        btnEstoyListo.addActionListener(listener);
        btnNoListo.addActionListener(listener);
    }

    public void addAceptarSolicitudListener(ActionListener listener) { btnEstoyListo.addActionListener(listener); }

    public void addRechazarSolicitudListener(ActionListener listener) { btnNoListo.addActionListener(listener); }

    /** Dibuja cada renglón con avatar, nombre, color y estado. */
    private class RenglonJugador implements ListCellRenderer<String> {
        @Override
        public Component getListCellRendererComponent(JList<? extends String> list, String value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JPanel p = new JPanel(new BorderLayout(10, 0));
            p.setBackground(Estilo.TARJETA);
            p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 6, 0, Estilo.FONDO),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            if (index >= jugadores.size()) {
                JLabel vacio = Estilo.textoSuave("    " + value);
                p.add(vacio, BorderLayout.CENTER);
                return p;
            }
            Jugador j = jugadores.get(index);
            Color color = Estilo.colorDe(j.getColor());
            JLabel nombre = Estilo.texto("<html><b>" + j.getNombreUsuario()
                    + (j.getIdJugador().equals(idJugadorLocal) ? " (Tú)" : "")
                    + (j.esHost() ? "  <span style='color:#facc15'>★ Anfitrión</span>" : "")
                    + "</b><br><span style='color:#9ca3af'>" + j.getColor()
                    + (j.isConectado() ? "" : " · desconectado") + "</span></html>");
            nombre.setIcon(Estilo.avatar(j.getAvatar(), color, 32));
            nombre.setIconTextGap(10);
            p.add(nombre, BorderLayout.CENTER);
            JLabel estado = new JLabel(j.isListo() ? " LISTO " : " ESPERANDO ");
            estado.setOpaque(true);
            estado.setFont(Estilo.fuente(Font.BOLD, 10));
            estado.setForeground(Color.WHITE);
            estado.setBackground(j.isListo() ? new Color(0x15, 0x80, 0x3d) : Estilo.TARJETA_2);
            estado.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
            JPanel der = new JPanel(new java.awt.GridBagLayout());
            der.setOpaque(false);
            der.add(estado);
            p.add(der, BorderLayout.EAST);
            return p;
        }
    }
}
