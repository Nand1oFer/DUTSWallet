package dutswallet.modelo;

import dutswallet.modelo.Rol;
import dutswallet.modelo.Usuario;
import java.time.LocalDateTime;

public class Administrador
extends Usuario {
    private String dependencia;

    public Administrador(String string, String string2, String string3, String string4, String string5, String string6, String string7, LocalDateTime localDateTime, String string8) {
        super(string, string2, string3, string4, string5, string6, string7, localDateTime);
        this.dependencia = string8;
    }

    @Override
    public Rol getRol() {
        return Rol.ADMINISTRADOR;
    }

    @Override
    public boolean puedeAdministrar() {
        return true;
    }

    @Override
    public String getDescripcion() {
        return "Administrador \u00b7 " + this.dependencia;
    }

    public String getDependencia() {
        return this.dependencia;
    }

    public void setDependencia(String string) {
        this.dependencia = string;
    }
}

