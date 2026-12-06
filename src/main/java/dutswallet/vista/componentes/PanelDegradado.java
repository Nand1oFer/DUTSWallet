package dutswallet.vista.componentes;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;

public class PanelDegradado
extends JPanel {
    private final Color superior;
    private final Color inferior;

    public PanelDegradado(LayoutManager layoutManager, Color color, Color color2) {
        super(layoutManager);
        this.superior = color;
        this.inferior = color2;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        graphics2D.setPaint(new GradientPaint(0.0f, 0.0f, this.superior, 0.0f, this.getHeight(), this.inferior));
        graphics2D.fillRect(0, 0, this.getWidth(), this.getHeight());
        graphics2D.dispose();
    }
}

