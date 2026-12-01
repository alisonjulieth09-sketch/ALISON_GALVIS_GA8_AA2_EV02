package co.ayb.movil.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import co.ayb.movil.R;
import co.ayb.movil.datos.ProductoRepositorio;
import co.ayb.movil.modelo.Producto;
import co.ayb.movil.util.Tarea;

import java.util.List;

/** HU04 - Consultar productos (con búsqueda y filtro por categoría) y HU07 - Cerrar sesión. */
public class ProductosActivity extends BaseActivity {

    public static final String EXTRA_ID = "id";
    public static final String EXTRA_AVISO = "aviso";
    private static final int ABRIR_DETALLE = 10;
    private static final int ABRIR_FORMULARIO = 11;

    private ProductoAdapter adaptador;
    private Spinner filtroCategoria;
    private EditText campoBuscar;
    private TextView alerta;
    private TextView textoVacio;
    private TextView textoResumen;
    private ProgressBar progreso;
    private Mascota mascota;
    private boolean primeraSeleccion = true;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        if (!configuracion().haySesion()) {
            irAlLogin();
            return;
        }
        setContentView(R.layout.activity_productos);
        setTitle(R.string.titulo_productos);

        ((TextView) findViewById(R.id.texto_usuario)).setText("Usuario: " + configuracion().getUsuario());
        alerta = (TextView) findViewById(R.id.alerta);
        textoVacio = (TextView) findViewById(R.id.texto_vacio);
        textoResumen = (TextView) findViewById(R.id.texto_resumen);
        progreso = (ProgressBar) findViewById(R.id.progreso);
        campoBuscar = (EditText) findViewById(R.id.campo_buscar);
        filtroCategoria = (Spinner) findViewById(R.id.filtro_categoria);

        adaptador = new ProductoAdapter(this);
        ListView lista = (ListView) findViewById(R.id.lista_productos);
        lista.setAdapter(adaptador);
        lista.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> padre, View vista, int posicion, long id) {
                Producto p = adaptador.getItem(posicion);
                Intent i = new Intent(ProductosActivity.this, DetalleProductoActivity.class);
                i.putExtra(EXTRA_ID, p.getId());
                startActivityForResult(i, ABRIR_DETALLE);
            }
        });

        ArrayAdapter<String> categorias = new ArrayAdapter<String>(this, R.layout.item_spinner,
                getResources().getStringArray(R.array.filtro_categorias));
        filtroCategoria.setAdapter(categorias);
        filtroCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> padre, View vista, int posicion, long id) {
                if (primeraSeleccion) {
                    primeraSeleccion = false;
                    return;
                }
                cargar();
            }

            @Override
            public void onNothingSelected(AdapterView<?> padre) {
            }
        });

        campoBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                adaptador.filtrar(s.toString());
                actualizarResumen();
            }
        });

        findViewById(R.id.boton_nuevo).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivityForResult(new Intent(ProductosActivity.this, ProductoFormActivity.class), ABRIR_FORMULARIO);
            }
        });

        mascota = new Mascota(this, findViewById(R.id.mascota), (TextView) findViewById(R.id.mascota_texto),
                findViewById(R.id.mascota_escuchar), findViewById(R.id.mascota_cerrar));
        cargar();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mascota != null) mascota.iniciar();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mascota != null) mascota.detener();
    }

    @Override
    protected void onDestroy() {
        if (mascota != null) mascota.liberar();
        super.onDestroy();
    }

    /** Al volver de crear, editar o eliminar se recarga la lista y se muestra el aviso. */
    @Override
    protected void onActivityResult(int solicitud, int resultado, Intent datos) {
        super.onActivityResult(solicitud, resultado, datos);
        if (resultado == RESULT_OK) {
            cargar();
            if (datos != null && datos.getStringExtra(EXTRA_AVISO) != null) {
                mostrarAlerta(alerta, true, datos.getStringExtra(EXTRA_AVISO));
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_productos, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.accion_actualizar) {
            ocultarAlerta(alerta);
            cargar();
            return true;
        }
        if (id == R.id.accion_servidor) {
            startActivity(new Intent(this, ServidorActivity.class));
            return true;
        }
        if (id == R.id.accion_salir) {
            confirmarSalida();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** GET /api/productos (o ?categoria=...). */
    private void cargar() {
        final String categoria = filtroCategoria.getSelectedItemPosition() > 0
                ? (String) filtroCategoria.getSelectedItem() : null;
        progreso.setVisibility(View.VISIBLE);
        textoVacio.setVisibility(View.GONE);
        final ProductoRepositorio repo = new ProductoRepositorio(cliente());
        Tarea.ejecutar(new Tarea.Trabajo<List<Producto>>() {
            @Override
            public List<Producto> ejecutar() throws Exception {
                return repo.listar(categoria);
            }
        }, new Tarea.Resultado<List<Producto>>() {
            @Override
            public void listo(List<Producto> productos) {
                if (!activa()) return;
                progreso.setVisibility(View.GONE);
                adaptador.setProductos(productos);
                actualizarResumen();
            }

            @Override
            public void error(Exception e) {
                if (!activa()) return;
                progreso.setVisibility(View.GONE);
                mostrarAlerta(alerta, false, mensajeDeError(e));
                actualizarResumen();
            }
        });
    }

    private void actualizarResumen() {
        int visibles = adaptador.getCount();
        textoVacio.setVisibility(visibles == 0 && progreso.getVisibility() != View.VISIBLE ? View.VISIBLE : View.GONE);
        textoResumen.setText(visibles == adaptador.getTotal()
                ? visibles + (visibles == 1 ? " producto" : " productos")
                : visibles + " de " + adaptador.getTotal() + " productos");
    }

    /** HU07 - Cerrar sesión. */
    private void confirmarSalida() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.cerrar_sesion)
                .setMessage("¿Desea cerrar la sesión de " + configuracion().getUsuario() + "?")
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.cerrar_sesion, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        configuracion().cerrarSesion();
                        irAlLogin();
                    }
                })
                .show();
    }

    private void irAlLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
