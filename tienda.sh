#!/usr/bin/env bash
# Tienda de Ropa AYB · GA8-220501096-AA2-EV02 · administración con Docker (web + app Android).
# Solo toca ESTA carpeta y el proyecto Docker "tienda-ayb".
set -euo pipefail
cd "$(dirname "$0")"

PROYECTO="tienda-ayb"
CONTENEDOR="tienda-ayb"
CONF="config.env"

[ -f "$CONF" ] || cat > "$CONF" <<'TXT'
# Tienda de Ropa AYB · configuración (después de cambiarla: ./tienda.sh reiniciar)
PUERTO=8080
# 0.0.0.0 = se entra desde otros equipos de la red | 127.0.0.1 = solo desde este equipo
INTERFAZ=0.0.0.0
# unless-stopped = arranca sola con el equipo | no = solo cuando se enciende a mano
REINICIO=unless-stopped
# Consola H2 en /h2-console (true / false). Se apaga sola al publicar por internet.
CONSOLA_H2=false
TXT
grep -q '^CLAVE_ADMIN=' "$CONF" || echo "CLAVE_ADMIN=$(LC_ALL=C tr -dc 'A-Za-z0-9' </dev/urandom | head -c 24 || true)" >> "$CONF"
chmod 600 "$CONF"

if command -v docker >/dev/null 2>&1 && docker compose version >/dev/null 2>&1; then
    MOTOR=docker; COMPOSE=(docker compose)
elif command -v podman >/dev/null 2>&1 && podman compose version >/dev/null 2>&1; then
    MOTOR=podman; COMPOSE=(podman compose)
else
    echo "Se necesita Docker con 'docker compose' (o Podman con compose)." >&2
    echo "Ubuntu/Debian: sudo apt install docker.io docker-compose-plugin" >&2
    exit 1
fi
if ! $MOTOR info >/dev/null 2>&1; then
    echo "No hay permiso para usar $MOTOR o el servicio está apagado." >&2
    echo "  - Ejecute con sudo:  sudo ./tienda.sh $*" >&2
    echo "  - O encienda el servicio:  sudo systemctl start docker" >&2
    exit 1
fi

mkdir -p tunel datos apk
IMAGEN_APK="localhost/tienda-ayb-apk:ga8-ev02"

compose() { "${COMPOSE[@]}" -p "$PROYECTO" -f docker-compose.yml --env-file "$CONF" "$@"; }
valor() { grep -E "^$1=" "$CONF" | tail -1 | cut -d= -f2-; }
fijar() { grep -q "^$1=" "$CONF" && sed -i "s|^$1=.*|$1=$2|" "$CONF" || echo "$1=$2" >> "$CONF"; }
corriendo() { $MOTOR ps --format '{{.Names}}' | grep -qx "$CONTENEDOR"; }
ip_local() { hostname -I 2>/dev/null | awk '{print $1}'; }
enlace() {
    if [ "$(valor INTERFAZ)" = "127.0.0.1" ] || [ -z "$(ip_local)" ]; then
        echo "http://localhost:$(valor PUERTO)/"
    else
        echo "http://$(ip_local):$(valor PUERTO)/"
    fi
}
puerto_libre() {
    local p; p="$(valor PUERTO)"
    corriendo && return 0
    if command -v ss >/dev/null 2>&1 && ss -ltnH "sport = :$p" 2>/dev/null | grep -q .; then
        echo "El puerto $p ya lo usa otro programa o contenedor:" >&2
        ss -ltnp "sport = :$p" 2>/dev/null | tail -n +2 >&2
        echo "Cámbielo en $CONF (PUERTO=8081, por ejemplo) y vuelva a intentar." >&2
        exit 1
    fi
}
esperar() {
    echo "Esperando a que la aplicación arranque (la primera vez tarda unos minutos)..."
    for _ in $(seq 1 120); do
        curl -fs -o /dev/null "http://127.0.0.1:$(valor PUERTO)/" && return 0
        corriendo || { echo "El contenedor se detuvo. Revise: ./tienda.sh logs" >&2; exit 1; }
        sleep 2
    done
    echo "La aplicación no respondió a tiempo. Revise: ./tienda.sh logs" >&2
    exit 1
}

# ---------------------------------------------------------------- enlace público (Cloudflare)
asegurar_cloudflared() {
    command -v cloudflared >/dev/null 2>&1 && return 0
    echo "Instalando cloudflared..."
    local arq destino="/usr/local/bin/cloudflared"
    arq="$(uname -m)"; [ "$arq" = x86_64 ] && arq=amd64; [ "$arq" = aarch64 ] && arq=arm64
    [ -w /usr/local/bin ] || destino="$HOME/.local/bin/cloudflared"
    mkdir -p "$(dirname "$destino")"
    curl -fsSL "https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-${arq}" -o "$destino"
    chmod +x "$destino"
    export PATH="$(dirname "$destino"):$PATH"
}
tunel_activo() { [ -f tunel/tunel.pid ] && kill -0 "$(cat tunel/tunel.pid)" 2>/dev/null; }
cerrar_tunel() {
    if [ -f tunel/tunel.pid ]; then kill "$(cat tunel/tunel.pid)" 2>/dev/null || true; fi
    rm -f tunel/tunel.pid tunel/tunel.url tunel/tunel.log
}
mensaje() {
    cat <<MSG
============================================================
 Tienda de Ropa AYB · GA8-220501096-AA2-EV02
------------------------------------------------------------
   Enlace por internet:  $1
   (se abre desde cualquier celular o computador)

   App Android:          ${1}app
   (en la app: Servidor -> pegar el enlace de arriba)

   1. Pestaña «Registrarse»: crear usuario y contraseña.
   2. «Iniciar sesión».
   3. Registrar, consultar, editar y eliminar productos.
============================================================
 El enlace dura mientras este equipo esté encendido.
 Para cerrarlo: ./tienda.sh despublicar
MSG
}
publicar() {
    # La consola H2 nunca queda abierta a internet.
    if [ "$(valor CONSOLA_H2)" = "true" ]; then
        echo "Apagando la consola H2 antes de publicar..."
        fijar CONSOLA_H2 false
        corriendo && compose up -d >/dev/null
    fi
    if ! corriendo; then puerto_libre; compose up -d --build; fi
    esperar
    asegurar_cloudflared
    cerrar_tunel
    echo "Abriendo enlace por internet (tarda unos segundos)..."
    nohup cloudflared tunnel --no-autoupdate --url "http://localhost:$(valor PUERTO)" > tunel/tunel.log 2>&1 &
    echo $! > tunel/tunel.pid
    local url=""
    for _ in $(seq 1 45); do
        url="$(grep -oE 'https://[a-z0-9-]+\.trycloudflare\.com' tunel/tunel.log | head -1 || true)"
        [ -n "$url" ] && break; sleep 1
    done
    [ -n "$url" ] || { echo "No se pudo abrir el túnel. Revise tunel/tunel.log" >&2; cat tunel/tunel.log >&2 || true; cerrar_tunel; exit 1; }
    echo "$url/" > tunel/tunel.url
    mensaje "$url/"
}

# ---------------------------------------------------------------- mascota que habla
enviar_mensaje() {
    local esc
    esc="$(printf '%s' "$1" | tr '\n\r\t' '   ' | sed 's/\\/\\\\/g; s/"/\\"/g')"
    curl -s -o /dev/null -w '%{http_code}' -X POST "http://127.0.0.1:$(valor PUERTO)/api/mensajes" \
        -H 'Content-Type: application/json; charset=utf-8' -H "X-Clave-Admin: $(valor CLAVE_ADMIN)" \
        --data-binary "{\"texto\":\"$esc\"}" || true
}
decir() {
    local texto="$*" codigo
    [ -n "$texto" ] || { echo 'Uso: ./tienda.sh decir "Hola Alison, ahora haz el paso 3"'; exit 1; }
    corriendo || { echo "La tienda está apagada: ./tienda.sh iniciar" >&2; exit 1; }
    codigo="$(enviar_mensaje "$texto")"
    if [ "$codigo" = "403" ]; then
        # El contenedor se creó antes de existir la clave: se recrea con la configuración actual.
        echo "Aplicando la clave de mensajes (unos segundos)..."
        compose up -d --force-recreate >/dev/null; esperar
        codigo="$(enviar_mensaje "$texto")"
    fi
    case "$codigo" in
        201) echo "🗣️  Enviado. Lo dirá la mascota en las pantallas abiertas: \"$texto\"" ;;
        400) echo "Mensaje vacío o de más de 300 caracteres." >&2; exit 1 ;;
        404) echo "Esta versión no tiene la mascota: ./tienda.sh actualizar" >&2; exit 1 ;;
        *)   echo "No se pudo enviar (código $codigo). Revise: ./tienda.sh logs" >&2; exit 1 ;;
    esac
}
conversar() {
    corriendo || { echo "La tienda está apagada: ./tienda.sh iniciar" >&2; exit 1; }
    echo "Escriba lo que debe decir la mascota y pulse Enter. Para salir: Ctrl + C"
    local linea
    while IFS= read -r -p "🗣️  > " linea; do
        [ -n "$linea" ] && decir "$linea"
    done
}

# ---------------------------------------------------------------- app móvil (Android)
info_apk() {
    if [ -f apk/TiendaAYB.apk ]; then
        echo " App Android (APK):    $(enlace)app"
        tunel_activo && echo " App por internet:     $(cat tunel/tunel.url)app" || true
    else
        echo " App Android:          sudo ./tienda.sh apk  (compila el APK)"
    fi
}
construir_apk() {
    echo "Compilando la app Android en Docker: pruebas unitarias + APK firmado"
    echo "(la primera vez descarga el SDK de Android y tarda unos minutos)..."
    $MOTOR build -t "$IMAGEN_APK" app-movil
    local tmp="tienda-ayb-apk-tmp"
    $MOTOR rm -f "$tmp" >/dev/null 2>&1 || true
    $MOTOR create --name "$tmp" "$IMAGEN_APK" >/dev/null
    $MOTOR cp "$tmp:/app/salida/TiendaAYB.apk" apk/TiendaAYB.apk
    $MOTOR rm "$tmp" >/dev/null
    # Si la tienda está encendida, se recrea solo si le falta la carpeta ./apk (versiones anteriores).
    corriendo && compose up -d >/dev/null 2>&1 || true
    echo "------------------------------------------------------------"
    echo " APK listo: $(pwd)/apk/TiendaAYB.apk ($(du -h apk/TiendaAYB.apk | cut -f1))"
    if corriendo; then
        echo " Descárguelo en el celular abriendo: $(enlace)app"
        tunel_activo && echo " o por internet:                     $(cat tunel/tunel.url)app" || true
    else
        echo " Para descargarlo desde el celular: sudo ./tienda.sh iniciar  y abrir  http://IP:PUERTO/app"
    fi
    echo " En Android: permitir «instalar apps desconocidas» para el navegador."
    echo "------------------------------------------------------------"
}

uso() {
    cat <<'TXT'
Uso: ./tienda.sh <comando>

  iniciar              Construye (la primera vez) y enciende; muestra el enlace
  apk                  Compila la app Android en Docker (pruebas + APK firmado) -> ./apk/TiendaAYB.apk
  detener | reiniciar | estado | logs
  decir "texto"        La mascota de la página dice el texto en voz alta (en todas las pantallas abiertas)
  conversar            Modo chat: cada línea que escriba la dice la mascota (Ctrl + C para salir)
  publicar             Enlace por INTERNET (Cloudflare): se abre desde cualquier parte
  despublicar | publicado
  info                 Enlaces de la aplicación
  abrir-puerto         Abre el puerto en el firewall (ufw o firewalld) para la red local
  con-consola | sin-consola   Encender / apagar la consola H2 (/h2-console)
  limpiar              Borra usuarios y productos (empezar las pruebas o el video de cero)
  respaldar            Copia ./datos a un .tar.gz con fecha
  siempre | a-demanda  Arranca sola con el equipo | solo a mano
  actualizar           Tras cambiar el código: reconstruye conservando ./datos
  desinstalar          Quita contenedor, imagen y red de ESTE proyecto (./datos se conserva)
TXT
}

cmd="${1:-}"; shift || true
case "$cmd" in
    iniciar)
        puerto_libre
        compose up -d --build
        esperar
        echo "------------------------------------------------------------"
        echo " Tienda de Ropa AYB:   $(enlace)"
        echo " En este equipo:       http://localhost:$(valor PUERTO)/"
        echo " Por internet:         ./tienda.sh publicar"
        info_apk
        if [ "$(valor CONSOLA_H2)" = "true" ]; then
            echo " Consola H2:           http://localhost:$(valor PUERTO)/h2-console  (JDBC: jdbc:h2:file:./data/aybdb, usuario sa)"
        fi
        echo "------------------------------------------------------------" ;;
    detener)    cerrar_tunel; compose stop ;;
    reiniciar)  compose up -d --force-recreate; esperar; echo "Lista: $(enlace)" ;;
    estado)     if corriendo; then echo "Encendida · $(enlace)"; else echo "Apagada (./tienda.sh iniciar)"; fi
                tunel_activo && echo "Publicada · $(cat tunel/tunel.url)" || true ;;
    logs)       $MOTOR logs -f --tail 200 "$CONTENEDOR" ;;
    apk)        construir_apk ;;
    decir)      decir "$@" ;;
    conversar)  conversar ;;
    publicar)   publicar ;;
    despublicar) cerrar_tunel; echo "Enlace público cerrado." ;;
    publicado)  if tunel_activo; then cat tunel/tunel.url; else echo "No hay enlace público abierto"; fi ;;
    info)       echo "Este equipo:  http://localhost:$(valor PUERTO)/"
                echo "Red local:    $(enlace)"
                tunel_activo && echo "Internet:     $(cat tunel/tunel.url)" || true
                info_apk ;;
    abrir-puerto)
        p="$(valor PUERTO)"
        if command -v ufw >/dev/null 2>&1; then ufw allow "$p/tcp" && echo "Abierto: $(enlace)"
        elif command -v firewall-cmd >/dev/null 2>&1; then firewall-cmd --permanent --add-port="$p/tcp" && firewall-cmd --reload && echo "Abierto: $(enlace)"
        else echo "No se encontró ufw ni firewalld: el puerto $p no está bloqueado por este equipo."; fi ;;
    con-consola) if tunel_activo; then echo "Hay un enlace público abierto: ciérrelo primero (./tienda.sh despublicar)."; exit 1; fi
                fijar CONSOLA_H2 true; corriendo && compose up -d >/dev/null
                echo "Consola H2: http://localhost:$(valor PUERTO)/h2-console  (JDBC: jdbc:h2:file:./data/aybdb, usuario sa, sin contraseña)" ;;
    sin-consola) fijar CONSOLA_H2 false; corriendo && compose up -d >/dev/null; echo "Consola H2 apagada." ;;
    limpiar)
        read -r -p "Se borrarán TODOS los usuarios y productos. ¿Continuar? (s/n) " r
        [ "$r" = "s" ] || { echo "Cancelado."; exit 0; }
        estaba=0; corriendo && estaba=1
        compose stop >/dev/null 2>&1 || true
        # Los archivos los crea el contenedor; se borran desde un contenedor para no necesitar permisos extra.
        compose run --rm --no-deps --entrypoint sh web -c 'rm -rf /app/data/*' >/dev/null
        if [ "$estaba" = 1 ]; then compose up -d >/dev/null; esperar; fi
        echo "Base de datos limpia (se cargan otra vez los 4 productos de ejemplo al arrancar)." ;;
    respaldar)  f="respaldo_tienda_ayb_$(TZ=America/Bogota date +%Y%m%d_%H%M%S).tar.gz"
                tar -czf "$f" datos && echo "Respaldo: $(pwd)/$f" ;;
    siempre)    fijar REINICIO unless-stopped; compose up -d; echo "Arrancará sola con el equipo." ;;
    a-demanda)  fijar REINICIO no; compose up -d; echo "Ya no arranca sola." ;;
    actualizar) compose down --remove-orphans >/dev/null 2>&1 || true; puerto_libre
                compose build && compose up -d --force-recreate && esperar && echo "Actualizada: $(enlace)" ;;
    desinstalar) cerrar_tunel; compose down --rmi all --remove-orphans
                $MOTOR rmi "$IMAGEN_APK" >/dev/null 2>&1 || true
                echo "Quitado lo de tienda-ayb. Se conservan ./datos y ./apk." ;;
    *)          uso ;;
esac
