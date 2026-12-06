package dutswallet.persistencia;

import dutswallet.modelo.NotaMateria;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Tabla "notas": materias y notas por corte de la calculadora de notas. */
public class RepositorioNotas
extends RepositorioBD<NotaMateria> {

    public List<NotaMateria> listarPorEstudiante(String estudianteId) {
        return this.listar().stream().filter(nota -> nota.getEstudianteId().equals(estudianteId)).toList();
    }

    @Override
    protected String tabla() {
        return "notas";
    }

    @Override
    protected String[] columnas() {
        return new String[]{"id", "estudiante_id", "materia", "corte1", "corte2", "corte3"};
    }

    @Override
    protected Object[] aValores(NotaMateria nota) {
        return new Object[]{nota.getId(), nota.getEstudianteId(), nota.getMateria(), decimal(nota.getCorte(0)), decimal(nota.getCorte(1)), decimal(nota.getCorte(2))};
    }

    @Override
    protected NotaMateria desdeFila(ResultSet fila) throws SQLException {
        return new NotaMateria(fila.getString("id"), fila.getString("estudiante_id"), fila.getString("materia"), doble(fila.getBigDecimal("corte1")), doble(fila.getBigDecimal("corte2")), doble(fila.getBigDecimal("corte3")));
    }

    @Override
    protected NotaMateria desdeCampos(String[] campos) {
        throw new UnsupportedOperationException("Las notas no existian en la version con archivos CSV.");
    }

    private static BigDecimal decimal(Double valor) {
        return valor == null ? null : BigDecimal.valueOf(valor);
    }

    private static Double doble(BigDecimal valor) {
        return valor == null ? null : valor.doubleValue();
    }
}
