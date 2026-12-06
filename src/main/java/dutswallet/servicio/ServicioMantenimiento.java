package dutswallet.servicio;

import dutswallet.excepcion.PersistenciaException;
import dutswallet.excepcion.ValidacionException;
import dutswallet.modelo.Inscripcion;
import dutswallet.modelo.Movimiento;
import dutswallet.modelo.Novedad;
import dutswallet.modelo.Usuario;
import dutswallet.persistencia.BaseDatos;
import dutswallet.persistencia.RepositorioInscripciones;
import dutswallet.persistencia.RepositorioMovimientos;
import dutswallet.persistencia.RepositorioNotas;
import dutswallet.persistencia.RepositorioNovedades;
import dutswallet.persistencia.RepositorioUsuarios;
import dutswallet.util.Bitacora;
import dutswallet.util.Formato;
import dutswallet.util.Rutas;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** Verificacion de integridad, copias de seguridad de la base de datos y bitacora. */
public class ServicioMantenimiento {
    private static final DateTimeFormatter MARCA = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private static final String SCRIPT = "dutswallet.sql";
    private final RepositorioUsuarios usuarios;
    private final RepositorioMovimientos movimientos;
    private final RepositorioNovedades novedades;
    private final RepositorioInscripciones inscripciones;
    private final RepositorioNotas notas;
    private final ServicioDuts duts;

    public ServicioMantenimiento(RepositorioUsuarios repositorioUsuarios, RepositorioMovimientos repositorioMovimientos, RepositorioNovedades repositorioNovedades, RepositorioInscripciones repositorioInscripciones, RepositorioNotas repositorioNotas, ServicioDuts servicioDuts) {
        this.notas = repositorioNotas;
        this.usuarios = repositorioUsuarios;
        this.movimientos = repositorioMovimientos;
        this.novedades = repositorioNovedades;
        this.inscripciones = repositorioInscripciones;
        this.duts = servicioDuts;
    }

    public List<String> verificarIntegridad() {
        ArrayList<String> hallazgos = new ArrayList<>();
        HashSet<String> documentos = new HashSet<>();
        HashSet<String> correos = new HashSet<>();
        Map<String, Long> saldos = this.duts.saldosPorCuenta();
        for (Usuario usuario : this.usuarios.listar()) {
            if (!documentos.add(usuario.getDocumento())) {
                hallazgos.add("Documento duplicado: " + usuario.getDocumento() + ".");
            }
            if (!correos.add(usuario.getCorreo())) {
                hallazgos.add("Correo duplicado: " + usuario.getCorreo() + ".");
            }
            long saldo = saldos.getOrDefault(usuario.getId(), 0L);
            if (saldo < 0L) {
                hallazgos.add("La cuenta de " + usuario.getNombre() + " tiene saldo negativo (" + Formato.duts(saldo) + ").");
            }
            if (usuario.getBloqueadoHasta() != null && !usuario.estaBloqueado()) {
                hallazgos.add("La cuenta " + usuario.getCorreo() + " conserva un bloqueo que ya venció.");
            }
        }
        for (Movimiento movimiento : this.movimientos.listar()) {
            if (this.esHuerfano(movimiento)) {
                hallazgos.add("El movimiento " + movimiento.getId() + " (" + Formato.duts(movimiento.getMonto()) + ") referencia una cuenta que no existe.");
            }
        }
        for (Inscripcion inscripcion : this.inscripciones.listar()) {
            if (this.esHuerfana(inscripcion)) {
                hallazgos.add("La inscripción " + inscripcion.getId() + " apunta a una novedad o a un estudiante que no existe.");
            }
        }
        for (Novedad novedad : this.novedades.listar()) {
            long inscritos = this.inscripciones.listarPorNovedad(novedad.getId()).stream().filter(Inscripcion::estaVigente).count();
            if (novedad.tieneCupoLimitado() && inscritos > novedad.getCupoMaximo()) {
                hallazgos.add("\"" + novedad.getTitulo() + "\" tiene " + inscritos + " inscritos y su cupo es de " + novedad.getCupoMaximo() + ".");
            }
        }
        Bitacora.info("Verificación de integridad: " + hallazgos.size() + " hallazgo(s)");
        return hallazgos;
    }

    public List<String> corregirInconsistencias() {
        ArrayList<String> ajustes = new ArrayList<>();
        for (Inscripcion inscripcion : this.inscripciones.listar()) {
            if (this.esHuerfana(inscripcion)) {
                this.inscripciones.eliminar(inscripcion.getId());
                ajustes.add("Se eliminó la inscripción huérfana " + inscripcion.getId() + ".");
            }
        }
        for (Movimiento movimiento : this.movimientos.listar()) {
            if (this.esHuerfano(movimiento)) {
                this.movimientos.eliminar(movimiento.getId());
                ajustes.add("Se eliminó el movimiento huérfano " + movimiento.getId() + ".");
            }
        }
        for (Usuario usuario : this.usuarios.listar()) {
            if (usuario.getBloqueadoHasta() != null && !usuario.estaBloqueado()) {
                usuario.reiniciarIntentos();
                this.usuarios.guardar(usuario);
                ajustes.add("Se liberó el bloqueo vencido de " + usuario.getCorreo() + ".");
            }
        }
        Bitacora.info("Corrección de inconsistencias: " + ajustes.size() + " ajuste(s)");
        return ajustes;
    }

    public List<String> leerBitacora(int lineas) {
        return Bitacora.leer(lineas);
    }

    public void limpiarBitacora() {
        Bitacora.limpiar();
    }

    /** Resumen de la base de datos: ubicacion y registros por tabla. */
    public String resumenBaseDatos() {
        StringBuilder sb = new StringBuilder("Base de datos H2 (relacional, embebida)\nArchivo: ");
        sb.append(Rutas.BASE_DATOS).append(".mv.db\n\nRegistros por tabla:\n");
        for (Map.Entry<String, Integer> tabla : BaseDatos.conteoPorTabla().entrySet()) {
            sb.append("  • ").append(tabla.getKey()).append(": ").append(tabla.getValue()).append('\n');
        }
        return sb.toString();
    }

    /** Copia de seguridad: exporta la base de datos completa a un script SQL. */
    public String crearRespaldo() {
        String marca = LocalDateTime.now().format(MARCA);
        Path carpeta = Rutas.RESPALDOS.resolve(marca);
        int n = 2;
        while (Files.exists(carpeta)) {
            carpeta = Rutas.RESPALDOS.resolve(marca + "-" + n);
            ++n;
        }
        try {
            Files.createDirectories(carpeta);
        } catch (IOException e) {
            throw new PersistenciaException("No fue posible crear la copia de seguridad.", e);
        }
        BaseDatos.exportarScript(carpeta.resolve(SCRIPT));
        Bitacora.info("Copia de seguridad creada: " + carpeta.getFileName());
        return carpeta.getFileName().toString();
    }

    public List<String> listarRespaldos() {
        if (!Files.isDirectory(Rutas.RESPALDOS)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.list(Rutas.RESPALDOS)) {
            return stream.filter(Files::isDirectory)
                .filter(p -> Files.exists(p.resolve(SCRIPT)) || Files.exists(p.resolve("usuarios.csv")))
                .map(p -> p.getFileName().toString())
                .sorted(Comparator.reverseOrder())
                .toList();
        } catch (IOException e) {
            throw new PersistenciaException("No fue posible consultar las copias de seguridad.", e);
        }
    }

    public void restaurarRespaldo(String nombre) {
        if (nombre == null || !this.listarRespaldos().contains(nombre)) {
            throw new ValidacionException("Seleccione una copia de seguridad existente.");
        }
        Path carpeta = Rutas.RESPALDOS.resolve(nombre);
        String automatica = this.crearRespaldo();
        if (Files.exists(carpeta.resolve(SCRIPT))) {
            BaseDatos.restaurarScript(carpeta.resolve(SCRIPT));
        } else {
            // copia hecha con la primera version (archivos CSV)
            BaseDatos.vaciar();
            this.usuarios.importarCsv(carpeta.resolve("usuarios.csv"));
            this.novedades.importarCsv(carpeta.resolve("novedades.csv"));
            this.movimientos.importarCsv(carpeta.resolve("movimientos.csv"));
            this.inscripciones.importarCsv(carpeta.resolve("inscripciones.csv"));
        }
        this.usuarios.recargar();
        this.movimientos.recargar();
        this.novedades.recargar();
        this.inscripciones.recargar();
        this.notas.recargar();
        Bitacora.info("Copia " + nombre + " restaurada (estado anterior guardado en " + automatica + ")");
    }

    private boolean esHuerfano(Movimiento movimiento) {
        return movimiento.getUsuariosInvolucrados().stream().anyMatch(id -> this.usuarios.buscarPorId(id).isEmpty());
    }

    private boolean esHuerfana(Inscripcion inscripcion) {
        return this.novedades.buscarPorId(inscripcion.getNovedadId()).isEmpty() || this.usuarios.buscarPorId(inscripcion.getEstudianteId()).isEmpty();
    }
}
