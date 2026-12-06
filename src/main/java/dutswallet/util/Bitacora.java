package dutswallet.util;

import dutswallet.util.Rutas;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class Bitacora {
    private static final DateTimeFormatter MARCA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Bitacora() {
    }

    public static void info(String string) {
        Bitacora.escribir("INFO", string);
    }

    public static void advertencia(String string) {
        Bitacora.escribir("AVISO", string);
    }

    public static void error(String string, Throwable throwable) {
        StackTraceElement[] stackTraceElementArray = throwable.getStackTrace();
        String string2 = stackTraceElementArray.length > 0 ? " en " + String.valueOf(stackTraceElementArray[0]) : "";
        Bitacora.escribir("ERROR", string + " -> " + String.valueOf(throwable) + string2);
    }

    public static List<String> leer(int n) {
        try {
            if (!Files.exists(Rutas.BITACORA, new LinkOption[0])) {
                return List.of();
            }
            List<String> list = Files.readAllLines(Rutas.BITACORA, StandardCharsets.UTF_8);
            return list.subList(Math.max(0, list.size() - n), list.size());
        }
        catch (IOException iOException) {
            return List.of("No fue posible leer la bit\u00e1cora: " + iOException.getMessage());
        }
    }

    public static synchronized void limpiar() {
        try {
            Files.deleteIfExists(Rutas.BITACORA);
        }
        catch (IOException iOException) {
            System.err.println("No fue posible limpiar la bit\u00e1cora: " + iOException.getMessage());
        }
        Bitacora.info("Bit\u00e1cora reiniciada");
    }

    private static synchronized void escribir(String string, String string2) {
        String string3 = String.format("%s | %-5s | %s", LocalDateTime.now().format(MARCA), string, string2.replace('\n', ' '));
        try {
            Files.createDirectories(Rutas.DATOS, new FileAttribute[0]);
            Files.writeString(Rutas.BITACORA, (CharSequence)(string3 + System.lineSeparator()), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        }
        catch (IOException iOException) {
            System.err.println(string3);
        }
    }
}

