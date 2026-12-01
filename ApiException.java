package co.ayb.movil.datos;

import java.util.ArrayList;
import java.util.List;

/** Error devuelto por la API (400, 401, 404, 409...) con su mensaje y la lista de errores por campo. */
public class ApiException extends Exception {

    private final int codigo;
    private final List<String> errores;

    public ApiException(int codigo, String mensaje, List<String> errores) {
        super(mensaje);
        this.codigo = codigo;
        this.errores = errores == null ? new ArrayList<String>() : errores;
    }

    public int getCodigo() { return codigo; }
    public List<String> getErrores() { return errores; }

    /** Mensaje completo para mostrar en pantalla. */
    public String getDetalle() {
        StringBuilder sb = new StringBuilder(getMessage() == null ? "Error" : getMessage());
        for (String e : errores) {
            sb.append("\n• ").append(e);
        }
        return sb.toString();
    }
}
