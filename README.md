# Tienda de Ropa AYB - GA8-220501096-AA2-EV02

## Descripción

Este proyecto corresponde a la evidencia **GA8-220501096-AA2-EV02 - APK (desarrollar módulos móviles según requerimientos del proyecto)** del programa de Análisis y Desarrollo de Software del SENA.

Continúa el proyecto de la evidencia GA7-220501096-AA3-EV02: la misma API REST (Spring Boot) y la misma interfaz web, y ahora una **aplicación móvil nativa para Android** (`app-movil/`) con los mismos módulos: registro, inicio de sesión, registrar, consultar, filtrar, editar y eliminar productos, y cerrar sesión. Todo se ejecuta con Docker mediante `./tienda.sh`.

```
Proyecto_Tienda_AYB/
├── src/ ...            Servidor: API REST + interfaz web (Java 17, Spring Boot)
├── app-movil/          App Android (Java): proyecto de Android Studio + Dockerfile que compila el APK
├── apk/TiendaAYB.apk   APK compilado (se descarga desde el celular en http://servidor/app)
├── Dockerfile, docker-compose.yml, tienda.sh
└── docs/               Documentación de la API y de la app móvil
```

## App móvil Android (GA8-220501096-AA2-EV02)

```bash
sudo ./tienda.sh apk        # compila la app en Docker (pruebas JUnit + APK firmado) -> ./apk/TiendaAYB.apk
sudo ./tienda.sh iniciar    # enciende el servidor; muestra el enlace  http://IP:8080/app  para descargar el APK
sudo ./tienda.sh publicar   # enlace por internet; la app se conecta a ese enlace desde cualquier parte
```

1. En el celular, abrir `http://IP-del-computador:8080/app` (o `https://….trycloudflare.com/app`) y descargar `TiendaAYB.apk`. Android pedirá permitir «instalar apps desconocidas».
2. Abrir **Tienda AYB** → tocar *Servidor* → escribir la dirección del servidor → *Probar conexión* → *Guardar*.
   - Emulador de Android Studio: `http://10.0.2.2:8080`
3. Registrarse, iniciar sesión y gestionar los productos. Lo que se haga en la app se ve en la web y al revés (es la misma base de datos).

También se puede abrir `app-movil/` en **Android Studio** (Run ▶). Detalle en `app-movil/README.md` y `docs/DOCUMENTACION_APP_MOVIL.md`.

## Interfaz web

Aplicación de **una sola pantalla** en `http://localhost:8080/`, adaptada a celular:

- Sin sesión: pestañas de inicio de sesión y registro (HU01, HU02).
- Con sesión: registrar, consultar, filtrar, editar y eliminar productos; cerrar sesión (HU03 a HU07).
- En pantallas pequeñas la tabla de productos se muestra como tarjetas.

Las validaciones (textos, caracteres especiales, números, fechas, longitudes y campos obligatorios) se hacen en la interfaz (`static/js/validaciones.js`) y se repiten en el servidor con Bean Validation.

## Tecnologías utilizadas

- Java 17
- Spring Boot 3.4.5
- Spring Web
- Spring Data JPA
- Spring Validation
- Spring Security Crypto (BCrypt)
- HTML5, CSS3 y JavaScript
- H2 Database
- Maven
- Git / GitHub para versionamiento
- Postman para pruebas
- App móvil: Java 8 (Android SDK, API 21 a 34), HttpURLConnection, org.json, TextToSpeech, JUnit 4
- Docker para compilar el APK (Ubuntu 24.04 + herramientas del SDK de Android)

## Servicios principales

### Autenticación

- `POST /api/auth/registro` - registra un usuario.
- `POST /api/auth/login` - valida usuario y contraseña.

### Productos

- `GET /api/productos` - consulta todos los productos.
- `GET /api/productos/{id}` - consulta un producto por ID.
- `GET /api/productos?categoria=Camisa` - filtra por categoría.
- `POST /api/productos` - crea un producto.
- `PUT /api/productos/{id}` - actualiza un producto.
- `DELETE /api/productos/{id}` - elimina un producto.

## Ejemplo de producto

```json
{
  "nombre": "Camiseta básica",
  "categoria": "Camisetas",
  "talla": "M",
  "color": "Blanco",
  "precio": 45000,
  "stock": 10,
  "descripcion": "Camiseta básica de algodón para dama.",
  "fechaIngreso": "2026-11-01"
}
```

## Ejemplo de autenticación

```json
{
  "usuario": "alison",
  "password": "Clave123"
}
```

## Ejecución

1. Abrir el proyecto en Visual Studio Code.
2. Verificar Java 17 y Maven.
3. Ejecutar `mvn clean test`.
4. Ejecutar `mvn spring-boot:run`.
5. Abrir `http://localhost:8080` en el navegador (la primera vez se cargan 4 productos de ejemplo).
6. Opcional: probar los endpoints desde Postman.

## Ejecución con Docker (Linux) · `./tienda.sh`

Requisito: Docker con `docker compose` (Ubuntu/Debian: `sudo apt install docker.io docker-compose-plugin`).
No se necesita Java ni Maven en el equipo.

```bash
chmod +x tienda.sh
sudo ./tienda.sh iniciar      # construye y enciende; muestra el enlace (la primera vez tarda unos minutos)
sudo ./tienda.sh publicar     # enlace https://....trycloudflare.com que se abre desde cualquier parte
```

| Comando | Qué hace |
|---|---|
| `iniciar` | Construye (la primera vez) y enciende. Muestra el enlace local y de la red |
| `apk` | Compila la app Android en Docker (pruebas + APK firmado) y la deja para descargar en `/app` |
| `publicar` / `despublicar` | Abre / cierra un enlace por internet (Cloudflare) para entrar desde cualquier celular o computador |
| `estado` · `info` · `logs` | Ver si está encendida, los enlaces y los mensajes de la aplicación |
| `detener` · `reiniciar` | Apagar / volver a encender |
| `limpiar` | Borra usuarios y productos (para repetir las pruebas o grabar el video desde cero) |
| `abrir-puerto` | Abre el puerto en el firewall (ufw o firewalld) para entrar desde la red local |
| `con-consola` · `sin-consola` | Enciende / apaga la consola H2 (`/h2-console`). Nunca queda abierta al publicar |
| `respaldar` | Guarda `./datos` en un `.tar.gz` con fecha |
| `siempre` · `a-demanda` | Arranca sola con el equipo / solo a mano |
| `actualizar` · `desinstalar` | Reconstruir tras cambiar el código / quitar contenedor e imagen (conserva `./datos` y `./apk`) |

### Mascota que habla 🗣️

El administrador puede enviar mensajes de voz a las pantallas abiertas (por ejemplo, para guiar a quien hace las pruebas desde el celular):

```bash
sudo ./tienda.sh decir "Alison, ahora haz el paso 3"   # un mensaje
sudo ./tienda.sh conversar                             # modo chat: cada línea que escriba se dice (Ctrl + C para salir)
```

En la página y en la app Android aparece Camí (la mascota de la tienda) con el mensaje en un globo y lo lee en voz alta con la mejor voz en español del dispositivo (prefiere la de Colombia). Los navegadores solo permiten hablar después de que la persona toca la pantalla una vez; mientras tanto se muestra el botón «🔊 Escuchar». Solo se puede enviar con la clave `CLAVE_ADMIN` de `config.env`, que el script crea sola.

La configuración queda en `config.env` (puerto, interfaz, reinicio, consola H2) y los datos en `./datos`.
Si el puerto 8080 está ocupado, cambie `PUERTO=8081` en `config.env`.

## Base de datos

Se utiliza H2 en modo archivo (con Docker queda en `./datos`):

`jdbc:h2:file:./data/aybdb`

La consola está disponible (con Docker, después de `sudo ./tienda.sh con-consola`) en:

`http://localhost:8080/h2-console`

## Documentación

La documentación detallada de cada servicio se encuentra en `docs/DOCUMENTACION_API.md`.

## Versionamiento

El proyecto está preparado para ser gestionado con Git y publicado en GitHub. El enlace del repositorio se encuentra en `REPOSITORIO.txt`.
