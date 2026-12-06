package dutswallet.modelo;

import dutswallet.excepcion.ValidacionException;
import dutswallet.modelo.Identificable;
import dutswallet.modelo.TipoMovimiento;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public abstract class Movimiento
implements Identificable,
Comparable<Movimiento> {
    private final String id;
    private final String usuarioId;
    private long monto;
    private String concepto;
    private final LocalDateTime fecha;

    protected Movimiento(String string, String string2, long l, String string3, LocalDateTime localDateTime) {
        this.id = Objects.requireNonNull(string);
        this.usuarioId = Objects.requireNonNull(string2);
        this.fecha = Objects.requireNonNull(localDateTime);
        this.setMonto(l);
        this.setConcepto(string3);
    }

    public abstract TipoMovimiento getTipo();

    public abstract long efectoPara(String var1);

    public boolean involucraA(String string) {
        return this.usuarioId.equals(string);
    }

    public List<String> getUsuariosInvolucrados() {
        return List.of(this.usuarioId);
    }

    public String etiquetaPara(String string) {
        return this.getTipo().getEtiqueta();
    }

    public String getContraparteDe(String string) {
        return null;
    }

    @Override
    public final String getId() {
        return this.id;
    }

    public final String getUsuarioId() {
        return this.usuarioId;
    }

    public final long getMonto() {
        return this.monto;
    }

    public final void setMonto(long l) {
        if (l <= 0L) {
            throw new ValidacionException("El monto debe ser mayor que cero.");
        }
        this.monto = l;
    }

    public final String getConcepto() {
        return this.concepto;
    }

    public final void setConcepto(String string) {
        this.concepto = string == null ? "" : string.trim();
    }

    public final LocalDateTime getFecha() {
        return this.fecha;
    }

    @Override
    public int compareTo(Movimiento movimiento) {
        return movimiento.fecha.compareTo(this.fecha);
    }
}

