package co.ayb.movil.datos;

import co.ayb.movil.modelo.Producto;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/** Servicios de productos: CRUD sobre /api/productos (HU03 a HU07). */
public class ProductoRepositorio {

    private static final String RUTA = "/api/productos";

    private final ClienteHttp cliente;

    public ProductoRepositorio(ClienteHttp cliente) {
        this.cliente = cliente;
    }

    /** Lista todos los productos o, si se envía categoría, solo los de esa categoría. */
    public List<Producto> listar(String categoria) throws IOException, ApiException {
        String ruta = RUTA;
        if (categoria != null && categoria.trim().length() > 0) {
            ruta += "?categoria=" + URLEncoder.encode(categoria.trim(), "UTF-8");
        }
        JSONArray arreglo = cliente.lista(ruta);
        List<Producto> productos = new ArrayList<Producto>();
        for (int i = 0; i < arreglo.length(); i++) {
            JSONObject obj = arreglo.optJSONObject(i);
            if (obj != null) {
                productos.add(desdeJson(obj));
            }
        }
        return productos;
    }

    public Producto buscar(long id) throws IOException, ApiException {
        return desdeJson(cliente.objeto("GET", RUTA + "/" + id, null));
    }

    public Producto crear(Producto producto) throws IOException, ApiException {
        return desdeJson(cliente.objeto("POST", RUTA, aJson(producto)));
    }

    public Producto actualizar(long id, Producto producto) throws IOException, ApiException {
        return desdeJson(cliente.objeto("PUT", RUTA + "/" + id, aJson(producto)));
    }

    public void eliminar(long id) throws IOException, ApiException {
        cliente.peticion("DELETE", RUTA + "/" + id, null);
    }

    // ------------------------------------------------------------ conversión JSON <-> Producto

    static Producto desdeJson(JSONObject o) {
        Producto p = new Producto();
        if (o.has("id") && !o.isNull("id")) p.setId(o.optLong("id"));
        p.setNombre(texto(o, "nombre"));
        p.setCategoria(texto(o, "categoria"));
        p.setTalla(texto(o, "talla"));
        p.setColor(texto(o, "color"));
        String precio = texto(o, "precio");
        if (precio != null && precio.length() > 0) {
            try {
                p.setPrecio(new BigDecimal(precio));
            } catch (NumberFormatException e) {
                p.setPrecio(BigDecimal.ZERO);
            }
        }
        if (o.has("stock") && !o.isNull("stock")) p.setStock(o.optInt("stock"));
        p.setDescripcion(texto(o, "descripcion"));
        p.setFechaIngreso(texto(o, "fechaIngreso"));
        return p;
    }

    static JSONObject aJson(Producto p) {
        try {
            JSONObject o = new JSONObject();
            o.put("nombre", p.getNombre());
            o.put("categoria", p.getCategoria());
            o.put("talla", p.getTalla());
            o.put("color", vacioANulo(p.getColor()));
            o.put("precio", p.getPrecio());
            o.put("stock", p.getStock());
            o.put("descripcion", vacioANulo(p.getDescripcion()));
            o.put("fechaIngreso", vacioANulo(p.getFechaIngreso()));
            return o;
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Object vacioANulo(String valor) {
        return valor == null || valor.trim().length() == 0 ? JSONObject.NULL : valor.trim();
    }

    private static String texto(JSONObject o, String campo) {
        return o.isNull(campo) ? null : o.optString(campo, null);
    }
}
