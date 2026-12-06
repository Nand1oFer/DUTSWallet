package dutswallet.modelo;

public enum Rol {
    ESTUDIANTE("Estudiante"),
    ADMINISTRADOR("Administrador");

    private final String etiqueta;

    private Rol(String string2) {
        this.etiqueta = string2;
    }

    public String getEtiqueta() {
        return this.etiqueta;
    }

    public String toString() {
        return this.etiqueta;
    }
}

