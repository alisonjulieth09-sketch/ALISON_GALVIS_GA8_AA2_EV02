package co.ayb.movil.datos;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

/** Servicios de autenticación: POST /api/auth/registro y POST /api/auth/login (HU01, HU02). */
public class AuthRepositorio {

    private final ClienteHttp cliente;

    public AuthRepositorio(ClienteHttp cliente) {
        this.cliente = cliente;
    }

    public String registrar(String usuario, String password) throws IOException, ApiException {
        return cliente.objeto("POST", "/api/auth/registro", credenciales(usuario, password))
                .optString("message", "Registro realizado correctamente");
    }

    public String iniciarSesion(String usuario, String password) throws IOException, ApiException {
        return cliente.objeto("POST", "/api/auth/login", credenciales(usuario, password))
                .optString("message", "Autenticación satisfactoria");
    }

    private static JSONObject credenciales(String usuario, String password) {
        try {
            JSONObject json = new JSONObject();
            json.put("usuario", usuario);
            json.put("password", password);
            return json;
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
    }
}
