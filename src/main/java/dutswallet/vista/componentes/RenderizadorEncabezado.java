package dutswallet.vista.componentes;

import dutswallet.vista.Tema;
import dutswallet.vista.componentes.RenderizadorMonto;
import java.awt.Color;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class RenderizadorEncabezado
extends DefaultTableCellRenderer {
    private static final Color FONDO = new Color(15397357);

    @Override
    public Component getTableCellRendererComponent(JTable jTable, Object object, boolean bl, boolean bl2, int n, int n2) {
        super.getTableCellRendererComponent(jTable, object, false, false, n, n2);
        this.setFont(Tema.FUENTE_ETIQUETA);
        this.setForeground(Tema.TEXTO_SUAVE);
        this.setBackground(Tema.ENCABEZADO_TABLA);
        this.setHorizontalAlignment(jTable.getColumnModel().getColumn(n2).getCellRenderer() instanceof RenderizadorMonto ? 4 : 2);
        this.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE), BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        return this;
    }
}

