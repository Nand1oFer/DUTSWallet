package dutswallet.util;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Seguridad {
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 60000;
    private static final int BITS_CLAVE = 256;
    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final HexFormat HEX = HexFormat.of();

    private Seguridad() {
    }

    public static String generarSal() {
        byte[] byArray = new byte[16];
        ALEATORIO.nextBytes(byArray);
        return HEX.formatHex(byArray);
    }

    public static String hash(char[] cArray, String string) {
        PBEKeySpec pBEKeySpec = new PBEKeySpec(cArray, string.getBytes(StandardCharsets.UTF_8), 60000, 256);
        try {
            byte[] byArray = SecretKeyFactory.getInstance(ALGORITMO).generateSecret(pBEKeySpec).getEncoded();
            String string2 = HEX.formatHex(byArray);
            return string2;
        }
        catch (GeneralSecurityException generalSecurityException) {
            throw new IllegalStateException("El entorno de Java no soporta PBKDF2WithHmacSHA256", generalSecurityException);
        }
        finally {
            pBEKeySpec.clearPassword();
        }
    }

    public static boolean verificar(char[] cArray, String string, String string2) {
        byte[] byArray = Seguridad.hash(cArray, string).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(byArray, string2.getBytes(StandardCharsets.UTF_8));
    }
}

