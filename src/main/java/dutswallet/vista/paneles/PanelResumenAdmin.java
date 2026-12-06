package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.modelo.Movimiento;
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

public class PanelResumenAdmin
extends PanelSeccion {
    private static final int MOVIMIENTOS_RECIENTES = 12;
    private final TarjetaIndicador tarjetaEstudiantes = new TarjetaIndicador("Estudiantes activos");
    private final TarjetaIndicador tarjetaCirculacion = new TarjetaIndicador("DUTS en circulaci\u00f3n");
    private final TarjetaIndicador tarjetaNovedades = new TarjetaIndicador("Novedades vigentes");
    private final TarjetaIndicador tarjetaMeta = new TarjetaIndicador("Con la meta cumplida");
    private final ModeloTabla<Movimiento> modelo = new ModeloTabla<Movimiento>().columna("Fecha", movimiento -> Formato.fechaHora(movimiento.getFecha())).columna("Estudiante", movimiento -> this.plataforma.duts().nombreDe(movimiento.getUsuarioId())).columna("Movimiento", movimiento -> this.plataforma.duts().detalleDe((Movimiento)movimiento, movimiento.getUsuarioId())).columna("Concepto", Movimiento::getConcepto).columna("Valor", movimiento -> movimiento.efectoPara(movimiento.getUsuarioId()));

    public PanelResumenAdmin(Plataforma plataforma) {
        super(plataforma, "Inicio", "Estado general de la plataforma");
        JPanel jPanel = PanelResumenAdmin.contenedor(new GridLayout(1, 4, 18, 0));
        jPanel.add(this.tarjetaEstudiantes);
        jPanel.add(this.tarjetaCirculacion);
        jPanel.add(this.tarjetaNovedades);
        jPanel.add(this.tarjetaMeta);
        JTable jTable = new JTable(this.modelo);
        Tarjeta tarjeta = Tarjeta.conTitulo("\u00daltimos movimientos de la plataforma", UI.tabla(jTable));
        UI.columnaMonto(jTable, 4);
        UI.anchos(jTable, 145, -170, -290, -230, 85);
        JPanel jPanel2 = PanelResumenAdmin.contenedor(new BorderLayout(0, 18));
        jPanel2.add((Component)jPanel, "North");
        jPanel2.add((Component)tarjeta, "Center");
        this.setCuerpo(jPanel2);
    }

    @Override
    public void refrescar() {
        this.setTitulo("Hola, " + this.usuario().getNombre().split(" ")[0]);
        List<PosicionRanking> list = this.plataforma.duts().ranking();
        long l = list.stream().mapToLong(PosicionRanking::saldo).sum();
        long l2 = list.stream().filter(posicionRanking -> posicionRanking.progreso() >= 1.0).count();
        int n = this.plataforma.novedades().listarVigentes().size();
        long l3 = this.plataforma.novedades().listarVigentes().stream().filter(novedad -> novedad.otorgaDuts()).count();
        this.tarjetaEstudiantes.mostrar(String.valueOf(list.size()), this.plataforma.usuarios().listarEstudiantes().size() + " registrados en total");
        this.tarjetaCirculacion.mostrar(Formato.numero(l), "Suma de todos los saldos");
        this.tarjetaNovedades.mostrar(String.valueOf(n), l3 + " de ellas otorgan DUTS");
        this.tarjetaMeta.mostrar(l2 + " de " + list.size(), "Tienen " + Formato.duts(70000L) + " o m\u00e1s");
        List<Movimiento> list2 = this.plataforma.duts().listarMovimientos();
        this.modelo.setFilas(list2.subList(0, Math.min(12, list2.size())));
    }
}

