"""Arranque autonomo del programa existente al alimentar el ESP32.

Respaldar el main.py de la placa antes de instalar este archivo en su raiz.
No modifica config.py, boot.py, sensores ni credenciales.
"""
import os
import time
import machine


def iniciar():
    # Crear un archivo NO_AUTOSTART permite reparar sin borrar el programa.
    if "NO_AUTOSTART" in os.listdir("/"):
        print("Arranque automatico suspendido por /NO_AUTOSTART.")
        return
    print("Aqua Monitor: arranque en 10 s. Ctrl+C detiene el inicio.")
    time.sleep(10)
    import config
    # Arrancar desde bateria no confirma la hora local como UTC.
    # Las versiones existentes de aqua_real sincronizan NTP al desactivar esto.
    config.RTC_SET_FROM_PC = False
    import aqua_real
    # Las versiones del proyecto conocidas usan ejecutar(); algunas usan main().
    entry = getattr(aqua_real, "ejecutar", None)
    if not callable(entry):
        entry = getattr(aqua_real, "main", None)
    if not callable(entry):
        print("aqua_real.py no contiene ejecutar() ni main(). Revisar la version instalada.")
        return
    entry()
    print("El programa termino. Reinicio en 30 s.")
    time.sleep(30)
    machine.reset()


try:
    iniciar()
except KeyboardInterrupt:
    print("Monitoreo detenido manualmente; consola disponible.")
except Exception as error:
    # No imprimir valores que pudieran contener credenciales del programa anterior.
    print("Fallo de arranque:", type(error).__name__, "Reinicio en 30 s.")
    try:
        time.sleep(30)
        machine.reset()
    except KeyboardInterrupt:
        print("Reinicio cancelado; consola disponible.")
