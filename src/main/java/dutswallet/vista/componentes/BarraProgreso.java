package dutswallet.vista.componentes;

import dutswallet.vista.Tema;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

public class BarraProgreso
extends JComponent {
    private static final int ALTO = 12;
    private static final Color PISTA = new Color(14871269);
    private double valor;

    public BarraProgreso() {
        this.setPreferredSize(new Dimension(160, 12));
        this.setMinimumSize(new Dimension(40, 12));
        this.setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
    }

    public void setValor(double d) {
        this.valor = Math.max(0.0, Math.min(1.0, d));
        this.setToolTipText(Math.round(this.valor * 100.0) + " % de la meta");
        this.repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Tema.suavizar(graphics2D);
        int n = this.getWidth();
        int n2 = this.getHeight();
        graphics2D.setColor(Tema.PISTA);
        graphics2D.fillRoundRect(0, 0, n, n2, n2, n2);
        if (this.valor > 0.0) {
            int n3 = (int)Math.max((long)n2, Math.round((double)n * this.valor));
            graphics2D.setPaint(new GradientPaint(0.0f, 0.0f, Tema.esOscuro() ? Tema.ACENTO.darker() : Tema.PRIMARIO, n, 0.0f, Tema.ACENTO));
            graphics2D.fillRoundRect(0, 0, n3, n2, n2, n2);
        }
        graphics2D.dispose();
    }
}

