package dutswallet.vista.componentes;

import dutswallet.util.Formato;
import dutswallet.vista.Tema;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JComponent;

public class GraficoBarras
extends JComponent {
    private static final Color COLOR_EGRESOS = new Color(14715452);
    private static final Color GUIA = new Color(15133928);
    private static final int MARGEN_IZQUIERDO = 62;
    private static final int MARGEN_DERECHO = 12;
    private static final int MARGEN_SUPERIOR = 30;
    private static final int MARGEN_INFERIOR = 26;
    private static final int DIVISIONES = 4;
    private Map<String, long[]> datos = new LinkedHashMap<String, long[]>();

    public GraficoBarras() {
        this.setPreferredSize(new Dimension(420, 220));
    }

    public void setDatos(Map<String, long[]> map) {
        this.datos = new LinkedHashMap<String, long[]>(map);
        this.repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Tema.suavizar(graphics2D);
        graphics2D.setFont(Tema.FUENTE_PEQUENA);
        FontMetrics fontMetrics = graphics2D.getFontMetrics();
        int n = this.getWidth() - 62 - 12;
        int n2 = this.getHeight() - 30 - 26;
        int n3 = 30 + n2;
        this.pintarLeyenda(graphics2D, fontMetrics);
        if (this.datos.isEmpty() || n <= 0 || n2 <= 0) {
            graphics2D.dispose();
            return;
        }
        long l = 0L;
        for (long[] lArray : this.datos.values()) {
            l = Math.max(l, Math.max(lArray[0], lArray[1]));
        }
        long l2 = GraficoBarras.escalaRedonda(l);
        for (int i = 0; i <= 4; ++i) {
            int n4 = n3 - n2 * i / 4;
            graphics2D.setColor(Tema.GUIA);
            graphics2D.drawLine(62, n4, 62 + n, n4);
            String string = Formato.numero(l2 * (long)i / 4L);
            graphics2D.setColor(Tema.TEXTO_SUAVE);
            graphics2D.drawString(string, 54 - fontMetrics.stringWidth(string), n4 + fontMetrics.getAscent() / 2 - 1);
        }
        double d = (double)n / (double)this.datos.size();
        int n5 = (int)Math.max(6.0, Math.min(28.0, d / 3.2));
        int n6 = 0;
        for (Map.Entry<String, long[]> entry : this.datos.entrySet()) {
            int n7 = (int)(62.0 + d * (double)n6 + d / 2.0);
            this.pintarBarra(graphics2D, n7 - n5 - 2, n3, n5, n2, entry.getValue()[0], l2, Tema.DESTACADO);
            this.pintarBarra(graphics2D, n7 + 2, n3, n5, n2, entry.getValue()[1], l2, COLOR_EGRESOS);
            graphics2D.setColor(Tema.TEXTO_SUAVE);
            String string = entry.getKey();
            graphics2D.drawString(string, n7 - fontMetrics.stringWidth(string) / 2, n3 + fontMetrics.getAscent() + 6);
            ++n6;
        }
        graphics2D.dispose();
    }

    private void pintarBarra(Graphics2D graphics2D, int n, int n2, int n3, int n4, long l, long l2, Color color) {
        if (l <= 0L) {
            return;
        }
        int n5 = (int)Math.max(2L, Math.round((double)n4 * ((double)l / (double)l2)));
        graphics2D.setColor(color);
        graphics2D.fillRoundRect(n, n2 - n5, n3, n5, 6, 6);
        graphics2D.fillRect(n, n2 - Math.min(n5, 4), n3, Math.min(n5, 4));
    }

    private void pintarLeyenda(Graphics2D graphics2D, FontMetrics fontMetrics) {
        int n = 62;
        int n2 = 6;
        n = this.pintarClave(graphics2D, fontMetrics, n, n2, Tema.DESTACADO, "Ingresos");
        this.pintarClave(graphics2D, fontMetrics, n + 18, n2, COLOR_EGRESOS, "Egresos");
    }

    private int pintarClave(Graphics2D graphics2D, FontMetrics fontMetrics, int n, int n2, Color color, String string) {
        graphics2D.setColor(color);
        graphics2D.fillRoundRect(n, n2 + 1, 12, 12, 4, 4);
        graphics2D.setColor(Tema.TEXTO);
        graphics2D.drawString(string, n + 18, n2 + fontMetrics.getAscent() - 1);
        return n + 18 + fontMetrics.stringWidth(string);
    }

    private static long escalaRedonda(long l) {
        if (l <= 0L) {
            return 4L;
        }
        double d = Math.pow(10.0, Math.floor(Math.log10(l)));
        for (double d2 : new double[]{1.0, 2.0, 4.0, 5.0, 8.0, 10.0}) {
            if (!(d2 * d >= (double)l)) continue;
            return (long)Math.max(4.0, d2 * d);
        }
        return l;
    }
}

