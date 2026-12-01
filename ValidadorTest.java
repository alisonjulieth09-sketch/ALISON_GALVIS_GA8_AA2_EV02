package co.ayb.movil;

import co.ayb.movil.util.Validador;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

/**
 * Pruebas unitarias del módulo de validaciones (formularios de registro, login y productos).
 * Se ejecutan en el computador, sin emulador: ./gradlew test  (o ./construir_apk.sh pruebas)
 */
public class ValidadorTest {

    // ---------------------------------------------------------------- usuario y contraseña (HU01, HU02)

    @Test
    public void usuarioValido() {
        assertNull(Validador.usuario("alison_galvis"));
        assertNull(Validador.usuario("ali.son2"));
    }

    @Test
    public void usuarioObligatorio() {
        assertEquals("El usuario es obligatorio", Validador.usuario("   "));
        assertEquals("El usuario es obligatorio", Validador.usuario(null));
    }

    @Test
    public void usuarioMuyCorto() {
        assertEquals("El usuario debe tener mínimo 3 caracteres", Validador.usuario("al"));
    }

    @Test
    public void usuarioConCaracteresEspeciales() {
        assertNotNull(Validador.usuario("alison#1"));
        assertNotNull(Validador.usuario("alison galvis"));
        assertNotNull(Validador.usuario("añil"));
    }

    @Test
    public void passwordReglas() {
        assertEquals("La contraseña es obligatoria", Validador.password(""));
        assertEquals("La contraseña debe tener mínimo 6 caracteres", Validador.password("abc12"));
        assertEquals("La contraseña no puede contener espacios", Validador.password("clave 123"));
        assertNull(Validador.password("Clave123"));
    }

    @Test
    public void passwordSeguraExigeLetrasYNumeros() {
        assertEquals("La contraseña debe combinar letras y números", Validador.passwordSegura("solotexto"));
        assertEquals("La contraseña debe combinar letras y números", Validador.passwordSegura("12345678"));
        assertNull(Validador.passwordSegura("Clave123"));
    }

    @Test
    public void confirmacionDeContrasena() {
        assertEquals("Debe confirmar la contraseña", Validador.confirmacion("", "Clave123"));
        assertEquals("Las contraseñas no coinciden", Validador.confirmacion("Clave124", "Clave123"));
        assertNull(Validador.confirmacion("Clave123", "Clave123"));
    }

    // ---------------------------------------------------------------- producto (HU03, HU05)

    @Test
    public void nombreProducto() {
        assertNull(Validador.nombreProducto("Camiseta básica, talla M"));
        assertEquals("El nombre es obligatorio", Validador.nombreProducto(""));
        assertEquals("El nombre debe tener mínimo 3 caracteres", Validador.nombreProducto("Ab"));
        assertEquals("El nombre no puede tener caracteres especiales (@, #, $, %, &, *, etc.)",
                Validador.nombreProducto("Camiseta #1"));
    }

    @Test
    public void nombreProductoMuyLargo() {
        StringBuilder largo = new StringBuilder();
        for (int i = 0; i < 121; i++) largo.append('a');
        assertEquals("El nombre no puede superar 120 caracteres", Validador.nombreProducto(largo.toString()));
    }

    @Test
    public void categoriaYTallaObligatorias() {
        assertEquals("Debe seleccionar una categoría", Validador.categoria(""));
        assertEquals("Debe seleccionar una talla", Validador.talla(null));
        assertNull(Validador.categoria("Jeans"));
        assertNull(Validador.talla("Única"));
    }

    @Test
    public void colorSoloLetrasYOpcional() {
        assertNull(Validador.color(""));
        assertNull(Validador.color("Azul rey"));
        assertEquals("El color solo puede contener letras", Validador.color("Azul2"));
    }

    @Test
    public void precio() {
        assertNull(Validador.precio("45000"));
        assertNull(Validador.precio("45000,50"));
        assertEquals("El precio es obligatorio", Validador.precio(""));
        assertEquals("El precio no puede ser negativo", Validador.precio("-100"));
        assertEquals("El precio debe ser mayor que 0", Validador.precio("0"));
        assertEquals("El precio debe ser un número válido (máximo 2 decimales)", Validador.precio("12abc"));
        assertEquals("El precio debe ser un número válido (máximo 2 decimales)", Validador.precio("10.555"));
        assertEquals("El precio no puede superar 99.999.999", Validador.precio("100000000"));
    }

    @Test
    public void stock() {
        assertNull(Validador.stock("0"));
        assertNull(Validador.stock("15"));
        assertEquals("El stock es obligatorio", Validador.stock(" "));
        assertEquals("El stock no puede ser negativo", Validador.stock("-1"));
        assertEquals("El stock debe ser un número entero (sin decimales ni letras)", Validador.stock("2.5"));
        assertEquals("El stock no puede superar 100.000 unidades", Validador.stock("100001"));
        assertEquals("El stock no puede superar 100.000 unidades", Validador.stock("99999999999"));
    }

    @Test
    public void fechaDeIngreso() {
        // "Hoy" fijo: 29 de noviembre de 2026
        assertNull(Validador.fecha("2026-11-29", 2026, 11, 29));
        assertNull(Validador.fecha("2024-02-29", 2026, 11, 29)); // año bisiesto
        assertEquals("La fecha de ingreso es obligatoria", Validador.fecha("", 2026, 11, 29));
        assertEquals("La fecha debe tener el formato AAAA-MM-DD", Validador.fecha("29/11/2026", 2026, 11, 29));
        assertEquals("La fecha no es válida", Validador.fecha("2026-02-30", 2026, 11, 29));
        assertEquals("La fecha no es válida", Validador.fecha("2025-02-29", 2026, 11, 29));
        assertEquals("La fecha no es válida", Validador.fecha("2026-13-01", 2026, 11, 29));
        assertEquals("La fecha de ingreso no puede ser futura", Validador.fecha("2026-11-30", 2026, 11, 29));
        assertEquals("La fecha de ingreso no puede ser anterior al año 2000", Validador.fecha("1999-12-31", 2026, 11, 29));
    }

    @Test
    public void descripcion() {
        assertNull(Validador.descripcion(""));
        assertNull(Validador.descripcion("Camiseta de algodón"));
        assertEquals("La descripción no puede contener los caracteres < o >",
                Validador.descripcion("<script>alert(1)</script>"));
    }
}
