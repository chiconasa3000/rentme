# RentaApp

Aplicación Android con Jetpack Compose y Retrofit.

## Estructura

- `ui/navigation`: rutas y navegación de la aplicación.
- `ui/tenants`: listado, formulario y estado de tenants.
- `ui/services`: pantalla y estado de servicios.
- `ui/payments`: registro y estado de pagos.
- `data/model` y `data/remote`: modelos y comunicación con el backend.

Desde **Tenants** se puede crear o editar un tenant y registrar un pago desde su tarjeta. La barra inferior permite cambiar a **Services**.

## Desarrollo

El cliente apunta a `http://127.0.0.1:8080/`. En una compilación debug, ejecuta el backend en el puerto 8080 y conecta el dispositivo por ADB:

```sh
adb reverse tcp:8080 tcp:8080
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

La conexión HTTP sin cifrar solo está habilitada en debug.
