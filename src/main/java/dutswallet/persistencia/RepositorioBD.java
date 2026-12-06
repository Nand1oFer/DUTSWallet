package dutswallet.persistencia;

import dutswallet.excepcion.PersistenciaException;
import dutswallet.modelo.Identificable;
import dutswallet.util.Bitacora;
import dutswallet.util.Csv;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repositorio generico (clase abstracta) que guarda objetos en una tabla de la
 * base de datos H2 por medio de JDBC.
 *
 * Estructura de datos: mantiene un LinkedHashMap (tabla hash que conserva el
 * orden de insercion) como cache en memoria, de modo que las consultas por id
 * son O(1); cada cambio se escribe inmediatamente en la base de datos.
 */
public abstract class RepositorioBD<T extends Identificable>
implements Repositorio<T> {
    private final Map<String, T> elementos = new LinkedHashMap<>();

    protected RepositorioBD() {
        this.recargar();
    }

    /** Nombre de la tabla. */
    protected abstract String tabla();

    /** Columnas de la tabla; la primera debe ser la llave primaria "id". */
    protected abstract String[] columnas();

    /** Convierte el objeto en los valores de las columnas (mismo orden que columnas()). */
    protected abstract Object[] aValores(T elemento);

    /** Construye el objeto a partir de una fila de la tabla. */
    protected abstract T desdeFila(ResultSet fila) throws SQLException;

    /** Construye el objeto desde una linea de los CSV de la version anterior (solo para migrar). */
    protected abstract T desdeCampos(String[] campos);

    @Override
    public void guardar(T elemento) {
        try (PreparedStatement ps = this.conexion().prepareStatement(this.sqlMerge())) {
            this.asignar(ps, elemento);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible guardar en la tabla " + this.tabla() + ": " + e.getMessage(), e);
        }
        this.elementos.put(elemento.getId(), elemento);
    }

    @Override
    public void guardarTodos(Collection<? extends T> coleccion) {
        Connection c = this.conexion();
        try {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(this.sqlMerge())) {
                for (T elemento : coleccion) {
                    this.asignar(ps, elemento);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            c.commit();
        } catch (SQLException e) {
            try {
                c.rollback();
            } catch (SQLException ignorada) {
                // la excepcion original es la importante
            }
            throw new PersistenciaException("No fue posible guardar en la tabla " + this.tabla() + ": " + e.getMessage(), e);
        } finally {
            try {
                c.setAutoCommit(true);
            } catch (SQLException ignorada) {
                // sin efecto
            }
        }
        for (T elemento : coleccion) {
            this.elementos.put(elemento.getId(), elemento);
        }
    }

    @Override
    public Optional<T> buscarPorId(String id) {
        return Optional.ofNullable(this.elementos.get(id));
    }

    @Override
    public List<T> listar() {
        return new ArrayList<>(this.elementos.values());
    }

    @Override
    public boolean eliminar(String id) {
        int filas;
        try (PreparedStatement ps = this.conexion().prepareStatement("DELETE FROM " + this.tabla() + " WHERE id = ?")) {
            ps.setString(1, id);
            filas = ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar de la tabla " + this.tabla() + ": " + e.getMessage(), e);
        }
        this.elementos.remove(id);
        return filas > 0;
    }

    @Override
    public int contar() {
        return this.elementos.size();
    }

    /** Vuelve a leer todos los registros de la tabla (SELECT). */
    public final void recargar() {
        this.elementos.clear();
        try (Statement st = this.conexion().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM " + this.tabla() + " ORDER BY orden")) {
            while (rs.next()) {
                try {
                    T elemento = this.desdeFila(rs);
                    this.elementos.put(elemento.getId(), elemento);
                } catch (RuntimeException e) {
                    Bitacora.error("Registro invalido en la tabla " + this.tabla(), e);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible leer la tabla " + this.tabla() + ".", e);
        }
    }

    /** Importa los registros de un archivo CSV de la primera version del proyecto. */
    public int importarCsv(Path archivo) {
        if (!Files.exists(archivo)) {
            return 0;
        }
        List<String> lineas;
        try {
            lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("No fue posible leer " + archivo.getFileName() + ".", e);
        }
        List<T> leidos = new ArrayList<>();
        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i);
            if (linea.isBlank() || linea.startsWith("#")) {
                continue;
            }
            try {
                leidos.add(this.desdeCampos(Csv.separar(linea)));
            } catch (RuntimeException e) {
                Bitacora.error("Registro invalido en " + archivo.getFileName() + ", linea " + (i + 1), e);
            }
        }
        this.guardarTodos(leidos);
        return leidos.size();
    }

    protected Connection conexion() {
        return BaseDatos.conexion();
    }

    private String sqlMerge() {
        String[] cols = this.columnas();
        String marcas = String.join(", ", java.util.Collections.nCopies(cols.length, "?"));
        return "MERGE INTO " + this.tabla() + " (" + String.join(", ", cols) + ") KEY (id) VALUES (" + marcas + ")";
    }

    private void asignar(PreparedStatement ps, T elemento) throws SQLException {
        Object[] valores = this.aValores(elemento);
        for (int i = 0; i < valores.length; i++) {
            ps.setObject(i + 1, valores[i]);
        }
    }
}
