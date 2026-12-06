package dutswallet.vista.componentes;

import dutswallet.excepcion.ValidacionException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javax.swing.JTable;
import javax.swing.table.AbstractTableModel;

public class ModeloTabla<T>
extends AbstractTableModel {
    private final List<String> titulos = new ArrayList<String>();
    private final List<Function<T, Object>> extractores = new ArrayList<Function<T, Object>>();
    private List<T> filas = new ArrayList<T>();

    public ModeloTabla<T> columna(String string, Function<T, Object> function) {
        this.titulos.add(string);
        this.extractores.add(function);
        return this;
    }

    public void setFilas(List<? extends T> list) {
        this.filas = new ArrayList<T>(list);
        this.fireTableDataChanged();
    }

    public List<T> getFilas() {
        return new ArrayList<T>(this.filas);
    }

    public Optional<T> seleccion(JTable jTable) {
        int n = jTable.getSelectedRow();
        return n < 0 || n >= this.filas.size() ? Optional.empty() : Optional.of(this.filas.get(n));
    }

    public T seleccionRequerida(JTable jTable, String string) {
        return this.seleccion(jTable).orElseThrow(() -> new ValidacionException(string));
    }

    @Override
    public int getRowCount() {
        return this.filas.size();
    }

    @Override
    public int getColumnCount() {
        return this.titulos.size();
    }

    @Override
    public String getColumnName(int n) {
        return this.titulos.get(n);
    }

    @Override
    public Object getValueAt(int n, int n2) {
        return this.extractores.get(n2).apply(this.filas.get(n));
    }
}

