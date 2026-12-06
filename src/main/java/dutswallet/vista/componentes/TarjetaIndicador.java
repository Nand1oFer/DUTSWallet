package dutswallet.vista.componentes;

import dutswallet.vista.Tema;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.Tarjeta;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;

public class TarjetaIndicador
extends Tarjeta {
    private final JLabel valor = new JLabel("\u2014");
    private final JLabel detalle = UI.textoPequeno(" ");

    public TarjetaIndicador(String string) {
        this(string, null);
    }

    public TarjetaIndicador(String string, JComponent jComponent) {
        this.setLayout(new BoxLayout(this, 1));
        this.valor.setFont(Tema.FUENTE_CIFRA);
        this.valor.setForeground(Tema.DESTACADO);
        this.agregar(UI.textoSuave(string));
        this.add(Box.createVerticalStrut(6));
        this.agregar(this.valor);
        if (jComponent != null) {
            this.add(Box.createVerticalStrut(8));
            this.agregar(jComponent);
        }
        this.add(Box.createVerticalStrut(8));
        this.agregar(this.detalle);
    }

    public void mostrar(String string, String string2) {
        this.valor.setText(string);
        this.detalle.setText(string2);
        this.detalle.setToolTipText(string2);
    }

    private void agregar(JComponent jComponent) {
        jComponent.setAlignmentX(0.0f);
        this.add(jComponent);
    }
}

