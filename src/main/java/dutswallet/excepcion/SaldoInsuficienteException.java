package dutswallet.excepcion;

import dutswallet.excepcion.DutsException;
import dutswallet.util.Formato;

public class SaldoInsuficienteException
extends DutsException {
    private final long saldoDisponible;
    private final long montoRequerido;

    public SaldoInsuficienteException(long l, long l2) {
        super("Saldo insuficiente: se requieren " + Formato.duts(l2) + " y el saldo disponible es de " + Formato.duts(l) + ".");
        this.saldoDisponible = l;
        this.montoRequerido = l2;
    }

    public long getSaldoDisponible() {
        return this.saldoDisponible;
    }

    public long getMontoRequerido() {
        return this.montoRequerido;
    }
}

