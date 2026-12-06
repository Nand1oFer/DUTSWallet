package dutswallet.persistencia;

import dutswallet.excepcion.PersistenciaException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Tabla "preferencias": configuracion que se conserva entre ejecuciones (por ejemplo, el modo oscuro). */
public class RepositorioPreferencias {
    public static final String TEMA = "tema";

    public Optional<String> obtener(String clave) {
        try (PreparedStatement ps = BaseDatos.conexion().prepareStatement("SELECT valor FROM preferencias WHERE clave = ?")) {
            ps.setString(1, clave);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getString(1)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible leer la preferencia " + clave + ".", e);
        }
    }

    public void guardar(String clave, String valor) {
        try (PreparedStatement ps = BaseDatos.conexion().prepareStatement("MERGE INTO preferencias (clave, valor) KEY (clave) VALUES (?, ?)")) {
            ps.setString(1, clave);
            ps.setString(2, valor);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible guardar la preferencia " + clave + ".", e);
        }
    }
}
