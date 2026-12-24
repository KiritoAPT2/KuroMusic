<p align="center">
  <img src="./banner.png" width="680" alt="KuroMusic Banner">
</p>

<p align="center">
  <a href="https://github.com/KiritoAPT2/KuroMusic/releases"><img src="https://img.shields.io/github/downloads/KiritoAPT2/KuroMusic/total?label=Descargas&amp;color=10B981" alt="Descargas" height="20"></a>
  <a href="https://github.com/KiritoAPT2/KuroMusic/blob/main/LICENSE"><img src="./.github/badges/license.svg" alt="License" height="20"></a>
  <a href="https://t.me/KiritoAPT2"><img src="./.github/badges/telegram.svg" alt="Telegram" height="20"></a>
  <a href="https://kiritoapt2.github.io/KuroMusic-Web/"><img src="./.github/badges/website.svg" alt="Website" height="20"></a>
  <a href="https://ko-fi.com/kuromusicofficial"><img src="./.github/badges/kofi.svg" alt="Ko-fi" height="20"></a>
  <a href="https://zapstore.dev/apps/com.kuromusic"><img src="https://zapstore.dev/public/get-it-on-zapstore.svg" alt="Get it on Zapstore" height="20"></a>
</p>

<pre align="center">
  <a href="#caracteristicas">CARACTERÍSTICAS</a> • <a href="#compilacion">COMPILACIÓN</a> • <a href="#dependencias">DEPENDENCIAS</a> • <a href="#descargar">DESCARGAR</a> • <a href="#agradecimientos">AGRADECIMIENTOS</a> • <a href="#licencia">LICENCIA</a>
</pre>

<p align="center">
  <em>Cliente de música para Android con interfaz fluida, fondo Aurora dinámico y reproducción sin anuncios. Visita la web oficial en <a href="https://kiritoapt2.github.io/KuroMusic-Web/">kiritoapt2.github.io/KuroMusic-Web</a>.</em>
</p>

## :octocat: ‎ <sup><sub><samp>¡HOLA! ¡GRACIAS POR VENIR!</samp></sub></sup>

<img src="./app/src/main/res/drawable/img_kuro_logo.png" align="right"
     alt="KuroMusic" width="160">

**KuroMusic 2.3.0** es un reproductor de música y cliente de YouTube Music para Android diseñado con enfoque en fluidez, estabilidad de sesión (con cuenta o como invitado), audio de alta calidad y personalización visual con **Aurora dinámica** según la carátula actual y **BeatBuddy** en el reproductor.

> [!NOTE]
> KuroMusic es un derivado de **BitChord**, cuyo código fuente, publicado bajo GPLv3, sirvió como base para este proyecto. Ese crédito se mantiene y debe conservarse en cualquier distribución.

> [!IMPORTANT]
> KuroMusic no está afiliado, respaldado ni conectado con YouTube ni Google LLC. Úsalo bajo tu propio criterio.

## <samp><a id="capturas"></a>Capturas de pantalla</samp>

<p align="center">
  <img src="./screenshots/home.jpg" width="240" alt="Inicio KuroMusic">
  <img src="./screenshots/player.jpg" width="240" alt="Reproductor KuroMusic">
  <img src="./screenshots/settings.jpg" width="240" alt="Ajustes KuroMusic">
</p>

## <samp><a id="caracteristicas"></a>Características</samp>

- **Aurora dinámica:** Fondo ambiental en Inicio que adapta su color vibrante a la carátula en reproducción.
- **BeatBuddy en MiniPlayer:** Mascota animada (gato u oso) bailando al ritmo de la música.
- **Selección rápida al instante:** Acceso directo en la parte superior del Inicio, Explorar, Radio, Biblioteca y Búsqueda.
- **Audio avanzado:** Audio Espacial, normalización de volumen, saltar silencio, crossfade y salida bit-perfect por USB DAC.
- **Letras y carátulas animadas:** Letras sincronizadas en tiempo real y portadas animadas (Canvas).
- **Sesión estable y modo invitado:** Renovación automática de sesión con cuenta Google y soporte completo sin cuenta.
- **Actualizador integrado:** Notifica, descarga e instala nuevas versiones directamente desde GitHub Releases.

## <samp><a id="compilacion"></a>Compilación</samp>

Requiere JDK 17, Android SDK y NDK 27.

```bash
git clone https://github.com/KiritoAPT2/KuroMusic.git
cd KuroMusic

# Producción (Google Play Services, actualizador integrado)
./gradlew :app:assembleProdRelease

# FOSS (IzzyOnDroid/F-Droid, sin Google Play Services ni actualizador)
./gradlew :app:assembleFossRelease
```

La variante `foss` es la que se publica en IzzyOnDroid y F-Droid.

## <samp><a id="dependencias"></a>Dependencias</samp>

| Nombre | Uso | Licencia |
| :----- | :-- | :------- |
| [Jetpack Compose & Material 3](https://developer.android.com/jetpack/compose) | Interfaz de usuario | Apache 2.0 |
| [Media3 ExoPlayer](https://developer.android.com/media/media3) | Reproducción y DSP de audio | Apache 2.0 |
| [Ktor & OkHttp](https://ktor.io/) | Cliente de red y API | Apache 2.0 |
| [Coil 3](https://coil-kt.github.io/coil/) | Carga de imágenes y carátulas | Apache 2.0 |
| [NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor) | Extracción de streams de respaldo | GPLv3 |

## <samp><a id="descargar"></a>Descargar</samp>

Puedes [descargar](https://github.com/KiritoAPT2/KuroMusic/releases) la última versión instalable (APK) de **KuroMusic** o visitar la [página web oficial](https://kiritoapt2.github.io/KuroMusic-Web/).

> [!TIP]
> **KuroMusic también está disponible para Windows y Linux:** descarga **KuroMusic Desktop** desde su [repositorio oficial](https://github.com/KiritoAPT2/KuroMusic-Desktop/releases/latest) — mismo estilo, Aurora dinámica y letras sincronizadas, renderizado nativo en la GPU.

> [!TIP]
> **¿No sabes qué APK descargar?** Descarga **`KuroMusic.apk`** (es la versión universal, funciona en todos los teléfonos Android). Si quieres una descarga más ligera (~40 MB) para celulares modernos de 64 bits, usa **`KuroMusic-arm64-v8a.apk`**.

### Instalar y actualizar con Zapstore

KuroMusic está listada y **reclamada por su desarrollador** en [Zapstore](https://zapstore.dev): la identidad Nostr de **KiritoAPT2** está vinculada al certificado del APK y el relay verifica cada release antes de mostrarlo.

- **[👉 Abrir KuroMusic en Zapstore](https://zapstore.dev/apps/com.kuromusic)**
- Desarrollador verificado: **KiritoAPT2** (`npub174d8v…qw7zl7`)
- Certificado: `81e37eb8…643edd7` · Última versión: **2.3.0** (version code `48`)

O manualmente: instala [Zapstore](https://zapstore.dev/download), busca **KuroMusic** y pulsa **Install**.

### Actualizar automáticamente con Obtainium
Si usas **[Obtainium](https://github.com/ImranR98/Obtainium)**, puedes agregar **KuroMusic** con un solo clic para recibir actualizaciones directo desde GitHub Releases:

- **[👉 Agregar KuroMusic a Obtainium (1 clic)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.kuromusic%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2FKiritoAPT2%2FKuroMusic%22%2C%22author%22%3A%22KiritoAPT2%22%2C%22name%22%3A%22KuroMusic%22%2C%22additionalSettings%22%3A%22%7B%5C%22apkFilterRegEx%5C%22%3A%5C%22%5EKuroMusic%5C%5C%5C%5C.apk%24%5C%22%7D%22%7D)**

O manualmente: abre **Obtainium** → **Agregar App** → pega `https://github.com/KiritoAPT2/KuroMusic` e instala **`KuroMusic.apk`**.

## <samp>Apoyar el proyecto</samp>

KuroMusic es gratis, sin anuncios y de código abierto. Si te resulta útil, puedes apoyar el proyecto con una donación voluntaria:

- **[Ko-fi](https://ko-fi.com/kuromusicofficial)** — tarjeta o PayPal.
- **[Binance](https://app.binance.com/uni-qr/TTgsNfUM)** — cripto.

Las donaciones son voluntarias y no desbloquean funciones ni contenido exclusivo. Gracias por escuchar.

## <samp>Colaboradores</samp>

1. ¡Bifúrcalo!
2. Crea tu rama de características: `git checkout -b nueva-funcion`
3. Confirma tus cambios con un asunto corto en inglés y, si hace falta, una línea en español: `git commit -am 'feat(player): add queue reordering'`
4. Empuje la rama: `git push origin nueva-funcion`
5. Envíe una pull request :D

El proyecto está mantenido por [KiritoAPT2](https://github.com/KiritoAPT2).

Antes de abrir un issue o una Pull Request, consulta la [guía de contribución](CONTRIBUTING.md), el [Código de Conducta](CODE_OF_CONDUCT.md) y la [Política de Seguridad](SECURITY.md).

<a href="https://github.com/KiritoAPT2/KuroMusic/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=KiritoAPT2/KuroMusic" />
</a>

## <samp><a id="agradecimientos"></a>Agradecimientos</samp>

| | | Dedicatoria |
| :-: | :-: | :---------- |
| 🫶 | 1 | **TeamAnimax** — Por el apoyo incondicional y los buenos momentos. Esto también es suyo. |
| 🎵 | 2 | **BitChord** y la comunidad open-source — Por el código fuente original que sirvió de base a KuroMusic bajo licencia GPLv3. Este proyecto no existiría sin ese trabajo. |

## <samp><a id="licencia"></a>Licencia</samp>

<pre align="center">
  <a href="https://github.com/KiritoAPT2/KuroMusic/blob/main/LICENSE">GPLv3</a> • <a href="https://kiritoapt2.github.io/KuroMusic-Web/">kiritoapt2.github.io/KuroMusic-Web</a> • <a href="https://github.com/KiritoAPT2">@KiritoAPT2</a> • <a href="https://t.me/KiritoAPT2">Telegram</a>
</pre>

<pre align="center">
  <a href="#readme">VOLVER ARRIBA</a>
</pre>
