package dutswallet.modelo;

public enum EstadoInscripcion {
    INSCRITO("Inscrito"),
    CANCELADA("Cancelada"),
    COMPLETADA("Asistencia confirmada");

    private final String etiqueta;

    private EstadoInscripcion(String string2) {
        this.etiqueta = string2;
    }

    public String getEtiqueta() {
        return this.etiqueta;
    }

    public String toString() {
        return this.etiqueta;
    }
}

