package mx.edu.itson.parchis_pingo.presentacion.vista;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;
import mx.edu.itson.parchis_pingo.dominio.entidades.Casilla;
import mx.edu.itson.parchis_pingo.dominio.entidades.Ficha;
import mx.edu.itson.parchis_pingo.dominio.entidades.Jugador;
import mx.edu.itson.parchis_pingo.dominio.entidades.Partida;
import mx.edu.itson.parchis_pingo.dominio.entidades.Tablero;

/**
 * Tablero central (CU3 y CU6). Dibuja el recorrido de 52 casillas, los
 * pasillos de llegada, la meta y las fichas; anima cada movimiento casilla
 * por casilla y permite elegir con un clic la ficha que se va a mover.
 */
public class TableroView extends JPanel {

    /** Esquina (fila, columna) de la base de cada color en la cuadrícula de 15x15. */
    private static final Map<String, int[]> ESQUINA = Map.of(
            "Rojo", new int[]{0, 0}, "Verde", new int[]{0, 9},
            "Amarillo", new int[]{9, 9}, "Azul", new int[]{9, 0});
    /** Celda (fila, columna) de cada casilla del recorrido: RECORRIDO[n - 1] es la casilla n. */
    private static final int[][] RECORRIDO = construirRecorrido();
    /** Lugar de cada ficha dentro de su base (en celdas desde la esquina). */
    private static final double[][] LUGAR_BASE = {{2, 2}, {4, 2}, {2, 4}, {4, 4}};
    private static final Color PAPEL = new Color(0xf5, 0xf0, 0xe6);
    private static final Color LINEA = new Color(0xc8, 0xc2, 0xb6);
    private static final Color INACTIVO = new Color(0xd1, 0xd5, 0xdb);
    private static final Color DORADO = new Color(0xfb, 0xbf, 0x24);

    private final PanelTablero pnlTablero = new PanelTablero();
    private final JButton btnLanzarDado = Estilo.botonPrimario("Lanzar dado");
    private final JLabel lblValorDado = new JLabel(caraDado(0, 64));
    private final JLabel lblTurnoActual = Estilo.texto(" ");
    private final List<JLabel> lblFichasEnMeta = new ArrayList<>();
    private final JLabel lblIndicacion = Estilo.textoSuave(" ");
    private final JLabel lblMensaje = Estilo.mensaje();
    private final JLabel lblResultadoSorteo = Estilo.textoSuave(" ");
    private final JPanel pnlJugadores = new JPanel();
    private final JTextArea txtBitacora = new JTextArea();

    private Partida partida;
    private Tablero tablero;
    private Jugador jugadorEnTurno;
    private List<Ficha> movibles = List.of();
    private int valorDado;
    private Point ultimoClic;
    private Ficha fichaBajoCursor;
    private final List<FichaDibujada> dibujadas = new ArrayList<>();

    /** Progreso que se está mostrando de cada ficha (avanza casilla por casilla hasta el real). */
    private final Map<Ficha, Integer> progresoMostrado = new HashMap<>();
    private double fase;
    private final Timer animacion = new Timer(90, e -> pasoAnimacion());
    private final Timer pulso = new Timer(60, e -> {
        fase += 0.2;
        pnlTablero.repaint();
    });
    private final Timer giroDado;
    private int girosRestantes;

    public TableroView() {
        super(new BorderLayout());
        setBackground(Estilo.FONDO);
        pnlTablero.setBackground(Estilo.FONDO);
        add(pnlTablero, BorderLayout.CENTER);
        add(crearPanelLateral(), BorderLayout.EAST);

        Random random = new Random();
        giroDado = new Timer(55, e -> {
            if (--girosRestantes <= 0) {
                ((Timer) e.getSource()).stop();
                lblValorDado.setIcon(caraDado(valorDado, 64));
            } else {
                lblValorDado.setIcon(caraDado(random.nextInt(6) + 1, 64));
            }
        });

        MouseAdapter cursor = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                Ficha f = fichaEn(e.getPoint(), true);
                if (f != fichaBajoCursor) {
                    fichaBajoCursor = f;
                    pnlTablero.setCursor(Cursor.getPredefinedCursor(f != null ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    pnlTablero.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                fichaBajoCursor = null;
                pnlTablero.repaint();
            }
        };
        pnlTablero.addMouseMotionListener(cursor);
        pnlTablero.addMouseListener(cursor);
    }

    private JComponent crearPanelLateral() {
        JPanel lado = Estilo.columna();
        lado.add(Estilo.titulo("Partida"));

        lado.add(Estilo.seccion("Turno actual"));
        JPanel turno = Estilo.tarjeta();
        turno.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        lblTurnoActual.setFont(Estilo.fuente(Font.BOLD, 15));
        turno.add(lblTurnoActual);
        lado.add(turno);

        lado.add(Estilo.seccion("Dado"));
        JPanel dado = Estilo.fila(java.awt.FlowLayout.LEFT);
        dado.add(lblValorDado);
        btnLanzarDado.setEnabled(false);
        btnLanzarDado.setPreferredSize(new Dimension(170, 44));
        dado.add(btnLanzarDado);
        lado.add(dado);
        lado.add(Estilo.espacio(6));
        lado.add(lblIndicacion);
        lado.add(lblMensaje);

        lado.add(Estilo.seccion("Jugadores"));
        pnlJugadores.setLayout(new javax.swing.BoxLayout(pnlJugadores, javax.swing.BoxLayout.Y_AXIS));
        pnlJugadores.setOpaque(false);
        pnlJugadores.setAlignmentX(LEFT_ALIGNMENT);
        lado.add(pnlJugadores);

        lado.add(Estilo.seccion("Movimientos"));
        txtBitacora.setEditable(false);
        txtBitacora.setLineWrap(true);
        txtBitacora.setWrapStyleWord(true);
        txtBitacora.setFont(Estilo.fuente(Font.PLAIN, 12));
        txtBitacora.setBackground(Estilo.TARJETA);
        txtBitacora.setForeground(Estilo.TEXTO);
        txtBitacora.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane scrollBitacora = new JScrollPane(txtBitacora);
        scrollBitacora.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        scrollBitacora.setAlignmentX(LEFT_ALIGNMENT);
        scrollBitacora.setPreferredSize(new Dimension(300, 150));
        scrollBitacora.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        lado.add(scrollBitacora);

        lado.add(Estilo.seccion("Sorteo del primer turno"));
        lado.add(lblResultadoSorteo);

        JScrollPane scroll = new JScrollPane(lado, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.setPreferredSize(new Dimension(370, 700));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    // ---- CU3 ----

    public void mostrarTablero(Partida partida) {
        this.partida = partida;
        this.tablero = partida.getTablero();
        progresoMostrado.clear();
        actualizarTablero(tablero);
    }

    /** Muestra el valor que sacó cada jugador en el sorteo. */
    public void mostrarSorteoTurnos(Map<String, Integer> resultados) {
        StringBuilder sb = new StringBuilder("<html>");
        resultados.forEach((nombre, valor) -> sb.append(nombre).append(": <b>").append(valor).append("</b>&nbsp;&nbsp; "));
        sb.append("</html>");
        lblResultadoSorteo.setText(sb.toString());
    }

    public void resaltarTurno(Jugador jugador) {
        this.jugadorEnTurno = jugador;
        lblTurnoActual.setIcon(Estilo.avatar(jugador.getAvatar(), Estilo.colorDe(jugador.getColor()), 34));
        lblTurnoActual.setIconTextGap(10);
        lblTurnoActual.setText("<html>Turno de <b>" + jugador.getNombreUsuario() + "</b><br>"
                + "<span style='font-size:9px;color:#9ca3af'>Color " + jugador.getColor() + "</span></html>");
        actualizarJugadores();
        pnlTablero.repaint();
    }

    // ---- CU6 ----

    /** Ficha sobre la que el jugador hizo clic (prefiere las que se pueden mover). */
    public Ficha getFichaSeleccionada() {
        return ultimoClic == null ? null : fichaEn(ultimoClic, false);
    }

    /** Muestra el dado girando hasta caer en el valor (0 = sin tirar). */
    public void mostrarValorDado(int valor) {
        this.valorDado = valor;
        if (valor < 1) {
            giroDado.stop();
            lblValorDado.setIcon(caraDado(0, 64));
            return;
        }
        girosRestantes = 8;
        giroDado.restart();
    }

    /** Resalta (con un aro que palpita) las fichas que se pueden mover. */
    public void resaltarFichasMovibles(List<Ficha> fichas) {
        movibles = fichas == null ? List.of() : List.copyOf(fichas);
        if (movibles.isEmpty()) {
            pulso.stop();
            fichaBajoCursor = null;
            pnlTablero.setCursor(Cursor.getDefaultCursor());
        } else if (!pulso.isRunning()) {
            pulso.start();
        }
        pnlTablero.repaint();
    }

    /** Redibuja las fichas (animando las que cambiaron de lugar), los jugadores y la bitácora. */
    public void actualizarTablero(Tablero tablero) {
        this.tablero = tablero;
        if (partida == null) {
            return;
        }
        boolean hayCambios = false;
        for (Jugador j : partida.getJugadores()) {
            for (Ficha f : j.getFichas()) {
                Integer mostrado = progresoMostrado.putIfAbsent(f, f.getProgreso());
                hayCambios |= mostrado != null && mostrado != f.getProgreso();
            }
        }
        if (hayCambios && !animacion.isRunning()) {
            animacion.start();
        }
        actualizarJugadores();
        List<String> eventos = new ArrayList<>(partida.getEventos());
        Collections.reverse(eventos);
        txtBitacora.setText(String.join("\n", eventos.stream().map(TableroView::sinEmojis).toList()));
        txtBitacora.setCaretPosition(0);
        pnlTablero.repaint();
    }

    public void mostrarMensaje(String mensaje) {
        lblMensaje.setForeground(Estilo.VERDE);
        lblMensaje.setText("<html><body style='width:240px'>" + sinEmojis(mensaje) + "</body></html>");
    }

    public void mostrarError(String mensaje) {
        lblMensaje.setForeground(Estilo.ROJO_ERROR);
        lblMensaje.setText("<html><body style='width:240px'>" + sinEmojis(mensaje) + "</body></html>");
    }

    /** Qué debe hacer ahora el jugador (debajo del dado). */
    public void mostrarIndicacion(String texto) {
        lblIndicacion.setText("<html><body style='width:240px'>" + texto + "</body></html>");
    }

    public void habilitarDado(boolean habilitar) {
        btnLanzarDado.setEnabled(habilitar);
        btnLanzarDado.setToolTipText(habilitar ? "Lanza el dado" : "No es tu turno o ya lanzaste.");
    }

    /** Anuncia el final de la partida. Regresa true si el jugador quiere volver al menú. */
    public boolean mostrarGanador(Jugador ganador, boolean esJugadorLocal) {
        String titulo = ganador == null ? "Partida terminada"
                : esJugadorLocal ? "¡Ganaste la partida!" : "¡" + ganador.getNombreUsuario() + " gana la partida!";
        String detalle = ganador == null ? "Todos abandonaron la partida."
                : esJugadorLocal ? "Metiste tus 4 fichas a la meta. ¡Felicidades!"
                : ganador.getNombreUsuario() + " (" + ganador.getColor() + ") metió todas sus fichas a la meta.";
        Object[] opciones = {"Volver al menú", "Ver tablero"};
        int r = JOptionPane.showOptionDialog(this, "<html><b>" + titulo + "</b><br><br>" + detalle + "</html>",
                "Fin de la partida", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                Estilo.avatar(ganador == null ? "?" : ganador.getAvatar(),
                        ganador == null ? Color.GRAY : Estilo.colorDe(ganador.getColor()), 48),
                opciones, opciones[0]);
        return r == 0;
    }

    public void addLanzarDadoListener(ActionListener listener) { btnLanzarDado.addActionListener(listener); }

    /** El listener se avisa cuando el jugador hace clic sobre el tablero. */
    public void addSeleccionarFichaListener(MouseListener listener) {
        pnlTablero.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                ultimoClic = e.getPoint();
                listener.mousePressed(e);
            }
        });
    }

    // ---- apoyo ----

    private void actualizarJugadores() {
        pnlJugadores.removeAll();
        lblFichasEnMeta.clear();
        if (partida == null) {
            return;
        }
        List<Jugador> orden = partida.getTurnoActual() != null
                ? partida.getTurnoActual().getOrdenJugadores() : partida.getJugadores();
        for (Jugador j : orden) {
            JPanel t = Estilo.tarjeta();
            t.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            boolean enTurno = jugadorEnTurno != null && j.getIdJugador().equals(jugadorEnTurno.getIdJugador());
            if (enTurno) {
                t.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Estilo.colorDe(j.getColor()), 2),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            }
            String estado = !j.isConectado() ? " · <span style='color:#f87171'>abandonó</span>"
                    : enTurno ? "  ◀ en turno" : "";
            JLabel l = Estilo.texto("<html><b>" + j.getNombreUsuario() + "</b>" + estado
                    + "<br><span style='color:#9ca3af'>" + j.getColor() + " · Fichas en meta: "
                    + j.getFichasEnMeta() + "/4</span></html>");
            l.setIcon(Estilo.avatar(j.getAvatar(), Estilo.colorDe(j.getColor()), 30));
            l.setIconTextGap(10);
            lblFichasEnMeta.add(l);
            t.add(l);
            pnlJugadores.add(t);
            pnlJugadores.add(Estilo.espacio(6));
        }
        pnlJugadores.revalidate();
        pnlJugadores.repaint();
    }

    /** Avanza una casilla las fichas que se mueven; las capturadas vuelven a casa al final. */
    private void pasoAnimacion() {
        if (partida == null) {
            animacion.stop();
            return;
        }
        boolean avanzando = false;
        for (Jugador j : partida.getJugadores()) {
            for (Ficha f : j.getFichas()) {
                int mostrado = progresoMostrado.getOrDefault(f, f.getProgreso());
                int real = f.getProgreso();
                if (real >= 0 && mostrado != real) {
                    progresoMostrado.put(f, mostrado < 0 ? 0 : mostrado < real ? mostrado + 1 : real);
                    avanzando = true;
                }
            }
        }
        if (!avanzando) {
            for (Jugador j : partida.getJugadores()) {
                j.getFichas().forEach(f -> progresoMostrado.put(f, f.getProgreso()));
            }
            animacion.stop();
        }
        pnlTablero.repaint();
    }

    private Ficha fichaEn(Point p, boolean soloMovibles) {
        Ficha encontrada = null;
        for (FichaDibujada d : dibujadas) {
            if (d.forma().contains(p)) {
                if (movibles.contains(d.ficha())) {
                    return d.ficha();
                }
                encontrada = d.ficha();
            }
        }
        return soloMovibles ? null : encontrada;
    }

    private static String sinEmojis(String texto) {
        if (texto == null) {
            return " ";
        }
        return texto.replaceAll("[\\x{1F000}-\\x{1FFFF}\\x{2600}-\\x{27BF}\\x{FE0F}]", "")
                .replaceAll("\\s{2,}", " ").trim();
    }

    private static int[][] construirRecorrido() {
        List<int[]> c = new ArrayList<>();
        for (int col = 1; col <= 5; col++) c.add(new int[]{6, col});      // salida Rojo (casilla 1)
        for (int fil = 5; fil >= 0; fil--) c.add(new int[]{fil, 6});
        c.add(new int[]{0, 7});
        for (int fil = 0; fil <= 5; fil++) c.add(new int[]{fil, 8});      // salida Verde (14)
        for (int col = 9; col <= 14; col++) c.add(new int[]{6, col});
        c.add(new int[]{7, 14});
        for (int col = 14; col >= 9; col--) c.add(new int[]{8, col});     // salida Amarillo (27)
        for (int fil = 9; fil <= 14; fil++) c.add(new int[]{fil, 8});
        c.add(new int[]{14, 7});
        for (int fil = 14; fil >= 9; fil--) c.add(new int[]{fil, 6});     // salida Azul (40)
        for (int col = 5; col >= 0; col--) c.add(new int[]{8, col});
        c.add(new int[]{7, 0});
        c.add(new int[]{6, 0});
        return c.toArray(new int[0][]);
    }

    /** Celda (fila, columna) del pasillo de llegada: k = 0 junto a la entrada, 4 junto a la meta. */
    private static int[] celdaPasillo(String color, int k) {
        return switch (color) {
            case "Rojo" -> new int[]{7, 1 + k};
            case "Verde" -> new int[]{1 + k, 7};
            case "Amarillo" -> new int[]{7, 13 - k};
            default -> new int[]{13 - k, 7};
        };
    }

    /** Cara del dado con sus puntos (0 = sin tirar). */
    private static Icon caraDado(int valor, int tam) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(x, y, tam - 1, tam - 1, 16, 16);
                g2.setColor(new Color(0xcb, 0xd5, 0xe1));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(x + 1, y + 1, tam - 3, tam - 3, 16, 16);
                g2.setColor(new Color(0x0f, 0x17, 0x2a));
                int[][] puntos = switch (valor) {
                    case 1 -> new int[][]{{1, 1}};
                    case 2 -> new int[][]{{0, 0}, {2, 2}};
                    case 3 -> new int[][]{{0, 0}, {1, 1}, {2, 2}};
                    case 4 -> new int[][]{{0, 0}, {2, 0}, {0, 2}, {2, 2}};
                    case 5 -> new int[][]{{0, 0}, {2, 0}, {1, 1}, {0, 2}, {2, 2}};
                    case 6 -> new int[][]{{0, 0}, {2, 0}, {0, 1}, {2, 1}, {0, 2}, {2, 2}};
                    default -> new int[0][];
                };
                if (puntos.length == 0) {
                    g2.setFont(Estilo.fuente(Font.BOLD, tam / 2));
                    int w = g2.getFontMetrics().stringWidth("?");
                    g2.setColor(new Color(0x94, 0xa3, 0xb8));
                    g2.drawString("?", x + (tam - w) / 2, y + tam / 2 + tam / 6);
                }
                int r = tam / 10;
                for (int[] p : puntos) {
                    int cx = x + tam / 4 + p[0] * tam / 4;
                    int cy = y + tam / 4 + p[1] * tam / 4;
                    g2.fillOval(cx - r, cy - r, r * 2, r * 2);
                }
                g2.dispose();
            }
            public int getIconWidth() { return tam; }
            public int getIconHeight() { return tam; }
        };
    }

    private record FichaDibujada(Ficha ficha, Ellipse2D forma) { }

    /** Dibujo del tablero de parchís (cruz de 15 x 15 casillas). */
    private class PanelTablero extends JPanel {

        private int cel;
        private int ox;
        private int oy;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            cel = Math.max(12, (Math.min(getWidth(), getHeight()) - 28) / 15);
            ox = (getWidth() - cel * 15) / 2;
            oy = (getHeight() - cel * 15) / 2;
            g2.setColor(PAPEL);
            g2.fillRoundRect(ox - 8, oy - 8, cel * 15 + 16, cel * 15 + 16, 18, 18);

            for (String color : Tablero.COLORES_HORARIO) {
                dibujarBase(g2, color);
                for (int k = 0; k < Tablero.CASILLAS_PASILLO; k++) {
                    int[] c = celdaPasillo(color, k);
                    casilla(g2, c[0], c[1], claro(color));
                }
            }
            for (int n = 1; n <= Tablero.TOTAL_CASILLAS; n++) {
                dibujarCasilla(g2, n);
            }
            dibujarMeta(g2);
            dibujarBloqueos(g2);
            dibujarFichas(g2);
            g2.dispose();
        }

        private void dibujarBase(Graphics2D g2, String color) {
            int[] e = ESQUINA.get(color);
            Jugador dueno = duenoDe(color);
            int bx = ox + e[1] * cel, by = oy + e[0] * cel;
            g2.setColor(dueno == null ? INACTIVO : Estilo.colorDe(color));
            g2.fillRect(bx, by, cel * 6, cel * 6);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(bx + cel, by + cel, cel * 4, cel * 4, cel, cel);
            g2.setColor(dueno == null ? INACTIVO : claro(color));
            for (double[] lugar : LUGAR_BASE) {
                int r = (int) (cel * 0.48);
                g2.fillOval(bx + (int) (lugar[0] * cel) - r, by + (int) (lugar[1] * cel) - r, r * 2, r * 2);
            }
            if (dueno != null && esJugadorEnTurno(dueno)) {
                g2.setColor(new Color(0x11, 0x18, 0x27));
                g2.setStroke(new BasicStroke(4f));
                g2.drawRect(bx + 2, by + 2, cel * 6 - 4, cel * 6 - 4);
                g2.setStroke(new BasicStroke(1f));
            }
            g2.setColor(dueno == null ? Color.GRAY : Color.WHITE);
            g2.setFont(Estilo.fuente(Font.BOLD, Math.max(11, cel / 3)));
            String etiqueta = dueno == null ? color + " (libre)" : dueno.getNombreUsuario();
            int w = g2.getFontMetrics().stringWidth(etiqueta);
            g2.drawString(etiqueta, bx + (cel * 6 - w) / 2, by + cel * 6 - cel / 4);
        }

        private void dibujarCasilla(Graphics2D g2, int n) {
            int[] c = RECORRIDO[n - 1];
            String colorSalida = Tablero.COLORES_HORARIO[(n - 1) / (Tablero.TOTAL_CASILLAS / 4)];
            casilla(g2, c[0], c[1], Tablero.esSalida(n) ? claro(colorSalida) : Color.WHITE);
            if (Tablero.esSeguro(n)) {
                estrella(g2, ox + c[1] * cel + cel / 2.0, oy + c[0] * cel + cel / 2.0, cel * 0.3,
                        Tablero.esSalida(n) ? Estilo.colorDe(colorSalida) : new Color(0xd4, 0xa0, 0x17));
            }
        }

        private void casilla(Graphics2D g2, int fila, int col, Color fondo) {
            g2.setColor(fondo);
            g2.fillRect(ox + col * cel, oy + fila * cel, cel, cel);
            g2.setColor(LINEA);
            g2.drawRect(ox + col * cel, oy + fila * cel, cel, cel);
        }

        private void dibujarMeta(Graphics2D g2) {
            int x0 = ox + 6 * cel, y0 = oy + 6 * cel, x1 = x0 + 3 * cel, y1 = y0 + 3 * cel;
            int mx = (x0 + x1) / 2, my = (y0 + y1) / 2;
            triangulo(g2, "Rojo", x0, y0, x0, y1, mx, my);
            triangulo(g2, "Verde", x0, y0, x1, y0, mx, my);
            triangulo(g2, "Amarillo", x1, y0, x1, y1, mx, my);
            triangulo(g2, "Azul", x0, y1, x1, y1, mx, my);
        }

        private void triangulo(Graphics2D g2, String color, int xa, int ya, int xb, int yb, int xc, int yc) {
            g2.setColor(duenoDe(color) == null ? INACTIVO : Estilo.colorDe(color));
            g2.fillPolygon(new Polygon(new int[]{xa, xb, xc}, new int[]{ya, yb, yc}, 3));
            g2.setColor(PAPEL);
            g2.drawPolygon(new Polygon(new int[]{xa, xb, xc}, new int[]{ya, yb, yc}, 3));
        }

        /** Marco oscuro en las casillas con bloqueo. */
        private void dibujarBloqueos(Graphics2D g2) {
            if (tablero == null || animacion.isRunning()) {
                return;
            }
            g2.setStroke(new BasicStroke(3f));
            for (Casilla c : tablero.getCasillas()) {
                if (c.estaBloqueada()) {
                    int[] rc = RECORRIDO[c.getNumero() - 1];
                    g2.setColor(new Color(0x11, 0x18, 0x27));
                    g2.drawRect(ox + rc[1] * cel + 1, oy + rc[0] * cel + 1, cel - 2, cel - 2);
                }
            }
            g2.setStroke(new BasicStroke(1f));
        }

        private void dibujarFichas(Graphics2D g2) {
            dibujadas.clear();
            if (partida == null) {
                return;
            }
            Map<String, List<Ficha>> grupos = new LinkedHashMap<>();
            for (Jugador j : partida.getJugadores()) {
                for (Ficha f : j.getFichas()) {
                    int p = progresoMostrado.getOrDefault(f, f.getProgreso());
                    grupos.computeIfAbsent(clave(f, p), k -> new ArrayList<>()).add(f);
                }
            }
            for (List<Ficha> grupo : grupos.values()) {
                int n = grupo.size();
                for (int i = 0; i < n; i++) {
                    Ficha f = grupo.get(i);
                    int p = progresoMostrado.getOrDefault(f, f.getProgreso());
                    Point2D centro = centro(f, p);
                    double r = cel * (n == 1 ? 0.38 : n == 2 ? 0.3 : 0.24);
                    double dx = 0, dy = 0;
                    if (n == 2) {
                        dx = (i == 0 ? -1 : 1) * cel * 0.2;
                    } else if (n > 2) {
                        dx = (i % 2 == 0 ? -1 : 1) * cel * 0.22;
                        dy = (i < 2 ? -1 : 1) * cel * 0.22;
                    }
                    dibujarFicha(g2, f, centro.getX() + dx, centro.getY() + dy, r);
                }
            }
            if (fichaBajoCursor != null && valorDado > 0 && movibles.contains(fichaBajoCursor)) {
                int destino = fichaBajoCursor.estaEnBase() ? 0 : fichaBajoCursor.getProgreso() + valorDado;
                Point2D d = centro(fichaBajoCursor, destino);
                double r = cel * 0.36;
                g2.setColor(new Color(0, 0, 0, 60));
                g2.fill(new Ellipse2D.Double(d.getX() - r, d.getY() - r, r * 2, r * 2));
                g2.setColor(Estilo.colorDe(fichaBajoCursor.getColor()));
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{5f, 4f}, 0f));
                g2.draw(new Ellipse2D.Double(d.getX() - r, d.getY() - r, r * 2, r * 2));
                g2.setStroke(new BasicStroke(1f));
            }
        }

        private void dibujarFicha(Graphics2D g2, Ficha f, double x, double y, double r) {
            Color color = Estilo.colorDe(f.getColor());
            if (movibles.contains(f)) {
                double extra = 4 + 3 * Math.sin(fase);
                g2.setColor(DORADO);
                g2.setStroke(new BasicStroke(3f));
                g2.draw(new Ellipse2D.Double(x - r - extra, y - r - extra, (r + extra) * 2, (r + extra) * 2));
                g2.setStroke(new BasicStroke(1f));
            }
            g2.setColor(new Color(0, 0, 0, 70));
            g2.fill(new Ellipse2D.Double(x - r + 1, y - r + 3, r * 2, r * 2));
            g2.setColor(color.darker());
            Ellipse2D forma = new Ellipse2D.Double(x - r, y - r, r * 2, r * 2);
            g2.fill(forma);
            g2.setColor(color);
            g2.fill(new Ellipse2D.Double(x - r * 0.72, y - r * 0.72, r * 1.44, r * 1.44));
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(forma);
            g2.setStroke(new BasicStroke(1f));
            g2.setFont(Estilo.fuente(Font.BOLD, Math.max(9, (int) r)));
            String id = String.valueOf(f.getIdFicha());
            int w = g2.getFontMetrics().stringWidth(id);
            g2.drawString(id, (float) (x - w / 2.0), (float) (y + r * 0.36));
            dibujadas.add(new FichaDibujada(f, forma));
        }

        /** Las fichas que comparten clave se dibujan juntas en la misma celda. */
        private String clave(Ficha f, int progreso) {
            if (progreso < 0) {
                return "B" + f.getColor() + f.getIdFicha();
            }
            if (progreso <= Tablero.ULTIMO_PROGRESO_RECORRIDO) {
                return "R" + Tablero.casillaAbsoluta(f.getColor(), progreso);
            }
            return (progreso >= Tablero.PROGRESO_META ? "M" : "P" + progreso) + f.getColor();
        }

        /** Centro en pantalla de una ficha según su progreso. */
        private Point2D centro(Ficha f, int progreso) {
            String color = f.getColor();
            if (progreso < 0) {
                int[] e = ESQUINA.get(color);
                double[] lugar = LUGAR_BASE[(f.getIdFicha() - 1) % 4];
                return new Point2D.Double(ox + (e[1] + lugar[0]) * cel, oy + (e[0] + lugar[1]) * cel);
            }
            int[] c;
            if (progreso <= Tablero.ULTIMO_PROGRESO_RECORRIDO) {
                c = RECORRIDO[Tablero.casillaAbsoluta(color, progreso) - 1];
            } else if (progreso < Tablero.PROGRESO_META) {
                c = celdaPasillo(color, progreso - Tablero.ULTIMO_PROGRESO_RECORRIDO - 1);
            } else {
                // Meta: dentro del triángulo de su color.
                double[] meta = switch (color) {
                    case "Rojo" -> new double[]{7.5, 6.55};
                    case "Verde" -> new double[]{6.55, 7.5};
                    case "Amarillo" -> new double[]{7.5, 8.45};
                    default -> new double[]{8.45, 7.5};
                };
                return new Point2D.Double(ox + meta[1] * cel, oy + meta[0] * cel);
            }
            return new Point2D.Double(ox + c[1] * cel + cel / 2.0, oy + c[0] * cel + cel / 2.0);
        }

        private void estrella(Graphics2D g2, double cx, double cy, double r, Color color) {
            Polygon p = new Polygon();
            for (int i = 0; i < 10; i++) {
                double ang = Math.PI / 2 + i * Math.PI / 5;
                double radio = i % 2 == 0 ? r : r * 0.45;
                p.addPoint((int) Math.round(cx + radio * Math.cos(ang)), (int) Math.round(cy - radio * Math.sin(ang)));
            }
            g2.setColor(color);
            g2.fillPolygon(p);
        }

        private Color claro(String color) {
            Color c = Estilo.colorDe(color);
            return new Color((c.getRed() + 255 * 2) / 3, (c.getGreen() + 255 * 2) / 3, (c.getBlue() + 255 * 2) / 3);
        }

        private Jugador duenoDe(String color) {
            if (partida == null) {
                return null;
            }
            return partida.getJugadores().stream().filter(j -> j.getColor().equals(color)).findFirst().orElse(null);
        }

        private boolean esJugadorEnTurno(Jugador j) {
            return jugadorEnTurno != null && j.getIdJugador().equals(jugadorEnTurno.getIdJugador());
        }
    }
}
