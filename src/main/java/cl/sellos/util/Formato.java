package cl.sellos.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class Formato {
    private static final NumberFormat PESOS = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    private Formato() {
    }

    /** Ejemplo: 3000 -> "$3.000". */
    public static String pesos(int valor) {
        return PESOS.format(valor);
    }
}
