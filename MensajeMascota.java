package co.ayb.movil.modelo;

/** Mensaje de voz que el administrador envía con ./tienda.sh decir "...". */
public class MensajeMascota {

    private final long id;
    private final String texto;
    private final long epoch;
    private final long ahora;

    public MensajeMascota(long id, String texto, long epoch, long ahora) {
        this.id = id;
        this.texto = texto;
        this.epoch = epoch;
        this.ahora = ahora;
    }

    public long getId() { return id; }
    public String getTexto() { return texto; }

    /** Milisegundos que han pasado desde que se envió (según el reloj del servidor). */
    public long getAntiguedad() { return ahora - epoch; }
}
