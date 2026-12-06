package dutswallet.modelo;

import dutswallet.modelo.Movimiento;
import dutswallet.modelo.TipoMovimiento;
import java.time.LocalDateTime;

public class Abono
extends Movimiento {
    public Abono(String string, String string2, long l, String string3, LocalDateTime localDateTime) {
        super(string, string2, l, string3, localDateTime);
    }

    @Override
    public TipoMovimiento getTipo() {
        return TipoMovimiento.ABONO;
    }

    @Override
    public long efectoPara(String string) {
        return this.involucraA(string) ? this.getMonto() : 0L;
    }
}

