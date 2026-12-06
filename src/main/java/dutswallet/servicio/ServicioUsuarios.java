package dutswallet.servicio;

import dutswallet.excepcion.CredencialesInvalidasException;
import dutswallet.excepcion.RegistroDuplicadoException;
import dutswallet.excepcion.ValidacionException;
import dutswallet.modelo.Estudiante;
import dutswallet.modelo.Usuario;
import dutswallet.persistencia.RepositorioUsuarios;
import dutswallet.servicio.ServicioDuts;
import dutswallet.util.Bitacora;
import dutswallet.util.Ids;
import dutswallet.util.Seguridad;
import dutswallet.util.Validador;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ServicioUsuarios {
    public static final int MAXIMO_INTENTOS = 3;
    public static final int SEGUNDOS_BLOQUEO = 60;
    public static final int SEMESTRE_MAXIMO = 3;
    public static final String[] PROGRAMAS = new String[]{"Ingenier\u00eda de Sistemas", "Tecnolog\u00eda en Desarrollo de Sistemas Inform\u00e1ticos", "Ingenier\u00eda Electr\u00f3nica", "Ingenier\u00eda Electromec\u00e1nica", "Ingenier\u00eda Industrial", "Ingenier\u00eda Ambiental", "Contadur\u00eda P\u00fablica", "Administraci\u00f3n de Empresas", "Marketing y Negocios Internacionales", "Profesional en Cultura F\u00edsica y Deporte"};
    private final RepositorioUsuarios usuarios;
    private final ServicioDuts duts;

    public ServicioUsuarios(RepositorioUsuarios repositorioUsuarios, ServicioDuts servicioDuts) {
        this.usuarios = repositorioUsuarios;
        this.duts = servicioDuts;
    }

    public Estudiante registrarEstudiante(String string, String string2, String codigoIngresado, String string3, String string4, String string5, int n, char[] cArray, char[] cArray2) {
        String string6 = Validador.nombre(string);
        String string7 = Validador.documento(string2);
        String codigo = Validador.codigo(codigoIngresado);
        String string8 = Validador.correo(string3);
        String string9 = Validador.telefono(string4);
        String string10 = Validador.texto(string5, "Programa acad\u00e9mico", 80);
        ServicioUsuarios.validarSemestre(n);
        Validador.contrasena(cArray);
        if (!Arrays.equals(cArray, cArray2)) {
            throw new ValidacionException("La contrase\u00f1a y su confirmaci\u00f3n no coinciden.");
        }
        if (this.usuarios.buscarPorDocumento(string7).isPresent()) {
            throw new RegistroDuplicadoException("Ya existe una cuenta con el documento " + string7 + ".");
        }
        if (this.usuarios.buscarPorCorreo(string8).isPresent()) {
            throw new RegistroDuplicadoException("Ya existe una cuenta con el correo " + string8 + ".");
        }
        if (this.usuarios.buscarPorCodigo(codigo).isPresent()) {
            throw new RegistroDuplicadoException("Ya existe una cuenta con el código estudiantil " + codigo + ".");
        }
        String string11 = Seguridad.generarSal();
        Estudiante estudiante = new Estudiante(Ids.nuevo("USR"), string6, string7, string8, string9, string11, Seguridad.hash(cArray, string11), LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS), codigo, string10, n);
        this.usuarios.guardar(estudiante);
        this.duts.abonar(estudiante.getId(), 1000L, "Bono de bienvenida");
        Bitacora.info("Nuevo estudiante registrado: " + string8);
        return estudiante;
    }

    public Usuario iniciarSesion(String string, char[] cArray) {
        String string2 = Validador.requerido(string, "Correo o documento");
        if (cArray == null || cArray.length == 0) {
            throw new ValidacionException("El campo \"Contrase\u00f1a\" es obligatorio.");
        }
        Usuario usuario = this.usuarios.buscarPorIdentificador(string2).orElse(null);
        if (usuario == null) {
            Bitacora.advertencia("Intento de acceso con una cuenta inexistente: " + string2);
            throw new CredencialesInvalidasException("Usuario o contrase\u00f1a incorrectos.");
        }
        if (!usuario.isActivo()) {
            throw new CredencialesInvalidasException("La cuenta est\u00e1 desactivada. Comun\u00edquese con el administrador.");
        }
        if (usuario.estaBloqueado()) {
            long l = Duration.between(LocalDateTime.now(), usuario.getBloqueadoHasta()).toSeconds() + 1L;
            throw new CredencialesInvalidasException("La cuenta est\u00e1 bloqueada por intentos fallidos. Intente de nuevo en " + l + " segundos.");
        }
        if (!Seguridad.verificar(cArray, usuario.getSal(), usuario.getHashContrasena())) {
            throw this.registrarFallo(usuario);
        }
        usuario.reiniciarIntentos();
        this.usuarios.guardar(usuario);
        Bitacora.info("Inicio de sesi\u00f3n: " + usuario.getCorreo());
        return usuario;
    }

    public void actualizarPerfil(Usuario usuario, String string, String string2, String string3) {
        String string4 = Validador.nombre(string);
        String string5 = Validador.correo(string2);
        String string6 = Validador.telefono(string3);
        Optional<Usuario> optional = this.usuarios.buscarPorCorreo(string5);
        if (optional.isPresent() && !optional.get().equals(usuario)) {
            throw new RegistroDuplicadoException("El correo " + string5 + " ya pertenece a otra cuenta.");
        }
        usuario.setNombre(string4);
        usuario.setCorreo(string5);
        usuario.setTelefono(string6);
        this.usuarios.guardar(usuario);
        Bitacora.info("Perfil actualizado: " + string5);
    }

    public void actualizarDatosAcademicos(Estudiante estudiante, String string, int n) {
        String string2 = Validador.texto(string, "Programa acad\u00e9mico", 80);
        ServicioUsuarios.validarSemestre(n);
        estudiante.setPrograma(string2);
        estudiante.setSemestre(n);
        this.usuarios.guardar(estudiante);
    }

    public void cambiarContrasena(Usuario usuario, char[] cArray, char[] cArray2, char[] cArray3) {
        if (cArray == null || !Seguridad.verificar(cArray, usuario.getSal(), usuario.getHashContrasena())) {
            throw new CredencialesInvalidasException("La contrase\u00f1a actual no es correcta.");
        }
        Validador.contrasena(cArray2);
        if (!Arrays.equals(cArray2, cArray3)) {
            throw new ValidacionException("La nueva contrase\u00f1a y su confirmaci\u00f3n no coinciden.");
        }
        if (Arrays.equals(cArray, cArray2)) {
            throw new ValidacionException("La nueva contrase\u00f1a debe ser distinta de la actual.");
        }
        String string = Seguridad.generarSal();
        usuario.cambiarCredenciales(string, Seguridad.hash(cArray2, string));
        this.usuarios.guardar(usuario);
        Bitacora.info("Contrase\u00f1a actualizada: " + usuario.getCorreo());
    }

    /**
     * Funcionalidad 6: recuperacion de contrasena. El estudiante demuestra su
     * identidad con el codigo estudiantil y el documento, y define una clave nueva.
     * Tambien libera el bloqueo por intentos fallidos.
     */
    public Estudiante recuperarContrasena(String codigoIngresado, String documentoIngresado, char[] nueva, char[] confirmacion) {
        String codigo = Validador.codigo(codigoIngresado);
        String documento = Validador.documento(documentoIngresado);
        Estudiante estudiante = this.usuarios.buscarPorCodigo(codigo).filter(e -> e.getDocumento().equals(documento)).orElse(null);
        if (estudiante == null) {
            Bitacora.advertencia("Recuperación de contraseña fallida para el código " + codigo);
            throw new CredencialesInvalidasException("El código estudiantil y el documento no corresponden a ninguna cuenta.");
        }
        if (!estudiante.isActivo()) {
            throw new CredencialesInvalidasException("La cuenta está desactivada. Comuníquese con el administrador.");
        }
        Validador.contrasena(nueva);
        if (!Arrays.equals(nueva, confirmacion)) {
            throw new ValidacionException("La nueva contraseña y su confirmación no coinciden.");
        }
        String sal = Seguridad.generarSal();
        estudiante.cambiarCredenciales(sal, Seguridad.hash(nueva, sal));
        estudiante.reiniciarIntentos();
        this.usuarios.guardar(estudiante);
        Bitacora.info("Contraseña restablecida por recuperación: " + estudiante.getCorreo());
        return estudiante;
    }

    /**
     * Funcionalidad 3: busqueda de companeros para transferir, por codigo
     * estudiantil, nombre, documento o correo. Excluye al propio usuario y a las
     * cuentas inactivas.
     */
    public List<Estudiante> buscarEstudiantes(String texto, Usuario excluir) {
        String buscado = texto == null ? "" : Validador.sinTildes(texto.trim().toLowerCase(java.util.Locale.ROOT));
        return this.usuarios.listarEstudiantes().stream()
            .filter(Usuario::isActivo)
            .filter(e -> excluir == null || !e.equals(excluir))
            .filter(e -> buscado.isEmpty()
                || Validador.sinTildes(e.getNombre().toLowerCase(java.util.Locale.ROOT)).contains(buscado)
                || (e.getCodigo() != null && e.getCodigo().contains(buscado))
                || e.getDocumento().contains(buscado)
                || e.getCorreo().contains(buscado))
            .sorted(Comparator.comparing(Usuario::getNombre))
            .toList();
    }

    public void cambiarEstado(Usuario usuario, Usuario usuario2, boolean bl) {
        if (!usuario.puedeAdministrar()) {
            throw new ValidacionException("Solo un administrador puede activar o desactivar cuentas.");
        }
        if (usuario.equals(usuario2) && !bl) {
            throw new ValidacionException("No puede desactivar su propia cuenta.");
        }
        usuario2.setActivo(bl);
        if (bl) {
            usuario2.reiniciarIntentos();
        }
        this.usuarios.guardar(usuario2);
        Bitacora.info("Cuenta " + (bl ? "activada" : "desactivada") + ": " + usuario2.getCorreo());
    }

    public List<Usuario> listar() {
        return this.usuarios.listar().stream().sorted(Comparator.comparing(Usuario::getNombre)).toList();
    }

    public List<Estudiante> listarEstudiantes() {
        return this.usuarios.listarEstudiantes().stream().sorted(Comparator.comparing(Usuario::getNombre)).toList();
    }

    public Optional<Usuario> buscarPorId(String string) {
        return this.usuarios.buscarPorId(string);
    }

    private CredencialesInvalidasException registrarFallo(Usuario usuario) {
        Object object;
        usuario.registrarIntentoFallido();
        if (usuario.getIntentosFallidos() >= 3) {
            usuario.bloquearHasta(LocalDateTime.now().plusSeconds(60L).truncatedTo(ChronoUnit.SECONDS));
            object = "Demasiados intentos fallidos. La cuenta se bloque\u00f3 durante 60 segundos.";
            Bitacora.advertencia("Cuenta bloqueada por intentos fallidos: " + usuario.getCorreo());
        } else {
            int n = 3 - usuario.getIntentosFallidos();
            object = "Usuario o contrase\u00f1a incorrectos. Intentos restantes: " + n + ".";
            Bitacora.advertencia("Contrase\u00f1a incorrecta para " + usuario.getCorreo());
        }
        this.usuarios.guardar(usuario);
        return new CredencialesInvalidasException((String)object);
    }

    private static void validarSemestre(int n) {
        if (n < 1 || n > SEMESTRE_MAXIMO) {
            throw new ValidacionException("El semestre debe estar entre 1 y 3.");
        }
    }
}

