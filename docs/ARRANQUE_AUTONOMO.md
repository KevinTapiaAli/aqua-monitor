# ESP32 con power bank y aplicación Android

## 1. Preparar la placa una sola vez

1. Conectar el ESP32 al PC con el cable USB de datos habitual y detener el programa en Thonny.
2. Descargar a una carpeta privada de respaldo los archivos de la placa: `main.py` si existe, `boot.py`, `aqua_real.py`, `config.py` y certificados. No publicarlos ni reemplazar el programa físico que ya funciona por una copia antigua del repositorio.
3. Abrir `firmware/main.py` de este repositorio y guardarlo como **Dispositivo MicroPython → /main.py**. No guardarlo dentro de `/firmware/` en la placa.
4. Mantener el `aqua_real.py` que funciona, sus dependencias, `config.py`, `certs/` y el controlador SSD1306. El lanzador busca `ejecutar()` y luego `main()`. Si el programa inicia directamente durante import, ese código también se ejecutará; no duplicar otro bucle en boot.py.
5. Confirmar en la configuración real de la placa Wi-Fi y token vigentes; host `aqua-monitor-gamma.vercel.app`, puerto 443, ruta `/api/v1/ingest`. Nunca usar localhost, la IP del PC ni una URL temporal de despliegue.
6. La hora de adquisición debe proceder de NTP en UTC. En versiones antiguas con `RTC_SET_FROM_PC`, dejarlo en `False`: arrancar desde batería no ajusta la hora desde el PC. Mantener validación HTTPS de CA y hostname.
7. Pulsar RESET/EN para comprobar un arranque real. F5 ejecuta el editor y no demuestra arranque automático. Tras diez segundos deben comenzar las lecturas, conexión Wi-Fi, NTP y envío.

## 2. Alimentar sin computadora

- Apagar/desconectar el montaje antes de cambiar conexiones.
- Conectar el extremo USB del cable habitual a una power bank con salida USB regulada de **5 V**, y el micro-USB al ESP32. También puede usarse USB-C a micro-USB compatible si esa es la salida de la batería. No conectar dos fuentes simultáneamente.
- El cable USB-A a USB-A no encaja en el ESP32 y no corresponde a este montaje.
- Conservar sensores, GND común y protección de ADC. La tensión de alimentación no es una indicación para conectar 5V a GPIO o 3V3.
- Elegir capacidad/corriente suficiente para ESP32, pantalla y calentador MQ-135; comprobar la etiqueta y evitar caídas de tensión. No se puede prometer autonomía sin medir consumo y capacidad útil.
- Algunas baterías se apagan con cargas pequeñas: si sucede, usar un modo de alimentación continua que indique su fabricante u otra batería adecuada. No añadir cargas improvisadas.
- Mantener encendido el router o punto de acceso Wi-Fi de 2,4 GHz configurado. La power bank solo aporta energía, no Internet.

## 3. Instalar Android

1. Descargar la [APK v0.3 con gráficas claras](https://github.com/KevinTapiaAli/aqua-monitor/releases/download/android-v0.3/Aqua-Monitor-v0.3.apk). Si está instalada la v0.2 de Diego, desinstalarla primero porque la nueva firma es distinta. Las mediciones de Supabase no se borran.
2. Android 8 o posterior, conexión a Internet y Android System WebView/Chrome actualizado. Autorizar instalación desde esa fuente únicamente si es necesario.
3. Iniciar sesión con la misma cuenta del sitio. No se crea otra base de datos ni se configura el token del ESP32 en Android.
4. Seleccionar la estación. Si no aparece, el propietario debe compartirla con la cuenta observadora desde la web; registrarse no da acceso a estaciones ajenas.
5. Esperar las actualizaciones, aproximadamente cada diez segundos. La app muestra temperatura y ADC de luz/gas; no interpreta gas como ppm.

La v0.3 se compila con una nueva firma local, ya que la clave privada de Diego no estaba disponible. Para futuras actualizaciones conservar y respaldar de forma privada `android/build/aqua-debug.jks`.

## 4. Verificación final con el PC apagado

1. Alimentar con power bank y esperar arranque, conexión y sincronización.
2. Abrir web o app en el teléfono. Confirmar que avance la **última recepción**, no solo que aparezca una gráfica histórica.
3. Iluminar/tapar el LDR y observar una lectura nueva; comprobar temperatura y señal del MQ-135 sin exponerlo deliberadamente a gases peligrosos.
4. Revisar los mismos registros en Historial. Un HTTP 201 confirma inserción; un indicador Realtime conectado solo confirma la conexión web–Supabase.
5. Desconectar/reconectar la power bank y confirmar que el envío vuelve sin pulsar F5. La cola RAM se pierde al cortar energía.
6. Si falla, conectar temporalmente a Thonny y copiar el error específico sin credenciales. No desactivar TLS ni inventar valores para ocultar errores.

## Recuperación

El arranque espera diez segundos. Conectar Thonny y enviar Ctrl+C durante esa pausa o durante el programa para volver a la consola. Para suspender el arranque conservando los archivos:

```python
with open('/NO_AUTOSTART', 'w') as archivo:
    archivo.write('pausa')
```

Para reactivarlo, borrar solo ese archivo desde Thonny y pulsar RESET. No borrar ni formatear el firmware completo.

Referencia del arranque: https://docs.micropython.org/en/latest/reference/reset_boot.html
