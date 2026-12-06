package dutswallet.excepcion;

import dutswallet.excepcion.DutsException;

public class PersistenciaException
extends DutsException {
    public PersistenciaException(String string, Throwable throwable) {
        super(string, throwable);
    }
}

