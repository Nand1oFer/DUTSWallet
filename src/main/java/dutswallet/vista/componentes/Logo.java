package dutswallet.vista.componentes;

import dutswallet.vista.Tema;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

public class Logo
extends JComponent {
    private final int lado;

    public Logo(int n) {
        this.lado = n;
        Dimension dimension = new Dimension(n, n);
        this.setPreferredSize(dimension);
        this.setMinimumSize(dimension);
        this.setMaximumSize(dimension);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Tema.suavizar(graphics2D);
        Tema.pintarMoneda(graphics2D, 0, 0, this.lado - 1);
        graphics2D.dispose();
    }
}

