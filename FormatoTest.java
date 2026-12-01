package co.ayb.movil;

import co.ayb.movil.datos.Configuracion;
import co.ayb.movil.util.Formato;

import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;

/** Pruebas unitarias de los formatos de presentación y de la dirección del servidor. */
public class FormatoTest {

    @Test
    public void precioEnPesosColombianos() {
        assertEquals("$ 45.000", Formato.precio(new BigDecimal("45000")));
        assertEquals("$ 119.900", Formato.precio(new BigDecimal("119900.00")));
        assertEquals("$ 1.250.000,50", Formato.precio(new BigDecimal("1250000.5")));
        assertEquals("$ 0", Formato.precio(null));
    }

    @Test
    public void precioEditable() {
        assertEquals("45000", Formato.precioEditable(new BigDecimal("45000.00")));
        assertEquals("45000.5", Formato.precioEditable(new BigDecimal("45000.50")));
        assertEquals("", Formato.precioEditable(null));
    }

    @Test
    public void textoDelStock() {
        assertEquals("Agotado", Formato.stock(0));
        assertEquals("Agotado", Formato.stock(null));
        assertEquals("1 unidad", Formato.stock(1));
        assertEquals("10 unidades", Formato.stock(10));
    }

    @Test
    public void direccionDelServidor() {
        assertEquals("http://192.168.1.10:8080", Configuracion.normalizar(" 192.168.1.10:8080/ "));
        assertEquals("https://abc.trycloudflare.com", Configuracion.normalizar("https://abc.trycloudflare.com//"));
        assertEquals("http://10.0.2.2:8080", Configuracion.normalizar("http://10.0.2.2:8080"));
        assertEquals("", Configuracion.normalizar(null));
    }
}
