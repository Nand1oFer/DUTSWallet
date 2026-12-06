package dutswallet.modelo;

/**
 * Notas de una materia de un estudiante, con el esquema de tres cortes de las
 * UTS: corte 1 = 33 %, corte 2 = 33 %, corte 3 = 34 %. Escala de 0.0 a 5.0,
 * se aprueba con 3.0. Un corte sin nota se guarda como null (aun no se ha calificado).
 */
public class NotaMateria
implements Identificable {
    public static final double[] PORCENTAJES = {0.33, 0.33, 0.34};
    public static final double NOTA_MINIMA = 0.0;
    public static final double NOTA_MAXIMA = 5.0;
    public static final double NOTA_APROBATORIA = 3.0;

    private final String id;
    private final String estudianteId;
    private String materia;
    private final Double[] cortes = new Double[3];

    public NotaMateria(String id, String estudianteId, String materia, Double corte1, Double corte2, Double corte3) {
        this.id = id;
        this.estudianteId = estudianteId;
        this.materia = materia;
        this.setCortes(corte1, corte2, corte3);
    }

    /** Suma de nota x porcentaje de los cortes que ya tienen nota. */
    public double acumulado() {
        return Math.round(this.sumaExacta() * 100.0) / 100.0;
    }

    private double sumaExacta() {
        double suma = 0.0;
        for (int i = 0; i < 3; i++) {
            if (this.cortes[i] != null) {
                suma += this.cortes[i] * PORCENTAJES[i];
            }
        }
        return suma;
    }

    /** Porcentaje del semestre que ya fue calificado (0 a 1). */
    public double porcentajeEvaluado() {
        double p = 0.0;
        for (int i = 0; i < 3; i++) {
            if (this.cortes[i] != null) {
                p += PORCENTAJES[i];
            }
        }
        return p;
    }

    public boolean estaCompleta() {
        return this.cortes[0] != null && this.cortes[1] != null && this.cortes[2] != null;
    }

    /**
     * Nota que necesita en promedio en los cortes pendientes para llegar a 3.0.
     * Devuelve 0 si ya aseguro la materia y un valor mayor que 5 si ya no alcanza.
     */
    public double notaNecesaria() {
        double pendiente = 1.0 - this.porcentajeEvaluado();
        if (pendiente <= 0.0001) {
            return 0.0;
        }
        double falta = NOTA_APROBATORIA - this.sumaExacta();
        return Math.max(0.0, Math.ceil(falta / pendiente * 10.0 - 1e-9) / 10.0);
    }

    public EstadoMateria estado() {
        if (this.estaCompleta()) {
            return this.acumulado() >= NOTA_APROBATORIA ? EstadoMateria.APROBADA : EstadoMateria.REPROBADA;
        }
        if (this.acumulado() >= NOTA_APROBATORIA) {
            return EstadoMateria.APROBADA;
        }
        return this.notaNecesaria() > NOTA_MAXIMA ? EstadoMateria.PERDIDA : EstadoMateria.EN_CURSO;
    }

    public final void setCortes(Double corte1, Double corte2, Double corte3) {
        this.cortes[0] = corte1;
        this.cortes[1] = corte2;
        this.cortes[2] = corte3;
    }

    public Double getCorte(int indice) {
        return this.cortes[indice];
    }

    @Override
    public String getId() {
        return this.id;
    }

    public String getEstudianteId() {
        return this.estudianteId;
    }

    public String getMateria() {
        return this.materia;
    }

    public void setMateria(String materia) {
        this.materia = materia;
    }

    /** Estados posibles de una materia segun sus notas. */
    public enum EstadoMateria {
        EN_CURSO("En curso"),
        APROBADA("Aprobada"),
        REPROBADA("Reprobada"),
        PERDIDA("Ya no alcanza el 3.0");

        private final String etiqueta;

        EstadoMateria(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        public String getEtiqueta() {
            return this.etiqueta;
        }
    }
}
