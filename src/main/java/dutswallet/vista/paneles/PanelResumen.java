package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.modelo.Inscripcion;
import dutswallet.modelo.Movimiento;
import dutswallet.modelo.Novedad;
import dutswallet.servicio.ServicioDuts;
import dutswallet.util.Formato;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.BarraProgreso;
import dutswallet.vista.componentes.ModeloTabla;
import dutswallet.vista.componentes.Tarjeta;
import dutswallet.vista.componentes.TarjetaIndicador;
import dutswallet.vista.paneles.PanelSeccion;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import javax.swing.JPanel;
import javax.swing.JTable;

public class PanelResumen
extends PanelSeccion {
    private static final int MOVIMIENTOS_RECIENTES = 8;
    private final TarjetaIndicador tarjetaSaldo = new TarjetaIndicador("Saldo disponible");
    private final BarraProgreso barraMeta = new BarraProgreso();
    private final TarjetaIndicador tarjetaMeta = new TarjetaIndicador("Meta de graduaci\u00f3n", this.barraMeta);
    private final TarjetaIndicador tarjetaPromedio = new TarjetaIndicador("Promedio mensual neto");
    private final ModeloTabla<Movimiento> movimientos = new ModeloTabla<Movimiento>().columna("Fecha", movimiento -> Formato.fecha(movimiento.getFecha().toLocalDate())).columna("Concepto", Movimiento::getConcepto).columna("Valor", movimiento -> movimiento.efectoPara(this.usuario().getId()));
    private final ModeloTabla<Inscripcion> inscripciones = new ModeloTabla<Inscripcion>().columna("Novedad", inscripcion -> this.novedadDe((Inscripcion)inscripcion).map(Novedad::getTitulo).orElse("Novedad eliminada")).columna("Inicia", inscripcion -> this.novedadDe((Inscripcion)inscripcion).map(novedad -> Formato.fecha(novedad.getFechaInicio())).orElse("")).columna("Estado", inscripcion -> inscripcion.getEstado().getEtiqueta());

    public PanelResumen(Plataforma plataforma) {
        super(plataforma, "Inicio", "Resumen de tu billetera de DUTS");
        JPanel jPanel = PanelResumen.contenedor(new GridLayout(1, 3, 18, 0));
        jPanel.add(this.tarjetaSaldo);
        jPanel.add(this.tarjetaMeta);
        jPanel.add(this.tarjetaPromedio);
        JTable jTable = new JTable(this.movimientos);
        Tarjeta tarjeta = Tarjeta.conTitulo("\u00daltimos movimientos", UI.tabla(jTable));
        UI.columnaMonto(jTable, 2);
        UI.anchos(jTable, 105, 0, 90);
        JTable jTable2 = new JTable(this.inscripciones);
        Tarjeta tarjeta2 = Tarjeta.conTitulo("Mis inscripciones a novedades", UI.tabla(jTable2));
        UI.anchos(jTable2, 0, 105, 175);
        JPanel jPanel2 = PanelResumen.contenedor(new GridLayout(1, 2, 18, 0));
        jPanel2.add(tarjeta);
        jPanel2.add(tarjeta2);
        JPanel jPanel3 = PanelResumen.contenedor(new BorderLayout(0, 18));
        jPanel3.add((Component)jPanel, "North");
        jPanel3.add((Component)jPanel2, "Center");
        this.setCuerpo(jPanel3);
    }

    @Override
    public void refrescar() {
        String string = this.usuario().getId();
        ServicioDuts servicioDuts = this.plataforma.duts();
        this.setTitulo("Hola, " + this.usuario().getNombre().split(" ")[0]);
        long l = servicioDuts.saldoDe(string);
        this.tarjetaSaldo.mostrar(Formato.duts(l), "Consultado el " + Formato.fechaHora(LocalDateTime.now()));
        double d = servicioDuts.progresoMeta(string);
        long l2 = servicioDuts.faltanteMeta(string);
        this.barraMeta.setValor(d);
        this.tarjetaMeta.mostrar(Formato.porcentaje(d), l2 == 0L ? "\u00a1Cumples el requisito de " + Formato.duts(70000L) + "!" : "Te faltan " + Formato.duts(l2) + " de " + Formato.numero(70000L));
        String string2 = l2 == 0L ? "Meta de graduaci\u00f3n alcanzada" : servicioDuts.mesEstimadoMeta(this.usuario()).map(yearMonth -> "Meta estimada: " + Formato.mes(yearMonth)).orElse("Sin proyecci\u00f3n por ahora");
        this.tarjetaPromedio.mostrar(Formato.decimal(servicioDuts.promedioMensualNeto(this.usuario())), string2);
        List<Movimiento> list = servicioDuts.movimientosDe(string);
        this.movimientos.setFilas(list.subList(0, Math.min(8, list.size())));
        this.inscripciones.setFilas(this.plataforma.novedades().inscripcionesDe(string));
    }

    private Optional<Novedad> novedadDe(Inscripcion inscripcion) {
        return this.plataforma.novedades().buscar(inscripcion.getNovedadId());
    }
}

