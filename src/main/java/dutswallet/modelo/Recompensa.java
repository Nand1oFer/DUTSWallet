package dutswallet.modelo;

import dutswallet.modelo.Abono;
import dutswallet.modelo.TipoMovimiento;
import java.time.LocalDateTime;

public class Recompensa
extends Abono {
    private final String novedadId;

    public Recompensa(String string, String string2, long l, String string3, LocalDateTime localDateTime, String string4) {
        super(string, string2, l, string3, localDateTime);
        this.novedadId = string4;
    }

    @Override
    public TipoMovimiento getTipo() {
        return TipoMovimiento.RECOMPENSA;
    }

    public String getNovedadId() {
        return this.novedadId;
    }
}

