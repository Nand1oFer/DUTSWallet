package dutswallet.util;

import java.nio.file.Path;

/** Ubicaciones de los archivos que usa la aplicacion (todas dentro de la carpeta "datos"). */
public final class Rutas {
    public static final Path DATOS = Path.of(System.getProperty("dutswallet.datos", "datos")).toAbsolutePath().normalize();
    /** Base de datos H2 embebida: se crea el archivo datos/dutswallet.mv.db */
    public static final Path BASE_DATOS = DATOS.resolve("dutswallet");
    public static final Path BITACORA = DATOS.resolve("bitacora.log");
    public static final Path RESPALDOS = DATOS.resolve("respaldos");
    public static final Path COMPROBANTES = DATOS.resolve("comprobantes");
    /** Archivos CSV de la primera version: solo se leen una vez para migrarlos a la base de datos. */
    public static final Path USUARIOS_CSV = DATOS.resolve("usuarios.csv");
    public static final Path MOVIMIENTOS_CSV = DATOS.resolve("movimientos.csv");
    public static final Path NOVEDADES_CSV = DATOS.resolve("novedades.csv");
    public static final Path INSCRIPCIONES_CSV = DATOS.resolve("inscripciones.csv");

    private Rutas() {
    }
}
