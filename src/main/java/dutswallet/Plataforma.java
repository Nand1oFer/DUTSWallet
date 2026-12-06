package dutswallet;

import dutswallet.modelo.Usuario;
import dutswallet.persistencia.RepositorioInscripciones;
import dutswallet.persistencia.RepositorioMovimientos;
import dutswallet.modelo.NotaMateria;
import dutswallet.persistencia.RepositorioNotas;
import dutswallet.persistencia.RepositorioNovedades;
import dutswallet.persistencia.RepositorioPreferencias;
import dutswallet.persistencia.RepositorioUsuarios;
import dutswallet.servicio.DatosIniciales;
import dutswallet.servicio.ServicioDuts;
import dutswallet.servicio.ServicioMantenimiento;
import dutswallet.servicio.ServicioNotas;
import dutswallet.servicio.ServicioNovedades;
import dutswallet.servicio.ServicioUsuarios;
import dutswallet.util.Bitacora;
import dutswallet.util.Ids;
import dutswallet.util.Rutas;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/** Punto de acceso a los servicios de la aplicacion y a la sesion activa. */
public class Plataforma {
    public static final String NOMBRE = "DUTS Wallet";
    public static final String LEMA = "La billetera digital de la comunidad uteísta";
    public static final String VERSION = "3.0";
    private final ServicioUsuarios usuarios;
    private final ServicioDuts duts;
    private final ServicioNovedades novedades;
    private final ServicioMantenimiento mantenimiento;
    private final RepositorioPreferencias preferencias;
    private final ServicioNotas notas;
    private Usuario sesion;

    public Plataforma() {
        RepositorioUsuarios repositorioUsuarios = new RepositorioUsuarios();
        RepositorioMovimientos repositorioMovimientos = new RepositorioMovimientos();
        RepositorioNovedades repositorioNovedades = new RepositorioNovedades();
        RepositorioInscripciones repositorioInscripciones = new RepositorioInscripciones();
        RepositorioNotas repositorioNotas = new RepositorioNotas();
        this.preferencias = new RepositorioPreferencias();
        if (repositorioUsuarios.contar() == 0) {
            if (Files.exists(Rutas.USUARIOS_CSV)) {
                Plataforma.migrarCsv(repositorioUsuarios, repositorioMovimientos, repositorioNovedades, repositorioInscripciones);
            } else {
                DatosIniciales.sembrar(repositorioUsuarios, repositorioMovimientos, repositorioNovedades, repositorioInscripciones);
                Plataforma.notasDeEjemplo(repositorioUsuarios, repositorioNotas);
            }
        }
        this.duts = new ServicioDuts(repositorioMovimientos, repositorioUsuarios);
        this.usuarios = new ServicioUsuarios(repositorioUsuarios, this.duts);
        this.novedades = new ServicioNovedades(repositorioNovedades, repositorioInscripciones, this.duts);
        this.mantenimiento = new ServicioMantenimiento(repositorioUsuarios, repositorioMovimientos, repositorioNovedades, repositorioInscripciones, repositorioNotas, this.duts);
        this.notas = new ServicioNotas(repositorioNotas);
    }

    /** Materias de ejemplo para la calculadora de notas de la cuenta de demostracion. */
    private static void notasDeEjemplo(RepositorioUsuarios u, RepositorioNotas n) {
        u.buscarPorCorreo(DatosIniciales.CORREO_ESTUDIANTE).ifPresent(laura -> n.guardarTodos(List.of(
            new NotaMateria(Ids.nuevo("NOT"), laura.getId(), "Programación Orientada a Objetos", 4.2, 3.8, null),
            new NotaMateria(Ids.nuevo("NOT"), laura.getId(), "Cálculo Integral", 2.5, 2.8, null),
            new NotaMateria(Ids.nuevo("NOT"), laura.getId(), "Bases de Datos", 4.5, 4.0, 4.6),
            new NotaMateria(Ids.nuevo("NOT"), laura.getId(), "Física Mecánica", 1.8, 2.4, null))));
    }

    /** Pasa los datos de los archivos CSV de la primera entrega a la base de datos (una sola vez). */
    private static void migrarCsv(RepositorioUsuarios u, RepositorioMovimientos m, RepositorioNovedades n, RepositorioInscripciones i) {
        int total = u.importarCsv(Rutas.USUARIOS_CSV) + n.importarCsv(Rutas.NOVEDADES_CSV) + m.importarCsv(Rutas.MOVIMIENTOS_CSV) + i.importarCsv(Rutas.INSCRIPCIONES_CSV);
        for (Path csv : List.of(Rutas.USUARIOS_CSV, Rutas.NOVEDADES_CSV, Rutas.MOVIMIENTOS_CSV, Rutas.INSCRIPCIONES_CSV)) {
            try {
                if (Files.exists(csv)) {
                    Files.move(csv, csv.resolveSibling(csv.getFileName() + ".migrado"), StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException e) {
                Bitacora.error("No se pudo renombrar " + csv.getFileName(), e);
            }
        }
        Bitacora.info("Migración de archivos CSV a la base de datos: " + total + " registro(s)");
    }

    public Usuario iniciarSesion(String identificador, char[] clave) {
        this.sesion = this.usuarios.iniciarSesion(identificador, clave);
        return this.sesion;
    }

    public void cerrarSesion() {
        if (this.sesion != null) {
            Bitacora.info("Cierre de sesión: " + this.sesion.getCorreo());
        }
        this.sesion = null;
    }

    public Usuario getSesion() {
        return this.sesion;
    }

    public ServicioUsuarios usuarios() {
        return this.usuarios;
    }

    public ServicioDuts duts() {
        return this.duts;
    }

    public ServicioNovedades novedades() {
        return this.novedades;
    }

    public ServicioMantenimiento mantenimiento() {
        return this.mantenimiento;
    }

    public ServicioNotas notas() {
        return this.notas;
    }

    public RepositorioPreferencias preferencias() {
        return this.preferencias;
    }
}
