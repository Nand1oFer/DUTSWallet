package dutswallet.servicio;

import dutswallet.excepcion.RegistroDuplicadoException;
import dutswallet.excepcion.ValidacionException;
import dutswallet.modelo.Estudiante;
import dutswallet.modelo.NotaMateria;
import dutswallet.modelo.Usuario;
import dutswallet.persistencia.RepositorioNotas;
import dutswallet.util.Bitacora;
import dutswallet.util.Ids;
import dutswallet.util.Validador;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Calculadora de notas: guarda las materias del estudiante y calcula definitivas. */
public class ServicioNotas {
    private final RepositorioNotas notas;

    public ServicioNotas(RepositorioNotas notas) {
        this.notas = notas;
    }

    public List<NotaMateria> materiasDe(Usuario usuario) {
        return this.notas.listarPorEstudiante(usuario.getId()).stream().sorted(Comparator.comparing(NotaMateria::getMateria)).toList();
    }

    /** Calcula sin guardar (boton "Calcular"). */
    public NotaMateria simular(String materia, String corte1, String corte2, String corte3) {
        return new NotaMateria("", "", materia == null ? "" : materia.trim(), nota(corte1, "Corte 1"), nota(corte2, "Corte 2"), nota(corte3, "Corte 3"));
    }

    /** Crea (id null) o actualiza una materia. */
    public NotaMateria guardar(Usuario usuario, String id, String materia, String corte1, String corte2, String corte3) {
        if (!(usuario instanceof Estudiante)) {
            throw new ValidacionException("La calculadora de notas es para estudiantes.");
        }
        String nombre = Validador.texto(materia, "Materia", 60);
        Double c1 = nota(corte1, "Corte 1");
        Double c2 = nota(corte2, "Corte 2");
        Double c3 = nota(corte3, "Corte 3");
        boolean repetida = this.materiasDe(usuario).stream().anyMatch(n -> n.getMateria().equalsIgnoreCase(nombre) && !n.getId().equals(id));
        if (repetida) {
            throw new RegistroDuplicadoException("Ya registraste la materia \"" + nombre + "\". Selecciónala en la tabla para editarla.");
        }
        NotaMateria nota = id == null ? new NotaMateria(Ids.nuevo("NOT"), usuario.getId(), nombre, c1, c2, c3) : this.notas.buscarPorId(id).orElseThrow(() -> new ValidacionException("La materia ya no existe."));
        nota.setMateria(nombre);
        nota.setCortes(c1, c2, c3);
        this.notas.guardar(nota);
        Bitacora.info("Notas guardadas (" + nombre + ") por " + usuario.getCorreo());
        return nota;
    }

    public void eliminar(String id) {
        this.notas.eliminar(id);
    }

    /** Promedio de las definitivas de las materias que ya tienen los tres cortes. */
    public double promedioGeneral(Usuario usuario) {
        return this.materiasDe(usuario).stream().filter(NotaMateria::estaCompleta).mapToDouble(NotaMateria::acumulado).average().orElse(0.0);
    }

    /** Convierte el texto en nota (acepta coma o punto); vacio = corte sin calificar. */
    static Double nota(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String limpio = texto.trim().replace(',', '.');
        if (!limpio.matches("\\d(\\.\\d{1,2})?")) {
            throw new ValidacionException("\"" + campo + "\" debe ser una nota entre 0.0 y 5.0 (por ejemplo 3.5).");
        }
        double valor = Double.parseDouble(limpio);
        if (valor < NotaMateria.NOTA_MINIMA || valor > NotaMateria.NOTA_MAXIMA) {
            throw new ValidacionException("\"" + campo + "\" debe estar entre 0.0 y 5.0.");
        }
        return valor;
    }

    public static String formato(double valor) {
        return String.format(Locale.ROOT, "%.1f", valor);
    }
}
