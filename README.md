# 🎯 Cannon Game

Un juego arcade 2D para Android desarrollado en Java. Apunta el cañón tocando la pantalla, esquiva la barrera en movimiento y destruye todos los objetivos antes de que se acabe el tiempo.

---

## 🎮 ¿Cómo funciona el juego?

El juego se ejecuta en **pantalla horizontal** (*landscape*) y la mecánica es sencilla:

* **Controles:** Toca cualquier parte de la pantalla para apuntar el cañón hacia ese punto y disparar (solo puede haber una bala en pantalla a la vez).
* **Tiempo inicial:** Empiezas cada partida con **10 segundos** en el reloj.
* **Objetivos (azules y amarillos):** Hay **7 objetivos** en movimiento. Cada vez que destruyes uno, ganas **+3 segundos** extra.
* **Barrera negra (*Blocker*):** Se mueve verticalmente frente a los objetivos. Si la bala choca contra ella, rebota y pierdes **2 segundos**.
* **Victoria o derrota:** Ganas si destruyes los 7 objetivos antes de que el contador llegue a cero. Al terminar, se muestra tu total de disparos y el tiempo de la partida con la opción de reiniciar.
* **Extras:** Cuenta con efectos de sonido (disparo, impacto en barrera e impacto en objetivo), adaptación automática al modo claro/oscuro del teléfono y soporte en **español e inglés**.

---

## 📋 Requisitos rápidos

* **Android Studio** instalado en tu PC.
* **Teléfono Android** (Android 7.0 / API 24 o superior) con cable USB, **o** **BlueStacks** instalado en tu PC.

---

## 🚀 Cómo ejecutar la app rápidamente

### 1. Abrir el proyecto
1. Clona o descarga este repositorio.
2. Abre **Android Studio** → **Open** y selecciona la carpeta `CannonGame`.
3. Espera unos segundos a que Gradle termine de sincronizar el proyecto.

---

### Opción A: Ejecutar en un teléfono real con cable USB

1. **Activa las Opciones de desarrollador en tu teléfono:**
   * Ve a **Ajustes** → **Acerca del teléfono** → **Información de software**.
   * Toca **7 veces seguidas** sobre **Número de compilación** hasta que aparezca el mensaje de que ya eres desarrollador.
2. **Activa la Depuración USB:**
   * Regresa a **Ajustes** → **Opciones de desarrollador** y activa **Depuración por USB**.
3. **Conecta el teléfono al PC** con el cable USB (en modo *Transferencia de archivos* si te lo pide).
4. Acepta la ventana emergente en la pantalla de tu teléfono (*"¿Permitir depuración USB?"*).
5. En Android Studio, verifica que tu teléfono aparezca seleccionado en la barra superior y presiona el botón **Run (▶)** (o `Shift + F10`).

---

### Opción B: Ejecutar en BlueStacks

1. Abre **BlueStacks**.
2. Ve a **Ajustes** (icono de engranaje ⚙️) → **Avanzado**.
3. Activa la opción **Android Debug Bridge (ADB)** y guarda los cambios.
4. *(Opcional, si Android Studio no lo detecta automáticamente)* Abre una terminal en Android Studio o en Windows y ejecuta:
   ```bash
   adb connect 127.0.0.1:5555
   ```
   *(Revisa en Ajustes → Avanzado de BlueStacks si el puerto es `5555` u otro, y úsalo en el comando).*
5. En Android Studio, selecciona el dispositivo de BlueStacks en la barra superior y presiona **Run (▶)**.

> **💡 Atajo sin Android Studio (instalar APK directo en BlueStacks):**
> Puedes generar el instalador `.apk` ejecutando en la carpeta del proyecto:
> ```bash
> .\gradlew.bat assembleDebug
> ```
> Luego busca el archivo generado en `app/build/outputs/apk/debug/app-debug.apk` y **arrástralo directamente** dentro de la ventana de BlueStacks para instalarlo al instante.
