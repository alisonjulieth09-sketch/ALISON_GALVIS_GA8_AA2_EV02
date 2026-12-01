package co.ayb.movil.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import co.ayb.movil.R;
import co.ayb.movil.modelo.Producto;
import co.ayb.movil.util.Formato;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Adaptador de la lista de productos (componente reutilizable de la capa de presentación). */
public class ProductoAdapter extends BaseAdapter {

    private final LayoutInflater inflador;
    private final Context contexto;
    private final List<Producto> todos = new ArrayList<Producto>();
    private final List<Producto> visibles = new ArrayList<Producto>();
    private String filtroTexto = "";

    public ProductoAdapter(Context contexto) {
        this.contexto = contexto;
        this.inflador = LayoutInflater.from(contexto);
    }

    public void setProductos(List<Producto> productos) {
        todos.clear();
        todos.addAll(productos);
        aplicarFiltro();
    }

    /** Filtro local por nombre (el de categoría lo hace la API). */
    public void filtrar(String texto) {
        filtroTexto = texto == null ? "" : texto.trim().toLowerCase(Locale.getDefault());
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        visibles.clear();
        for (Producto p : todos) {
            String nombre = p.getNombre() == null ? "" : p.getNombre().toLowerCase(Locale.getDefault());
            if (filtroTexto.length() == 0 || nombre.contains(filtroTexto)) {
                visibles.add(p);
            }
        }
        notifyDataSetChanged();
    }

    public int getTotal() {
        return todos.size();
    }

    @Override
    public int getCount() {
        return visibles.size();
    }

    @Override
    public Producto getItem(int posicion) {
        return visibles.get(posicion);
    }

    @Override
    public long getItemId(int posicion) {
        Long id = visibles.get(posicion).getId();
        return id == null ? posicion : id;
    }

    @Override
    public View getView(int posicion, View vista, ViewGroup padre) {
        Contenedor c;
        if (vista == null) {
            vista = inflador.inflate(R.layout.item_producto, padre, false);
            c = new Contenedor();
            c.nombre = (TextView) vista.findViewById(R.id.item_nombre);
            c.precio = (TextView) vista.findViewById(R.id.item_precio);
            c.detalle = (TextView) vista.findViewById(R.id.item_detalle);
            c.stock = (TextView) vista.findViewById(R.id.item_stock);
            vista.setTag(c);
        } else {
            c = (Contenedor) vista.getTag();
        }
        Producto p = getItem(posicion);
        c.nombre.setText(p.getNombre());
        c.precio.setText(Formato.precio(p.getPrecio()));
        StringBuilder detalle = new StringBuilder(Formato.texto(p.getCategoria()));
        detalle.append(" · Talla ").append(Formato.texto(p.getTalla()));
        if (p.getColor() != null && p.getColor().trim().length() > 0) {
            detalle.append(" · ").append(p.getColor().trim());
        }
        c.detalle.setText(detalle.toString());
        c.stock.setText(Formato.stock(p.getStock()));
        c.stock.setBackgroundResource(p.estaAgotado() ? R.drawable.fondo_agotado : R.drawable.fondo_etiqueta);
        c.stock.setTextColor(contexto.getResources().getColor(p.estaAgotado() ? R.color.error : R.color.primario));
        return vista;
    }

    /** Patrón ViewHolder: evita buscar las vistas cada vez que se dibuja una fila. */
    private static class Contenedor {
        TextView nombre;
        TextView precio;
        TextView detalle;
        TextView stock;
    }
}
