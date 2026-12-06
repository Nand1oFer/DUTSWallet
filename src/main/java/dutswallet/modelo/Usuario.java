package dutswallet.modelo;

import dutswallet.modelo.Identificable;
import dutswallet.modelo.Rol;
import java.time.LocalDateTime;
import java.util.Objects;

public abstract class Usuario
implements Identificable {
    private final String id;
    private String nombre;
    private final String documento;
    private String correo;
    private String telefono;
    private String sal;
    private String hashContrasena;
    private final LocalDateTime fechaRegistro;
    private boolean activo = true;
    private int intentosFallidos;
    private LocalDateTime bloqueadoHasta;

    protected Usuario(String string, String string2, String string3, String string4, String string5, String string6, String string7, LocalDateTime localDateTime) {
        this.id = Objects.requireNonNull(string);
        this.nombre = string2;
        this.documento = string3;
        this.correo = string4;
        this.telefono = string5;
        this.sal = string6;
        this.hashContrasena = string7;
        this.fechaRegistro = localDateTime;
    }

    public abstract Rol getRol();

    public abstract boolean puedeAdministrar();

    public abstract String getDescripcion();

    public boolean estaBloqueado() {
        return this.bloqueadoHasta != null && LocalDateTime.now().isBefore(this.bloqueadoHasta);
    }

    public void registrarIntentoFallido() {
        ++this.intentosFallidos;
    }

    public void bloquearHasta(LocalDateTime localDateTime) {
        this.bloqueadoHasta = localDateTime;
        this.intentosFallidos = 0;
    }

    public void reiniciarIntentos() {
        this.intentosFallidos = 0;
        this.bloqueadoHasta = null;
    }

    public void restaurarSeguridad(int n, LocalDateTime localDateTime) {
        this.intentosFallidos = n;
        this.bloqueadoHasta = localDateTime;
    }

    public void cambiarCredenciales(String string, String string2) {
        this.sal = string;
        this.hashContrasena = string2;
    }

    public String getIniciales() {
        StringBuilder stringBuilder = new StringBuilder();
        for (String string : this.nombre.trim().split("\\s+")) {
            if (string.isEmpty() || stringBuilder.length() >= 2) continue;
            stringBuilder.append(Character.toUpperCase(string.charAt(0)));
        }
        return stringBuilder.toString();
    }

    @Override
    public String getId() {
        return this.id;
    }

    public String getNombre() {
        return this.nombre;
    }

    public void setNombre(String string) {
        this.nombre = string;
    }

    public String getDocumento() {
        return this.documento;
    }

    public String getCorreo() {
        return this.correo;
    }

    public void setCorreo(String string) {
        this.correo = string;
    }

    public String getTelefono() {
        return this.telefono;
    }

    public void setTelefono(String string) {
        this.telefono = string;
    }

    public String getSal() {
        return this.sal;
    }

    public String getHashContrasena() {
        return this.hashContrasena;
    }

    public LocalDateTime getFechaRegistro() {
        return this.fechaRegistro;
    }

    public boolean isActivo() {
        return this.activo;
    }

    public void setActivo(boolean bl) {
        this.activo = bl;
    }

    public int getIntentosFallidos() {
        return this.intentosFallidos;
    }

    public LocalDateTime getBloqueadoHasta() {
        return this.bloqueadoHasta;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean equals(Object object) {
        if (!(object instanceof Usuario)) return false;
        Usuario usuario = (Usuario)object;
        if (!this.id.equals(usuario.id)) return false;
        return true;
    }

    public int hashCode() {
        return this.id.hashCode();
    }

    public String toString() {
        return this.nombre + " (" + this.documento + ")";
    }
}

