package dutswallet.persistencia;

import dutswallet.modelo.Novedad;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/** Tabla "novedades": eventos institucionales de las UTS. */
public class RepositorioNovedades
extends RepositorioBD<Novedad> {

    @Override
    protected String tabla() {
        return "novedades";
    }

    @Override
    protected String[] columnas() {
        return new String[]{"id", "titulo", "descripcion", "lugar", "fecha_inicio", "fecha_fin", "recompensa_duts", "condiciones", "cupo_maximo", "activa"};
    }

    @Override
    protected Object[] aValores(Novedad novedad) {
        return new Object[]{novedad.getId(), novedad.getTitulo(), novedad.getDescripcion(), novedad.getLugar(), novedad.getFechaInicio(), novedad.getFechaFin(), novedad.getRecompensaDuts(), novedad.getCondiciones(), novedad.getCupoMaximo(), novedad.isActiva()};
    }

    @Override
    protected Novedad desdeFila(ResultSet fila) throws SQLException {
        String condiciones = fila.getString("condiciones");
        return new Novedad(fila.getString("id"), fila.getString("titulo"), fila.getString("descripcion"), fila.getString("lugar"), fila.getObject("fecha_inicio", LocalDate.class), fila.getObject("fecha_fin", LocalDate.class), fila.getLong("recompensa_duts"), condiciones == null ? "" : condiciones, fila.getInt("cupo_maximo"), fila.getBoolean("activa"));
    }

    @Override
    protected Novedad desdeCampos(String[] campos) {
        return new Novedad(campos[0], campos[1], campos[2], campos[3], LocalDate.parse(campos[4]), LocalDate.parse(campos[5]), Long.parseLong(campos[6]), campos[7], Integer.parseInt(campos[8]), Boolean.parseBoolean(campos[9]));
    }
}
