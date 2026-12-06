package dutswallet.servicio;

import dutswallet.modelo.Periodo;

public record PromedioPeriodo(Periodo periodo, long cantidadPeriodos, long totalIngresos, long totalEgresos) {
    public double promedioIngresos() {
        return (double)this.totalIngresos / (double)this.cantidadPeriodos;
    }

    public double promedioEgresos() {
        return (double)this.totalEgresos / (double)this.cantidadPeriodos;
    }

    public double promedioNeto() {
        return (double)(this.totalIngresos - this.totalEgresos) / (double)this.cantidadPeriodos;
    }
}

