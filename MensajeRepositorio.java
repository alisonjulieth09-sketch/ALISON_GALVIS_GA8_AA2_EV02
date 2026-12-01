package co.ayb.movil.datos;

import co.ayb.movil.modelo.MensajeMascota;

import org.json.JSONObject;

import java.io.IOException;

/** Consulta el último mensaje de la mascota: GET /api/mensajes/ultimo?desde={id}. */
public class MensajeRepositorio {

    private final ClienteHttp cliente;

    public MensajeRepositorio(ClienteHttp cliente) {
        this.cliente = cliente;
    }

    /** Devuelve null si no hay mensajes nuevos (la API responde 204). */
    public MensajeMascota ultimo(long desde) throws IOException, ApiException {
        String texto = cliente.peticion("GET", "/api/mensajes/ultimo?desde=" + desde, null);
        if (texto == null || texto.trim().length() == 0) {
            return null;
        }
        try {
            JSONObject o = new JSONObject(texto);
            return new MensajeMascota(o.optLong("id"), o.optString("texto", ""),
                    o.optLong("epoch"), o.optLong("ahora"));
        } catch (org.json.JSONException e) {
            return null;
        }
    }
}
