package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.servicio.PromedioPeriodo;
import dutswallet.util.Formato;
import dutswallet.vista.Tema;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.GraficoBarras;
import dutswallet.vista.componentes.ModeloTabla;
import dutswallet.vista.componentes.Tarjeta;
import dutswallet.vista.paneles.PanelSeccion;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

public class PanelEstadisticas
extends PanelSeccion {
    private static final int MESES_DEL_GRAFICO = 6;
    private final ModeloTabla<PromedioPeriodo> promedios = new ModeloTabla<PromedioPeriodo>().columna("Promedio", promedioPeriodo -> "Por " + promedioPeriodo.periodo().getEtiqueta().toLowerCase(Locale.ROOT)).columna("Periodos transcurridos", promedioPeriodo -> Formato.numero(promedioPeriodo.cantidadPeriodos())).columna("DUTS recibidos", promedioPeriodo -> Formato.decimal(promedioPeriodo.promedioIngresos())).columna("DUTS entregados", promedioPeriodo -> Formato.decimal(promedioPeriodo.promedioEgresos())).columna("Promedio neto", promedioPeriodo -> Formato.decimal(promedioPeriodo.promedioNeto()));
    private final GraficoBarras grafico = new GraficoBarras();
    private final JLabel proyeccion = UI.texto(" ");

    public PanelEstadisticas(Plataforma plataforma) {
        super(plataforma, "Estad\u00edsticas", "Promedio de DUTS por semana, mes, semestre y a\u00f1o");
        JTable jTable = new JTable(this.promedios);
        JScrollPane jScrollPane = UI.tabla(jTable);
        jScrollPane.setPreferredSize(new Dimension(0, 36 + 4 * jTable.getRowHeight() + 3));
        Tarjeta tarjeta = Tarjeta.conTitulo("Promedio de DUTS por periodo", jScrollPane);
        tarjeta.add((Component)UI.textoPequeno("Se cuentan todos los periodos desde tu primer movimiento hasta hoy, incluidos los que no tuvieron actividad."), "South");
        this.proyeccion.setForeground(Tema.DESTACADO);
        this.proyeccion.setFont(Tema.FUENTE_NEGRITA);
        Tarjeta tarjeta2 = Tarjeta.conTitulo("Ingresos y egresos de los \u00faltimos 6 meses", this.grafico);
        tarjeta2.add((Component)this.proyeccion, "South");
        JPanel jPanel = PanelEstadisticas.contenedor(new BorderLayout(0, 18));
        jPanel.add((Component)tarjeta, "North");
        jPanel.add((Component)tarjeta2, "Center");
        this.setCuerpo(jPanel);
    }

    @Override
    public void refrescar() {
        this.promedios.setFilas(this.plataforma.duts().promediosDe(this.usuario()));
        LinkedHashMap<String, long[]> linkedHashMap = new LinkedHashMap<String, long[]>();
        for (Map.Entry<YearMonth, long[]> entry : this.plataforma.duts().serieMensual(this.usuario().getId(), 6).entrySet()) {
            linkedHashMap.put(Formato.mesCorto(entry.getKey()), entry.getValue());
        }
        this.grafico.setDatos(linkedHashMap);
        this.proyeccion.setText(this.plataforma.duts().proyeccionMeta(this.usuario()));
    }
}

