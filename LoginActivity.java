package co.ayb.movil.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import co.ayb.movil.R;
import co.ayb.movil.datos.AuthRepositorio;
import co.ayb.movil.util.Tarea;
import co.ayb.movil.util.Validador;

/** HU02 - Iniciar sesión. Es la pantalla de entrada de la aplicación. */
public class LoginActivity extends BaseActivity {

    public static final String EXTRA_USUARIO = "usuario";
    public static final String EXTRA_MENSAJE = "mensaje";

    private EditText campoUsuario;
    private EditText campoPassword;
    private TextView errorUsuario;
    private TextView errorPassword;
    private TextView alerta;
    private TextView textoServidor;
    private Button botonIngresar;
    private ProgressBar progreso;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        if (configuracion().haySesion()) {
            abrirProductos();
            return;
        }
        setContentView(R.layout.activity_login);

        campoUsuario = (EditText) findViewById(R.id.campo_usuario);
        campoPassword = (EditText) findViewById(R.id.campo_password);
        errorUsuario = (TextView) findViewById(R.id.error_usuario);
        errorPassword = (TextView) findViewById(R.id.error_password);
        alerta = (TextView) findViewById(R.id.alerta);
        textoServidor = (TextView) findViewById(R.id.texto_servidor);
        botonIngresar = (Button) findViewById(R.id.boton_ingresar);
        progreso = (ProgressBar) findViewById(R.id.progreso);

        botonIngresar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ingresar();
            }
        });
        campoPassword.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int accion, KeyEvent evento) {
                if (accion == EditorInfo.IME_ACTION_DONE) {
                    ingresar();
                    return true;
                }
                return false;
            }
        });
        findViewById(R.id.boton_ir_registro).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivityForResult(new Intent(LoginActivity.this, RegistroActivity.class), 1);
            }
        });
        textoServidor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, ServidorActivity.class));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (textoServidor != null) {
            textoServidor.setText("Servidor: " + configuracion().getServidor() + "\n(toque para cambiarlo)");
        }
    }

    /** Al volver del registro se llena el usuario y se muestra el mensaje de éxito. */
    @Override
    protected void onActivityResult(int solicitud, int resultado, Intent datos) {
        super.onActivityResult(solicitud, resultado, datos);
        if (resultado == RESULT_OK && datos != null) {
            campoUsuario.setText(datos.getStringExtra(EXTRA_USUARIO));
            campoPassword.setText("");
            campoPassword.requestFocus();
            mostrarAlerta(alerta, true, datos.getStringExtra(EXTRA_MENSAJE) + ". Ahora inicie sesión.");
        }
    }

    private void ingresar() {
        ocultarAlerta(alerta);
        final String usuario = texto(campoUsuario).trim();
        final String password = texto(campoPassword);
        boolean ok = errorCampo(errorUsuario, campoUsuario, Validador.usuario(usuario));
        ok &= errorCampo(errorPassword, campoPassword, Validador.password(password));
        if (!ok) {
            return;
        }
        cargando(true);
        final AuthRepositorio auth = new AuthRepositorio(cliente());
        Tarea.ejecutar(new Tarea.Trabajo<String>() {
            @Override
            public String ejecutar() throws Exception {
                return auth.iniciarSesion(usuario, password);
            }
        }, new Tarea.Resultado<String>() {
            @Override
            public void listo(String mensaje) {
                if (!activa()) return;
                cargando(false);
                configuracion().iniciarSesion(usuario);
                abrirProductos();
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
        botonIngresar.setEnabled(!si);
        progreso.setVisibility(si ? View.VISIBLE : View.GONE);
    }

    private void abrirProductos() {
        startActivity(new Intent(this, ProductosActivity.class));
        finish();
    }
}
