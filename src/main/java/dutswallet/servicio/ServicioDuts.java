package dutswallet.servicio;

import dutswallet.excepcion.PersistenciaException;
import dutswallet.excepcion.SaldoInsuficienteException;
import dutswallet.excepcion.ValidacionException;
import dutswallet.modelo.Abono;
import dutswallet.modelo.Descuento;
import dutswallet.modelo.Estudiante;
import dutswallet.modelo.Movimiento;
import dutswallet.modelo.Periodo;
import dutswallet.modelo.Recompensa;
import dutswallet.modelo.Transferencia;
import dutswallet.modelo.Usuario;
import dutswallet.persistencia.RepositorioMovimientos;
import dutswallet.persistencia.RepositorioUsuarios;
import dutswallet.servicio.PosicionRanking;
import dutswallet.servicio.PromedioPeriodo;
import dutswallet.util.Bitacora;
import dutswallet.util.Formato;
import dutswallet.util.Ids;
import dutswallet.util.Rutas;
import dutswallet.util.Validador;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ServicioDuts {
    public static final long META_GRADUACION = 70000L;
    public static final long BONO_BIENVENIDA = 1000L;
    public static final long MONTO_MAXIMO = 1000000L;
    private static final int LONGITUD_CONCEPTO = 80;
    private final RepositorioMovimientos movimientos;
    private final RepositorioUsuarios usuarios;

    public ServicioDuts(RepositorioMovimientos repositorioMovimientos, RepositorioUsuarios repositorioUsuarios) {
        this.movimientos = repositorioMovimientos;
        this.usuarios = repositorioUsuarios;
    }

    public long saldoDe(String string) {
        long l = 0L;
        for (Movimiento movimiento : this.movimientos.listar()) {
            l += movimiento.efectoPara(string);
        }
        return l;
    }

    public List<Movimiento> movimientosDe(String string) {
        ArrayList<Movimiento> arrayList = new ArrayList<Movimiento>(this.movimientos.listar());
        arrayList.removeIf(movimiento -> !movimiento.involucraA(string));
        return ServicioDuts.recientesPrimero(arrayList);
    }

    public List<Movimiento> listarMovimientos() {
        return ServicioDuts.recientesPrimero(new ArrayList<Movimiento>(this.movimientos.listar()));
    }

    public double progresoMeta(String string) {
        return Math.min(1.0, (double)Math.max(0L, this.saldoDe(string)) / 70000.0);
    }

    public long faltanteMeta(String string) {
        return Math.max(0L, 70000L - this.saldoDe(string));
    }

    public String nombreDe(String string) {
        return this.usuarios.buscarPorId(string).map(Usuario::getNombre).orElse("Cuenta inexistente");
    }

    public String detalleDe(Movimiento movimiento, String string) {
        String string2 = movimiento.etiquetaPara(string);
        String string3 = movimiento.getContraparteDe(string);
        return string3 == null ? string2 : string2 + ": " + this.nombreDe(string3);
    }

    public Transferencia transferir(Usuario usuario, String string, long l, String string2) {
        if (!(usuario instanceof Estudiante)) {
            throw new ValidacionException("Solo los estudiantes pueden transferir DUTS.");
        }
        String string3 = Validador.requerido(string, "Destinatario");
        Usuario usuario2 = this.usuarios.buscarPorIdentificador(string3).orElseThrow(() -> new ValidacionException("No hay ning\u00fan usuario registrado con el correo, documento o c\u00f3digo \"" + string3 + "\"."));
        if (usuario2.equals(usuario)) {
            throw new ValidacionException("No puede transferirse DUTS a su propia cuenta.");
        }
        if (!(usuario2 instanceof Estudiante) || !usuario2.isActivo()) {
            throw new ValidacionException("El destinatario no tiene una billetera de estudiante activa.");
        }
        ServicioDuts.validarMonto(l);
        long l2 = this.saldoDe(usuario.getId());
        if (l > l2) {
            Bitacora.advertencia("Transferencia rechazada por saldo insuficiente: " + usuario.getCorreo());
            throw new SaldoInsuficienteException(l2, l);
        }
        String string4 = string2 == null || string2.isBlank() ? "Transferencia a " + usuario2.getNombre() : Validador.texto(string2, "Concepto", 80);
        Transferencia transferencia = new Transferencia(Ids.nuevo("MOV"), usuario.getId(), usuario2.getId(), l, string4, ServicioDuts.ahora());
        this.movimientos.guardar(transferencia);
        Bitacora.info("Transferencia de " + Formato.duts(l) + ": " + usuario.getCorreo() + " -> " + usuario2.getCorreo());
        return transferencia;
    }

    public Abono abonar(String string, long l, String string2) {
        Estudiante estudiante = this.estudiante(string);
        ServicioDuts.validarMonto(l);
        Abono abono = new Abono(Ids.nuevo("MOV"), estudiante.getId(), l, Validador.texto(string2, "Concepto", 80), ServicioDuts.ahora());
        this.movimientos.guardar(abono);
        Bitacora.info("Abono de " + Formato.duts(l) + " a " + estudiante.getCorreo());
        return abono;
    }

    public Recompensa recompensar(String string, long l, String string2, String string3) {
        Estudiante estudiante = this.estudiante(string);
        ServicioDuts.validarMonto(l);
        Recompensa recompensa = new Recompensa(Ids.nuevo("MOV"), estudiante.getId(), l, Validador.texto(string2, "Concepto", 80), ServicioDuts.ahora(), string3);
        this.movimientos.guardar(recompensa);
        Bitacora.info("Recompensa de " + Formato.duts(l) + " a " + estudiante.getCorreo());
        return recompensa;
    }

    public Descuento descontar(String string, long l, String string2) {
        Estudiante estudiante = this.estudiante(string);
        ServicioDuts.validarMonto(l);
        String string3 = Validador.texto(string2, "Concepto", 80);
        long l2 = this.saldoDe(estudiante.getId());
        if (l > l2) {
            throw new SaldoInsuficienteException(l2, l);
        }
        Descuento descuento = new Descuento(Ids.nuevo("MOV"), estudiante.getId(), l, string3, ServicioDuts.ahora());
        this.movimientos.guardar(descuento);
        Bitacora.info("Descuento de " + Formato.duts(l) + " a " + estudiante.getCorreo());
        return descuento;
    }

    public void actualizarMovimiento(String string, long l, String string2) {
        Movimiento movimiento = this.movimiento(string);
        ServicioDuts.validarMonto(l);
        String string3 = Validador.texto(string2, "Concepto", 80);
        for (String string4 : movimiento.getUsuariosInvolucrados()) {
            long l2 = movimiento.efectoPara(string4);
            long l3 = (long)Long.signum(l2) * l;
            this.exigirSaldoNoNegativo(string4, this.saldoDe(string4) - l2 + l3, "modificar");
        }
        movimiento.setMonto(l);
        movimiento.setConcepto(string3);
        this.movimientos.guardar(movimiento);
        Bitacora.info("Movimiento " + string + " actualizado a " + Formato.duts(l));
    }

    public void eliminarMovimiento(String string) {
        Movimiento movimiento = this.movimiento(string);
        for (String string2 : movimiento.getUsuariosInvolucrados()) {
            this.exigirSaldoNoNegativo(string2, this.saldoDe(string2) - movimiento.efectoPara(string2), "eliminar");
        }
        this.movimientos.eliminar(string);
        Bitacora.info("Movimiento " + string + " eliminado (" + Formato.duts(movimiento.getMonto()) + ")");
    }

    public List<PromedioPeriodo> promediosDe(Usuario usuario) {
        String string = usuario.getId();
        LocalDate localDate = usuario.getFechaRegistro().toLocalDate();
        long l = 0L;
        long l2 = 0L;
        for (Movimiento object2 : this.movimientosDe(string)) {
            LocalDate localDate2;
            long l3 = object2.efectoPara(string);
            if (l3 > 0L) {
                l += l3;
            } else {
                l2 -= l3;
            }
            if (!(localDate2 = object2.getFecha().toLocalDate()).isBefore(localDate)) continue;
            localDate = localDate2;
        }
        LocalDate localDate3 = LocalDate.now();
        ArrayList<PromedioPeriodo> arrayList = new ArrayList<PromedioPeriodo>();
        for (Periodo periodo : Periodo.values()) {
            arrayList.add(new PromedioPeriodo(periodo, periodo.periodosEntre(localDate, localDate3), l, l2));
        }
        return arrayList;
    }

    public Map<YearMonth, long[]> serieMensual(String string, int n) {
        LinkedHashMap<YearMonth, long[]> linkedHashMap = new LinkedHashMap<YearMonth, long[]>();
        YearMonth yearMonth = YearMonth.now();
        for (int i = n - 1; i >= 0; --i) {
            linkedHashMap.put(yearMonth.minusMonths(i), new long[2]);
        }
        for (Movimiento movimiento : this.movimientosDe(string)) {
            long[] lArray = (long[])linkedHashMap.get(YearMonth.from(movimiento.getFecha()));
            if (lArray == null) continue;
            long l = movimiento.efectoPara(string);
            if (l > 0L) {
                lArray[0] = lArray[0] + l;
                continue;
            }
            lArray[1] = lArray[1] - l;
        }
        return linkedHashMap;
    }

    /**
     * Calendario de DUTS: para cada dia del rango devuelve {ingresos, egresos}
     * del usuario. Se usa un TreeMap (arbol ordenado por fecha).
     */
    public java.util.TreeMap<LocalDate, long[]> gananciasPorDia(String usuarioId, LocalDate desde, LocalDate hasta) {
        java.util.TreeMap<LocalDate, long[]> dias = new java.util.TreeMap<LocalDate, long[]>();
        for (LocalDate dia = desde; !dia.isAfter(hasta); dia = dia.plusDays(1L)) {
            dias.put(dia, new long[2]);
        }
        for (Movimiento movimiento : this.movimientosDe(usuarioId)) {
            long[] valores = dias.get(movimiento.getFecha().toLocalDate());
            if (valores == null) continue;
            long efecto = movimiento.efectoPara(usuarioId);
            if (efecto > 0L) {
                valores[0] += efecto;
            } else {
                valores[1] -= efecto;
            }
        }
        return dias;
    }

    public double promedioMensualNeto(Usuario usuario) {
        return this.promediosDe(usuario).stream().filter(promedioPeriodo -> promedioPeriodo.periodo() == Periodo.MES).mapToDouble(PromedioPeriodo::promedioNeto).findFirst().orElse(0.0);
    }

    public Optional<YearMonth> mesEstimadoMeta(Usuario usuario) {
        long l = this.faltanteMeta(usuario.getId());
        double d = this.promedioMensualNeto(usuario);
        if (l == 0L || d <= 0.0) {
            return Optional.empty();
        }
        return Optional.of(YearMonth.now().plusMonths((long)Math.ceil((double)l / d)));
    }

    public String proyeccionMeta(Usuario usuario) {
        if (this.faltanteMeta(usuario.getId()) == 0L) {
            return "\u00a1Meta de graduaci\u00f3n alcanzada!";
        }
        return this.mesEstimadoMeta(usuario).map(yearMonth -> {
            long l = YearMonth.now().until((Temporal)yearMonth, ChronoUnit.MONTHS);
            return "A este ritmo alcanzar\u00edas la meta en " + Formato.mes(yearMonth) + " (" + l + (l == 1L ? " mes)." : " meses).");
        }).orElse("A\u00fan no hay ingresos suficientes para proyectar la meta.");
    }

    public List<PosicionRanking> ranking() {
        Map<String, Long> map = this.saldosPorCuenta();
        ArrayList<Estudiante> arrayList = new ArrayList<Estudiante>(this.usuarios.listarEstudiantes());
        arrayList.removeIf(estudiante -> !estudiante.isActivo());
        arrayList.sort(Comparator.<Estudiante>comparingLong(estudiante -> map.getOrDefault(estudiante.getId(), 0L)).reversed().thenComparing(Usuario::getNombre));
        ArrayList<PosicionRanking> arrayList2 = new ArrayList<PosicionRanking>();
        for (Estudiante estudiante2 : arrayList) {
            arrayList2.add(new PosicionRanking(arrayList2.size() + 1, estudiante2, map.getOrDefault(estudiante2.getId(), 0L)));
        }
        return arrayList2;
    }

    public Map<String, Long> saldosPorCuenta() {
        HashMap<String, Long> hashMap = new HashMap<String, Long>();
        for (Movimiento movimiento : this.movimientos.listar()) {
            for (String string : movimiento.getUsuariosInvolucrados()) {
                hashMap.merge(string, movimiento.efectoPara(string), Long::sum);
            }
        }
        return hashMap;
    }

    public void exportarExtracto(Usuario usuario, Path path) {
        String string = usuario.getId();
        ArrayList<Movimiento> arrayList = new ArrayList<Movimiento>(this.movimientosDe(string));
        Collections.reverse(arrayList);
        ArrayList<String> arrayList2 = new ArrayList<String>();
        arrayList2.add("\ufeffExtracto de DUTS;" + ServicioDuts.celda(usuario.getNombre()) + ";Documento " + usuario.getDocumento());
        arrayList2.add("Fecha;Movimiento;Concepto;Valor;Saldo");
        long l = 0L;
        for (Movimiento movimiento : arrayList) {
            long l2 = movimiento.efectoPara(string);
            arrayList2.add(String.join((CharSequence)";", Formato.fechaHora(movimiento.getFecha()), ServicioDuts.celda(this.detalleDe(movimiento, string)), ServicioDuts.celda(movimiento.getConcepto()), String.valueOf(l2), String.valueOf(l += l2)));
        }
        try {
            Files.write(path, arrayList2, StandardCharsets.UTF_8, new OpenOption[0]);
        }
        catch (IOException iOException) {
            throw new PersistenciaException("No fue posible escribir el archivo " + String.valueOf(path.getFileName()) + ".", iOException);
        }
        Bitacora.info("Extracto exportado para " + usuario.getCorreo() + ": " + String.valueOf(path.getFileName()));
    }

    /**
     * Funcionalidad 4: genera el comprobante de una transferencia en un archivo
     * de texto dentro de datos/comprobantes y devuelve su ruta.
     */
    public Path generarComprobante(Transferencia transferencia) {
        Usuario origen = this.usuarios.buscarPorId(transferencia.getUsuarioId()).orElse(null);
        Usuario destino = this.usuarios.buscarPorId(transferencia.getDestinoId()).orElse(null);
        String linea = "=".repeat(52);
        List<String> texto = new ArrayList<String>();
        texto.add(linea);
        texto.add("          DUTS WALLET - COMPROBANTE DE TRANSFERENCIA");
        texto.add("          Unidades Tecnológicas de Santander");
        texto.add(linea);
        texto.add("Número de comprobante : " + transferencia.getId());
        texto.add("Fecha y hora          : " + Formato.fechaHora(transferencia.getFecha()));
        texto.add("");
        texto.add("ORIGEN");
        texto.add("  Nombre              : " + (origen == null ? "Cuenta inexistente" : origen.getNombre()));
        texto.add("  Código estudiantil  : " + ServicioDuts.codigoDe(origen));
        texto.add("  Correo              : " + (origen == null ? "" : origen.getCorreo()));
        texto.add("");
        texto.add("DESTINO");
        texto.add("  Nombre              : " + (destino == null ? "Cuenta inexistente" : destino.getNombre()));
        texto.add("  Código estudiantil  : " + ServicioDuts.codigoDe(destino));
        texto.add("  Correo              : " + (destino == null ? "" : destino.getCorreo()));
        texto.add("");
        texto.add("Valor transferido     : " + Formato.duts(transferencia.getMonto()));
        texto.add("Concepto              : " + transferencia.getConcepto());
        texto.add(linea);
        texto.add("Transferencia inmediata y sin costo. Conserve este comprobante.");
        Path archivo = Rutas.COMPROBANTES.resolve("Comprobante_" + transferencia.getId() + ".txt");
        try {
            Files.createDirectories(Rutas.COMPROBANTES);
            Files.write(archivo, texto, StandardCharsets.UTF_8);
        } catch (IOException iOException) {
            throw new PersistenciaException("No fue posible guardar el comprobante.", iOException);
        }
        Bitacora.info("Comprobante generado: " + archivo.getFileName());
        return archivo;
    }

    private static String codigoDe(Usuario usuario) {
        return usuario instanceof Estudiante estudiante && estudiante.getCodigo() != null ? estudiante.getCodigo() : "No aplica";
    }

    private static List<Movimiento> recientesPrimero(List<Movimiento> list) {
        Collections.reverse(list);
        Collections.sort(list);
        return list;
    }

    private static String celda(String string) {
        return string.replace(';', ',').replace('\n', ' ');
    }

    private static LocalDateTime ahora() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    private static void validarMonto(long l) {
        if (l <= 0L) {
            throw new ValidacionException("El monto debe ser mayor que cero.");
        }
        if (l > 1000000L) {
            throw new ValidacionException("El monto m\u00e1ximo por operaci\u00f3n es de " + Formato.duts(1000000L) + ".");
        }
    }

    private void exigirSaldoNoNegativo(String string, long l, String string2) {
        if (l < 0L) {
            throw new ValidacionException("No se puede " + string2 + " el movimiento: la cuenta de " + this.nombreDe(string) + " quedar\u00eda con saldo negativo (" + Formato.duts(l) + ").");
        }
    }

    private Movimiento movimiento(String string) {
        Optional<Movimiento> optional = this.movimientos.buscarPorId(string);
        return optional.orElseThrow(() -> new ValidacionException("El movimiento ya no existe."));
    }

    private Estudiante estudiante(String string) {
        if (string != null && this.usuarios.buscarPorId(string).orElse(null) instanceof Estudiante estudiante) {
            return estudiante;
        }
        throw new ValidacionException("Seleccione un estudiante registrado.");
    }
}

