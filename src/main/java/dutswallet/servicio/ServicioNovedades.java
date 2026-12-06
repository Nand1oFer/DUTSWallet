package dutswallet.servicio;

import dutswallet.excepcion.RegistroDuplicadoException;
import dutswallet.excepcion.ValidacionException;
import dutswallet.modelo.EstadoInscripcion;
import dutswallet.modelo.Estudiante;
import dutswallet.modelo.Inscripcion;
import dutswallet.modelo.Novedad;
import dutswallet.modelo.Usuario;
import dutswallet.persistencia.RepositorioInscripciones;
import dutswallet.persistencia.RepositorioNovedades;
import dutswallet.servicio.ServicioDuts;
import dutswallet.util.Bitacora;
import dutswallet.util.Formato;
import dutswallet.util.Ids;
import dutswallet.util.Validador;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ServicioNovedades {
    public static final long RECOMPENSA_MAXIMA = 20000L;
    private static final int LONGITUD_TITULO = 80;
    private static final int LONGITUD_TEXTO = 400;
    private final RepositorioNovedades novedades;
    private final RepositorioInscripciones inscripciones;
    private final ServicioDuts duts;

    public ServicioNovedades(RepositorioNovedades repositorioNovedades, RepositorioInscripciones repositorioInscripciones, ServicioDuts servicioDuts) {
        this.novedades = repositorioNovedades;
        this.inscripciones = repositorioInscripciones;
        this.duts = servicioDuts;
    }

    public List<Novedad> listar() {
        return this.novedades.listar().stream().sorted(Comparator.comparing(Novedad::getFechaInicio)).toList();
    }

    public List<Novedad> listarVigentes() {
        return this.listar().stream().filter(Novedad::admiteInscripciones).toList();
    }

    public Optional<Novedad> buscar(String string) {
        return this.novedades.buscarPorId(string);
    }

    public Novedad crear(String string, String string2, String string3, LocalDate localDate, LocalDate localDate2, long l, String string4, int n, boolean bl) {
        ServicioNovedades.validarFechas(localDate, localDate2);
        Novedad novedad = new Novedad(Ids.nuevo("NOV"), "", "", "", localDate, localDate2, 0L, "", 0, bl);
        this.aplicar(novedad, string, string2, string3, localDate, localDate2, l, string4, n, bl);
        Bitacora.info("Novedad creada: " + novedad.getTitulo());
        return novedad;
    }

    public void actualizar(String string, String string2, String string3, String string4, LocalDate localDate, LocalDate localDate2, long l, String string5, int n, boolean bl) {
        this.aplicar(this.novedad(string), string2, string3, string4, localDate, localDate2, l, string5, n, bl);
        Bitacora.info("Novedad actualizada: " + string2.trim());
    }

    public void eliminar(String string) {
        Novedad novedad = this.novedad(string);
        int n = this.contarInscritos(string);
        if (n > 0) {
            throw new ValidacionException("\"" + novedad.getTitulo() + "\" tiene " + n + " inscripci\u00f3n(es) vigente(s). Desact\u00edvela en lugar de eliminarla.");
        }
        for (Inscripcion inscripcion : this.inscripciones.listarPorNovedad(string)) {
            this.inscripciones.eliminar(inscripcion.getId());
        }
        this.novedades.eliminar(string);
        Bitacora.info("Novedad eliminada: " + novedad.getTitulo());
    }

    public Inscripcion inscribir(Usuario usuario, String string) {
        Inscripcion inscripcion;
        if (!(usuario instanceof Estudiante)) {
            throw new ValidacionException("Solo los estudiantes pueden inscribirse en las novedades.");
        }
        Novedad novedad = this.novedad(string);
        if (!novedad.isActiva()) {
            throw new ValidacionException("\"" + novedad.getTitulo() + "\" no est\u00e1 disponible para inscripciones.");
        }
        if (novedad.haFinalizado()) {
            throw new ValidacionException("\"" + novedad.getTitulo() + "\" ya finaliz\u00f3.");
        }
        Optional<Inscripcion> optional = this.inscripciones.buscar(string, usuario.getId());
        if (optional.isPresent() && optional.get().estaVigente()) {
            throw new RegistroDuplicadoException("Ya tiene una inscripci\u00f3n en \"" + novedad.getTitulo() + "\".");
        }
        if (this.cuposDisponibles(novedad) == 0) {
            throw new ValidacionException("No quedan cupos disponibles para \"" + novedad.getTitulo() + "\".");
        }
        if (optional.isPresent()) {
            inscripcion = optional.get();
            inscripcion.reactivar(ServicioNovedades.ahora());
        } else {
            inscripcion = new Inscripcion(Ids.nuevo("INS"), string, usuario.getId(), ServicioNovedades.ahora(), EstadoInscripcion.INSCRITO);
        }
        this.inscripciones.guardar(inscripcion);
        Bitacora.info("Inscripci\u00f3n de " + usuario.getCorreo() + " en " + novedad.getTitulo());
        return inscripcion;
    }

    public void cancelarInscripcion(Usuario usuario, String string) {
        Inscripcion inscripcion = this.inscripcionVigente(string, usuario.getId()).orElseThrow(() -> new ValidacionException("No tiene una inscripci\u00f3n activa en esta novedad."));
        if (inscripcion.getEstado() == EstadoInscripcion.COMPLETADA) {
            throw new ValidacionException("La asistencia ya fue confirmada; la inscripci\u00f3n no se puede cancelar.");
        }
        inscripcion.cancelar();
        this.inscripciones.guardar(inscripcion);
        Bitacora.info("Inscripci\u00f3n cancelada por " + usuario.getCorreo() + " en " + this.novedad(string).getTitulo());
    }

    public void confirmarAsistencia(String string) {
        Inscripcion inscripcion = (Inscripcion)this.inscripciones.buscarPorId(string).orElseThrow(() -> new ValidacionException("La inscripci\u00f3n ya no existe."));
        if (inscripcion.getEstado() != EstadoInscripcion.INSCRITO) {
            throw new ValidacionException("Solo se puede confirmar la asistencia de una inscripci\u00f3n activa.");
        }
        Novedad novedad = this.novedad(inscripcion.getNovedadId());
        if (novedad.getFechaInicio().isAfter(LocalDate.now())) {
            throw new ValidacionException("La novedad a\u00fan no ha comenzado: inicia el " + Formato.fecha(novedad.getFechaInicio()) + ".");
        }
        if (novedad.otorgaDuts()) {
            this.duts.recompensar(inscripcion.getEstudianteId(), novedad.getRecompensaDuts(), "Recompensa: " + novedad.getTitulo(), novedad.getId());
        }
        inscripcion.completar();
        this.inscripciones.guardar(inscripcion);
    }

    public Optional<Inscripcion> inscripcionVigente(String string, String string2) {
        return this.inscripciones.buscar(string, string2).filter(Inscripcion::estaVigente);
    }

    public List<Inscripcion> inscripcionesDe(String string) {
        return this.inscripciones.listarPorEstudiante(string).stream().filter(Inscripcion::estaVigente).sorted(Comparator.comparing(Inscripcion::getFecha).reversed()).toList();
    }

    public List<Inscripcion> inscripcionesEn(String string) {
        return this.inscripciones.listarPorNovedad(string).stream().sorted(Comparator.comparing(Inscripcion::getFecha)).toList();
    }

    public int contarInscritos(String string) {
        return (int)this.inscripciones.listarPorNovedad(string).stream().filter(Inscripcion::estaVigente).count();
    }

    public int cuposDisponibles(Novedad novedad) {
        if (!novedad.tieneCupoLimitado()) {
            return Integer.MAX_VALUE;
        }
        return Math.max(0, novedad.getCupoMaximo() - this.contarInscritos(novedad.getId()));
    }

    public String describirCupos(Novedad novedad) {
        if (!novedad.tieneCupoLimitado()) {
            return "Sin l\u00edmite";
        }
        int n = this.cuposDisponibles(novedad);
        return n == 0 ? "Agotados" : n + " de " + novedad.getCupoMaximo();
    }

    private void aplicar(Novedad novedad, String string, String string2, String string3, LocalDate localDate, LocalDate localDate2, long l, String string4, int n, boolean bl) {
        String string5;
        String string6 = Validador.texto(string, "T\u00edtulo", 80);
        String string7 = Validador.texto(string2, "Descripci\u00f3n", 400);
        String string8 = Validador.texto(string3, "Lugar", 80);
        ServicioNovedades.validarFechas(localDate, localDate2);
        if (l < 0L || l > 20000L) {
            throw new ValidacionException("La recompensa debe estar entre 0 y " + Formato.duts(20000L) + ".");
        }
        String string9 = string5 = string4 == null ? "" : string4.trim();
        if (string5.length() > 400) {
            throw new ValidacionException("Las condiciones admiten m\u00e1ximo 400 caracteres.");
        }
        if (l > 0L && string5.isEmpty()) {
            throw new ValidacionException("Indique las condiciones que debe cumplir el estudiante para obtener los DUTS.");
        }
        int n2 = this.contarInscritos(novedad.getId());
        if (n < 0 || n > 0 && n < n2) {
            throw new ValidacionException("El cupo debe ser 0 (sin l\u00edmite) o un n\u00famero mayor o igual a los " + n2 + " inscritos actuales.");
        }
        boolean bl2 = this.novedades.listar().stream().anyMatch(novedad2 -> !novedad2.getId().equals(novedad.getId()) && novedad2.getTitulo().equalsIgnoreCase(string6) && novedad2.getFechaInicio().equals(localDate));
        if (bl2) {
            throw new RegistroDuplicadoException("Ya existe una novedad \"" + string6 + "\" que inicia el " + Formato.fecha(localDate) + ".");
        }
        novedad.setTitulo(string6);
        novedad.setDescripcion(string7);
        novedad.setLugar(string8);
        novedad.setFechas(localDate, localDate2);
        novedad.setRecompensaDuts(l);
        novedad.setCondiciones(string5);
        novedad.setCupoMaximo(n);
        novedad.setActiva(bl);
        this.novedades.guardar(novedad);
    }

    private static void validarFechas(LocalDate localDate, LocalDate localDate2) {
        if (localDate == null || localDate2 == null) {
            throw new ValidacionException("Indique la fecha de inicio y la de finalizaci\u00f3n.");
        }
        if (localDate2.isBefore(localDate)) {
            throw new ValidacionException("La fecha de finalizaci\u00f3n no puede ser anterior a la de inicio.");
        }
    }

    private Novedad novedad(String string) {
        return (Novedad)this.novedades.buscarPorId(string).orElseThrow(() -> new ValidacionException("La novedad ya no existe."));
    }

    private static LocalDateTime ahora() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }
}

