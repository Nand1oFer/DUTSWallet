package dutswallet.excepcion;

public class DutsException
extends RuntimeException {
    public DutsException(String string) {
        super(string);
    }

    public DutsException(String string, Throwable throwable) {
        super(string, throwable);
    }
}

