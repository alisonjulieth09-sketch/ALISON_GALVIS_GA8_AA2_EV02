package co.ayb.movil.datos;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Capa de acceso a datos: cliente HTTP para los servicios REST de la API.
 * Usa HttpURLConnection (incluido en Android) e intercambia JSON en UTF-8.
 * Siempre se llama desde un hilo secundario (ver util.Tarea).
 */
public class ClienteHttp {

    private static final int TIEMPO_MS = 15000;

    private final String servidor;

    public ClienteHttp(String servidor) {
        this.servidor = Configuracion.normalizar(servidor);
    }

    /** Respuesta en texto plano; null si la API respondió 204 (sin contenido). */
    public String peticion(String metodo, String ruta, String json) throws IOException, ApiException {
        HttpURLConnection con = null;
        try {
            con = (HttpURLConnection) new URL(servidor + ruta).openConnection();
            con.setRequestMethod(metodo);
            con.setConnectTimeout(TIEMPO_MS);
            con.setReadTimeout(TIEMPO_MS);
            con.setRequestProperty("Accept", "application/json");
            if (json != null) {
                con.setDoOutput(true);
                con.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                byte[] datos = json.getBytes("UTF-8");
                OutputStream salida = con.getOutputStream();
                try {
                    salida.write(datos);
                } finally {
                    salida.close();
                }
            }
            int codigo = con.getResponseCode();
            if (codigo == HttpURLConnection.HTTP_NO_CONTENT) {
                return null;
            }
            if (codigo >= 200 && codigo < 300) {
                return leer(con.getInputStream());
            }
            throw errorDeApi(codigo, leer(con.getErrorStream()));
        } finally {
            if (con != null) {
                con.disconnect();
            }
        }
    }

    /** Convierte {"success":false,"message":"...","errores":{...}} en ApiException. */
    static ApiException errorDeApi(int codigo, String cuerpo) {
        String mensaje = "El servidor respondió con el código " + codigo;
        List<String> errores = new ArrayList<String>();
        try {
            if (cuerpo != null && cuerpo.trim().startsWith("{")) {
                JSONObject obj = new JSONObject(cuerpo);
                mensaje = obj.optString("message", mensaje);
                JSONObject lista = obj.optJSONObject("errores");
                if (lista != null) {
                    Iterator<String> claves = lista.keys();
                    while (claves.hasNext()) {
                        errores.add(lista.optString(claves.next()));
                    }
                }
            } else if (codigo == 502 || codigo == 503 || codigo == 530) {
                mensaje = "El servidor no está disponible. Verifique que la tienda esté encendida.";
            }
        } catch (JSONException ignorada) {
            // Se deja el mensaje genérico.
        }
        return new ApiException(codigo, mensaje, errores);
    }

    public JSONObject objeto(String metodo, String ruta, JSONObject cuerpo) throws IOException, ApiException {
        String texto = peticion(metodo, ruta, cuerpo == null ? null : cuerpo.toString());
        try {
            return texto == null ? new JSONObject() : new JSONObject(texto);
        } catch (JSONException e) {
            throw new IOException("La respuesta del servidor no es válida. ¿La dirección es la de la tienda?");
        }
    }

    public JSONArray lista(String ruta) throws IOException, ApiException {
        String texto = peticion("GET", ruta, null);
        try {
            return new JSONArray(texto == null ? "[]" : texto);
        } catch (JSONException e) {
            throw new IOException("La respuesta del servidor no es válida. ¿La dirección es la de la tienda?");
        }
    }

    private static String leer(InputStream entrada) throws IOException {
        if (entrada == null) return "";
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] bloque = new byte[4096];
            int n;
            while ((n = entrada.read(bloque)) != -1) {
                buffer.write(bloque, 0, n);
            }
            return buffer.toString("UTF-8");
        } finally {
            entrada.close();
        }
    }
}
