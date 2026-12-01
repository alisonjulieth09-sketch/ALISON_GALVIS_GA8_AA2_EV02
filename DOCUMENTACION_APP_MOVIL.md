# App móvil Android · Tienda de Ropa AYB · GA8-220501096-AA2-EV02

La documentación completa (requerimientos, diagramas de clases, paquetes y componentes, mapa de
navegación, librerías, patrones, configuración, pruebas y ambientes) está en
`Documento_APK_ALISON_GALVIS_GA8_AA2_EV02.pdf`. Resumen técnico en `app-movil/README.md`.

| Dato | Valor |
|---|---|
| Paquete | `co.ayb.movil` |
| Versión | 1.0 (versionCode 1) |
| Android | 5.0 (API 21) a 14 (API 34) |
| Permisos | `INTERNET` |
| Firma | `app-movil/firma/tienda-ayb.jks` (alias `tienda-ayb`) |
| Compilar | `sudo ./tienda.sh apk` (Docker) · Android Studio · `app-movil/construir_apk.sh` |
| Pruebas | 19 pruebas JUnit (`app-movil/app/src/test`) |

## Servicios que consume

| Pantalla | Servicio |
|---|---|
| RegistroActivity | `POST /api/auth/registro` |
| LoginActivity | `POST /api/auth/login` |
| ProductosActivity | `GET /api/productos`, `GET /api/productos?categoria=` |
| DetalleProductoActivity | `GET /api/productos/{id}`, `DELETE /api/productos/{id}` |
| ProductoFormActivity | `POST /api/productos`, `PUT /api/productos/{id}` |
| ServidorActivity | `GET /api/productos` (probar conexión) |
| Mascota | `GET /api/mensajes/ultimo?desde=` |
