# Tienda AYB · app móvil Android · GA8-220501096-AA2-EV02

Aplicación nativa para Android (Java) que consume la misma API REST de la tienda
(`../src/main/java/co/ayb/auth`). Tiene los mismos módulos que la interfaz web:

| Módulo | Pantalla (Activity) | Servicio de la API |
|---|---|---|
| HU01 Registro | `RegistroActivity` | `POST /api/auth/registro` |
| HU02 Inicio de sesión | `LoginActivity` | `POST /api/auth/login` |
| HU03 Registrar producto | `ProductoFormActivity` | `POST /api/productos` |
| HU04 Consultar / filtrar | `ProductosActivity` | `GET /api/productos[?categoria=]` |
| Detalle | `DetalleProductoActivity` | `GET /api/productos/{id}` |
| HU05 Editar producto | `ProductoFormActivity` | `PUT /api/productos/{id}` |
| HU06 Eliminar producto | `DetalleProductoActivity` | `DELETE /api/productos/{id}` |
| HU07 Cerrar sesión | menú de `ProductosActivity` | — |
| Servidor | `ServidorActivity` | prueba `GET /api/productos` |
| Mascota Camí | `Mascota` (TextToSpeech) | `GET /api/mensajes/ultimo` |

## Arquitectura (paquetes = capas)

```
co.ayb.movil
├── ui       Capa de presentación: Activities, ProductoAdapter, Mascota, BaseActivity
├── datos    Acceso a datos: ClienteHttp, AuthRepositorio, ProductoRepositorio,
│            MensajeRepositorio, Configuracion (SharedPreferences), ApiException
├── modelo   Producto, MensajeMascota
└── util     Validador, Formato, Tarea (hilos)
```

Patrones: Repositorio (acceso a datos), Adaptador + ViewHolder (lista), Plantilla
(`BaseActivity`), Callback/Observador (`Tarea.Resultado`), Singleton de hilos (`Tarea`).

## Compilar

**Con Docker (recomendado, sin instalar nada):** desde la carpeta del proyecto

```bash
sudo ./tienda.sh apk      # deja el APK en ./apk/TiendaAYB.apk y lo publica en /app
```

**Con Android Studio:** File → Open → carpeta `app-movil` → Run ▶ (emulador o celular).
Pruebas: clic derecho en `app/src/test` → *Run tests*, o `./gradlew test`.

**Línea de comandos (Ubuntu):** `./construir_apk.sh todo` (pruebas + APK en `salida/`).

## Conectar la app con el servidor

En la pantalla de inicio, toque *Servidor* y escriba:

- Emulador: `http://10.0.2.2:8080`
- Celular en la misma Wi-Fi: `http://IP-del-computador:8080` (`sudo ./tienda.sh info`)
- Desde cualquier parte: el enlace de `sudo ./tienda.sh publicar`

Use *Probar conexión* y luego *Guardar*.

Firma: `firma/tienda-ayb.jks` (clave `tiendaayb`) — firma de desarrollo para la evidencia.
