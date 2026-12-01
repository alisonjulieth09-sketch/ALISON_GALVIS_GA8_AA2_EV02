#!/usr/bin/env bash
# Tienda de Ropa AYB · app móvil · GA8-220501096-AA2-EV02
# Compila el APK con las herramientas del SDK de Android desde la línea de comandos
# (es lo mismo que hace Android Studio por dentro: aapt -> javac -> dex -> zipalign -> apksigner).
#
#   ./construir_apk.sh           compila y firma salida/TiendaAYB.apk
#   ./construir_apk.sh pruebas   ejecuta las pruebas unitarias (JUnit)
#
# Normalmente se ejecuta dentro de Docker (ver Dockerfile y ../tienda.sh apk), así no hay que
# instalar nada. En Ubuntu también funciona directo:
#   sudo apt install default-jdk-headless android-sdk-platform-23 aapt apksigner zipalign dalvik-exchange junit4
set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_SDK:-/usr/lib/android-sdk}"
ANDROID_JAR="$SDK/platforms/android-23/android.jar"
PAQUETE="co.ayb.movil"
VERSION_CODE="${VERSION_CODE:-1}"
VERSION_NOMBRE="${VERSION_NOMBRE:-1.0}"
MIN_SDK=21      # Android 5.0
TARGET_SDK=34   # Android 14
APP="app/src/main"
TMP="build"
SALIDA="salida"
KS="firma/tienda-ayb.jks"; KS_PASS="tiendaayb"; KS_ALIAS="tienda-ayb"

[ -f "$ANDROID_JAR" ] || { echo "No se encontró $ANDROID_JAR (instale android-sdk-platform-23)." >&2; exit 1; }
DX="$(command -v dalvik-exchange || command -v dx || true)"

primero() { local f; for f in "$@"; do [ -f "$f" ] && { echo "$f"; return; }; done; echo ""; }

pruebas() {
    local junit hamcrest
    junit="$(primero /usr/share/java/junit4.jar /opt/gradle*/lib/junit-4*.jar)"
    hamcrest="$(primero /usr/share/java/hamcrest-core.jar /usr/share/java/hamcrest.jar /opt/gradle*/lib/hamcrest-core*.jar)"
    [ -n "$junit" ] || { echo "Falta JUnit 4 (sudo apt install junit4)" >&2; exit 1; }
    rm -rf "$TMP/pruebas"; mkdir -p "$TMP/pruebas"
    # Las clases que se prueban son Java puro (util y Configuracion.normalizar).
    javac -nowarn -encoding UTF-8 -d "$TMP/pruebas" -cp "$junit:$ANDROID_JAR" \
        $(find "$APP/java/co/ayb/movil/util" -name 'Validador.java' -o -name 'Formato.java' | sort) \
        "$APP/java/co/ayb/movil/datos/Configuracion.java" \
        $(find app/src/test/java -name '*.java' | sort)
    echo "== Pruebas unitarias (JUnit) =="
    java -cp "$TMP/pruebas:$junit:$hamcrest:$ANDROID_JAR" org.junit.runner.JUnitCore \
        co.ayb.movil.ValidadorTest co.ayb.movil.FormatoTest
}

compilar() {
    rm -rf "$TMP"; mkdir -p "$TMP/gen" "$TMP/clases" "$SALIDA"

    echo "1/6 Manifiesto (paquete $PAQUETE, versión $VERSION_NOMBRE, minSdk $MIN_SDK, targetSdk $TARGET_SDK)"
    # En Android Studio estos datos están en app/build.gradle; aquí se agregan al manifiesto.
    sed -e "s|<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\">|<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\" package=\"$PAQUETE\" android:versionCode=\"$VERSION_CODE\" android:versionName=\"$VERSION_NOMBRE\">\n    <uses-sdk android:minSdkVersion=\"$MIN_SDK\" android:targetSdkVersion=\"$TARGET_SDK\" />|" \
        "$APP/AndroidManifest.xml" > "$TMP/AndroidManifest.xml"

    echo "2/6 Recursos (aapt): layouts, textos, colores, íconos -> R.java"
    aapt package -f -m -J "$TMP/gen" -M "$TMP/AndroidManifest.xml" -S "$APP/res" -I "$ANDROID_JAR" \
        -F "$TMP/recursos.apk" --auto-add-overlay

    echo "3/6 Código Java (javac)"
    javac -nowarn -Xlint:-options -source 8 -target 8 -encoding UTF-8 -bootclasspath "$ANDROID_JAR" \
        -d "$TMP/clases" $(find "$TMP/gen" "$APP/java" -name '*.java' | sort)

    echo "4/6 Bytecode Dalvik (dex)"
    "$DX" --dex --min-sdk-version="$MIN_SDK" --output="$TMP/classes.dex" "$TMP/clases"

    echo "5/6 Empaquetar y alinear (aapt + zipalign)"
    cp "$TMP/recursos.apk" "$TMP/sin_firmar.apk"
    (cd "$TMP" && aapt add -k sin_firmar.apk classes.dex >/dev/null)
    zipalign -f -p 4 "$TMP/sin_firmar.apk" "$TMP/alineado.apk"

    echo "6/6 Firmar (apksigner v1 + v2)"
    apksigner sign --ks "$KS" --ks-pass "pass:$KS_PASS" --ks-key-alias "$KS_ALIAS" --key-pass "pass:$KS_PASS" \
        --min-sdk-version "$MIN_SDK" --out "$SALIDA/TiendaAYB.apk" "$TMP/alineado.apk"
    apksigner verify "$SALIDA/TiendaAYB.apk"
    rm -f "$SALIDA/TiendaAYB.apk.idsig"

    echo "------------------------------------------------------------"
    echo " APK listo: $(pwd)/$SALIDA/TiendaAYB.apk ($(du -h "$SALIDA/TiendaAYB.apk" | cut -f1))"
    echo "------------------------------------------------------------"
}

case "${1:-apk}" in
    pruebas) pruebas ;;
    apk)     compilar ;;
    todo)    pruebas; compilar ;;
    *)       echo "Uso: ./construir_apk.sh [apk|pruebas|todo]"; exit 1 ;;
esac
