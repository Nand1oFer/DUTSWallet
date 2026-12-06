package dutswallet.modelo;

import dutswallet.modelo.Movimiento;
import dutswallet.modelo.TipoMovimiento;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class Transferencia
extends Movimiento {
    private final String destinoId;

    public Transferencia(String string, String string2, String string3, long l, String string4, LocalDateTime localDateTime) {
        super(string, string2, l, string4, localDateTime);
        this.destinoId = Objects.requireNonNull(string3);
    }

    @Override
    public TipoMovimiento getTipo() {
        return TipoMovimiento.TRANSFERENCIA;
    }

    @Override
    public long efectoPara(String string) {
        if (this.getOrigenId().equals(string)) {
            return -this.getMonto();
        }
        return this.destinoId.equals(string) ? this.getMonto() : 0L;
    }

    @Override
    public boolean involucraA(String string) {
        return this.getOrigenId().equals(string) || this.destinoId.equals(string);
    }

    @Override
    public List<String> getUsuariosInvolucrados() {
        return List.of(this.getOrigenId(), this.destinoId);
    }

    @Override
    public String etiquetaPara(String string) {
        if (this.destinoId.equals(string)) {
            return "Transferencia recibida";
        }
        return this.getOrigenId().equals(string) ? "Transferencia enviada" : "Transferencia";
    }

    @Override
    public String getContraparteDe(String string) {
        return this.destinoId.equals(string) ? this.getOrigenId() : this.destinoId;
    }

    public String getOrigenId() {
        return this.getUsuarioId();
    }

    public String getDestinoId() {
        return this.destinoId;
    }
}

