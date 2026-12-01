package co.ayb.movil.util;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Ejecuta las llamadas a la API en un hilo secundario y entrega el resultado en el hilo
 * principal (Android no permite usar la red en el hilo de la interfaz).
 */
public final class Tarea {

    public interface Trabajo<T> {
        T ejecutar() throws Exception;
    }

    public interface Resultado<T> {
        void listo(T valor);

        void error(Exception e);
    }

    private static final ExecutorService HILOS = Executors.newFixedThreadPool(3);
    private static final Handler PRINCIPAL = new Handler(Looper.getMainLooper());

    private Tarea() {
    }

    public static <T> void ejecutar(final Trabajo<T> trabajo, final Resultado<T> resultado) {
        HILOS.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final T valor = trabajo.ejecutar();
                    PRINCIPAL.post(new Runnable() {
                        @Override
                        public void run() {
                            resultado.listo(valor);
                        }
                    });
                } catch (final Exception e) {
                    PRINCIPAL.post(new Runnable() {
                        @Override
                        public void run() {
                            resultado.error(e);
                        }
                    });
                }
            }
        });
    }
}
