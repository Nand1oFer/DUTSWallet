package dutswallet.persistencia;

import dutswallet.modelo.Administrador;
import dutswallet.modelo.Estudiante;
import dutswallet.modelo.Rol;
import dutswallet.modelo.Usuario;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Tabla "usuarios": guarda estudiantes y administradores (herencia de Usuario). */
public class RepositorioUsuarios
extends RepositorioBD<Usuario> {

    public Optional<Usuario> buscarPorCorreo(String correo) {
        String buscado = correo.trim().toLowerCase(Locale.ROOT);
        return this.listar().stream().filter(usuario -> usuario.getCorreo().equals(buscado)).findFirst();
    }

    public Optional<Usuario> buscarPorDocumento(String documento) {
        String buscado = documento.trim();
        return this.listar().stream().filter(usuario -> usuario.getDocumento().equals(buscado)).findFirst();
    }

    public Optional<Estudiante> buscarPorCodigo(String codigo) {
        String buscado = codigo.trim();
        return this.listarEstudiantes().stream().filter(estudiante -> buscado.equals(estudiante.getCodigo())).findFirst();
    }

    /** Busca por correo (si tiene @), por documento o por codigo estudiantil. */
    public Optional<Usuario> buscarPorIdentificador(String identificador) {
        if (identificador.contains("@")) {
            return this.buscarPorCorreo(identificador);
        }
        Optional<Usuario> porDocumento = this.buscarPorDocumento(identificador);
        if (porDocumento.isPresent()) {
            return porDocumento;
        }
        return this.buscarPorCodigo(identificador).map(Usuario.class::cast);
    }

    public List<Estudiante> listarEstudiantes() {
        ArrayList<Estudiante> estudiantes = new ArrayList<>();
        for (Usuario usuario : this.listar()) {
            if (usuario instanceof Estudiante estudiante) {
                estudiantes.add(estudiante);
            }
        }
        return estudiantes;
    }

    @Override
    protected String tabla() {
        return "usuarios";
    }

    @Override
    protected String[] columnas() {
        return new String[]{"id", "rol", "nombre", "documento", "correo", "telefono", "sal", "hash_contrasena", "fecha_registro", "activo", "intentos_fallidos", "bloqueado_hasta", "codigo_estudiantil", "programa", "semestre", "dependencia"};
    }

    @Override
    protected Object[] aValores(Usuario usuario) {
        String codigo = null;
        String programa = null;
        Integer semestre = null;
        String dependencia = null;
        if (usuario instanceof Estudiante estudiante) {
            codigo = estudiante.getCodigo();
            programa = estudiante.getPrograma();
            semestre = estudiante.getSemestre();
        } else if (usuario instanceof Administrador administrador) {
            dependencia = administrador.getDependencia();
        }
        return new Object[]{usuario.getId(), usuario.getRol().name(), usuario.getNombre(), usuario.getDocumento(), usuario.getCorreo(), usuario.getTelefono(), usuario.getSal(), usuario.getHashContrasena(), usuario.getFechaRegistro(), usuario.isActivo(), usuario.getIntentosFallidos(), usuario.getBloqueadoHasta(), codigo, programa, semestre, dependencia};
    }

    @Override
    protected Usuario desdeFila(ResultSet fila) throws SQLException {
        Rol rol = Rol.valueOf(fila.getString("rol"));
        LocalDateTime registro = fila.getObject("fecha_registro", LocalDateTime.class);
        Usuario usuario = switch (rol) {
            case ESTUDIANTE -> new Estudiante(fila.getString("id"), fila.getString("nombre"), fila.getString("documento"), fila.getString("correo"), fila.getString("telefono"), fila.getString("sal"), fila.getString("hash_contrasena"), registro, fila.getString("codigo_estudiantil"), fila.getString("programa"), fila.getInt("semestre"));
            case ADMINISTRADOR -> new Administrador(fila.getString("id"), fila.getString("nombre"), fila.getString("documento"), fila.getString("correo"), fila.getString("telefono"), fila.getString("sal"), fila.getString("hash_contrasena"), registro, fila.getString("dependencia"));
        };
        usuario.setActivo(fila.getBoolean("activo"));
        usuario.restaurarSeguridad(fila.getInt("intentos_fallidos"), fila.getObject("bloqueado_hasta", LocalDateTime.class));
        return usuario;
    }

    @Override
    protected Usuario desdeCampos(String[] campos) {
        Rol rol = Rol.valueOf(campos[0]);
        LocalDateTime registro = LocalDateTime.parse(campos[8]);
        Usuario usuario = switch (rol) {
            // la version en CSV no tenia codigo estudiantil: se usa el documento como codigo inicial
            case ESTUDIANTE -> new Estudiante(campos[1], campos[2], campos[3], campos[4], campos[5], campos[6], campos[7], registro, campos[3], campos[12], Math.min(3, Integer.parseInt(campos[13])));
            case ADMINISTRADOR -> new Administrador(campos[1], campos[2], campos[3], campos[4], campos[5], campos[6], campos[7], registro, campos[12]);
        };
        usuario.setActivo(Boolean.parseBoolean(campos[9]));
        usuario.restaurarSeguridad(Integer.parseInt(campos[10]), campos[11].isEmpty() ? null : LocalDateTime.parse(campos[11]));
        return usuario;
    }
}
