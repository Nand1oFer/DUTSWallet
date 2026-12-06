package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.servicio.PosicionRanking;
import dutswallet.util.Formato;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.ModeloTabla;
import dutswallet.vista.componentes.Tarjeta;
import dutswallet.vista.componentes.TarjetaIndicador;
import dutswallet.vista.paneles.PanelSeccion;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JTable;

public class PanelRanking
extends PanelSeccion {
    /** El ranking muestra solo los 16 mejores estudiantes. */
    public static final int TOP = 16;
    private final TarjetaIndicador tarjetaPuesto = new TarjetaIndicador("Tu posici\u00f3n");
    private final TarjetaIndicador tarjetaMeta = new TarjetaIndicador("Estudiantes con la meta cumplida");
    private final ModeloTabla<PosicionRanking> modelo = new ModeloTabla<PosicionRanking>().columna("Puesto", posicionRanking -> posicionRanking.puesto() + ".\u00ba").columna("Estudiante", posicionRanking -> posicionRanking.estudiante().getNombre() + (this.esPropia((PosicionRanking)posicionRanking) ? "   (t\u00fa)" : "")).columna("Programa", posicionRanking -> posicionRanking.estudiante().getPrograma()).columna("Saldo", posicionRanking -> Formato.duts(posicionRanking.saldo())).columna("Avance de la meta", posicionRanking -> Formato.porcentaje(posicionRanking.progreso()) + (posicionRanking.progreso() >= 1.0 ? "  \u00b7  Meta cumplida" : ""));

    public PanelRanking(Plataforma plataforma) {
        super(plataforma, "Ranking", "As\u00ed van los estudiantes en el camino hacia los " + Formato.duts(70000L));
        JPanel jPanel = PanelRanking.contenedor(new GridLayout(1, 2, 18, 0));
        jPanel.add(this.tarjetaPuesto);
        jPanel.add(this.tarjetaMeta);
        JTable jTable = new JTable(this.modelo);
        Tarjeta tarjeta = Tarjeta.conTitulo("Top " + TOP + " de estudiantes", UI.tabla(jTable));
        UI.anchos(jTable, 75, -220, -260, 125, 185);
        JPanel jPanel2 = PanelRanking.contenedor(new BorderLayout(0, 18));
        jPanel2.add((Component)jPanel, "North");
        jPanel2.add((Component)tarjeta, "Center");
        this.setCuerpo(jPanel2);
    }

    @Override
    public void refrescar() {
        List<PosicionRanking> list = this.plataforma.duts().ranking();
        this.modelo.setFilas(list.subList(0, Math.min(TOP, list.size())));
        PosicionRanking posicionRanking2 = list.stream().filter(this::esPropia).findFirst().orElse(null);
        if (posicionRanking2 == null) {
            this.tarjetaPuesto.mostrar("\u2014", "Tu cuenta no participa en el ranking");
        } else {
            this.tarjetaPuesto.mostrar(posicionRanking2.puesto() + ".\u00ba de " + list.size(), "Con " + Formato.duts(posicionRanking2.saldo()) + " acumulados" + (posicionRanking2.puesto() <= TOP ? "  \u00b7  \u00a1Est\u00e1s en el top " + TOP + "!" : "  \u00b7  Fuera del top " + TOP));
        }
        long l = list.stream().filter(posicionRanking -> posicionRanking.progreso() >= 1.0).count();
        this.tarjetaMeta.mostrar(l + " de " + list.size(), "Ya reunieron los " + Formato.duts(70000L) + " para graduarse");
    }

    private boolean esPropia(PosicionRanking posicionRanking) {
        return posicionRanking.estudiante().equals(this.usuario());
    }
}

