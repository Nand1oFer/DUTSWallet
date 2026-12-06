package dutswallet.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Formato {
    private static final Locale COLOMBIA = Locale.forLanguageTag("es-CO");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MMMM 'de' yyyy", COLOMBIA);
    private static final DateTimeFormatter MES_CORTO = DateTimeFormatter.ofPattern("MMM yy", COLOMBIA);

    private Formato() {
    }

    public static String duts(long l) {
        return Formato.numero(l) + " DUTS";
    }

    public static String numero(long l) {
        return String.format(COLOMBIA, "%,d", l);
    }

    public static String conSigno(long l) {
        return (l > 0L ? "+" : "") + Formato.numero(l);
    }

    public static String decimal(double d) {
        return String.format(COLOMBIA, "%,.1f", d);
    }

    public static String porcentaje(double d) {
        return Math.round(d * 100.0) + " %";
    }

    public static String fecha(LocalDate localDate) {
        return localDate.format(FECHA);
    }

    public static String fechaHora(LocalDateTime localDateTime) {
        return localDateTime.format(FECHA_HORA);
    }

    public static String rango(LocalDate localDate, LocalDate localDate2) {
        return localDate.equals(localDate2) ? Formato.fecha(localDate) : Formato.fecha(localDate) + " al " + Formato.fecha(localDate2);
    }

    public static String mes(YearMonth yearMonth) {
        return yearMonth.format(MES);
    }

    public static String mesCorto(YearMonth yearMonth) {
        return yearMonth.format(MES_CORTO).replace(".", "");
    }
}

