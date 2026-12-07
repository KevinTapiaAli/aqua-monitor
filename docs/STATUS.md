# Estado actual — 7/12/2026

## Actualización de gráficas v0.3

- Dashboard: se retiran los tres gráficos pequeños de dos horas. El análisis de línea queda visible, a ancho completo, con selector de temperatura/luz/gas y ventanas de 2/5/10 minutos.
- Android: ventanas de 2/5/10 minutos, gráfica alta con cuadrícula y horas con segundos, mínimo/máximo y lista de cinco lecturas. Pausas, errores y cambios de calidad interrumpen el trazo; no se inventan puntos. Versión 0.3, código 3.
- TypeScript, lint y sintaxis JavaScript comprobados. La revisión no equivale a ejecutar la app en un teléfono ni a verificar sensores físicos.
- Firma de Diego no disponible: nueva firma local excluida de Git. La instalación sobre v0.2 requiere desinstalar la anterior y volver a iniciar sesión, sin borrar datos del servidor.
- Sin cambios en firmware, base de datos, autenticación ni permisos de estaciones.
- APK v0.3 compilada con JDK17/SDK36/BuildTools35.0.1. Firma v2/v3 y alineación verificadas; HTML empaquetado idéntico al fuente. SHA-256: `bc0c4d2849d29b07499c73196297ff1313d4443b0d9af2b8d0fd83c623c98a91`. Pendiente instalación y prueba en teléfono físico.

## Integración anterior v0.2

- Integración del PR #2 de Diego, head `13d5565`, app Android v0.2. Conserva el origen HTTPS y la autenticación del sitio; no añade tablas ni cambia la ingesta.
- APK publicada por Diego descargada y SHA-256 comprobado contra el digest de GitHub. Sintaxis JavaScript correcta; sin prueba Android física ni recompilación.
- Añadido `firmware/main.py`: pausa inicial de diez segundos, ejecución del programa existente, NTP en lugar de confiar en RTC del PC, recuperación con Ctrl+C/NO_AUTOSTART y reinicio tras excepción no controlada. No se instaló en el ESP32 físico.
- Documentada alimentación mediante power bank USB 5V al micro-USB de la placa. No requiere PC encendido; sí Wi-Fi/Internet. No se modificó el circuito.
- TypeScript sin emisión/incremental y lint pasan. No se inició servidor local ni simulación. Conservado cambio local previo de `next-env.d.ts`, fuera del commit de integración.
- Pendiente confirmación física: encendido desde power bank, recepción HTTP 201 reciente, login Android y gráficas/observador. Las migraciones de noviembre para observadores y privacidad ya están en main; verificar aplicación antes de repetirlas.

## Registro de entrega — 25/11/2026

- Entrega actual: tres sensores (temperatura, luz, gas), interpretación de luz 0/1, gas en porcentaje de escala, gráficas continuas, privacidad y documentación del equipo. Humedad se conserva solo por compatibilidad de datos.
- Next.js y eslint-config-next actualizados a 16.4.6. `npm audit fix --ignore-scripts` aplicó actualizaciones compatibles sin --force; auditoría resultante: cero vulnerabilidades conocidas reportadas en esta fecha.
- TypeScript (`tsc --noEmit --incremental false`) y lint finalizados sin errores. Se corrigió el uso del reloj durante render en las gráficas; las estadísticas avanzan con un temporizador con limpieza.
- Vercel: sesión del propietario y proyecto `kevin-tapia-ali/aqua-monitor` confirmados, repositorio GitHub correcto, rama de producción main, Node 24. Las cuatro variables necesarias existen en producción como secretos; no se imprimieron ni publicaron.
- Entorno local no contiene las tres variables de Supabase; no se afirma consulta directa de PostgreSQL ni auditoría de políticas instaladas. Usuario confirmó migración ambiental aplicada. No se ejecutaron migraciones nuevas ni se borraron datos.
- Usuario confirmó lecturas físicas. Su última captura web seguía mostrando una recepción antigua; pendiente HTTP 201 reciente, historial correspondiente y diagnóstico TLS -15104. El programa físico de la captura difiere del integrado en el repositorio: respaldarlo antes de reemplazarlo.
- No hubo simulación de sensores, cambios físicos, pruebas E2E ni servidor de desarrollo iniciado por esta actualización. Las pruebas de aislamiento entre usuarios y el circuito completo siguen pendientes.
- README y `docs/TERCER_PARCIAL.md` explican alcance actual, seguridad, fuentes, evidencias y la diferencia entre la rúbrica Python y el dashboard Next.js.

## Registro histórico: cambio ambiental — 19/10/2026

- Preparado localmente: dashboards, historial, CSV, configuración, API/tipos y firmware para temperatura, humedad del suelo tipo YL-69, MQ-135 y LDR.
- Temperatura física y HTTP 201 confirmados por el usuario antes de este cambio. Se conserva su adaptador GPIO 4 y su calidad sin calibrar.
- Nuevas entradas opcionales ADC1, desactivadas con GPIO/atenuación `None`; sin datos simulados. Suelo en ADC, no porcentaje; MQ-135 no representa CO2 ppm; LDR no representa lux.
- Nueva migración `202610190001_environmental_sensors.sql`: conserva temperatura y archiva datos de sensores retirados en un esquema privado; mantiene RLS e idempotencia. No aplicada.
- Pendientes: aplicar la migración, publicar, copiar firmware a la placa, identificar módulos/GPIO/voltajes y conectar los sensores nuevos. El paquete privado `.local-run/esp32-temperature` está actualizado sin publicar credenciales.
- Solo revisión estática. No se ejecutaron pruebas, compilación, instalación, servidores ni procesos de fondo para este cambio. La verificación física posterior corresponde a los pasos de SETUP/HARDWARE.

## Registro histórico anterior (no describe el alcance actual)

# Estado de implementación

Actualizado: 16 de octubre de 2026 (Bolivia).

## Implementado en código

- Next.js App Router, TypeScript estricto, Tailwind, Lucide y Recharts.
- Registro/login/logout, confirmación PKCE y recuperación de contraseña con Supabase Auth.
- Rutas de dashboard protegidas y APIs autenticadas, con manejo de errores.
- Esquema PostgreSQL versionado: perfiles, estaciones, asociaciones, mediciones, calibraciones, reglas y alertas.
- RLS y permisos por columna; verificadores de tokens en esquema privado.
- Registro de dispositivos, habilitar/deshabilitar, rotar/revocar tokens.
- Ingesta transaccional, validación estricta, deduplicación, rango instrumental configurable y límite por dispositivo.
- Dashboard Realtime, cuatro variables/gráficos, estado de conexión y alertas reconocibles.
- Historial paginado, filtros, estadísticas de registros cargados y CSV de periodo acotado.
- Configuración de perfil, estación, umbrales y evidencia de calibración.
- Módulos MicroPython: contrato, Wi-Fi, RTC UTC por NTP, HTTPS con CERT_REQUIRED y hostname, cola RAM y backoff. Adaptación dirigida a ESP32_GENERIC / MicroPython 1.28.0 informado por el usuario; sin ejecución del firmware integrado por el agente.
- Adaptador de temperatura basado en `IoT_medidor_temp.py`: DS18x20, GPIO 4 y espera de 750 ms. Original preservado en `firmware/reference/`; entrada manual `run_temperature.py`. Sin ejecución ni validación física. Lectura en `raw` mientras no se confirme calibración; pH, turbidez y EC permanecen ausentes.
- Documentación de configuración, arquitectura, permisos, integración física y revisión manual.
- Swagger local en `/swagger` y OpenAPI 3.1 en `/api/openapi`: 12 rutas y 16 operaciones. Esquemas de entrada derivados de Zod y recursos servidos sin CDN.

## Pendiente de información y configuración externa

- El usuario confirmó SQL aplicado, registro/inicio de sesión y estación registrada; mostró acceso al dashboard publicado en https://aqua-monitor-gamma.vercel.app. Clave privada configurada por el usuario; primera ingesta real pendiente.
- Código de pH, turbidez y EC; modelo exacto de la sonda y evidencia de calibración. El usuario confirmó lectura local de temperatura (26,3 °C) en ESP32_GENERIC / MicroPython 1.28.0 con el programa original en Thonny. El adaptador integrado aún no se ha ejecutado en la placa.
- Comprobar adquisición y transporte en la placa: memoria, TLS, RTC, DNS y timeouts. No se ejecutaron pruebas al integrar la temperatura.
- Repositorio GitHub KevinTapiaAli/aqua-monitor conectado y despliegue Vercel realizado por el usuario. Copiar el paquete local .local-run/esp32-temperature a la placa, completar Wi-Fi/token y ejecutar run_temperature.py manualmente.

## Ejecución local autorizada

El usuario solicitó ejecutar el proyecto y obtener las URL de la web y Swagger. Se instalaron las dependencias y se generó `package-lock.json`. Se inició Next.js localmente en el puerto 3000.

- `npm run typecheck`: finalizó correctamente, sin errores.
- `/`: redirigió a `/setup`, que respondió HTTP 200 al faltar configuración Supabase.
- `/login` y `/swagger`: HTTP 200.
- `/api/openapi`: HTTP 200, documento OpenAPI 3.1 con 12 rutas y 16 operaciones.
- JavaScript y CSS de Swagger: HTTP 200, con los tipos de contenido correspondientes.

Son comprobaciones HTTP y de tipos; no se realizó una inspección visual ni una interacción automatizada en navegador.

## Pendiente de verificación

Lint, aislamiento entre usuarios, demás operaciones autenticadas y circuito completo ESP32 → API → PostgreSQL → Realtime. Vercel compiló por acción del usuario; SQL, acceso web y lectura local están respaldados por sus capturas, no por pruebas automatizadas del agente.

El agente no ejecutó build de producción, suites, navegador, capturas ni simulaciones en esta integración. Tampoco envió lecturas ficticias. La puesta en marcha web no equivale a una transmisión física verificada.

## Límites deliberados de la primera versión

- Solo temperatura tiene un adaptador basado en código físico recibido; los otros tres sensores siguen pendientes. No hay valores predeterminados de potabilidad.
- No hay interfaz de invitaciones; asociaciones adicionales se administran explícitamente en Supabase.
- Dashboard: 120 recepciones. Alertas: hasta 50 pendientes por consulta; pueden actualizarse para cargar las siguientes. Dispositivos: hasta 100 visibles. Calibraciones: 100 recientes.
- Historial: periodos de 31 días, páginas de hasta 500; UI hasta unas 5 000 filas. CSV: máximo 10 000 filas por archivo.
- Estadísticas sobre filas cargadas, claramente etiquetadas. No hay agregados históricos precalculados.
- Firmware síncrono con timeouts; cola volátil y pérdida explícita al llenarse/reiniciar. No garantiza muestreo estricto durante una solicitud de red.
- No hay WAF/cuotas globales, retención automática ni exportaciones asíncronas. Se incorporarán según volumen real, sin añadir infraestructura innecesaria.

## Siguiente paso

El usuario confirmó lectura física, conexión Wi-Fi y sincronización UTC mediante los mensajes de Thonny. TLS falla con «The certificate is not correctly signed by the trusted CA» usando ISRG Root X1. Se preparó GTS Root R1 desde https://pki.goog/repo/certs/gtsr1.der en firmware/certs/root-ca.der y en la entrega local; SHA-256 D947432ABDE7B7FA90FC2E6B59101B1280E0E1C7E4E40FA3C6887FFF57A7F4CF, coincidente con la raíz del almacén Mozilla incluido en Node. Google documenta la cadena WR1 → GTS Root R1. La selección para este dominio sigue pendiente de confirmar en la placa: la consulta TLS desde el PC recibió una cadena emitida por Avast, por lo que no demuestra la cadena pública que recibe el ESP32. No se incorporó la raíz de Avast ni se desactivó la verificación TLS.

El usuario confirmó después del reemplazo de CA varias respuestas HTTP 201, estación conectada y lecturas originales visibles en dashboard e historial. También confirmó que la temperatura responde al sostener la sonda. Son comprobaciones físicas realizadas por el usuario, no pruebas automatizadas del agente. Modelo declarado: DS18B20; sin termómetro de referencia, se conserva la calidad sin calibrar. Quedan pendientes reconexión, rechazo de CA/hostname incorrectos, tiempos DNS/TLS y rotación de token en placa.

## Dashboard: señales en tiempo real

La vista general presenta un dashboard por sensor, con temperatura seleccionada inicialmente y navegación a pH, turbidez y conductividad. `src/components/charts/live-sensor-chart.tsx`, integrado en `overview.tsx`, muestra evolución con área y barrido al recibir datos, última lectura, promedio, extremos, desviación estándar poblacional, histograma, cambio entre lecturas consecutivas, distribución de estados y tabla de diez recepciones. Permite seleccionar las últimas 30/60/120 recepciones y analizar originales sin calibrar o lecturas válidas. Las alertas se filtran por sensor; los umbrales configurados se dibujan solo para lecturas válidas de la misma unidad.

Los cálculos están en `src/lib/utils/sensor-analysis.ts`: se separan calidad y unidades, se omiten errores y valores fuera de rango, y las pausas interrumpen la curva y el cálculo de diferencias. Los estados y la tabla incluyen todas las recepciones de la ventana y lo indican explícitamente. Las lecturas originales mantienen línea discontinua y advertencia de calibración. Sensores ausentes esperan datos. Se reutiliza Realtime, sin polling ni simulaciones; se respeta movimiento reducido. El historial conserva su comportamiento anterior. Estas estadísticas describen la ventana cargada, no toda la base de datos.

Revisión únicamente estática por instrucción del usuario; no se ejecutaron pruebas, compilación, servidores ni procesos en segundo plano. Pendiente publicar los cambios web y comprobar manualmente la actualización con el ESP32, la visualización móvil, las interrupciones y los sensores todavía ausentes.
