package co.ayb.auth.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Mensajes de voz de la mascota.
 * El administrador envía un texto desde el servidor (./tienda.sh decir "...") y la pantalla
 * de la tienda lo muestra y lo lee en voz alta. Solo se guarda el último mensaje, en memoria.
 */
@RestController
@RequestMapping("/api/mensajes")
public class MensajeController {

    private static final int MAXIMO = 300;

    private final AtomicLong secuencia = new AtomicLong();
    private volatile Map<String, Object> ultimo;

    // Clave que solo conoce el administrador (se genera en config.env).
    @Value("${CLAVE_ADMIN:}")
    private String claveAdmin;

    @PostMapping
    public ResponseEntity<Map<String, Object>> enviar(
            @RequestHeader(value = "X-Clave-Admin", required = false) String clave,
            @RequestBody Map<String, String> cuerpo) {

        if (!claveValida(clave)) {
            return respuesta(HttpStatus.FORBIDDEN, "No autorizado para enviar mensajes");
        }
        String texto = cuerpo == null ? null : cuerpo.get("texto");
        if (texto == null || texto.isBlank()) {
            return respuesta(HttpStatus.BAD_REQUEST, "El mensaje es obligatorio");
        }
        texto = texto.trim();
        if (texto.length() > MAXIMO) {
            return respuesta(HttpStatus.BAD_REQUEST, "El mensaje no puede superar " + MAXIMO + " caracteres");
        }

        Map<String, Object> mensaje = new LinkedHashMap<>();
        mensaje.put("id", secuencia.incrementAndGet());
        mensaje.put("texto", texto);
        mensaje.put("fecha", Instant.now().toString());
        mensaje.put("epoch", System.currentTimeMillis());
        ultimo = mensaje;

        Map<String, Object> ok = new LinkedHashMap<>(mensaje);
        ok.put("success", true);
        return ResponseEntity.status(HttpStatus.CREATED).body(ok);
    }

    // La pantalla pregunta cada pocos segundos si hay un mensaje nuevo (id mayor que "desde").
    @GetMapping("/ultimo")
    public ResponseEntity<Map<String, Object>> ultimo(@RequestParam(defaultValue = "0") long desde) {
        Map<String, Object> mensaje = ultimo;
        if (mensaje == null || (long) mensaje.get("id") <= desde) {
            return ResponseEntity.noContent().build();
        }
        Map<String, Object> copia = new LinkedHashMap<>(mensaje);
        copia.put("ahora", System.currentTimeMillis());
        return ResponseEntity.ok(copia);
    }

    private boolean claveValida(String clave) {
        if (claveAdmin == null || claveAdmin.isBlank() || clave == null) {
            return false;
        }
        return MessageDigest.isEqual(
                claveAdmin.getBytes(StandardCharsets.UTF_8),
                clave.getBytes(StandardCharsets.UTF_8));
    }

    private ResponseEntity<Map<String, Object>> respuesta(HttpStatus estado, String mensaje) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("success", false);
        r.put("message", mensaje);
        return ResponseEntity.status(estado).body(r);
    }
}
