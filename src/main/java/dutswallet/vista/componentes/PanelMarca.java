package dutswallet.vista.componentes;

import dutswallet.util.Formato;
import dutswallet.vista.Tema;
import dutswallet.vista.componentes.Logo;
import dutswallet.vista.componentes.PanelDegradado;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;

public class PanelMarca
extends PanelDegradado {
    private static final Color TEXTO_CLARO = new Color(0xDDDDDD);
    private static final Color ADORNO = new Color(255, 255, 255, 18);

    public PanelMarca(int n) {
        super(null, Tema.PRIMARIO_OSCURO, Tema.PRIMARIO);
        this.setLayout(new BoxLayout(this, 1));
        this.setBorder(BorderFactory.createEmptyBorder(44, 40, 36, 40));
        this.setPreferredSize(new Dimension(n, 0));
        this.agregar(new Logo(64));
        this.add(Box.createVerticalStrut(22));
        this.agregar(PanelMarca.etiqueta("DUTS Wallet", Tema.FUENTE_MARCA, Color.WHITE));
        this.add(Box.createVerticalStrut(4));
        this.agregar(PanelMarca.etiqueta("La billetera digital de la comunidad ute\u00edsta", Tema.FUENTE, TEXTO_CLARO));
        this.add(Box.createVerticalStrut(34));
        this.agregar(PanelMarca.vineta("Administra tus DUTS y consulta tus movimientos"));
        this.agregar(PanelMarca.vineta("Transfiere a otros estudiantes al instante"));
        this.agregar(PanelMarca.vineta("Participa en las novedades UTS y gana DUTS"));
        this.agregar(PanelMarca.vineta("Meta de graduaci\u00f3n: " + Formato.duts(70000L)));
        this.add(Box.createVerticalGlue());
        this.agregar(PanelMarca.etiqueta("Unidades Tecnol\u00f3gicas de Santander", Tema.FUENTE_ETIQUETA, TEXTO_CLARO));
        this.agregar(PanelMarca.etiqueta("Prototipo acad\u00e9mico \u00b7 versi\u00f3n 3.0", Tema.FUENTE_PEQUENA, TEXTO_CLARO));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D graphics2D = (Graphics2D)graphics.create();
        Tema.suavizar(graphics2D);
        graphics2D.setColor(ADORNO);
        graphics2D.fillOval(this.getWidth() - 170, -90, 300, 300);
        graphics2D.fillOval(-120, this.getHeight() - 190, 280, 280);
        graphics2D.dispose();
    }

    private void agregar(JComponent jComponent) {
        jComponent.setAlignmentX(0.0f);
        this.add(jComponent);
    }

    private static JLabel vineta(String string) {
        JLabel jLabel = PanelMarca.etiqueta("\u2022   " + string, Tema.FUENTE, Color.WHITE);
        jLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        return jLabel;
    }

    private static JLabel etiqueta(String string, Font font, Color color) {
        JLabel jLabel = new JLabel(string);
        jLabel.setFont(font);
        jLabel.setForeground(color);
        return jLabel;
    }
}

