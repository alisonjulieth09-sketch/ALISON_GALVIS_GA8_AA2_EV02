package co.ayb.movil.ui;

import android.app.Activity;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import co.ayb.movil.R;
import co.ayb.movil.datos.ApiException;
import co.ayb.movil.datos.ClienteHttp;
import co.ayb.movil.datos.Configuracion;

import java.io.IOException;

/** Funciones comunes de las pantallas: acceso a la configuración, alertas y errores por campo. */
public abstract class BaseActivity extends Activity {

    private Configuracion configuracion;

    protected Configuracion configuracion() {
        if (configuracion == null) {
            configuracion = new Configuracion(this);
        }
        return configuracion;
    }

    protected ClienteHttp cliente() {
        return new ClienteHttp(configuracion().getServidor());
    }

    /** true mientras la pantalla siga abierta (para no tocar vistas al volver de un hilo). */
    protected boolean activa() {
        return !isFinishing() && !isDestroyed();
    }

    protected String mensajeDeError(Exception e) {
        if (e instanceof ApiException) {
            return ((ApiException) e).getDetalle();
        }
        if (e instanceof IOException) {
            String detalle = e.getMessage() != null && e.getMessage().startsWith("La respuesta") ? "\n" + e.getMessage() : "";
            return "No se pudo conectar con el servidor " + configuracion().getServidor() + "."
                    + detalle
                    + "\nVerifique que la tienda esté encendida (./tienda.sh iniciar) y la dirección en «Servidor».";
        }
        return "Ocurrió un error inesperado: " + e.getMessage();
    }

    protected void mostrarAlerta(TextView alerta, boolean exito, String mensaje) {
        alerta.setText(mensaje);
        alerta.setBackgroundResource(exito ? R.drawable.fondo_exito : R.drawable.fondo_error);
        alerta.setTextColor(getResources().getColor(exito ? R.color.exito : R.color.error));
        alerta.setVisibility(View.VISIBLE);
    }

    protected void ocultarAlerta(TextView alerta) {
        alerta.setVisibility(View.GONE);
    }

    /** Muestra u oculta el error debajo del campo. Devuelve true si no hay error. */
    protected boolean errorCampo(TextView destino, EditText campo, String mensaje) {
        if (mensaje == null) {
            destino.setVisibility(View.GONE);
            if (campo != null) campo.setError(null);
            return true;
        }
        destino.setText(mensaje);
        destino.setVisibility(View.VISIBLE);
        if (campo != null) campo.setError(mensaje);
        return false;
    }

    protected static String texto(EditText campo) {
        return campo.getText().toString();
    }
}
