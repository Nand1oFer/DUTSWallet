package dutswallet.modelo;

import dutswallet.excepcion.ValidacionException;
import dutswallet.modelo.Identificable;
import java.time.LocalDate;
import java.util.Objects;

public class Novedad
implements Identificable {
    private final String id;
    private String titulo;
    private String descripcion;
    private String lugar;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private long recompensaDuts;
    private String condiciones;
    private int cupoMaximo;
    private boolean activa;

    public Novedad(String string, String string2, String string3, String string4, LocalDate localDate, LocalDate localDate2, long l, String string5, int n, boolean bl) {
        this.id = Objects.requireNonNull(string);
        this.titulo = string2;
        this.descripcion = string3;
        this.lugar = string4;
        this.setFechas(localDate, localDate2);
        this.setRecompensaDuts(l);
        this.condiciones = string5;
        this.setCupoMaximo(n);
        this.activa = bl;
    }

    public boolean otorgaDuts() {
        return this.recompensaDuts > 0L;
    }

    public boolean haFinalizado() {
        return this.fechaFin.isBefore(LocalDate.now());
    }

    public boolean tieneCupoLimitado() {
        return this.cupoMaximo > 0;
    }

    public boolean admiteInscripciones() {
        return this.activa && !this.haFinalizado();
    }

    public final void setFechas(LocalDate localDate, LocalDate localDate2) {
        if (localDate == null || localDate2 == null) {
            throw new ValidacionException("La novedad debe tener fecha de inicio y de finalizaci\u00f3n.");
        }
        if (localDate2.isBefore(localDate)) {
            throw new ValidacionException("La fecha de finalizaci\u00f3n no puede ser anterior a la de inicio.");
        }
        this.fechaInicio = localDate;
        this.fechaFin = localDate2;
    }

    public final void setRecompensaDuts(long l) {
        if (l < 0L) {
            throw new ValidacionException("La recompensa en DUTS no puede ser negativa.");
        }
        this.recompensaDuts = l;
    }

    public final void setCupoMaximo(int n) {
        if (n < 0) {
            throw new ValidacionException("El cupo no puede ser negativo.");
        }
        this.cupoMaximo = n;
    }

    @Override
    public String getId() {
        return this.id;
    }

    public String getTitulo() {
        return this.titulo;
    }

    public void setTitulo(String string) {
        this.titulo = string;
    }

    public String getDescripcion() {
        return this.descripcion;
    }

    public void setDescripcion(String string) {
        this.descripcion = string;
    }

    public String getLugar() {
        return this.lugar;
    }

    public void setLugar(String string) {
        this.lugar = string;
    }

    public LocalDate getFechaInicio() {
        return this.fechaInicio;
    }

    public LocalDate getFechaFin() {
        return this.fechaFin;
    }

    public long getRecompensaDuts() {
        return this.recompensaDuts;
    }

    public String getCondiciones() {
        return this.condiciones;
    }

    public void setCondiciones(String string) {
        this.condiciones = string;
    }

    public int getCupoMaximo() {
        return this.cupoMaximo;
    }

    public boolean isActiva() {
        return this.activa;
    }

    public void setActiva(boolean bl) {
        this.activa = bl;
    }

    public String toString() {
        return this.titulo;
    }
}

