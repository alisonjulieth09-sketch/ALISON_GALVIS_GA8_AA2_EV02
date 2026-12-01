package co.ayb.movil.datos;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Configuración del servidor y de la sesión, guardada en SharedPreferences.
 * - servidor: dirección de la API (emulador, red local o enlace de ./tienda.sh publicar).
 * - usuario: usuario con sesión iniciada (vacío = sin sesión).
 */
public class Configuracion {

    /** El emulador de Android Studio ve el computador como 10.0.2.2. */
    public static final String SERVIDOR_POR_DEFECTO = "http://10.0.2.2:8080";

    private static final String ARCHIVO = "tienda_ayb";
    private static final String CLAVE_SERVIDOR = "servidor";
    private static final String CLAVE_USUARIO = "usuario";

    private final SharedPreferences prefs;

    public Configuracion(Context contexto) {
        prefs = contexto.getApplicationContext().getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE);
    }

    public String getServidor() {
        return prefs.getString(CLAVE_SERVIDOR, SERVIDOR_POR_DEFECTO);
    }

    public void setServidor(String url) {
        prefs.edit().putString(CLAVE_SERVIDOR, normalizar(url)).apply();
    }

    public String getUsuario() {
        return prefs.getString(CLAVE_USUARIO, "");
    }

    public boolean haySesion() {
        return getUsuario().length() > 0;
    }

    public void iniciarSesion(String usuario) {
        prefs.edit().putString(CLAVE_USUARIO, usuario).apply();
    }

    public void cerrarSesion() {
        prefs.edit().remove(CLAVE_USUARIO).apply();
    }

    /** Quita espacios y la barra final; agrega http:// si no tiene esquema. */
    public static String normalizar(String url) {
        if (url == null) return "";
        String u = url.trim();
        while (u.endsWith("/")) {
            u = u.substring(0, u.length() - 1);
        }
        if (u.length() > 0 && !u.startsWith("http://") && !u.startsWith("https://")) {
            u = "http://" + u;
        }
        return u;
    }
}
