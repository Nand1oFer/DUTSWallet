package dutswallet.vista.componentes;

import dutswallet.vista.Tema;
import dutswallet.vista.UI;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;

public class Tarjeta
extends JPanel {
    private static final int RADIO = 16;

    public Tarjeta() {
        this(new BorderLayout());
    }

    public Tarjeta(LayoutManager layoutManager) {
        super(layoutManager);
        this.setOpaque(false);
        this.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
    }

    public static Tarjeta conTitulo(String string, JComponent jComponent) {
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 12));
        tarjeta.add((Component)UI.subtitulo(string), "North");
        tarjeta.add((Component)jComponent, "Center");
        return tarjeta;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Tema.suavizar(graphics2D);
        graphics2D.setColor(Tema.SUPERFICIE);
        graphics2D.fillRoundRect(0, 0, this.getWidth() - 1, this.getHeight() - 1, 16, 16);
        graphics2D.setColor(Tema.BORDE);
        graphics2D.drawRoundRect(0, 0, this.getWidth() - 1, this.getHeight() - 1, 16, 16);
        graphics2D.dispose();
    }
}

