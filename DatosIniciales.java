package co.ayb.auth.config;

import co.ayb.auth.model.Producto;
import co.ayb.auth.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Carga productos de ejemplo la primera vez que se ejecuta la aplicación.
@Configuration
public class DatosIniciales {

    @Bean
    CommandLineRunner cargarProductos(ProductoRepository repositorio) {
        return args -> {
            if (repositorio.count() > 0) {
                return;
            }
            List<Producto> productos = List.of(
                    producto("Camiseta básica", "Camisetas", "M", "Blanco", "45000", 10,
                            "Camiseta de algodón para dama.", 30),
                    producto("Jean tiro alto", "Jeans", "8", "Azul", "119900", 6,
                            "Jean bota recta en dril elástico.", 20),
                    producto("Vestido floral", "Vestidos", "S", "Rosado", "135000", 4,
                            "Vestido corto con estampado floral.", 12),
                    producto("Bolso de mano", "Accesorios", "Única", "Negro", "89900", 0,
                            "Bolso en cuero sintético.", 5)
            );
            repositorio.saveAll(productos);
        };
    }

    private Producto producto(String nombre, String categoria, String talla, String color,
                              String precio, int stock, String descripcion, int diasAtras) {
        Producto p = new Producto(nombre, categoria, talla, color, new BigDecimal(precio), stock, descripcion);
        p.setFechaIngreso(LocalDate.now().minusDays(diasAtras));
        return p;
    }
}
