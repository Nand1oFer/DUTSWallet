package dutswallet.vista.componentes;

import dutswallet.vista.UI;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextArea;

public class Formulario
extends JPanel {
    private static final int SEPARACION = 14;
    private final int columnas;
    private final int anchoColumna;
    private int fila;
    private int columna;

    public Formulario(int n, int n2) {
        super(new GridBagLayout());
        this.columnas = n;
        this.anchoColumna = n2;
        this.setOpaque(false);
    }

    public <C extends JComponent> C agregar(String string, C c) {
        return this.agregar(string, c, 1);
    }

    public <C extends JComponent> C agregar(String string, C c, int n) {
        if (this.columna + n > this.columnas) {
            ++this.fila;
            this.columna = 0;
        }
        JPanel jPanel = new JPanel(new BorderLayout(0, 4));
        jPanel.setOpaque(false);
        if (string != null) {
            jPanel.add((Component)UI.etiquetaCampo(string), "North");
        }
        jPanel.add(c instanceof JTextArea ? UI.desplazable(c) : c, "Center");
        jPanel.setPreferredSize(new Dimension(this.anchoColumna * n + 14 * (n - 1), jPanel.getPreferredSize().height));
        GridBagConstraints gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = this.columna;
        gridBagConstraints.gridy = this.fila;
        gridBagConstraints.gridwidth = n;
        gridBagConstraints.weightx = n;
        gridBagConstraints.fill = 2;
        gridBagConstraints.anchor = 18;
        gridBagConstraints.insets = new Insets(0, this.columna == 0 ? 0 : 14, 12, 0);
        this.add((Component)jPanel, gridBagConstraints);
        this.columna += n;
        if (this.columna >= this.columnas) {
            ++this.fila;
            this.columna = 0;
        }
        return c;
    }
}

