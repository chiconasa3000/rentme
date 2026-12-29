# rentme
App to rent houses

## Run locally

1. Configure PostgreSQL using `rentas/src/main/resources/application.properties`,
   then start the backend with `cd rentas && ./gradlew bootRun`.
2. Connect an Android device or emulator and run `adb reverse tcp:8080 tcp:8080`.
   The debug app connects to `127.0.0.1:8080` through this tunnel.
3. Build and run the debug app from `RentaApp` (for example, with Android Studio).

Run backend tests with `cd rentas && ./gradlew test`, and Android unit tests
with `cd RentaApp && ./gradlew testDebugUnitTest`. The local HTTP configuration
is for debug builds; a release build needs an HTTPS backend URL.
