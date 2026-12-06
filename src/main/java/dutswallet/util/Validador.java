package dutswallet.util;

import dutswallet.excepcion.ValidacionException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.regex.Pattern;

public final class Validador {
    public static final int LONGITUD_MINIMA_CONTRASENA = 8;
    public static final String FORMATO_FECHA = "dd/mm/aaaa";
    private static final Pattern NOMBRE = Pattern.compile("[\\p{L} .'-]{3,60}");
    private static final Pattern DOCUMENTO = Pattern.compile("\\d{6,12}");
    private static final Pattern TELEFONO = Pattern.compile("\\d{10}");
    private static final Pattern CORREO = Pattern.compile("[a-z0-9._%+-]+@([a-z0-9-]+\\.)*uts\\.edu\\.co");
    private static final Pattern ENTERO = Pattern.compile("\\d{1,9}");
    private static final Pattern ENTERO_CON_PUNTOS = Pattern.compile("\\d{1,3}(\\.\\d{3})+");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Validador() {
    }

    public static String requerido(String string, String string2) {
        if (string == null || string.isBlank()) {
            throw new ValidacionException("El campo \"" + string2 + "\" es obligatorio.");
        }
        return string.trim();
    }

    public static String texto(String string, String string2, int n) {
        String string3 = Validador.requerido(string, string2);
        if (string3.length() > n) {
            throw new ValidacionException("El campo \"" + string2 + "\" admite m\u00e1ximo " + n + " caracteres.");
        }
        return string3;
    }

    public static String nombre(String string) {
        String string2 = Validador.requerido(string, "Nombre completo").replaceAll("\\s+", " ");
        if (!NOMBRE.matcher(string2).matches()) {
            throw new ValidacionException("El nombre debe tener entre 3 y 60 letras, sin n\u00fameros ni s\u00edmbolos.");
        }
        return string2;
    }

    public static String documento(String string) {
        String string2 = Validador.requerido(string, "Documento");
        if (!DOCUMENTO.matcher(string2).matches()) {
            throw new ValidacionException("El documento debe tener entre 6 y 12 d\u00edgitos, sin puntos ni espacios.");
        }
        return string2;
    }

    public static String codigo(String string) {
        String string2 = Validador.requerido(string, "Código estudiantil").replace(" ", "");
        if (!DOCUMENTO.matcher(string2).matches()) {
            throw new ValidacionException("El código estudiantil debe tener entre 6 y 12 dígitos.");
        }
        return string2;
    }

    /** Quita las tildes para que las busquedas no dependan de ellas. */
    public static String sinTildes(String texto) {
        return java.text.Normalizer.normalize(texto, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    public static String correo(String string) {
        String string2 = Validador.requerido(string, "Correo institucional").toLowerCase(Locale.ROOT);
        if (!CORREO.matcher(string2).matches()) {
            throw new ValidacionException("Ingrese un correo institucional v\u00e1lido, por ejemplo nombre@uts.edu.co.");
        }
        return string2;
    }

    public static String telefono(String string) {
        String string2 = Validador.requerido(string, "Tel\u00e9fono").replace(" ", "");
        if (!TELEFONO.matcher(string2).matches()) {
            throw new ValidacionException("El tel\u00e9fono debe tener 10 d\u00edgitos.");
        }
        return string2;
    }

    public static void contrasena(char[] cArray) {
        if (cArray == null || cArray.length < 8) {
            throw new ValidacionException("La contrase\u00f1a debe tener al menos 8 caracteres.");
        }
        boolean bl = false;
        boolean bl2 = false;
        for (char c : cArray) {
            bl |= Character.isLetter(c);
            bl2 |= Character.isDigit(c);
        }
        if (!bl || !bl2) {
            throw new ValidacionException("La contrase\u00f1a debe combinar letras y n\u00fameros.");
        }
    }

    public static long monto(String string, String string2) {
        long l = Validador.enteroNoNegativo(string, string2);
        if (l == 0L) {
            throw new ValidacionException("\"" + string2 + "\" debe ser mayor que cero.");
        }
        return l;
    }

    public static long enteroNoNegativo(String string, String string2) {
        String string3 = Validador.requerido(string, string2).replace(" ", "");
        if (ENTERO_CON_PUNTOS.matcher(string3).matches()) {
            string3 = string3.replace(".", "");
        }
        if (!ENTERO.matcher(string3).matches()) {
            throw new ValidacionException("\"" + string2 + "\" debe ser un n\u00famero entero, sin decimales ni signos.");
        }
        return Long.parseLong(string3);
    }

    public static LocalDate fecha(String string, String string2) {
        String string3 = Validador.requerido(string, string2);
        try {
            return LocalDate.parse(string3, FECHA);
        }
        catch (DateTimeParseException dateTimeParseException) {
            throw new ValidacionException("\"" + string2 + "\" no es una fecha v\u00e1lida. Use el formato dd/mm/aaaa.");
        }
    }
}

