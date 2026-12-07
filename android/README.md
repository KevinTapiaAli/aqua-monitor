# Aqua Monitor para Android

La app v0.3 muestra la última lectura y gráficas de línea de temperatura, luz y respuesta a gases. Permite elegir ventanas de 2, 5 y 10 minutos (2 por defecto), muestra mínimo/máximo y las últimas cinco lecturas. Consulta aproximadamente cada 10 segundos. Necesita Android 8 o posterior y conexión a internet. Temperatura en °C; LDR y MQ-135 en ADC, no lux ni ppm.

## Instalar y probar

1. Descarga [Aqua-Monitor-v0.3.apk](https://github.com/KevinTapiaAli/aqua-monitor/releases/download/android-v0.3/Aqua-Monitor-v0.3.apk). Si tienes la v0.2 de Diego, desinstálala primero: esta versión tiene una firma local distinta porque su clave privada no estaba disponible. Se cerrará la sesión local, pero se conservan las mediciones de Supabase. Según el teléfono, puede hacer falta autorizar la instalación desde la aplicación que abrió el archivo.
2. Abre Aqua Monitor e inicia sesión con la cuenta que ya utilizas en la web. La sesión se inicia dentro de la app en [el sitio de Aqua Monitor](https://aqua-monitor-gamma.vercel.app).
3. Elige una estación a la que tenga acceso la cuenta. Con el ESP32 enviando datos, comprueba que se actualicen la hora de la última lectura y las tres gráficas. Una estación sin lecturas recientes puede mostrar un historial vacío.
4. Si tienes una cuenta de observador, repite la prueba y comprueba que aparezcan únicamente las estaciones compartidas con esa cuenta.

La app usa la sesión del sitio publicado para consultar estaciones y lecturas a través de su API. Las gráficas están incluidas en la APK: desplegar la web no actualiza una APK ya instalada. Las actualizaciones posteriores deben conservar la clave local `android/build/aqua-debug.jks`; respáldala de forma privada, nunca en GitHub. Es una firma de prueba para la entrega académica, no una publicación en Play Store.

### Verificación de v0.3

Compilada con JDK 17, plataforma Android 36 y Build Tools 35.0.1. `apksigner verify` confirmó firma v2/v3 y `zipalign` confirmó alineación. Se comprobó que `assets/readings.html` dentro de la APK coincide byte por byte con el archivo fuente. Paquete `app.aquamonitor.lecturas`, versión 0.3, código 3, mínimo Android 8 (API 26).

```text
SHA-256: bc0c4d2849d29b07499c73196297ff1313d4443b0d9af2b8d0fd83c623c98a91
```

Pendiente en teléfono: iniciar sesión, seleccionar estación, cambiar entre 2/5/10 minutos y comprobar lecturas nuevas. No se ejecutó un emulador ni se verificó físicamente el circuito durante este cambio.

## Registro de integración v0.2 con el ESP32 autónomo (7/12/2026)

El PR #2 se integra sin modificar el código de la APK v0.2. El ESP32 no se conecta por USB ni Bluetooth al teléfono: envía por Wi-Fi/HTTPS a la API y la app consulta esas mediciones con la sesión del usuario. Ambos necesitan Internet, pero no la misma red.

Seguir [arranque con power bank](../docs/ARRANQUE_AUTONOMO.md). La APK muestra temperatura en °C y luz/gas en ADC; no convierte gas a ppm. Tener Android System WebView/Chrome actualizado además de Android 8+.

Integridad de la APK descargada comprobada el 7/12/2026 frente al digest de GitHub:

```text
SHA-256: 6b819e52253c6265af191ae06204b073c470a58bc6e6b933990d79714fb45825
```

Se revisó compatibilidad de endpoints, paginación, sesión y sintaxis JavaScript. No se ejecutó la APK en un teléfono ni se reprodujo su compilación/firma en esta integración; sigue pendiente la prueba con lecturas reales y cuenta observadora.

## Compilar en Windows

Requiere PowerShell, JDK 17 en PATH, Android SDK Platform 36 y Android SDK Build Tools 35.0.1. Configura ANDROID_HOME si el SDK está fuera de la ruta predeterminada de Android Studio.

Desde la raíz del repositorio:

```powershell
.\android\build-apk.ps1 -Output "$PWD\Aqua-Monitor-v0.3.apk"
```

El script crea o reutiliza una clave local de pruebas en android/build. Conserva esa clave fuera de Git para firmar actualizaciones de tus propias compilaciones. Android exige el mismo certificado de firma para actualizar una app instalada.
