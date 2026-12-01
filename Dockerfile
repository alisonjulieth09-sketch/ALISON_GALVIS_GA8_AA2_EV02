# Tienda de Ropa AYB · app móvil (Android) · GA8-220501096-AA2-EV02
# Compila el APK dentro de un contenedor: no hay que instalar Android Studio ni el SDK.
# Se usa con:  sudo ./tienda.sh apk   (desde la carpeta del proyecto)
FROM ubuntu:24.04
ENV DEBIAN_FRONTEND=noninteractive LANG=C.UTF-8 TZ=America/Bogota

# JDK + herramientas del SDK de Android (plataforma API 23, aapt, dex, zipalign, apksigner) + JUnit 4
RUN apt-get update \
 && apt-get install -y --no-install-recommends \
        default-jdk-headless android-sdk-platform-23 aapt dalvik-exchange zipalign apksigner \
        junit4 libhamcrest-java \
 && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY . .
# Pruebas unitarias y luego el APK firmado en /app/salida/TiendaAYB.apk
RUN chmod +x construir_apk.sh && ./construir_apk.sh todo
CMD ["ls", "-l", "/app/salida"]
