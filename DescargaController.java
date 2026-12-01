package co.ayb.auth.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Descarga de la app móvil (GA8-220501096-AA2-EV02).
 * El APK lo compila ./tienda.sh apk (en Docker) y queda en ./apk/TiendaAYB.apk;
 * desde el celular se descarga abriendo http(s)://servidor/app
 */
@RestController
public class DescargaController {

    private static final MediaType APK = MediaType.parseMediaType("application/vnd.android.package-archive");

    @Value("${APK_RUTA:./apk/TiendaAYB.apk}")
    private String rutaApk;

    @GetMapping({"/app", "/descargas/TiendaAYB.apk"})
    public ResponseEntity<?> descargar() {
        File archivo = new File(rutaApk);
        if (!archivo.isFile()) {
            Map<String, Object> respuesta = new LinkedHashMap<>();
            respuesta.put("success", false);
            respuesta.put("message", "La app todavía no se ha compilado. En el servidor ejecute: sudo ./tienda.sh apk");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
        }
        return ResponseEntity.ok()
                .contentType(APK)
                .contentLength(archivo.length())
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"TiendaAYB.apk\"")
                .header(HttpHeaders.CACHE_CONTROL, "no-cache")
                .body(new FileSystemResource(archivo));
    }
}
