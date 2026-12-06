package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.modelo.Usuario;
import dutswallet.vista.Tema;
import dutswallet.vista.UI;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

public abstract class PanelSeccion
extends JPanel {
    protected final Plataforma plataforma;
    private final JLabel titulo;

    protected PanelSeccion(Plataforma plataforma, String string, String string2) {
        super(new BorderLayout(0, 18));
        this.plataforma = plataforma;
        this.titulo = UI.titulo(string);
        this.setBackground(Tema.FONDO);
        this.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        JPanel jPanel = new JPanel(new BorderLayout(0, 2));
        jPanel.setOpaque(false);
        jPanel.add((Component)this.titulo, "North");
        jPanel.add((Component)UI.textoSuave(string2), "Center");
        this.add((Component)jPanel, "North");
    }

    public abstract void refrescar();

    protected final void setCuerpo(JComponent jComponent) {
        this.add((Component)jComponent, "Center");
    }

    protected final void setTitulo(String string) {
        this.titulo.setText(string);
    }

    protected final Usuario usuario() {
        return this.plataforma.getSesion();
    }

    protected static JPanel contenedor(LayoutManager layoutManager) {
        JPanel jPanel = new JPanel(layoutManager);
        jPanel.setOpaque(false);
        return jPanel;
    }
}

