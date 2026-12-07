import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Colores, fuentes y piezas visuales compartidas por la interfaz gráfica (tema oscuro).
 * No contiene lógica del sistema: solo define la apariencia.
 */
public class Tema {

    // Paleta del tema oscuro
    public static final Color FONDO = new Color(0x070b18);
    public static final Color FONDO_2 = new Color(0x0e1528);
    public static final Color FONDO_3 = new Color(0x141d36);
    public static final Color LINEA = new Color(0x24345e);
    public static final Color LINEA_GRAFO = new Color(0x3a4f86);
    public static final Color TEXTO = new Color(0xe6ebf5);
    public static final Color TEXTO_SUAVE = new Color(0x9aa8c6);
    public static final Color AZUL = new Color(0x6aa8ff);
    public static final Color VERDE = new Color(0x4fd1a5);
    public static final Color NARANJA = new Color(0xff9a5c);
    public static final Color DORADO = new Color(0xf7c873);
    public static final Color ROJO = new Color(0xff6b6b);
    public static final Color TEXTO_SOBRE_DORADO = new Color(0x412402);

    // Fuentes
    public static final Font FUENTE = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FUENTE_PEQUENA = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FUENTE_NEGRITA = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 16);

    // Configura el aspecto Nimbus con colores oscuros; se llama antes de crear la ventana
    public static void aplicar() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Si Nimbus no está disponible se usa el aspecto por defecto
        }
        UIManager.put("control", FONDO_2);
        UIManager.put("nimbusBase", new Color(0x1a2647));
        UIManager.put("nimbusLightBackground", FONDO_3);
        UIManager.put("nimbusFocus", DORADO);
        UIManager.put("nimbusSelectionBackground", new Color(0x2c4a86));
        UIManager.put("nimbusSelectedText", TEXTO);
        UIManager.put("nimbusDisabledText", TEXTO_SUAVE);
        UIManager.put("text", TEXTO);
        UIManager.put("info", FONDO_3);
        UIManager.put("nimbusInfoBlue", AZUL);
        UIManager.put("nimbusAlertYellow", DORADO);
        UIManager.put("nimbusOrange", NARANJA);
        UIManager.put("nimbusRed", ROJO);
        UIManager.put("nimbusGreen", VERDE);
        UIManager.put("defaultFont", FUENTE);
        UIManager.put("Table.alternateRowColor", new Color(0x111a31));
    }

    // Etiqueta de texto con el color y la fuente indicados
    public static JLabel etiqueta(String texto, Color color, Font fuente) {
        JLabel label = new JLabel(texto);
        label.setForeground(color);
        label.setFont(fuente);
        return label;
    }

    // Panel tipo tarjeta: fondo secundario, borde fino y margen interno
    public static JPanel tarjeta(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(FONDO_2);
        panel.setBorder(BorderFactory.createCompoundBorder(new LineBorder(LINEA, 1, true), new EmptyBorder(12, 14, 12, 14)));
        return panel;
    }

    // Botón principal dorado, dibujado a mano para que conserve su color con cualquier aspecto
    public static JButton botonPrincipal(String texto) {
        JButton boton = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fondo = getModel().isPressed() ? DORADO.darker() : getModel().isRollover() ? DORADO.brighter() : DORADO;
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(TEXTO_SOBRE_DORADO);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        boton.setFont(FUENTE_NEGRITA);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setRolloverEnabled(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(220, 40));
        return boton;
    }

    // Botón secundario: solo borde, para acciones que no son la principal de la pantalla
    public static JButton botonSecundario(String texto) {
        JButton boton = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? FONDO_3 : FONDO_2);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(getModel().isRollover() ? AZUL : LINEA_GRAFO);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(TEXTO);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        boton.setFont(FUENTE);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setRolloverEnabled(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(200, 36));
        return boton;
    }

    // Botón de pestaña: texto dorado subrayado cuando está seleccionada
    public static JToggleButton botonPestana(String texto) {
        JToggleButton boton = new JToggleButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                boolean activa = isSelected();
                g2.setColor(activa ? DORADO : getModel().isRollover() ? TEXTO : TEXTO_SUAVE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2 - 1);
                if (activa) {
                    g2.fillRect(8, getHeight() - 3, getWidth() - 16, 3);
                }
                g2.dispose();
            }
        };
        boton.setFont(FUENTE_NEGRITA);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setRolloverEnabled(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(120, 42));
        return boton;
    }

    // Color asociado a cada prioridad de cliente
    public static Color colorPrioridad(int prioridad) {
        switch (prioridad) {
            case 3:  return DORADO;
            case 2:  return VERDE;
            default: return AZUL;
        }
    }
}
