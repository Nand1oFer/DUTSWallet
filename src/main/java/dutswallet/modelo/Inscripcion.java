package dutswallet.modelo;

import dutswallet.modelo.EstadoInscripcion;
import dutswallet.modelo.Identificable;
import java.time.LocalDateTime;
import java.util.Objects;

public class Inscripcion
implements Identificable {
    private final String id;
    private final String novedadId;
    private final String estudianteId;
    private LocalDateTime fecha;
    private EstadoInscripcion estado;

    public Inscripcion(String string, String string2, String string3, LocalDateTime localDateTime, EstadoInscripcion estadoInscripcion) {
        this.id = Objects.requireNonNull(string);
        this.novedadId = Objects.requireNonNull(string2);
        this.estudianteId = Objects.requireNonNull(string3);
        this.fecha = localDateTime;
        this.estado = estadoInscripcion;
    }

    public boolean estaVigente() {
        return this.estado != EstadoInscripcion.CANCELADA;
    }

    public void cancelar() {
        this.estado = EstadoInscripcion.CANCELADA;
    }

    public void completar() {
        this.estado = EstadoInscripcion.COMPLETADA;
    }

    public void reactivar(LocalDateTime localDateTime) {
        this.estado = EstadoInscripcion.INSCRITO;
        this.fecha = localDateTime;
    }

    @Override
    public String getId() {
        return this.id;
    }

    public String getNovedadId() {
        return this.novedadId;
    }

    public String getEstudianteId() {
        return this.estudianteId;
    }

    public LocalDateTime getFecha() {
        return this.fecha;
    }

    public EstadoInscripcion getEstado() {
        return this.estado;
    }
}

