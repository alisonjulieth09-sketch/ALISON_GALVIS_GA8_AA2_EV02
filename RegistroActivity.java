package co.ayb.movil.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import co.ayb.movil.R;
import co.ayb.movil.datos.AuthRepositorio;
import co.ayb.movil.util.Tarea;
import co.ayb.movil.util.Validador;

/** HU01 - Registrar usuario. */
public class RegistroActivity extends BaseActivity {

    private EditText campoUsuario;
    private EditText campoPassword;
    private EditText campoConfirmar;
    private TextView errorUsuario;
    private TextView errorPassword;
    private TextView errorConfirmar;
    private TextView alerta;
    private Button botonCrear;
    private ProgressBar progreso;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setContentView(R.layout.activity_registro);
        setTitle(R.string.titulo_registro);
        if (getActionBar() != null) getActionBar().setDisplayHomeAsUpEnabled(true);

        campoUsuario = (EditText) findViewById(R.id.campo_usuario);
        campoPassword = (EditText) findViewById(R.id.campo_password);
        campoConfirmar = (EditText) findViewById(R.id.campo_confirmar);
        errorUsuario = (TextView) findViewById(R.id.error_usuario);
        errorPassword = (TextView) findViewById(R.id.error_password);
        errorConfirmar = (TextView) findViewById(R.id.error_confirmar);
        alerta = (TextView) findViewById(R.id.alerta);
        botonCrear = (Button) findViewById(R.id.boton_crear);
        progreso = (ProgressBar) findViewById(R.id.progreso);

        botonCrear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registrar();
            }
        });
        findViewById(R.id.boton_ir_login).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    @Override
    public boolean onNavigateUp() {
        finish();
        return true;
    }

    private void registrar() {
        ocultarAlerta(alerta);
        final String usuario = texto(campoUsuario).trim();
        final String password = texto(campoPassword);
        boolean ok = errorCampo(errorUsuario, campoUsuario, Validador.usuario(usuario));
        ok &= errorCampo(errorPassword, campoPassword, Validador.passwordSegura(password));
        ok &= errorCampo(errorConfirmar, campoConfirmar, Validador.confirmacion(texto(campoConfirmar), password));
        if (!ok) {
            return;
        }
        cargando(true);
        final AuthRepositorio auth = new AuthRepositorio(cliente());
        Tarea.ejecutar(new Tarea.Trabajo<String>() {
            @Override
            public String ejecutar() throws Exception {
                return auth.registrar(usuario, password);
            }
        }, new Tarea.Resultado<String>() {
            @Override
            public void listo(String mensaje) {
                if (!activa()) return;
                cargando(false);
                Intent datos = new Intent();
                datos.putExtra(LoginActivity.EXTRA_USUARIO, usuario);
                datos.putExtra(LoginActivity.EXTRA_MENSAJE, mensaje);
                setResult(RESULT_OK, datos);
                finish();
            }

            @Override
            public void error(Exception e) {
                if (!activa()) return;
                cargando(false);
                mostrarAlerta(alerta, false, mensajeDeError(e));
            }
        });
    }

    private void cargando(boolean si) {
        botonCrear.setEnabled(!si);
        progreso.setVisibility(si ? View.VISIBLE : View.GONE);
    }
}
