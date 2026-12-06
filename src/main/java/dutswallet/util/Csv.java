package dutswallet.util;

import java.util.ArrayList;

public final class Csv {
    private static final char SEPARADOR = ';';
    private static final char ESCAPE = '\\';

    private Csv() {
    }

    public static String unir(String ... stringArray) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < stringArray.length; ++i) {
            if (i > 0) {
                stringBuilder.append(';');
            }
            Csv.escapar(stringArray[i], stringBuilder);
        }
        return stringBuilder.toString();
    }

    public static String[] separar(String string) {
        ArrayList<String> arrayList = new ArrayList<String>();
        StringBuilder stringBuilder = new StringBuilder();
        boolean bl = false;
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (bl) {
                stringBuilder.append(c == 'n' ? (char)'\n' : (char)c);
                bl = false;
                continue;
            }
            if (c == '\\') {
                bl = true;
                continue;
            }
            if (c == ';') {
                arrayList.add(stringBuilder.toString());
                stringBuilder.setLength(0);
                continue;
            }
            stringBuilder.append(c);
        }
        arrayList.add(stringBuilder.toString());
        return arrayList.toArray(new String[0]);
    }

    private static void escapar(String string, StringBuilder stringBuilder) {
        if (string == null) {
            return;
        }
        block5: for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            switch (c) {
                case ';': 
                case '\\': {
                    stringBuilder.append('\\').append(c);
                    continue block5;
                }
                case '\n': {
                    stringBuilder.append('\\').append('n');
                    continue block5;
                }
                case '\r': {
                    continue block5;
                }
                default: {
                    stringBuilder.append(c);
                }
            }
        }
    }
}

