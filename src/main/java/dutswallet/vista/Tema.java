package dutswallet.vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.util.Map;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;

/**
 * Colores institucionales de las UTS (verde y verde lima) y tipografias.
 * Funcionalidad 10: tiene una paleta clara y una oscura; la preferencia se
 * guarda en la tabla "preferencias" de la base de datos.
 */
public final class Tema {
    /** Negro: color principal que identifica a este proyecto. */
    public static Color PRIMARIO;
    public static Color PRIMARIO_OSCURO;
    public static Color PRIMARIO_CLARO;
    /** Verde lima institucional UTS. */
    public static Color ACENTO;
    /** Color de cifras, enlaces y botones secundarios (negro en modo claro, lima en modo oscuro). */
    public static Color DESTACADO;
    public static Color DESTACADO_SUAVE;
    public static Color FONDO;
    public static Color SUPERFICIE;
    public static Color BORDE;
    public static Color TEXTO;
    public static Color TEXTO_SUAVE;
    public static Color EXITO;
    public static Color PELIGRO;
    public static Color SELECCION;
    public static Color FILA_ALTERNA;
    public static Color ENCABEZADO_TABLA;
    public static Color PISTA;
    public static Color DESHABILITADO;
    public static Color GUIA;
    private static boolean oscuro;

    private static final String FAMILIA = "Segoe UI";
    public static final Font FUENTE = new Font(FAMILIA, Font.PLAIN, 14);
    public static final Font FUENTE_NEGRITA = new Font(FAMILIA, Font.BOLD, 14);
    public static final Font FUENTE_PEQUENA = new Font(FAMILIA, Font.PLAIN, 12);
    public static final Font FUENTE_ETIQUETA = new Font(FAMILIA, Font.BOLD, 12);
    public static final Font FUENTE_SUBTITULO = new Font(FAMILIA, Font.BOLD, 16);
    public static final Font FUENTE_TITULO = new Font(FAMILIA, Font.BOLD, 24);
    public static final Font FUENTE_CIFRA = new Font(FAMILIA, Font.BOLD, 28);
    public static final Font FUENTE_MARCA = new Font(FAMILIA, Font.BOLD, 34);
    public static final Font FUENTE_CONSOLA = new Font("Monospaced", Font.PLAIN, 12);

    static {
        Tema.cargarPaleta(false);
    }

    private Tema() {
    }

    public static boolean esOscuro() {
        return oscuro;
    }

    private static void cargarPaleta(boolean modoOscuro) {
        oscuro = modoOscuro;
        // Identidad del proyecto: color principal NEGRO con el verde lima institucional de las UTS como acento.
        ACENTO = new Color(0xC4D600);
        if (!modoOscuro) {
            PRIMARIO = new Color(0x161616);
            PRIMARIO_OSCURO = new Color(0x000000);
            PRIMARIO_CLARO = new Color(0x3A3A3A);
            DESTACADO = new Color(0x111111);
            DESTACADO_SUAVE = new Color(0x4A4A4A);
            FONDO = new Color(0xF1F1EF);
            SUPERFICIE = Color.WHITE;
            BORDE = new Color(0xDADAD6);
            TEXTO = new Color(0x161616);
            TEXTO_SUAVE = new Color(0x5E5E5A);
            EXITO = new Color(0x17794E);
            PELIGRO = new Color(0xC0392B);
            SELECCION = new Color(0xEEF3C4);
            FILA_ALTERNA = new Color(0xF8F8F6);
            ENCABEZADO_TABLA = new Color(0xECECE8);
            PISTA = new Color(0xE3E3DF);
            DESHABILITADO = new Color(0xE6E6E2);
            GUIA = new Color(0xE8E8E4);
        } else {
            PRIMARIO = new Color(0x2B2B2B);
            PRIMARIO_OSCURO = new Color(0x000000);
            PRIMARIO_CLARO = new Color(0x424242);
            DESTACADO = new Color(0xC4D600);
            DESTACADO_SUAVE = new Color(0xDCEB4A);
            FONDO = new Color(0x0B0B0B);
            SUPERFICIE = new Color(0x171717);
            BORDE = new Color(0x2E2E2E);
            TEXTO = new Color(0xEDEDED);
            TEXTO_SUAVE = new Color(0xA6A6A6);
            EXITO = new Color(0x4CC38A);
            PELIGRO = new Color(0xF0705F);
            SELECCION = new Color(0x3A4210);
            FILA_ALTERNA = new Color(0x1E1E1E);
            ENCABEZADO_TABLA = new Color(0x242424);
            PISTA = new Color(0x2E2E2E);
            DESHABILITADO = new Color(0x2E2E2E);
            GUIA = new Color(0x2A2A2A);
        }
    }

    /** Aplica el modo claro u oscuro. Las ventanas que se creen despues usan los nuevos colores. */
    public static void aplicar(boolean modoOscuro) {
        Tema.cargarPaleta(modoOscuro);
        Tema.aplicar();
    }

    public static void aplicar() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception exception) {
            // se conserva el aspecto por defecto de Swing
        }
        UIManager.put("OptionPane.messageFont", FUENTE);
        UIManager.put("OptionPane.buttonFont", FUENTE);
        UIManager.put("OptionPane.yesButtonText", "Sí");
        UIManager.put("OptionPane.noButtonText", "No");
        UIManager.put("OptionPane.okButtonText", "Aceptar");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        UIManager.put("ToolTip.font", FUENTE_PEQUENA);
        ColorUIResource fondo = new ColorUIResource(oscuro ? FONDO : new Color(0xF0F0F0));
        ColorUIResource superficie = new ColorUIResource(SUPERFICIE);
        ColorUIResource texto = new ColorUIResource(TEXTO);
        if (oscuro) {
            UIManager.put("Panel.background", fondo);
            UIManager.put("OptionPane.background", fondo);
            UIManager.put("OptionPane.messageForeground", texto);
            UIManager.put("Label.foreground", texto);
            UIManager.put("CheckBox.foreground", texto);
            UIManager.put("RadioButton.foreground", texto);
            UIManager.put("TextField.background", superficie);
            UIManager.put("TextField.foreground", texto);
            UIManager.put("TextField.caretForeground", texto);
            UIManager.put("PasswordField.background", superficie);
            UIManager.put("PasswordField.foreground", texto);
            UIManager.put("PasswordField.caretForeground", texto);
            UIManager.put("FormattedTextField.background", superficie);
            UIManager.put("FormattedTextField.foreground", texto);
            UIManager.put("TextArea.background", superficie);
            UIManager.put("TextArea.foreground", texto);
            UIManager.put("ComboBox.background", superficie);
            UIManager.put("ComboBox.foreground", texto);
            UIManager.put("ComboBox.selectionBackground", new ColorUIResource(SELECCION));
            UIManager.put("ComboBox.selectionForeground", texto);
            UIManager.put("ComboBox.buttonBackground", superficie);
            UIManager.put("ComboBox.buttonShadow", new ColorUIResource(BORDE));
            UIManager.put("ComboBox.buttonDarkShadow", texto);
            UIManager.put("ComboBox.buttonHighlight", superficie);
            UIManager.put("ComboBox.disabledBackground", superficie);
            UIManager.put("ComboBox.disabledForeground", new ColorUIResource(TEXTO_SUAVE));
            UIManager.put("List.selectionBackground", new ColorUIResource(SELECCION));
            UIManager.put("List.selectionForeground", texto);
            UIManager.put("List.background", superficie);
            UIManager.put("List.foreground", texto);
            UIManager.put("Table.background", superficie);
            UIManager.put("Table.foreground", texto);
            UIManager.put("Viewport.background", superficie);
            UIManager.put("ScrollPane.background", fondo);
            UIManager.put("ToolTip.background", superficie);
            UIManager.put("ToolTip.foreground", texto);
        }
    }

    public static void suavizar(Graphics2D graphics2D) {
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics2D.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        Object object = Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
        if (object instanceof Map<?, ?> map) {
            graphics2D.addRenderingHints(map);
        } else {
            graphics2D.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        }
    }

    public static void pintarMoneda(Graphics2D graphics2D, int x, int y, int lado) {
        graphics2D.setColor(ACENTO);
        graphics2D.fillOval(x, y, lado, lado);
        graphics2D.setColor(new Color(0x111111));
        graphics2D.setStroke(new BasicStroke(Math.max(1.5f, (float)lado / 18.0f)));
        int margen = Math.round((float)lado * 0.13f);
        graphics2D.drawOval(x + margen, y + margen, lado - 2 * margen, lado - 2 * margen);
        graphics2D.setFont(new Font(FAMILIA, Font.BOLD, Math.round((float)lado * 0.48f)));
        FontMetrics fontMetrics = graphics2D.getFontMetrics();
        String letra = "D";
        graphics2D.drawString(letra, (float)x + (float)(lado - fontMetrics.stringWidth(letra)) / 2.0f, (float)y + (float)(lado - fontMetrics.getHeight()) / 2.0f + (float)fontMetrics.getAscent());
    }

    public static Image icono() {
        int lado = 64;
        BufferedImage imagen = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics2D = imagen.createGraphics();
        Tema.suavizar(graphics2D);
        Tema.pintarMoneda(graphics2D, 2, 2, lado - 4);
        graphics2D.dispose();
        return imagen;
    }
}
