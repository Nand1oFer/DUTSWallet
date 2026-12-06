package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.modelo.Movimiento;
import dutswallet.util.Formato;
import dutswallet.vista.Tema;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.ModeloTabla;
import dutswallet.vista.componentes.Tarjeta;
import dutswallet.vista.componentes.TarjetaIndicador;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.TreeMap;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

/**
 * Calendario de DUTS: muestra en una cuadricula mensual cuanto gano (o gasto) el
 * estudiante cada dia, el total de cada semana (columna derecha) y el total del mes.
 */
public class PanelCalendario
extends PanelSeccion {
    private static final String[] DIAS = {"Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"};
    private static final java.time.format.DateTimeFormatter CORTA = java.time.format.DateTimeFormatter.ofPattern("dd/MM");
    private static final String[] VISTAS = {"Ver movimientos del día", "Ver movimientos de la semana", "Ver movimientos del mes"};
    private final JPanel cuadricula = new JPanel(new GridLayout(0, 8, 6, 6));
    private final JLabel tituloMes = UI.subtitulo(" ");
    private final TarjetaIndicador tarjetaDia = new TarjetaIndicador("Ganancia del día");
    private final TarjetaIndicador tarjetaSemana = new TarjetaIndicador("Ganancia de la semana");
    private final TarjetaIndicador tarjetaMes = new TarjetaIndicador("Ganancia del mes");
    private final JComboBox<String> comboVista = UI.combo(VISTAS);
    private final JLabel tituloTabla = UI.subtitulo(" ");
    private final ModeloTabla<Movimiento> modelo = new ModeloTabla<Movimiento>()
        .columna("Fecha", m -> Formato.fechaHora(m.getFecha()))
        .columna("Movimiento", m -> this.plataforma.duts().detalleDe(m, this.usuario().getId()))
        .columna("Valor", m -> m.efectoPara(this.usuario().getId()));
    private YearMonth mes = YearMonth.now();
    private LocalDate seleccionado = LocalDate.now();
    private TreeMap<LocalDate, long[]> datos = new TreeMap<>();

    public PanelCalendario(Plataforma plataforma) {
        super(plataforma, "Calendario de DUTS", "Tus ganancias por día, por semana y por mes. Haz clic en un día para ver el detalle.");
        Boton anterior = UI.botonSecundario("<");
        Boton siguiente = UI.botonSecundario(">");
        Boton hoy = UI.botonEnlace("Hoy");
        anterior.addActionListener(e -> this.irA(this.mes.minusMonths(1L), null));
        siguiente.addActionListener(e -> this.irA(this.mes.plusMonths(1L), null));
        hoy.addActionListener(e -> this.irA(YearMonth.now(), LocalDate.now()));
        this.comboVista.addActionListener(e -> this.actualizarTabla());
        this.tituloMes.setFont(Tema.FUENTE_SUBTITULO.deriveFont(20.0f));
        this.tituloMes.setPreferredSize(new Dimension(230, 34));
        this.tituloMes.setHorizontalAlignment(JLabel.CENTER);
        this.cuadricula.setOpaque(false);
        Tarjeta tarjetaCalendario = new Tarjeta(new BorderLayout(0, 14));
        tarjetaCalendario.add((Component)UI.fila(anterior, this.tituloMes, siguiente, hoy), "North");
        JPanel encabezados = PanelCalendario.contenedor(new GridLayout(1, 8, 6, 0));
        for (String dia : DIAS) {
            encabezados.add(PanelCalendario.encabezado(dia));
        }
        encabezados.add(PanelCalendario.encabezado("Semana"));
        JPanel calendario = PanelCalendario.contenedor(new BorderLayout(0, 8));
        calendario.add((Component)encabezados, "North");
        calendario.add((Component)this.cuadricula, "Center");
        tarjetaCalendario.add((Component)calendario, "Center");
        tarjetaCalendario.add((Component)UI.textoPequeno("Verde: días con ganancia · Rojo: días con gasto neto · Columna \"Semana\": total de lunes a domingo"), "South");
        JPanel indicadores = PanelCalendario.contenedor(new GridLayout(3, 1, 0, 14));
        indicadores.add(this.tarjetaDia);
        indicadores.add(this.tarjetaSemana);
        indicadores.add(this.tarjetaMes);
        JTable tabla = new JTable(this.modelo);
        UI.columnaMonto(tabla, 2);
        UI.anchos(tabla, 120, 0, 80);
        tabla.setPreferredScrollableViewportSize(new Dimension(320, 120));
        Tarjeta tarjetaTabla = new Tarjeta(new BorderLayout(0, 10));
        JPanel cabeceraTabla = PanelCalendario.contenedor(new BorderLayout(0, 8));
        cabeceraTabla.add((Component)this.tituloTabla, "North");
        cabeceraTabla.add((Component)this.comboVista, "South");
        tarjetaTabla.add((Component)cabeceraTabla, "North");
        tarjetaTabla.add((Component)UI.tabla(tabla), "Center");
        JPanel derecha = PanelCalendario.contenedor(new BorderLayout(0, 14));
        derecha.setPreferredSize(new Dimension(360, 0));
        derecha.add((Component)indicadores, "North");
        derecha.add((Component)tarjetaTabla, "Center");
        JPanel cuerpo = PanelCalendario.contenedor(new BorderLayout(18, 0));
        cuerpo.add((Component)tarjetaCalendario, "Center");
        cuerpo.add((Component)derecha, "East");
        this.setCuerpo(cuerpo);
    }

    @Override
    public void refrescar() {
        this.irA(this.mes, this.seleccionado);
    }

    private void irA(YearMonth nuevoMes, LocalDate dia) {
        this.mes = nuevoMes;
        this.seleccionado = dia != null && YearMonth.from(dia).equals(nuevoMes) ? dia : (nuevoMes.equals(YearMonth.now()) ? LocalDate.now() : nuevoMes.atDay(1));
        LocalDate inicio = nuevoMes.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate fin = nuevoMes.atEndOfMonth().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        this.datos = this.plataforma.duts().gananciasPorDia(this.usuario().getId(), inicio, fin);
        this.tituloMes.setText(PanelCalendario.capital(Formato.mes(nuevoMes)));
        this.dibujarCuadricula(inicio, fin);
        this.actualizarIndicadores();
    }

    private void dibujarCuadricula(LocalDate inicio, LocalDate fin) {
        this.cuadricula.removeAll();
        long maximo = 1L;
        for (long[] v : this.datos.values()) {
            maximo = Math.max(maximo, Math.abs(v[0] - v[1]));
        }
        for (LocalDate lunes = inicio; !lunes.isAfter(fin); lunes = lunes.plusWeeks(1L)) {
            long totalSemana = 0L;
            for (int i = 0; i < 7; i++) {
                LocalDate dia = lunes.plusDays(i);
                long[] v = this.datos.getOrDefault(dia, new long[2]);
                totalSemana += YearMonth.from(dia).equals(this.mes) ? v[0] - v[1] : 0L;
                this.cuadricula.add(new CeldaDia(dia, v, maximo));
            }
            this.cuadricula.add(new CeldaSemana(lunes, totalSemana));
        }
        this.cuadricula.revalidate();
        this.cuadricula.repaint();
    }

    private void actualizarIndicadores() {
        long[] dia = this.datos.getOrDefault(this.seleccionado, new long[2]);
        this.tarjetaDia.mostrar(Formato.conSigno(dia[0] - dia[1]) + " DUTS", Formato.fecha(this.seleccionado) + "  ·  +" + Formato.numero(dia[0]) + " / -" + Formato.numero(dia[1]));
        LocalDate lunes = this.seleccionado.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        long[] semana = this.sumar(lunes, lunes.plusDays(6L));
        this.tarjetaSemana.mostrar(Formato.conSigno(semana[0] - semana[1]) + " DUTS", "Del " + lunes.format(CORTA) + " al " + lunes.plusDays(6L).format(CORTA));
        long[] total = this.sumar(this.mes.atDay(1), this.mes.atEndOfMonth());
        this.tarjetaMes.mostrar(Formato.conSigno(total[0] - total[1]) + " DUTS", "Ingresos " + Formato.numero(total[0]) + "  ·  Gastos " + Formato.numero(total[1]));
        this.actualizarTabla();
        this.cuadricula.repaint();
    }

    private long[] sumar(LocalDate desde, LocalDate hasta) {
        long[] suma = new long[2];
        for (long[] v : this.plataforma.duts().gananciasPorDia(this.usuario().getId(), desde, hasta).values()) {
            suma[0] += v[0];
            suma[1] += v[1];
        }
        return suma;
    }

    private void actualizarTabla() {
        LocalDate desde;
        LocalDate hasta;
        switch (this.comboVista.getSelectedIndex()) {
            case 1 -> {
                desde = this.seleccionado.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                hasta = desde.plusDays(6L);
                this.tituloTabla.setText("Semana del " + Formato.fecha(desde));
            }
            case 2 -> {
                desde = this.mes.atDay(1);
                hasta = this.mes.atEndOfMonth();
                this.tituloTabla.setText(PanelCalendario.capital(Formato.mes(this.mes)));
            }
            default -> {
                desde = this.seleccionado;
                hasta = this.seleccionado;
                this.tituloTabla.setText("Día " + Formato.fecha(this.seleccionado));
            }
        }
        List<Movimiento> lista = this.plataforma.duts().movimientosDe(this.usuario().getId()).stream().filter(m -> {
            LocalDate f = m.getFecha().toLocalDate();
            return !f.isBefore(desde) && !f.isAfter(hasta);
        }).toList();
        this.modelo.setFilas(lista);
    }

    private static String capital(String texto) {
        return texto.isEmpty() ? texto : Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    private static JLabel encabezado(String texto) {
        JLabel etiqueta = UI.etiquetaCampo(texto);
        etiqueta.setHorizontalAlignment(JLabel.CENTER);
        return etiqueta;
    }

    /** Celda de un dia: numero del dia y ganancia neta, coloreada segun el valor. */
    private class CeldaDia extends JComponent {
        private final LocalDate dia;
        private final long neto;
        private final long maximo;

        CeldaDia(LocalDate dia, long[] valores, long maximo) {
            this.dia = dia;
            this.neto = valores[0] - valores[1];
            this.maximo = maximo;
            this.setPreferredSize(new Dimension(84, 62));
            this.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            this.setToolTipText(Formato.fecha(dia) + ": ingresos " + Formato.duts(valores[0]) + ", gastos " + Formato.duts(valores[1]));
            this.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (YearMonth.from(CeldaDia.this.dia).equals(PanelCalendario.this.mes)) {
                        PanelCalendario.this.seleccionado = CeldaDia.this.dia;
                        PanelCalendario.this.actualizarIndicadores();
                    } else {
                        PanelCalendario.this.irA(YearMonth.from(CeldaDia.this.dia), CeldaDia.this.dia);
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D)graphics.create();
            Tema.suavizar(g);
            int w = this.getWidth();
            int h = this.getHeight();
            boolean delMes = YearMonth.from(this.dia).equals(PanelCalendario.this.mes);
            Color fondo = Tema.FILA_ALTERNA;
            if (delMes && this.neto != 0L) {
                Color base = this.neto > 0L ? Tema.EXITO : Tema.PELIGRO;
                int alfa = (int)(40 + 150 * Math.min(1.0, Math.abs(this.neto) / (double)this.maximo));
                fondo = new Color(base.getRed(), base.getGreen(), base.getBlue(), alfa);
            }
            g.setColor(Tema.SUPERFICIE);
            g.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
            g.setColor(fondo);
            g.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
            boolean seleccionada = this.dia.equals(PanelCalendario.this.seleccionado);
            g.setColor(seleccionada ? Tema.DESTACADO : Tema.BORDE);
            g.setStroke(new BasicStroke(seleccionada ? 2.5f : 1f));
            g.drawRoundRect(1, 1, w - 3, h - 3, 10, 10);
            g.setFont(Tema.FUENTE_ETIQUETA);
            g.setColor(delMes ? Tema.TEXTO : Tema.BORDE);
            String numero = String.valueOf(this.dia.getDayOfMonth());
            if (this.dia.equals(LocalDate.now())) {
                g.setColor(Tema.ACENTO);
                g.fillOval(5, 4, 22, 22);
                g.setColor(Color.BLACK);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(numero, 16 - fm.stringWidth(numero) / 2, 20);
            } else {
                g.drawString(numero, 9, 19);
            }
            if (delMes && this.neto != 0L) {
                g.setFont(Tema.FUENTE_NEGRITA);
                g.setColor(Tema.TEXTO);
                String valor = Formato.conSigno(this.neto);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(valor, w - fm.stringWidth(valor) - 9, h - 11);
            }
            g.dispose();
        }
    }

    /** Celda con el total de la semana. */
    private class CeldaSemana extends JComponent {
        private final LocalDate lunes;
        private final long total;

        CeldaSemana(LocalDate lunes, long total) {
            this.lunes = lunes;
            this.total = total;
            this.setPreferredSize(new Dimension(84, 62));
            this.setToolTipText("Semana del " + Formato.fecha(lunes) + " (solo días de este mes)");
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D)graphics.create();
            Tema.suavizar(g);
            int w = this.getWidth();
            int h = this.getHeight();
            boolean actual = !PanelCalendario.this.seleccionado.isBefore(this.lunes) && PanelCalendario.this.seleccionado.isBefore(this.lunes.plusDays(7L));
            g.setColor(actual ? Tema.PRIMARIO : Tema.ENCABEZADO_TABLA);
            g.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
            g.setFont(Tema.FUENTE_PEQUENA);
            g.setColor(actual ? Color.WHITE : Tema.TEXTO_SUAVE);
            g.drawString("Total", 9, 18);
            g.setFont(Tema.FUENTE_NEGRITA);
            g.setColor(actual ? Tema.ACENTO : (this.total > 0 ? Tema.EXITO : (this.total < 0 ? Tema.PELIGRO : Tema.TEXTO_SUAVE)));
            String valor = Formato.conSigno(this.total);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(valor, w - fm.stringWidth(valor) - 9, h - 11);
            g.dispose();
        }
    }
}
