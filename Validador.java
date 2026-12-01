package co.ayb.movil.util;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.regex.Pattern;

/**
 * Reglas de validación de los formularios de la app.
 * Son las mismas de la interfaz web (validaciones.js) y de la API (Bean Validation).
 * Cada método devuelve null si el valor es válido o el mensaje de error si no lo es.
 * Es Java puro (no usa clases de Android) para poder probarlo con JUnit.
 */
public final class Validador {

    private static final Pattern USUARIO = Pattern.compile("^[A-Za-z0-9._]+$");
    private static final Pattern NOMBRE = Pattern.compile("^[A-Za-zÁÉÍÓÚáéíóúÑñÜü0-9 .,-]+$");
    private static final Pattern LETRAS = Pattern.compile("^[A-Za-zÁÉÍÓÚáéíóúÑñÜü ]+$");
    private static final Pattern ENTERO = Pattern.compile("^\\d+$");
    private static final Pattern DECIMAL = Pattern.compile("^\\d+(\\.\\d{1,2})?$");
    private static final Pattern FECHA = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
    private static final Pattern LETRA = Pattern.compile(".*[A-Za-z].*");
    private static final Pattern DIGITO = Pattern.compile(".*\\d.*");
    private static final Pattern ESPACIO = Pattern.compile(".*\\s.*");

    private Validador() {
    }

    private static boolean vacio(String v) {
        return v == null || v.trim().length() == 0;
    }

    private static String longitud(String v, int min, int max, String campo) {
        int largo = v.trim().length();
        if (min > 0 && largo < min) return campo + " debe tener mínimo " + min + " caracteres";
        if (max > 0 && largo > max) return campo + " no puede superar " + max + " caracteres";
        return null;
    }

    public static String usuario(String v) {
        if (vacio(v)) return "El usuario es obligatorio";
        String l = longitud(v, 3, 80, "El usuario");
        if (l != null) return l;
        if (!USUARIO.matcher(v.trim()).matches()) {
            return "Solo se permiten letras, números, punto (.) o guion bajo (_), sin espacios ni caracteres especiales";
        }
        return null;
    }

    public static String password(String v) {
        if (v == null || v.length() == 0) return "La contraseña es obligatoria";
        if (v.length() < 6) return "La contraseña debe tener mínimo 6 caracteres";
        if (v.length() > 100) return "La contraseña no puede superar 100 caracteres";
        if (ESPACIO.matcher(v).matches()) return "La contraseña no puede contener espacios";
        return null;
    }

    /** Para el registro: además exige letras y números. */
    public static String passwordSegura(String v) {
        String basico = password(v);
        if (basico != null) return basico;
        if (!LETRA.matcher(v).matches() || !DIGITO.matcher(v).matches()) {
            return "La contraseña debe combinar letras y números";
        }
        return null;
    }

    public static String confirmacion(String v, String original) {
        if (v == null || v.length() == 0) return "Debe confirmar la contraseña";
        return v.equals(original) ? null : "Las contraseñas no coinciden";
    }

    public static String nombreProducto(String v) {
        if (vacio(v)) return "El nombre es obligatorio";
        String l = longitud(v, 3, 120, "El nombre");
        if (l != null) return l;
        if (!NOMBRE.matcher(v.trim()).matches()) {
            return "El nombre no puede tener caracteres especiales (@, #, $, %, &, *, etc.)";
        }
        return null;
    }

    public static String categoria(String v) {
        return vacio(v) ? "Debe seleccionar una categoría" : null;
    }

    public static String talla(String v) {
        return vacio(v) ? "Debe seleccionar una talla" : null;
    }

    public static String color(String v) {
        if (vacio(v)) return null; // opcional
        String l = longitud(v, 0, 50, "El color");
        if (l != null) return l;
        return LETRAS.matcher(v.trim()).matches() ? null : "El color solo puede contener letras";
    }

    public static String precio(String v) {
        String t = v == null ? "" : v.trim().replace(",", ".");
        if (t.length() == 0) return "El precio es obligatorio";
        if (t.startsWith("-")) return "El precio no puede ser negativo";
        if (!DECIMAL.matcher(t).matches()) return "El precio debe ser un número válido (máximo 2 decimales)";
        BigDecimal numero = new BigDecimal(t);
        if (numero.signum() <= 0) return "El precio debe ser mayor que 0";
        if (numero.compareTo(new BigDecimal("99999999")) > 0) return "El precio no puede superar 99.999.999";
        return null;
    }

    public static String stock(String v) {
        String t = v == null ? "" : v.trim();
        if (t.length() == 0) return "El stock es obligatorio";
        if (t.startsWith("-")) return "El stock no puede ser negativo";
        if (!ENTERO.matcher(t).matches()) return "El stock debe ser un número entero (sin decimales ni letras)";
        if (t.length() > 6 || Integer.parseInt(t) > 100000) return "El stock no puede superar 100.000 unidades";
        return null;
    }

    public static String fecha(String v) {
        Calendar hoy = Calendar.getInstance();
        return fecha(v, hoy.get(Calendar.YEAR), hoy.get(Calendar.MONTH) + 1, hoy.get(Calendar.DAY_OF_MONTH));
    }

    /** Versión con la fecha de "hoy" como parámetro, para las pruebas unitarias. */
    public static String fecha(String v, int anioHoy, int mesHoy, int diaHoy) {
        if (vacio(v)) return "La fecha de ingreso es obligatoria";
        String t = v.trim();
        if (!FECHA.matcher(t).matches()) return "La fecha debe tener el formato AAAA-MM-DD";
        int a = Integer.parseInt(t.substring(0, 4));
        int m = Integer.parseInt(t.substring(5, 7));
        int d = Integer.parseInt(t.substring(8, 10));
        if (m < 1 || m > 12 || d < 1 || d > diasDelMes(a, m)) return "La fecha no es válida";
        int fecha = a * 10000 + m * 100 + d;
        int hoy = anioHoy * 10000 + mesHoy * 100 + diaHoy;
        if (fecha > hoy) return "La fecha de ingreso no puede ser futura";
        if (a < 2000) return "La fecha de ingreso no puede ser anterior al año 2000";
        return null;
    }

    public static String descripcion(String v) {
        if (v == null || v.length() == 0) return null; // opcional
        String l = longitud(v, 0, 500, "La descripción");
        if (l != null) return l;
        return v.indexOf('<') >= 0 || v.indexOf('>') >= 0
                ? "La descripción no puede contener los caracteres < o >" : null;
    }

    private static int diasDelMes(int anio, int mes) {
        switch (mes) {
            case 2:
                boolean bisiesto = (anio % 4 == 0 && anio % 100 != 0) || anio % 400 == 0;
                return bisiesto ? 29 : 28;
            case 4: case 6: case 9: case 11:
                return 30;
            default:
                return 31;
        }
    }
}
