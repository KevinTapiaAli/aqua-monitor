# Aqua Monitor para Android

La app muestra la última lectura y las gráficas de temperatura, luz y respuesta a gases de los últimos 30 minutos. Consulta los datos aproximadamente cada 10 segundos y anima las actualizaciones. Necesita Android 8 o posterior y conexión a internet.

## Instalar y probar

1. Descarga [Aqua-Monitor-graficas.apk](https://github.com/diegocoaquira-source/aqua-monitor/releases/download/android-v0.2/Aqua-Monitor-graficas.apk) e instálala en Android. Según el teléfono, puede hacer falta autorizar la instalación desde la aplicación que abrió el archivo.
2. Abre Aqua Monitor e inicia sesión con la cuenta que ya utilizas en la web. La sesión se inicia dentro de la app en [el sitio de Aqua Monitor](https://aqua-monitor-gamma.vercel.app).
3. Elige una estación a la que tenga acceso la cuenta. Con el ESP32 enviando datos, comprueba que se actualicen la hora de la última lectura y las tres gráficas. Una estación sin lecturas recientes puede mostrar un historial vacío.
4. Si tienes una cuenta de observador, repite la prueba y comprueba que aparezcan únicamente las estaciones compartidas con esa cuenta.

La app usa la sesión del sitio publicado para consultar estaciones y lecturas a través de su API. Las gráficas están incluidas en la APK. Para instalar esta versión o actualizar la APK de prueba previa, usa el instalador firmado de la publicación.

## Compilar en Windows

Requiere PowerShell, JDK 17 en PATH, Android SDK Platform 36 y Android SDK Build Tools 35.0.1. Configura ANDROID_HOME si el SDK está fuera de la ruta predeterminada de Android Studio.

Desde la raíz del repositorio:

```powershell
.\android\build-apk.ps1 -Output "$PWD\Aqua-Monitor-graficas.apk"
```

El script crea o reutiliza una clave local de pruebas en android/build. Conserva esa clave fuera de Git para firmar actualizaciones de tus propias compilaciones. Android exige el mismo certificado de firma para actualizar una app instalada.
