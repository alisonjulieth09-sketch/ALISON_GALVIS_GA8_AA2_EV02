package co.ayb.movil.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import co.ayb.movil.R;
import co.ayb.movil.datos.ClienteHttp;
import co.ayb.movil.datos.Configuracion;
import co.ayb.movil.datos.ProductoRepositorio;
import co.ayb.movil.util.Tarea;

/** Configuración del servidor: a qué dirección se conecta la app (acceso a datos). */
public class ServidorActivity extends BaseActivity {

    private EditText campoServidor;
    private TextView alerta;
    private ProgressBar progreso;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setContentView(R.layout.activity_servidor);
        setTitle(R.string.titulo_servidor);
        if (getActionBar() != null) getActionBar().setDisplayHomeAsUpEnabled(true);

        campoServidor = (EditText) findViewById(R.id.campo_servidor);
        alerta = (TextView) findViewById(R.id.alerta);
        progreso = (ProgressBar) findViewById(R.id.progreso);
        campoServidor.setText(configuracion().getServidor());

        findViewById(R.id.boton_probar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                probar();
            }
        });
        findViewById(R.id.boton_emulador).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                campoServidor.setText(Configuracion.SERVIDOR_POR_DEFECTO);
                ocultarAlerta(alerta);
            }
        });
        findViewById(R.id.boton_guardar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = Configuracion.normalizar(texto(campoServidor));
                if (url.length() == 0) {
                    mostrarAlerta(alerta, false, "Escriba la dirección del servidor");
                    return;
                }
                configuracion().setServidor(url);
                Toast.makeText(ServidorActivity.this, "Servidor guardado: " + url, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    @Override
    public boolean onNavigateUp() {
        finish();
        return true;
    }

    /** Consulta GET /api/productos en la dirección escrita para comprobar que responde. */
    private void probar() {
        final String url = Configuracion.normalizar(texto(campoServidor));
        if (url.length() == 0) {
            mostrarAlerta(alerta, false, "Escriba la dirección del servidor");
            return;
        }
        ocultarAlerta(alerta);
        progreso.setVisibility(View.VISIBLE);
        final ProductoRepositorio repo = new ProductoRepositorio(new ClienteHttp(url));
        Tarea.ejecutar(new Tarea.Trabajo<Integer>() {
            @Override
            public Integer ejecutar() throws Exception {
                return repo.listar(null).size();
            }
        }, new Tarea.Resultado<Integer>() {
            @Override
            public void listo(Integer cantidad) {
                if (!activa()) return;
                progreso.setVisibility(View.GONE);
                mostrarAlerta(alerta, true, "✔ Conexión correcta con " + url + "\nProductos registrados: " + cantidad);
            }

            @Override
            public void error(Exception e) {
                if (!activa()) return;
                progreso.setVisibility(View.GONE);
                mostrarAlerta(alerta, false, "✖ No responde " + url + "\n" + e.getClass().getSimpleName()
                        + (e.getMessage() != null ? ": " + e.getMessage() : ""));
            }
        });
    }
}
