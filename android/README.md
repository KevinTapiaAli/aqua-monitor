# Aqua Monitor para Android

La app muestra la última lectura y las gráficas de temperatura, luz y respuesta a gases de los últimos 30 minutos. Consulta los datos aproximadamente cada 10 segundos y anima las actualizaciones. Necesita Android 8 o posterior y conexión a internet.

## Instalar y probar

1. Descarga [Aqua-Monitor-graficas.apk](https://github.com/diegocoaquira-source/aqua-monitor/releases/download/android-v0.2/Aqua-Monitor-graficas.apk) e instálala en Android. Según el teléfono, puede hacer falta autorizar la instalación desde la aplicación que abrió el archivo.
2. Abre Aqua Monitor e inicia sesión con la cuenta que ya utilizas en la web. La sesión se inicia dentro de la app en [el sitio de Aqua Monitor](https://aqua-monitor-gamma.vercel.app).
3. Elige una estación a la que tenga acceso la cuenta. Con el ESP32 enviando datos, comprueba que se actualicen la hora de la última lectura y las tres gráficas. Una estación sin lecturas recientes puede mostrar un historial vacío.
4. Si tienes una cuenta de observador, repite la prueba y comprueba que aparezcan únicamente las estaciones compartidas con esa cuenta.

La app usa la sesión del sitio publicado para consultar estaciones y lecturas a través de su API. Las gráficas están incluidas en la APK. Para instalar esta versión o actualizar la APK de prueba previa, usa el instalador firmado de la publicación.

## Integración con el ESP32 autónomo (7/12/2026)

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
.\android\build-apk.ps1 -Output "$PWD\Aqua-Monitor-graficas.apk"
```

El script crea o reutiliza una clave local de pruebas en android/build. Conserva esa clave fuera de Git para firmar actualizaciones de tus propias compilaciones. Android exige el mismo certificado de firma para actualizar una app instalada.
