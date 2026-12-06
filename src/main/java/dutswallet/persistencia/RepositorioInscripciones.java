package dutswallet.persistencia;

import dutswallet.modelo.EstadoInscripcion;
import dutswallet.modelo.Inscripcion;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Tabla "inscripciones": relacion entre estudiantes y novedades. */
public class RepositorioInscripciones
extends RepositorioBD<Inscripcion> {

    public List<Inscripcion> listarPorNovedad(String novedadId) {
        return this.listar().stream().filter(inscripcion -> inscripcion.getNovedadId().equals(novedadId)).toList();
    }

    public List<Inscripcion> listarPorEstudiante(String estudianteId) {
        return this.listar().stream().filter(inscripcion -> inscripcion.getEstudianteId().equals(estudianteId)).toList();
    }

    public Optional<Inscripcion> buscar(String novedadId, String estudianteId) {
        return this.listar().stream().filter(inscripcion -> inscripcion.getNovedadId().equals(novedadId) && inscripcion.getEstudianteId().equals(estudianteId)).findFirst();
    }

    @Override
    protected String tabla() {
        return "inscripciones";
    }

    @Override
    protected String[] columnas() {
        return new String[]{"id", "novedad_id", "estudiante_id", "fecha", "estado"};
    }

    @Override
    protected Object[] aValores(Inscripcion inscripcion) {
        return new Object[]{inscripcion.getId(), inscripcion.getNovedadId(), inscripcion.getEstudianteId(), inscripcion.getFecha(), inscripcion.getEstado().name()};
    }

    @Override
    protected Inscripcion desdeFila(ResultSet fila) throws SQLException {
        return new Inscripcion(fila.getString("id"), fila.getString("novedad_id"), fila.getString("estudiante_id"), fila.getObject("fecha", LocalDateTime.class), EstadoInscripcion.valueOf(fila.getString("estado")));
    }

    @Override
    protected Inscripcion desdeCampos(String[] campos) {
        return new Inscripcion(campos[0], campos[1], campos[2], LocalDateTime.parse(campos[3]), EstadoInscripcion.valueOf(campos[4]));
    }
}
