package co.ayb.movil.ui;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import co.ayb.movil.R;
import co.ayb.movil.datos.ProductoRepositorio;
import co.ayb.movil.modelo.Producto;
import co.ayb.movil.util.Formato;
import co.ayb.movil.util.Tarea;
import co.ayb.movil.util.Validador;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Locale;

/** HU03 - Registrar producto y HU05 - Editar producto (el mismo formulario). */
public class ProductoFormActivity extends BaseActivity {

    public static final String EXTRA_PRODUCTO = "producto";

    private Producto original; // null = producto nuevo
    private String[] categorias;
    private String[] tallas;

    private EditText campoNombre, campoColor, campoPrecio, campoStock, campoFecha, campoDescripcion;
    private Spinner campoCategoria, campoTalla;
    private TextView errorNombre, errorCategoria, errorTalla, errorColor, errorPrecio, errorStock, errorFecha, errorDescripcion;
    private TextView alerta;
    private Button botonGuardar;
    private ProgressBar progreso;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setContentView(R.layout.activity_producto_form);
        if (getActionBar() != null) getActionBar().setDisplayHomeAsUpEnabled(true);

        original = (Producto) getIntent().getSerializableExtra(EXTRA_PRODUCTO);
        setTitle(original == null ? R.string.titulo_nuevo : R.string.titulo_editar);

        campoNombre = (EditText) findViewById(R.id.campo_nombre);
        campoColor = (EditText) findViewById(R.id.campo_color);
        campoPrecio = (EditText) findViewById(R.id.campo_precio);
        campoStock = (EditText) findViewById(R.id.campo_stock);
        campoFecha = (EditText) findViewById(R.id.campo_fecha);
        campoDescripcion = (EditText) findViewById(R.id.campo_descripcion);
        campoCategoria = (Spinner) findViewById(R.id.campo_categoria);
        campoTalla = (Spinner) findViewById(R.id.campo_talla);
        errorNombre = (TextView) findViewById(R.id.error_nombre);
        errorCategoria = (TextView) findViewById(R.id.error_categoria);
        errorTalla = (TextView) findViewById(R.id.error_talla);
        errorColor = (TextView) findViewById(R.id.error_color);
        errorPrecio = (TextView) findViewById(R.id.error_precio);
        errorStock = (TextView) findViewById(R.id.error_stock);
        errorFecha = (TextView) findViewById(R.id.error_fecha);
        errorDescripcion = (TextView) findViewById(R.id.error_descripcion);
        alerta = (TextView) findViewById(R.id.alerta);
        botonGuardar = (Button) findViewById(R.id.boton_guardar);
        progreso = (ProgressBar) findViewById(R.id.progreso);

        categorias = getResources().getStringArray(R.array.categorias);
        tallas = getResources().getStringArray(R.array.tallas);
        campoCategoria.setAdapter(new ArrayAdapter<String>(this, R.layout.item_spinner, categorias));
        campoTalla.setAdapter(new ArrayAdapter<String>(this, R.layout.item_spinner, tallas));

        campoFecha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                elegirFecha();
            }
        });
        botonGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardar();
            }
        });
        findViewById(R.id.boton_cancelar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        if (original != null) {
            llenar(original);
            botonGuardar.setText(R.string.guardar_cambios);
        } else {
            campoFecha.setText(hoy());
        }
    }

    @Override
    public boolean onNavigateUp() {
        finish();
        return true;
    }

    private void llenar(Producto p) {
        campoNombre.setText(p.getNombre());
        seleccionar(campoCategoria, categorias, p.getCategoria());
        seleccionar(campoTalla, tallas, p.getTalla());
        campoColor.setText(p.getColor());
        campoPrecio.setText(Formato.precioEditable(p.getPrecio()));
        campoStock.setText(p.getStock() == null ? "" : String.valueOf(p.getStock()));
        campoFecha.setText(p.getFechaIngreso());
        campoDescripcion.setText(p.getDescripcion());
    }

    private static void seleccionar(Spinner spinner, String[] opciones, String valor) {
        for (int i = 1; i < opciones.length; i++) {
            if (opciones[i].equalsIgnoreCase(valor == null ? "" : valor.trim())) {
                spinner.setSelection(i);
                return;
            }
        }
        spinner.setSelection(0);
    }

    private static String valorSpinner(Spinner spinner) {
        return spinner.getSelectedItemPosition() > 0 ? (String) spinner.getSelectedItem() : "";
    }

    private static String hoy() {
        Calendar c = Calendar.getInstance();
        return String.format(Locale.US, "%04d-%02d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    /** Calendario para elegir la fecha; no deja escoger fechas futuras. */
    private void elegirFecha() {
        Calendar c = Calendar.getInstance();
        String actual = texto(campoFecha);
        if (Validador.fecha(actual) == null) {
            c.set(Integer.parseInt(actual.substring(0, 4)), Integer.parseInt(actual.substring(5, 7)) - 1,
                    Integer.parseInt(actual.substring(8, 10)));
        }
        DatePickerDialog dialogo = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker vista, int anio, int mes, int dia) {
                campoFecha.setText(String.format(Locale.US, "%04d-%02d-%02d", anio, mes + 1, dia));
                errorCampo(errorFecha, null, null);
            }
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialogo.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialogo.show();
    }

    private void guardar() {
        ocultarAlerta(alerta);
        String nombre = texto(campoNombre).trim();
        String categoria = valorSpinner(campoCategoria);
        String talla = valorSpinner(campoTalla);
        String color = texto(campoColor).trim();
        String precio = texto(campoPrecio).trim().replace(",", ".");
        String stock = texto(campoStock).trim();
        String fecha = texto(campoFecha).trim();
        String descripcion = texto(campoDescripcion).trim();

        // Validaciones del lado del cliente (las mismas de la web y de la API).
        boolean ok = errorCampo(errorNombre, campoNombre, Validador.nombreProducto(nombre));
        ok &= errorCampo(errorCategoria, null, Validador.categoria(categoria));
        ok &= errorCampo(errorTalla, null, Validador.talla(talla));
        ok &= errorCampo(errorColor, campoColor, Validador.color(color));
        ok &= errorCampo(errorPrecio, campoPrecio, Validador.precio(precio));
        ok &= errorCampo(errorStock, campoStock, Validador.stock(stock));
        ok &= errorCampo(errorFecha, null, Validador.fecha(fecha));
        ok &= errorCampo(errorDescripcion, campoDescripcion, Validador.descripcion(descripcion));
        if (!ok) {
            mostrarAlerta(alerta, false, "Revise los campos marcados en rojo");
            ((ScrollView) findViewById(R.id.scroll)).smoothScrollTo(0, 0);
            return;
        }

        final Producto p = new Producto(nombre, categoria, talla, color, new BigDecimal(precio),
                Integer.valueOf(stock), descripcion, fecha);
        final boolean nuevo = original == null;
        final long id = nuevo ? -1 : original.getId();

        cargando(true);
        final ProductoRepositorio repo = new ProductoRepositorio(cliente());
        Tarea.ejecutar(new Tarea.Trabajo<Producto>() {
            @Override
            public Producto ejecutar() throws Exception {
                return nuevo ? repo.crear(p) : repo.actualizar(id, p);
            }
        }, new Tarea.Resultado<Producto>() {
            @Override
            public void listo(Producto guardado) {
                if (!activa()) return;
                cargando(false);
                Intent datos = new Intent();
                datos.putExtra(ProductosActivity.EXTRA_AVISO, nuevo
                        ? "Producto «" + guardado.getNombre() + "» registrado correctamente"
                        : "Producto «" + guardado.getNombre() + "» actualizado correctamente");
                setResult(RESULT_OK, datos);
                finish();
            }

            @Override
            public void error(Exception e) {
                if (!activa()) return;
                cargando(false);
                mostrarAlerta(alerta, false, mensajeDeError(e));
                ((ScrollView) findViewById(R.id.scroll)).smoothScrollTo(0, 0);
            }
        });
    }

    private void cargando(boolean si) {
        botonGuardar.setEnabled(!si);
        progreso.setVisibility(si ? View.VISIBLE : View.GONE);
    }
}
