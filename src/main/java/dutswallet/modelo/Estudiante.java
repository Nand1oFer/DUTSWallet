package dutswallet.modelo;

import java.time.LocalDateTime;

/**
 * Estudiante de las UTS: tiene billetera de DUTS, codigo estudiantil,
 * programa academico y semestre (1 a 3).
 */
public class Estudiante
extends Usuario {
    private String codigo;
    private String programa;
    private int semestre;

    public Estudiante(String id, String nombre, String documento, String correo, String telefono, String sal, String hash, LocalDateTime fechaRegistro, String codigo, String programa, int semestre) {
        super(id, nombre, documento, correo, telefono, sal, hash, fechaRegistro);
        this.codigo = codigo;
        this.programa = programa;
        this.semestre = semestre;
    }

    @Override
    public Rol getRol() {
        return Rol.ESTUDIANTE;
    }

    @Override
    public boolean puedeAdministrar() {
        return false;
    }

    @Override
    public String getDescripcion() {
        return this.programa + " · Semestre " + this.semestre;
    }

    public String getCodigo() {
        return this.codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getPrograma() {
        return this.programa;
    }

    public void setPrograma(String programa) {
        this.programa = programa;
    }

    public int getSemestre() {
        return this.semestre;
    }

    public void setSemestre(int semestre) {
        this.semestre = semestre;
    }
}
