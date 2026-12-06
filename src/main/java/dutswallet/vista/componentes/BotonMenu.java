package dutswallet.vista.componentes;

import dutswallet.vista.Tema;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JToggleButton;

public class BotonMenu
extends JToggleButton {
    private static final int RADIO = 12;
    private static final Color RESALTE = new Color(255, 255, 255, 46);
    private static final Color RESALTE_SUAVE = new Color(255, 255, 255, 22);

    public BotonMenu(String string) {
        super(string);
        this.setFont(Tema.FUENTE);
        this.setCursor(Cursor.getPredefinedCursor(12));
        this.setContentAreaFilled(false);
        this.setBorderPainted(false);
        this.setFocusPainted(false);
        this.setOpaque(false);
        this.setRolloverEnabled(true);
        this.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Tema.suavizar(graphics2D);
        int n = this.getWidth();
        int n2 = this.getHeight();
        if (this.isSelected()) {
            graphics2D.setColor(RESALTE);
            graphics2D.fillRoundRect(0, 0, n, n2, 12, 12);
            graphics2D.setColor(Tema.ACENTO);
            graphics2D.fillRoundRect(0, 8, 4, n2 - 16, 4, 4);
        } else if (this.getModel().isRollover() || this.isFocusOwner()) {
            graphics2D.setColor(RESALTE_SUAVE);
            graphics2D.fillRoundRect(0, 0, n, n2, 12, 12);
        }
        graphics2D.setFont(this.isSelected() ? Tema.FUENTE_NEGRITA : this.getFont());
        graphics2D.setColor(Color.WHITE);
        FontMetrics fontMetrics = graphics2D.getFontMetrics();
        graphics2D.drawString(this.getText(), 16, (n2 - fontMetrics.getHeight()) / 2 + fontMetrics.getAscent());
        graphics2D.dispose();
    }
}

