package dutswallet.vista.componentes;

import dutswallet.vista.Tema;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;

public class Boton
extends JButton {
    private static final int RADIO = 12;
    private static final Color PELIGRO_CLARO = new Color(14241855);
    private static final Color PELIGRO_OSCURO = new Color(10234656);
    private static final Color DESHABILITADO = new Color(15002342);
    private final Estilo estilo;

    public Boton(String string, Estilo estilo) {
        super(string);
        this.estilo = estilo;
        this.setFont(Tema.FUENTE_NEGRITA);
        this.setCursor(Cursor.getPredefinedCursor(12));
        this.setContentAreaFilled(false);
        this.setBorderPainted(false);
        this.setFocusPainted(false);
        this.setOpaque(false);
        this.setRolloverEnabled(true);
        this.setBorder(estilo == Estilo.ENLACE ? BorderFactory.createEmptyBorder(4, 2, 4, 2) : BorderFactory.createEmptyBorder(10, 18, 10, 18));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Color color;
        Color color2;
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Tema.suavizar(graphics2D);
        ButtonModel buttonModel = this.getModel();
        boolean bl = buttonModel.isArmed() && buttonModel.isPressed();
        boolean bl2 = buttonModel.isRollover();
        Color color3 = null;
        switch (this.estilo.ordinal()) {
            case 0: {
                if (Tema.esOscuro()) {
                    // en modo oscuro el boton principal es verde lima con texto negro
                    color2 = bl ? Tema.ACENTO.darker() : (bl2 ? Tema.DESTACADO_SUAVE : Tema.ACENTO);
                    color = Color.BLACK;
                } else {
                    color2 = bl ? Tema.PRIMARIO_OSCURO : (bl2 ? Tema.PRIMARIO_CLARO : Tema.PRIMARIO);
                    color = Color.WHITE;
                }
                break;
            }
            case 2: {
                color2 = bl ? PELIGRO_OSCURO : (bl2 ? PELIGRO_CLARO : Tema.PELIGRO);
                color = Color.WHITE;
                break;
            }
            case 1: {
                color2 = bl ? Tema.SELECCION : (bl2 ? Tema.FILA_ALTERNA : Tema.SUPERFICIE);
                color = Tema.DESTACADO;
                color3 = bl2 ? Tema.DESTACADO : Tema.BORDE;
                break;
            }
            default: {
                color2 = null;
                color = bl2 ? Tema.DESTACADO_SUAVE : Tema.DESTACADO;
            }
        }
        if (!this.isEnabled()) {
            color2 = this.estilo == Estilo.ENLACE ? null : Tema.DESHABILITADO;
            color = Tema.TEXTO_SUAVE;
            color3 = null;
        }
        int n = this.getWidth();
        int n2 = this.getHeight();
        if (color2 != null) {
            graphics2D.setColor(color2);
            graphics2D.fillRoundRect(0, 0, n, n2, 12, 12);
        }
        if (color3 != null) {
            graphics2D.setColor(color3);
            graphics2D.drawRoundRect(0, 0, n - 1, n2 - 1, 12, 12);
        }
        if (this.isFocusOwner() && this.estilo != Estilo.ENLACE) {
            graphics2D.setColor(this.estilo == Estilo.SECUNDARIO ? Tema.PRIMARIO_CLARO : Tema.ACENTO);
            graphics2D.drawRoundRect(2, 2, n - 5, n2 - 5, 9, 9);
        }
        graphics2D.setFont(this.getFont());
        graphics2D.setColor(color);
        FontMetrics fontMetrics = graphics2D.getFontMetrics();
        int n3 = (n - fontMetrics.stringWidth(this.getText())) / 2;
        int n4 = (n2 - fontMetrics.getHeight()) / 2 + fontMetrics.getAscent();
        graphics2D.drawString(this.getText(), n3, n4);
        if (this.estilo == Estilo.ENLACE && (bl2 || this.isFocusOwner()) && this.isEnabled()) {
            graphics2D.drawLine(n3, n4 + 2, n3 + fontMetrics.stringWidth(this.getText()), n4 + 2);
        }
        graphics2D.dispose();
    }

    public static enum Estilo {
        PRIMARIO,
        SECUNDARIO,
        PELIGRO,
        ENLACE;

    }
}

