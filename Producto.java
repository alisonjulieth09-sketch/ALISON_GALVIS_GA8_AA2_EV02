package co.ayb.movil.modelo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Capa de modelo: representa una prenda o accesorio de la Tienda de Ropa AYB.
 * Tiene los mismos campos que la entidad Producto de la API (Spring Boot).
 */
public class Producto implements Serializable {

    private Long id;
    private String nombre;
    private String categoria;
    private String talla;
    private String color;
    private BigDecimal precio;
    private Integer stock;
    private String descripcion;
    private String fechaIngreso; // formato AAAA-MM-DD

    public Producto() {
    }

    public Producto(String nombre, String categoria, String talla, String color,
                    BigDecimal precio, Integer stock, String descripcion, String fechaIngreso) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.talla = talla;
        this.color = color;
        this.precio = precio;
        this.stock = stock;
        this.descripcion = descripcion;
        this.fechaIngreso = fechaIngreso;
    }

    public boolean estaAgotado() {
        return stock == null || stock <= 0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getTalla() { return talla; }
    public void setTalla(String talla) { this.talla = talla; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(String fechaIngreso) { this.fechaIngreso = fechaIngreso; }
}
