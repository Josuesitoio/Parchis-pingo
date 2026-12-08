package mx.edu.itson.parchis_pingo.presentacion.vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.border.Border;
import javax.swing.text.JTextComponent;

/**
 * Colores y componentes reutilizables con el estilo oscuro de las pantallas de Figma.
 * No forma parte del diagrama de clases: es solo apoyo visual de la capa Vista.
 */
public final class Estilo {

    public static final Color FONDO = new Color(0x17, 0x18, 0x1d);
    public static final Color TARJETA = new Color(0x24, 0x25, 0x2c);
    public static final Color TARJETA_2 = new Color(0x2e, 0x30, 0x38);
    public static final Color BORDE = new Color(0x3a, 0x3c, 0x46);
    public static final Color TEXTO = new Color(0xf3, 0xf4, 0xf6);
    public static final Color TEXTO_SUAVE = new Color(0x9c, 0xa3, 0xaf);
    public static final Color AZUL = new Color(0x3b, 0x82, 0xf6);
    public static final Color VERDE = new Color(0x22, 0xc5, 0x5e);
    public static final Color ROJO_ERROR = new Color(0xf8, 0x71, 0x71);

    public static final Color ROJO = new Color(0xef, 0x44, 0x44);
    public static final Color AZUL_FICHA = new Color(0x3b, 0x82, 0xf6);
    public static final Color AMARILLO = new Color(0xea, 0xb3, 0x08);
    public static final Color VERDE_FICHA = new Color(0x22, 0xc5, 0x5e);

    private Estilo() { }

    /** Ajustes globales de Swing para el tema oscuro (se llama una vez al iniciar). */
    public static void aplicarTema() {
        javax.swing.UIManager.put("ComboBox.buttonDarkShadow", TEXTO);
        javax.swing.UIManager.put("ComboBox.background", TARJETA_2);
        javax.swing.UIManager.put("ComboBox.foreground", TEXTO);
        javax.swing.UIManager.put("ComboBox.selectionBackground", AZUL);
        javax.swing.UIManager.put("ComboBox.selectionForeground", Color.WHITE);
    }

    public static Color colorDe(String nombre) {
        if (nombre == null) {
            return Color.GRAY;
        }
        switch (nombre) {
            case "Rojo": return ROJO;
            case "Azul": return AZUL_FICHA;
            case "Amarillo": return AMARILLO;
            case "Verde": return VERDE_FICHA;
            default: return Color.GRAY;
        }
    }

    public static Font fuente(int estilo, int tam) { return new Font("SansSerif", estilo, tam); }

    /** Panel de pantalla completa con fondo oscuro y contenido en columna. */
    public static JPanel columna() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        return p;
    }

    public static JPanel tarjeta() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(TARJETA);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE), BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    public static JPanel fila(int alineacion) {
        JPanel p = new JPanel(new FlowLayout(alineacion, 8, 0)) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    public static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(fuente(Font.BOLD, 20));
        l.setForeground(TEXTO);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    public static JLabel seccion(String texto) {
        JLabel l = new JLabel(texto.toUpperCase());
        l.setFont(fuente(Font.BOLD, 11));
        l.setForeground(TEXTO_SUAVE);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(14, 0, 6, 0));
        return l;
    }

    public static JLabel texto(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(fuente(Font.PLAIN, 13));
        l.setForeground(TEXTO);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    public static JLabel textoSuave(String texto) {
        JLabel l = texto(texto);
        l.setFont(fuente(Font.PLAIN, 12));
        l.setForeground(TEXTO_SUAVE);
        return l;
    }

    /** Etiqueta para mensajes de estado y error de cada vista. */
    public static JLabel mensaje() {
        JLabel l = texto(" ");
        l.setFont(fuente(Font.BOLD, 12));
        l.setBorder(BorderFactory.createEmptyBorder(8, 0, 4, 0));
        return l;
    }

    public static void ponerMensaje(JLabel lbl, String mensaje) {
        boolean error = mensaje != null && (mensaje.startsWith("Error") || mensaje.startsWith("No ")
                || mensaje.startsWith("Alerta") || mensaje.startsWith("Código inválido") || mensaje.startsWith("La sala"));
        lbl.setForeground(error ? ROJO_ERROR : VERDE);
        lbl.setText("<html><body style='width:300px'>" + (mensaje == null ? " " : mensaje) + "</body></html>");
    }

    public static JButton boton(String texto, Color fondo) {
        JButton b = new JButton(texto);
        estilizar(b, fondo);
        return b;
    }

    public static JButton botonPrimario(String texto) { return boton(texto, AZUL); }

    public static JButton botonSecundario(String texto) { return boton(texto, TARJETA_2); }

    public static void estilizar(AbstractButton b, Color fondo) {
        b.setBackground(fondo);
        b.setForeground(Color.WHITE);
        b.setFont(fuente(Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
    }

    /** Botón de selección (segmentado) que se ilumina en azul cuando está activo. */
    public static JToggleButton toggle(String texto) {
        JToggleButton b = new JToggleButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                setBackground(isSelected() ? AZUL : TARJETA_2);
                super.paintComponent(g);
            }
        };
        estilizar(b, TARJETA_2);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        return b;
    }

    public static JButton botonRegresar() {
        JButton b = new JButton("←");
        estilizar(b, TARJETA_2);
        b.setFont(fuente(Font.BOLD, 16));
        b.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        b.setMaximumSize(new Dimension(46, 34));
        b.setToolTipText("Regresar");
        return b;
    }

    public static JCheckBox check(String texto) {
        JCheckBox c = new JCheckBox(texto);
        c.setOpaque(false);
        c.setForeground(TEXTO);
        c.setFont(fuente(Font.PLAIN, 13));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    /** Combo con colores oscuros. */
    public static void estilizarCombo(javax.swing.JComboBox<?> cb) {
        cb.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton b = new javax.swing.plaf.basic.BasicArrowButton(javax.swing.SwingConstants.SOUTH,
                        TARJETA_2, TARJETA_2, TEXTO, TARJETA_2);
                b.setBorder(BorderFactory.createEmptyBorder());
                return b;
            }
        });
        cb.setBackground(TARJETA_2);
        cb.setForeground(TEXTO);
        Object popup = cb.getAccessibleContext().getAccessibleChild(0);
        if (popup instanceof javax.swing.plaf.basic.ComboPopup p) {
            p.getList().setBackground(TARJETA_2);
            p.getList().setForeground(TEXTO);
            p.getList().setSelectionBackground(AZUL);
            p.getList().setSelectionForeground(Color.WHITE);
        }
        cb.setFont(fuente(Font.PLAIN, 14));
        cb.setBorder(BorderFactory.createLineBorder(BORDE));
        cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        cb.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    public static JTextField campo() { return estilizarCampo(new JTextField()); }

    public static JPasswordField campoPassword() { return estilizarCampo(new JPasswordField()); }

    private static <T extends JTextComponent> T estilizarCampo(T c) {
        c.setBackground(TARJETA_2);
        c.setForeground(TEXTO);
        c.setCaretColor(TEXTO);
        c.setFont(fuente(Font.PLAIN, 14));
        Border b = BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE),
                BorderFactory.createEmptyBorder(8, 10, 8, 10));
        c.setBorder(b);
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return c;
    }

    /** Campo con su etiqueta encima. */
    public static void agregarCampo(JComponent destino, String etiqueta, JComponent campo) {
        destino.add(seccion(etiqueta));
        destino.add(campo);
    }

    public static Component espacio(int alto) { return Box.createRigidArea(new Dimension(0, alto)); }

    /** Logo con los cuatro puntos de colores y el nombre del juego. */
    public static JPanel logo() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel puntos = new JLabel(new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color[] cs = {ROJO, AZUL_FICHA, AMARILLO, VERDE_FICHA};
                for (int i = 0; i < 4; i++) {
                    g2.setColor(cs[i]);
                    g2.fillOval(x + i * 14, y, 9, 9);
                }
            }
            public int getIconWidth() { return 52; }
            public int getIconHeight() { return 10; }
        });
        puntos.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel nombre = new JLabel("PARCHIS PIN-GO");
        nombre.setFont(fuente(Font.BOLD, 22));
        nombre.setForeground(TEXTO);
        nombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(puntos);
        p.add(espacio(6));
        p.add(nombre);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        return p;
    }

    /** Avatar: círculo del color del jugador con la inicial del avatar. */
    public static Icon avatar(String avatar, Color color, int tam) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(x, y, tam, tam);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(x, y, tam - 1, tam - 1);
                String ini = (avatar == null || avatar.isEmpty()) ? "?" : avatar.substring(0, 1).toUpperCase();
                g2.setFont(fuente(Font.BOLD, tam / 2));
                int w = g2.getFontMetrics().stringWidth(ini);
                g2.drawString(ini, x + (tam - w) / 2, y + tam / 2 + tam / 6);
                g2.dispose();
            }
            public int getIconWidth() { return tam; }
            public int getIconHeight() { return tam; }
        };
    }

    /** Pastilla de color (para selección de color y listas). */
    public static Icon punto(Color color, int tam) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(x, y, tam, tam);
            }
            public int getIconWidth() { return tam; }
            public int getIconHeight() { return tam; }
        };
    }
}
