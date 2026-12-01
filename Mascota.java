package co.ayb.movil.ui;

import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.TextView;

import co.ayb.movil.datos.ClienteHttp;
import co.ayb.movil.datos.MensajeRepositorio;
import co.ayb.movil.modelo.MensajeMascota;
import co.ayb.movil.util.Tarea;

import java.util.Locale;

/**
 * Camí, la mascota de la tienda: cada pocos segundos pregunta a la API si el administrador
 * envió un mensaje (./tienda.sh decir "...") y lo muestra y lo lee en voz alta (TextToSpeech).
 */
public class Mascota implements TextToSpeech.OnInitListener {

    private static final long INTERVALO_MS = 4000;
    private static final long VIGENCIA_MS = 2 * 60 * 1000; // al abrir solo se dice un mensaje reciente

    private final BaseActivity pantalla;
    private final View caja;
    private final TextView texto;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextToSpeech voz;
    private boolean vozLista;
    private boolean activa;
    private boolean primeraConsulta = true;
    private long ultimoId;
    private String ultimoTexto = "";

    public Mascota(BaseActivity pantalla, View caja, TextView texto, View escuchar, View cerrar) {
        this.pantalla = pantalla;
        this.caja = caja;
        this.texto = texto;
        voz = new TextToSpeech(pantalla.getApplicationContext(), this);
        escuchar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hablar(ultimoTexto);
            }
        });
        cerrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                caja.setVisibility(View.GONE);
                if (voz != null) voz.stop();
            }
        });
    }

    @Override
    public void onInit(int estado) {
        if (estado != TextToSpeech.SUCCESS || voz == null) return;
        // Prefiere la voz de Colombia; si no está instalada, otra en español.
        Locale[] opciones = {new Locale("es", "CO"), new Locale("es", "US"), new Locale("es", "MX"), new Locale("es", "ES"), new Locale("es")};
        for (Locale l : opciones) {
            int r = voz.setLanguage(l);
            if (r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED) {
                vozLista = true;
                break;
            }
        }
        voz.setPitch(1.05f);
    }

    public void iniciar() {
        activa = true;
        handler.removeCallbacks(consulta);
        handler.post(consulta);
    }

    public void detener() {
        activa = false;
        handler.removeCallbacks(consulta);
    }

    public void liberar() {
        detener();
        if (voz != null) {
            voz.stop();
            voz.shutdown();
            voz = null;
        }
    }

    private final Runnable consulta = new Runnable() {
        @Override
        public void run() {
            if (!activa) return;
            final MensajeRepositorio repo = new MensajeRepositorio(
                    new ClienteHttp(pantalla.configuracion().getServidor()));
            final long desde = ultimoId;
            Tarea.ejecutar(new Tarea.Trabajo<MensajeMascota>() {
                @Override
                public MensajeMascota ejecutar() throws Exception {
                    return repo.ultimo(desde);
                }
            }, new Tarea.Resultado<MensajeMascota>() {
                @Override
                public void listo(MensajeMascota m) {
                    if (m != null && m.getId() > ultimoId) {
                        ultimoId = m.getId();
                        // Al abrir la pantalla no se repiten mensajes viejos.
                        if (!primeraConsulta || m.getAntiguedad() < VIGENCIA_MS) {
                            mostrar(m.getTexto());
                        }
                    }
                    primeraConsulta = false;
                    programar();
                }

                @Override
                public void error(Exception e) {
                    // Servidores sin la mascota o sin conexión: se vuelve a intentar más tarde.
                    primeraConsulta = false;
                    programar();
                }
            });
        }
    };

    private void programar() {
        if (activa) handler.postDelayed(consulta, INTERVALO_MS);
    }

    private void mostrar(String mensaje) {
        if (!pantalla.activa()) return;
        ultimoTexto = mensaje;
        texto.setText(mensaje);
        caja.setVisibility(View.VISIBLE);
        hablar(mensaje);
    }

    @SuppressWarnings("deprecation")
    private void hablar(String frase) {
        if (voz == null || !vozLista || frase == null || frase.length() == 0) return;
        voz.speak(frase, TextToSpeech.QUEUE_FLUSH, null);
    }
}
