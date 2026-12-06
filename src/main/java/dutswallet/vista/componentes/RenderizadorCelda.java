package dutswallet.vista.componentes;

import dutswallet.vista.Tema;
import java.awt.Color;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class RenderizadorCelda
extends DefaultTableCellRenderer {
    public RenderizadorCelda() {
        this(2);
    }

    public RenderizadorCelda(int n) {
        this.setHorizontalAlignment(n);
    }

    @Override
    public Component getTableCellRendererComponent(JTable jTable, Object object, boolean bl, boolean bl2, int n, int n2) {
        super.getTableCellRendererComponent(jTable, object, bl, false, n, n2);
        String string = this.formatear(object);
        this.setText(string);
        this.setToolTipText(string.length() > 28 ? string : null);
        this.setForeground(this.colorDe(object));
        this.setBackground(bl ? Tema.SELECCION : (n % 2 == 0 ? Tema.SUPERFICIE : Tema.FILA_ALTERNA));
        this.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        return this;
    }

    protected String formatear(Object object) {
        return object == null ? "" : object.toString();
    }

    protected Color colorDe(Object object) {
        return Tema.TEXTO;
    }
}

