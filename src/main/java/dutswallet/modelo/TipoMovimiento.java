package dutswallet.modelo;

public enum TipoMovimiento {
    ABONO("Abono"),
    RECOMPENSA("Recompensa"),
    DESCUENTO("Descuento"),
    TRANSFERENCIA("Transferencia");

    private final String etiqueta;

    private TipoMovimiento(String string2) {
        this.etiqueta = string2;
    }

    public String getEtiqueta() {
        return this.etiqueta;
    }

    public String toString() {
        return this.etiqueta;
    }
}

