[English](USER_GUIDE_en.md) | [简体中文](USER_GUIDE_zh-CN.md) | [繁體中文](USER_GUIDE_zh-TW.md) | [Français](USER_GUIDE_fr.md) | [Deutsch](USER_GUIDE_de.md) | **Español** | [हिन्दी](USER_GUIDE_hi.md)

# Guía de uso de Write & Learn (v1.1.0)

> **Una aplicación Android para tabletas 100 % sin conexión dedicada a la práctica de escritura en inglés, copia de textos y dictado por repetición espaciada.**  
> Sin anuncios · Sin cuentas · Sin envío de datos personales · Gratuita y de código abierto

---

## 1. Introducción y aspectos destacados

**Write & Learn** convierte tu tableta Android en un cuaderno digital de caligrafía y estudio de dictado totalmente autónomo:

- **100 % sin conexión y sin anuncios**: sin registro, sin rastreadores y sin suscripciones. Tus trazos, mazos importados e historial permanecen únicamente en tu dispositivo.
- **Lienzo con S Pen de 4096 niveles de presión**: almacenamiento en caché de mapa de bits fuera de pantalla y suavizado cuadrático de Bézier para trazos fluidos y sin retrasos. Compatible con borrado mediante botón lateral o borrador del S Pen, vista previa flotante y **Solo S Pen (rechazo de palma)** (desactivable al instante para escribir con el dedo o lápiz capacitivo).
- **Dictado científico FSRS v4.5**: programa tus repasos con el algoritmo FSRS v4.5 y corrige tus respuestas manuscritas sin conexión mediante Google ML Kit Digital Ink Recognition.
- **Voces neuronales Piper sin conexión**: incluye 4 voces naturales de inglés estadounidense (`Lessac`, `Kristin`, `Bryce`, `Joe`) dentro del propio APK para escuchar palabras y frases sin internet.
- **7 idiomas de interfaz con cambio instantáneo sin reiniciar**: alterna libremente entre `English`, `简体中文`, `繁體中文`, `Français`, `Deutsch`, `Español` e `हिन्दी` (o **Seguir al sistema**) sin perder los trazos actuales del lienzo ni la página abierta.

---

## 2. Requisitos, instalación y actualización desde v1.0.0

### Requisitos de dispositivo y sistema
- **Sistema mínimo**: Android 9.0 (API 28) o superior, arquitectura `arm64-v8a`.
- **Compatible con Android 15/16**: compilado con alineación de páginas de 16 KB.
- **Hardware recomendado**: tableta Android de 10 pulgadas o más — optimizada y probada en **Samsung Galaxy Tab** con **S Pen** (como Galaxy Tab S9 FE).
- **Usuarios con dedo o lápiz capacitivo**: abre **Ajustes → Escritura y apariencia** y desactiva **Solo S Pen (rechazo de palma)** para escribir con el dedo o cualquier lápiz estándar.

### Instalación y actualización sin pérdida desde v1.0.0
1. Descarga `WriteAndLearn-Public-v1.1.0.apk` y verifica opcionalmente su suma con `WriteAndLearn-Public-v1.1.0.apk.sha256.txt`.
2. Toca el APK para instalar (permite *«Instalar aplicaciones desconocidas»* si Android lo solicita).
3. **Actualización desde v1.0.0**: instala directamente encima de tu **Write & Learn** existente (`com.writeandlearn.app`) **sin desinstalar** antes. Tu progreso, trazos, mazos importados y calendarios FSRS se **conservan al 100 %**, y el cuaderno integrado de 52 páginas **no** se duplicará.

---

## 3. Inicio rápido: cómo cambiar el idioma de la app

**Write & Learn** integra **7 idiomas de interfaz** (`English`, `简体中文`, `繁體中文`, `Français`, `Deutsch`, `Español`, `हिन्दी`) y la opción **Seguir al sistema**.

Puedes cambiar el idioma en cualquier momento por dos vías:
1. **Selector rápido en la barra superior**: toca el icono del globo con la insignia de idioma (`EN` / `简` / `繁` / `FR` / `DE` / `ES` / `हिं`) junto a **Idioma**, arriba a la derecha.
2. **Menú de ajustes**: entra en **Ajustes → Escritura y apariencia → Idioma de la app → Elegir idioma** (o **Seguir al sistema**).

### Comportamiento y compatibilidad
- **Cambio inmediato sin reinicio**: la interfaz se actualiza al instante sin reiniciar la aplicación; los trazos en curso y tu página actual se mantienen intactos, mientras los avisos, mensajes de voz, diagnósticos del dictado y previsiones de intervalos FSRS se traducen en tiempo real.
- **Sincronización con el sistema**: sincronización bidireccional con «Idiomas de la app» en Android 13+, y persistencia local automática en Android 9–12.
- **Cuaderno integrado localizado**: el *Cuaderno de Alfabeto, Números y Símbolos (Aa–Zz)* actualiza dinámicamente su título, unidades y las 52 páginas de guía al idioma elegido.

---

## 4. Guía de los cinco módulos principales

La barra superior ofrece acceso directo a **Inicio**, **Calco**, **Dictado**, **Textos**, **Ajustes**, **Idioma** y **Salir**.

### 4.1 Inicio (`Mi estante`)
Cuatro contadores en tiempo real resumen tu progreso:
- **Nuevos**: elementos aún no estudiados.
- **Pendientes**: elementos programados para repasar hoy según FSRS.
- **Refuerzo**: elementos difíciles que requieren práctica adicional.
- **Hoy**: total de elementos practicados en el día.

**Acciones clave:**
- **Refuerzo** (barra superior): accede directamente a una sesión enfocada en palabras difíciles o pendientes.
- **Importar**: abre el asistente de importación multiformato.
- **Tarjetas del estante**: cada mazo muestra tres accesos directos — **Calcar**, **Dictado** y **Copiar**.
- **Protección del cuaderno integrado**: el *Cuaderno de Alfabeto, Números y Símbolos (Aa–Zz)* (52 páginas con `A–Z`, `a–z`, pares confusos, dígitos `0–9`, puntuación y pangramas) permanece fijado y protegido contra borrado accidental. Tus mazos propios pueden eliminarse cuando quieras.

### 4.2 Práctica de calco (`Calco`)
- **Marcador automático**: guarda automáticamente la última página practicada de cada mazo.
- **Lectura en voz alta (`Leer`)**: escucha sin conexión las 4 voces neuronales Piper (`Lessac`, `Kristin`, `Bryce`, `Joe`).
- **6 fuentes manuscritas (`Fuente`)**: *Andika* (imprenta), *Patrick Hand*, *Kalam*, *Caveat*, *Dancing Script* (cursiva) e *Indie Flower*.
- **4 tipos de papel (`Papel`)**: **4 líneas** (con línea base roja inglesa), **Rayado**, **Puntos** y **Blanco**.
- **Barra inferior del lienzo**:
  - **4 colores de tinta**: cambio rápido de color.
  - **Borrador**: borra manualmente o al instante con el botón lateral / borrador del S Pen.
  - **Deshacer** y **Limpiar**: retrocede un trazo o limpia la página actual.
  - **Ajustar**: regula **la opacidad de la guía (`0 %–60 %`)**, **el tamaño de fuente (`28–78 sp`)**, **el grosor del trazo (`3–16 px`)** o introduce **texto en inglés personalizado** para practicarlo al instante.

### 4.3 Dictado científico FSRS (`Dictado`)
- **Prioridad FSRS v4.5**: ordena automáticamente elementos **Pendientes**, de **Refuerzo** y **Nuevos** para maximizar la retención.
- **Controles del dictado**:
  - **Leer**: vuelve a reproducir la palabra o frase objetivo.
  - **Ejemplo**: muestra o reproduce la frase de ejemplo en contexto.
  - **Pista** / **Ocultar**: muestra u oculta ayudas visuales.
  - **Revisar**: evalúa tu escritura sin conexión mediante Google ML Kit Digital Ink.
- **Tarjeta de diagnóstico y corrección manual**:
  - Tras tocar **Revisar**, una tarjeta compara carácter por carácter tu respuesta con la esperada.
  - Si escribiste correctamente pero la cursiva confundió al motor, pulsa **Está bien** para validarla manualmente.
- **Calificación en 4 niveles con vista previa de intervalo**: elige **Repetir**, **Difícil**, **Bien** o **Fácil**; cada botón muestra el intervalo exacto calculado por FSRS v4.5.

### 4.4 Cuaderno de textos y subtítulos (`Textos`)
Pensado para artículos largos, notas bilingües, diálogos de cine y letras de canciones:
- **Guardado automático de posición**: retoma exactamente donde lo dejaste en textos extensos.
- **Cajón de índice**: salta de inmediato a cualquier frase o párrafo.
- **Alternar Calco / Libre**: cambia entre **Calco** (guía semitransparente) y **Libre** (copia mirando el texto superior en papel limpio).
- **Importación rápida**: carga nuevos archivos `.txt`, `.srt` o `.lrc` directamente desde la barra de herramientas.

### 4.5 Importar materiales personalizados (`Importar`)
Disponible desde **Mi estante → Importar**, **Textos → Importar** o **Ajustes → Reconocimiento y mazos**. La aplicación emplea el selector del sistema **SAF (Storage Access Framework)** — **sin solicitar permiso global de almacenamiento** — y también permite pegar texto directamente.

- **5 formatos compatibles**:
  - **`.json`**: mazos estructurados con campos opcionales (`translation`, `phonetic`, `exampleSentence`, `note`, `cefrLevel`) o listas simples de texto.
  - **`.txt`**: líneas bilingües separadas por `|`, `｜` o `Tab`, o párrafos en inglés divididos automáticamente por oraciones.
  - **`.csv`**: listas tabulares de vocabulario (con o sin fila de encabezado).
  - **`.srt`**: subtítulos de películas/series — elimina marcas de tiempo y etiquetas HTML y separa líneas bilingües.
  - **`.lrc`**: letras sincronizadas — elimina marcas `[00:12.34]`.
- **Codificación y análisis multilingüe mejorados**:
  - Compatible automáticamente con **UTF-8** y **GB18030**.
  - Los títulos y descripciones predeterminados se generan en el idioma activo de la interfaz.
  - Separación bilingüe inteligente compatible con **chino, japonés, coreano, hindi (devanagari)** y traducciones con tildes/acentos en **francés, alemán y español**.

---

## 5. Centro de ajustes (`Ajustes`)

- **Escritura y apariencia**:
  - **3 temas visuales**: **Estudio suave**, **Blanco puro** y **Azul tinta**.
  - **Solo S Pen (rechazo de palma)**: mantenlo activado para S Pen o desactívalo para escribir con el dedo o lápiz capacitivo.
  - **Idioma de la app**: elige entre los 7 idiomas o **Seguir al sistema**.
- **Voz y lectura**:
  - Selecciona entre las 4 voces neuronales Piper sin conexión (`Lessac`, `Kristin`, `Bryce`, `Joe`), ajusta la velocidad entre **`0,60x` y `1,25x`**, con respaldo automático de TTS del sistema.
- **Reconocimiento y mazos**:
  - **Revisar**: descarga o comprueba el modelo sin conexión ML Kit `en-US` (~20 MB) y gestiona tus mazos personalizados.

---

## 6. Preguntas frecuentes (FAQ)

- **P: ¿Por qué la corrección del dictado pide internet la primera vez?**  
  **R:** El reconocimiento manuscrito usa el modelo ML Kit `en-US` (~20 MB), que no se incluye en el APK para mantenerlo ligero. Pulsa **Revisar** una vez en **Ajustes** con conexión; después funcionará al 100 % sin conexión.
- **P: No puedo dibujar con el dedo ni con un lápiz normal. ¿Por qué?**  
  **R:** La opción **Solo S Pen (rechazo de palma)** viene activada por defecto. Ve a **Ajustes → Escritura y apariencia** y desactívala.
- **P: ¿Tengo que descargar paquetes de voz aparte?**  
  **R:** No. Las 4 voces neuronales Piper (`Lessac`, `Kristin`, `Bryce`, `Joe`) ya vienen incluidas dentro del APK.
- **P: ¿Por qué la app no pide permiso de acceso a todos los archivos?**  
  **R:** Para proteger tu privacidad, utiliza únicamente el selector del sistema SAF y solo lee el archivo específico que eliges importar.
- **P: ¿Actualizar desde la v1.0.0 o cambiar de idioma borra mi progreso?**  
  **R:** No. Instalar sobre la `v1.0.0` (`com.writeandlearn.app`) y alternar entre los 7 idiomas conserva el 100 % de tu progreso, trazos, repasos FSRS y mazos propios sin duplicar el cuaderno integrado.

---

## 7. Privacidad y avisos de código abierto

- **Cero telemetría**: `android.permission.INTERNET` se usa solo para descargar bajo demanda el modelo ML Kit `en-US`. Sin anuncios, sin analíticas ni sincronización en la nube.
- **Licencias abiertas**: código fuente bajo **licencia MIT**. Impulsado por Sherpa-ONNX, ONNX Runtime, eSpeak NG, Piper TTS (el conjunto `en_US-lessac-medium` incluido es solo para uso educativo gratuito y no comercial), 6 fuentes SIL OFL 1.1, FSRS v4.5, Kotlin / Android Jetpack y Google ML Kit. Consulta `THIRD_PARTY_NOTICES.md` en el repositorio.
