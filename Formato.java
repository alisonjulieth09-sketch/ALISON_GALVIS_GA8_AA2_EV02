package co.ayb.movil.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/** Formatos de presentación (pesos colombianos). Java puro para poder probarlo. */
public final class Formato {

    private Formato() {
    }

    /** 45000 -> "$ 45.000" ; 45000.5 -> "$ 45.000,50" */
    public static String precio(BigDecimal valor) {
        if (valor == null) return "$ 0";
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        boolean entero = valor.stripTrailingZeros().scale() <= 0;
        DecimalFormat df = new DecimalFormat(entero ? "#,##0" : "#,##0.00", simbolos);
        return "$ " + df.format(valor);
    }

    /** Texto del precio para el formulario de edición: 45000.00 -> "45000". */
    public static String precioEditable(BigDecimal valor) {
        if (valor == null) return "";
        BigDecimal limpio = valor.stripTrailingZeros();
        if (limpio.scale() < 0) limpio = limpio.setScale(0);
        return limpio.toPlainString();
    }

    public static String stock(Integer stock) {
        if (stock == null || stock <= 0) return "Agotado";
        return stock == 1 ? "1 unidad" : stock + " unidades";
    }

    public static String texto(String valor) {
        return valor == null || valor.trim().length() == 0 ? "—" : valor.trim();
    }
}
