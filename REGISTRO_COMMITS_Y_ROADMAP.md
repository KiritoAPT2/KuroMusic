# Registro de commits y roadmap

Actualizado: 2026-12-07  
Rama: `feat/mochy-theme-compat-and-player-customization`

## Commits recientes

| Commit | Tipo | Resumen |
| --- | --- | --- |
| `fbe6b549` | fix(playback) | Usa la duración del catálogo y limpia las letras anteriores antes de buscar. |
| `39195857` | fix(lyrics) | Identifica la grabación y recuerda el ISRC solo con duración conocida. |
| `8aa214c6` | fix(lyrics) | Valida los resultados de LrcLib por título, versión, artista y duración. |
| `f3bc8982` | fix(canvas) | Reintenta Boidu sin álbum cuando la ficha no trae animación. |
| `effd1cf8` | fix(canvas) | Acepta variantes de título y álbum al validar el clip. |
| `84792b3a` | fix(lyrics) | Clave de búsqueda con la duración del catálogo en segundos. |
| `20068380` | feat(skin) | Elimina módulos de apariencia desde su detalle, con confirmación. |
| `6bf1c026` | feat(skin) | Takeover de Settings con hero y fallback nativo. |
| `1e893ba0` | feat(skin) | Takeover híbrido de Search y división de BitChordApp para el límite JVM. |
| `93039b70` | docs | Registro del hito de page takeovers y roadmap. |
| `542ea9a8` | feat(skin) | Renderer de page takeovers Mochy para Library y páginas de álbum, playlist y artista. |
| `6adad951` | refactor(spotify) | Elimina el parser de enlaces de playlist sin uso. |
| `536aa6fb` | refactor(import) | Unifica la importación de playlists en un solo diálogo. |
| `a3997b2c` | i18n(import) | Generaliza los textos de importación en todos los idiomas. |
| `18aaf040` | feat(import) | Lee enlaces de Apple Music, Tidal, Deezer, YouTube y SoundCloud. |
| `3c15c011` | fix(skin) | Ajusta TopRoom y los insets estables de la barra de estado. |
| `fe6aa483` | fix(player) | Fuerza los insets edge-to-edge del diálogo del reproductor. |
| `49c8c23c` | feat(sources) | Añade el hub de módulos de apariencia estilo Mochy. |

## Tanda de letras y carátulas (noche del 2026-12-07)

- Letras: LrcLib filtra por título base, versión, artista y tolerancia de ±10 s; entre los válidos gana el más cercano en duración. La identificación por búsqueda y el ISRC esperan a tener duración, la clave de búsqueda incluye la duración en segundos y el servicio limpia las letras anteriores y no consulta sin ninguna longitud.
- Carátulas: la validación acepta variantes de título y álbum por palabras completas y un solo artista en común; si Boidu devuelve una ficha sin animación para el álbum, se reintenta sin álbum (caso AURORA – Runaway de Sky: Concert in the Light, cuyo lanzamiento no tiene motion artwork de Apple).
- Validado con `:app:compileProdReleaseKotlin`, `LyricsLookupKeyTest` y `LrcLibTest`; APKs `prod` y `foss` release regenerados.

## Hito actual

- `MochyPageTakeoverView` sustituye la pantalla nativa cuando una página Mochy declara `replaces` y su `when` es verdadero.
- Soportado: fondos y capas, cards, rows, columns, stacks, imágenes, tabs, canciones, álbumes, artistas, playlists, cover, play/shuffle y botón para volver a la vista nativa.
- Conectado en:
  - Library.
  - Álbum.
  - Playlist.
  - Artista.
- La selección de página se prueba por ruta y condición `when` en `KuroSkinManifestTest`.
- Search usa takeover hibrido: cubre la pagina solo en movil, con consulta vacia y sin resultados; al escribir vuelve a la UI nativa. `search_input` enfoca el campo y las rutas abren historial, descargas y Library.
- Settings usa takeover con hero y el bloque `mochy_settings` abre la pantalla nativa (fallback explícito); las secciones siguen nativas.
- `BitChordApp` se dividio en `BitChordApp` + `BitChordUi` para no superar el limite JVM de 64 KB tras el wiring de Search.

## Validación del hito

```powershell
.\gradlew.bat :app:compileDevDebugKotlin
.\gradlew.bat :app:testDevDebugUnitTest
.\gradlew.bat :app:assembleDevDebug
```

Tras dividir `BitChordApp`, `:app:compileDevDebugKotlin` y `:app:testDevDebugUnitTest` pasan.

APK generado:

```text
app\build\outputs\apk\dev\debug\KuroMusic-Dev-Debug.apk
```

## Roadmap

1. Probar el skin `journey.zip` en dispositivo: tabs de Library, grids de playlists/álbumes/artistas, detalle de álbum/playlist y página de artista.
2. Takeover de Search: hecho en modo hibrido (movil, consulta vacia) con rutas y vuelta a la UI nativa al buscar.
3. Takeover de Settings: hecho con hero de Mochy y botón "Open settings" hacia la pantalla nativa; incrustar las filas nativas queda como mejora.
4. Validar la variante `foss` y los escáneres de IzzyOnDroid/F-Droid antes de afirmar compatibilidad.
5. Generar un release actualizado y verificar firma, R8 y APK final.
6. Revisar el trabajo pendiente del mini-player y las animaciones de colapso antes de mezclarlo con este hito.

## Pendiente de verificar

- `journey.zip` en dispositivo: Library, grids de playlists/álbumes/artistas, detalle de álbum/playlist, artista, Search y Settings.
- Eliminar un módulo de apariencia activo y otro inactivo desde Fuentes.
- Search: deep links exactos para `library/*`, `liked` y `top_playlist*`, y comportamiento con fuente Library/Addons.
- Settings: incrustar las filas nativas bajo el hero como mejora sobre el botón "Open settings".
- Variante `foss` y escáneres de IzzyOnDroid/F-Droid.
- Release: firma, R8 y APK final.

## Pendiente fuera de este commit

El working tree conserva cambios ajenos sin commitear: fuentes, strings, `MainActivity` (radio y fondo de skin), `SettingsSheet`, `SourcesScreen`, `NowPlayingScreen`, documentación y archivos de Monochrome. No mezclar esos cambios con el registro de page takeovers.
