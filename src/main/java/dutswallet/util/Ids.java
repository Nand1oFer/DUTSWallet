package dutswallet.util;

import java.util.UUID;

public final class Ids {
    private Ids() {
    }

    public static String nuevo(String string) {
        return string + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}

