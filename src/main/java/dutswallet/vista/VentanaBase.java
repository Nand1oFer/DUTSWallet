package dutswallet.vista;

import dutswallet.Plataforma;
import dutswallet.vista.Tema;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import javax.swing.JFrame;

public abstract class VentanaBase
extends JFrame {
    protected final Plataforma plataforma;

    protected VentanaBase(Plataforma plataforma, String string) {
        super("DUTS Wallet \u00b7 " + string);
        this.plataforma = plataforma;
        this.setDefaultCloseOperation(3);
        this.setIconImage(Tema.icono());
    }

    protected void ajustarTamano(int n, int n2) {
        Rectangle rectangle = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        this.setSize(Math.min(n, rectangle.width), Math.min(n2, rectangle.height));
    }

    public void abrir() {
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    protected void navegarA(VentanaBase ventanaBase) {
        ventanaBase.abrir();
        this.dispose();
    }
}

