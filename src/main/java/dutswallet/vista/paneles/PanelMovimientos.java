package dutswallet.vista.paneles;

import dutswallet.Plataforma;
import dutswallet.modelo.Movimiento;
import dutswallet.modelo.TipoMovimiento;
import dutswallet.util.Formato;
import dutswallet.vista.UI;
import dutswallet.vista.componentes.Boton;
import dutswallet.vista.componentes.ModeloTabla;
import dutswallet.vista.componentes.Tarjeta;
import dutswallet.vista.paneles.PanelSeccion;
import java.awt.BorderLayout;
import java.awt.Component;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class PanelMovimientos
extends PanelSeccion {
    private static final String TODOS = "Todos los tipos";
    private final JComboBox<Object> filtroTipo = UI.combo(PanelMovimientos.opcionesDeTipo());
    private static final String[] PERIODOS = {"Cualquier fecha", "Últimos 7 días", "Últimos 30 días", "Últimos 6 meses", "Este año"};
    private final JComboBox<String> filtroFecha = UI.combo(PERIODOS);
    private final JTextField campoBusqueda = UI.campoTexto();
    private final JLabel resumen = UI.textoSuave(" ");
    private final ModeloTabla<Movimiento> modelo = new ModeloTabla<Movimiento>().columna("Fecha", movimiento -> Formato.fechaHora(movimiento.getFecha())).columna("Movimiento", this::detalle).columna("Concepto", Movimiento::getConcepto).columna("Valor", movimiento -> movimiento.efectoPara(this.usuario().getId()));
    private List<Movimiento> todos = List.of();

    public PanelMovimientos(Plataforma plataforma) {
        super(plataforma, "Movimientos", "Consulta todas las entradas y salidas de DUTS de tu cuenta");
        Boton boton = UI.botonSecundario("Exportar extracto");
        boton.addActionListener(actionEvent -> this.exportar());
        this.filtroTipo.addActionListener(actionEvent -> this.filtrar());
        this.filtroFecha.addActionListener(actionEvent -> this.filtrar());
        this.campoBusqueda.setToolTipText("Busca por concepto o por nombre del otro estudiante");
        this.campoBusqueda.getDocument().addDocumentListener(new DocumentListener(){

            @Override
            public void insertUpdate(DocumentEvent documentEvent) {
                PanelMovimientos.this.filtrar();
            }

            @Override
            public void removeUpdate(DocumentEvent documentEvent) {
                PanelMovimientos.this.filtrar();
            }

            @Override
            public void changedUpdate(DocumentEvent documentEvent) {
                PanelMovimientos.this.filtrar();
            }
        });
        JPanel jPanel = PanelMovimientos.contenedor(new BorderLayout(12, 0));
        jPanel.add((Component)UI.fila(UI.etiquetaCampo("Tipo"), this.filtroTipo, UI.etiquetaCampo("  Fecha"), this.filtroFecha, UI.etiquetaCampo("  Buscar"), this.campoBusqueda), "West");
        jPanel.add((Component)boton, "East");
        JTable jTable = new JTable(this.modelo);
        Tarjeta tarjeta = new Tarjeta(new BorderLayout(0, 14));
        tarjeta.add((Component)jPanel, "North");
        tarjeta.add((Component)UI.tabla(jTable), "Center");
        tarjeta.add((Component)this.resumen, "South");
        UI.columnaMonto(jTable, 3);
        UI.anchos(jTable, 145, -300, -260, 95);
        this.campoBusqueda.setColumns(12);
        this.setCuerpo(tarjeta);
    }

    @Override
    public void refrescar() {
        this.todos = this.plataforma.duts().movimientosDe(this.usuario().getId());
        this.filtrar();
    }

    private void filtrar() {
        Object object = this.filtroTipo.getSelectedItem();
        String string = this.campoBusqueda.getText().trim().toLowerCase(Locale.ROOT);
        ArrayList<Movimiento> arrayList = new ArrayList<Movimiento>();
        LocalDate hoy = LocalDate.now();
        LocalDate desde = switch (this.filtroFecha.getSelectedIndex()) {
            case 1 -> hoy.minusDays(7);
            case 2 -> hoy.minusDays(30);
            case 3 -> hoy.minusMonths(6);
            case 4 -> hoy.withDayOfYear(1);
            default -> LocalDate.MIN;
        };
        long l = 0L;
        long l2 = 0L;
        for (Movimiento movimiento : this.todos) {
            boolean bl;
            boolean bl2 = TODOS.equals(object) || movimiento.getTipo() == object;
            boolean bl3 = bl = string.isEmpty() || movimiento.getConcepto().toLowerCase(Locale.ROOT).contains(string) || this.detalle(movimiento).toLowerCase(Locale.ROOT).contains(string);
            if (!bl2 || !bl || movimiento.getFecha().toLocalDate().isBefore(desde)) continue;
            arrayList.add(movimiento);
            long l3 = movimiento.efectoPara(this.usuario().getId());
            if (l3 > 0L) {
                l += l3;
                continue;
            }
            l2 -= l3;
        }
        this.modelo.setFilas(arrayList);
        this.resumen.setText(arrayList.size() + " movimiento(s)  \u00b7  Entradas: " + Formato.duts(l) + "  \u00b7  Salidas: " + Formato.duts(l2) + "  \u00b7  Saldo actual: " + Formato.duts(this.plataforma.duts().saldoDe(this.usuario().getId())));
    }

    private void exportar() {
        File file;
        JFileChooser jFileChooser = new JFileChooser();
        jFileChooser.setDialogTitle("Guardar extracto de DUTS");
        jFileChooser.setSelectedFile(new File("extracto-duts-" + this.usuario().getDocumento() + ".csv"));
        if (jFileChooser.showSaveDialog(this) != 0) {
            return;
        }
        File file2 = jFileChooser.getSelectedFile();
        File file3 = file = file2.getName().toLowerCase(Locale.ROOT).endsWith(".csv") ? file2 : new File(file2.getParentFile(), file2.getName() + ".csv");
        if (file.exists() && !UI.confirmar(this, "El archivo " + file.getName() + " ya existe.\n\u00bfDeseas reemplazarlo?")) {
            return;
        }
        if (UI.ejecutar(this, () -> this.plataforma.duts().exportarExtracto(this.usuario(), file.toPath()))) {
            UI.informar(this, "Extracto guardado en:\n" + file.getAbsolutePath());
        }
    }

    private String detalle(Movimiento movimiento) {
        return this.plataforma.duts().detalleDe(movimiento, this.usuario().getId());
    }

    private static Object[] opcionesDeTipo() {
        ArrayList<Object> arrayList = new ArrayList<Object>();
        arrayList.add(TODOS);
        arrayList.addAll(List.of(TipoMovimiento.values()));
        return arrayList.toArray();
    }
}

