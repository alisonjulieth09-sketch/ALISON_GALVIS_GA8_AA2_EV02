package co.ayb.movil.ui;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import co.ayb.movil.R;
import co.ayb.movil.datos.ProductoRepositorio;
import co.ayb.movil.modelo.Producto;
import co.ayb.movil.util.Formato;
import co.ayb.movil.util.Tarea;

/** Detalle de un producto (GET /api/productos/{id}); desde aquí se edita (HU05) o se elimina (HU06). */
public class DetalleProductoActivity extends BaseActivity {

    private static final int EDITAR = 20;

    private long id;
    private Producto producto;
    private TextView alerta;
    private View tarjeta;
    private View progreso;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setContentView(R.layout.activity_detalle);
        setTitle(R.string.titulo_detalle);
        if (getActionBar() != null) getActionBar().setDisplayHomeAsUpEnabled(true);

        id = getIntent().getLongExtra(ProductosActivity.EXTRA_ID, -1);
        alerta = (TextView) findViewById(R.id.alerta);
        tarjeta = findViewById(R.id.tarjeta);
        progreso = findViewById(R.id.progreso);

        findViewById(R.id.boton_editar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (producto == null) return;
                Intent i = new Intent(DetalleProductoActivity.this, ProductoFormActivity.class);
                i.putExtra(ProductoFormActivity.EXTRA_PRODUCTO, producto);
                startActivityForResult(i, EDITAR);
            }
        });
        findViewById(R.id.boton_eliminar).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmarEliminar();
            }
        });
        cargar();
    }

    @Override
    public boolean onNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onActivityResult(int solicitud, int resultado, Intent datos) {
        super.onActivityResult(solicitud, resultado, datos);
        if (solicitud == EDITAR && resultado == RESULT_OK) {
            // Se vuelve a la lista con el aviso de "producto actualizado".
            setResult(RESULT_OK, datos);
            finish();
        }
    }

    private void cargar() {
        tarjeta.setVisibility(View.GONE);
        progreso.setVisibility(View.VISIBLE);
        final ProductoRepositorio repo = new ProductoRepositorio(cliente());
        Tarea.ejecutar(new Tarea.Trabajo<Producto>() {
            @Override
            public Producto ejecutar() throws Exception {
                return repo.buscar(id);
            }
        }, new Tarea.Resultado<Producto>() {
            @Override
            public void listo(Producto p) {
                if (!activa()) return;
                progreso.setVisibility(View.GONE);
                mostrar(p);
            }

            @Override
            public void error(Exception e) {
                if (!activa()) return;
                progreso.setVisibility(View.GONE);
                mostrarAlerta(alerta, false, mensajeDeError(e));
            }
        });
    }

    private void mostrar(Producto p) {
        producto = p;
        tarjeta.setVisibility(View.VISIBLE);
        ((TextView) findViewById(R.id.detalle_nombre)).setText(p.getNombre());
        ((TextView) findViewById(R.id.detalle_precio)).setText(Formato.precio(p.getPrecio()));
        TextView stock = (TextView) findViewById(R.id.detalle_stock);
        stock.setText(Formato.stock(p.getStock()));
        stock.setBackgroundResource(p.estaAgotado() ? R.drawable.fondo_agotado : R.drawable.fondo_etiqueta);
        stock.setTextColor(getResources().getColor(p.estaAgotado() ? R.color.error : R.color.primario));
        String campos = "Código: " + p.getId()
                + "\nCategoría: " + Formato.texto(p.getCategoria())
                + "\nTalla: " + Formato.texto(p.getTalla())
                + "\nColor: " + Formato.texto(p.getColor())
                + "\nFecha de ingreso: " + Formato.texto(p.getFechaIngreso())
                + "\nDescripción: " + Formato.texto(p.getDescripcion());
        ((TextView) findViewById(R.id.detalle_campos)).setText(campos);
    }

    /** HU06 - Eliminar producto, con confirmación. */
    private void confirmarEliminar() {
        if (producto == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Eliminar producto")
                .setMessage("¿Seguro que desea eliminar «" + producto.getNombre() + "»? Esta acción no se puede deshacer.")
                .setNegativeButton(R.string.cancelar, null)
                .setPositiveButton(R.string.eliminar, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        eliminar();
                    }
                })
                .show();
    }

    private void eliminar() {
        progreso.setVisibility(View.VISIBLE);
        final String nombre = producto.getNombre();
        final ProductoRepositorio repo = new ProductoRepositorio(cliente());
        Tarea.ejecutar(new Tarea.Trabajo<Boolean>() {
            @Override
            public Boolean ejecutar() throws Exception {
                repo.eliminar(id);
                return Boolean.TRUE;
            }
        }, new Tarea.Resultado<Boolean>() {
            @Override
            public void listo(Boolean ok) {
                if (!activa()) return;
                Intent datos = new Intent();
                datos.putExtra(ProductosActivity.EXTRA_AVISO, "Producto «" + nombre + "» eliminado correctamente");
                setResult(RESULT_OK, datos);
                finish();
            }

            @Override
            public void error(Exception e) {
                if (!activa()) return;
                progreso.setVisibility(View.GONE);
                mostrarAlerta(alerta, false, mensajeDeError(e));
            }
        });
    }
}
