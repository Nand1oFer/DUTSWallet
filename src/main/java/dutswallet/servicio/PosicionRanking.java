package dutswallet.servicio;

import dutswallet.modelo.Estudiante;

public record PosicionRanking(int puesto, Estudiante estudiante, long saldo) {
    public double progreso() {
        return Math.min(1.0, (double)Math.max(0L, this.saldo) / 70000.0);
    }
}

