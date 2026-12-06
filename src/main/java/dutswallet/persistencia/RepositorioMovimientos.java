package dutswallet.persistencia;

import dutswallet.modelo.Abono;
import dutswallet.modelo.Descuento;
import dutswallet.modelo.Movimiento;
import dutswallet.modelo.Recompensa;
import dutswallet.modelo.TipoMovimiento;
import dutswallet.modelo.Transferencia;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

/** Tabla "movimientos": abonos, descuentos, recompensas y transferencias (polimorfismo). */
public class RepositorioMovimientos
extends RepositorioBD<Movimiento> {

    @Override
    protected String tabla() {
        return "movimientos";
    }

    @Override
    protected String[] columnas() {
        return new String[]{"id", "tipo", "usuario_id", "monto", "concepto", "fecha", "referencia"};
    }

    @Override
    protected Object[] aValores(Movimiento movimiento) {
        String referencia = null;
        if (movimiento instanceof Transferencia transferencia) {
            referencia = transferencia.getDestinoId();
        } else if (movimiento instanceof Recompensa recompensa) {
            referencia = recompensa.getNovedadId();
        }
        return new Object[]{movimiento.getId(), movimiento.getTipo().name(), movimiento.getUsuarioId(), movimiento.getMonto(), movimiento.getConcepto(), movimiento.getFecha(), referencia};
    }

    @Override
    protected Movimiento desdeFila(ResultSet fila) throws SQLException {
        return crear(TipoMovimiento.valueOf(fila.getString("tipo")), fila.getString("id"), fila.getString("usuario_id"), fila.getLong("monto"), fila.getString("concepto"), fila.getObject("fecha", LocalDateTime.class), fila.getString("referencia"));
    }

    @Override
    protected Movimiento desdeCampos(String[] campos) {
        return crear(TipoMovimiento.valueOf(campos[0]), campos[1], campos[2], Long.parseLong(campos[3]), campos[4], LocalDateTime.parse(campos[5]), campos[6]);
    }

    private static Movimiento crear(TipoMovimiento tipo, String id, String usuarioId, long monto, String concepto, LocalDateTime fecha, String referencia) {
        return switch (tipo) {
            case ABONO -> new Abono(id, usuarioId, monto, concepto, fecha);
            case RECOMPENSA -> new Recompensa(id, usuarioId, monto, concepto, fecha, referencia);
            case DESCUENTO -> new Descuento(id, usuarioId, monto, concepto, fecha);
            case TRANSFERENCIA -> new Transferencia(id, usuarioId, referencia, monto, concepto, fecha);
        };
    }
}
