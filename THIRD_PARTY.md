# Third-party notices

## Icons (`app/src/main/java/com/kuromusic/ui/icons`)

The icons in `KuroMusicIcons.kt` and `BrokenHeart.kt` are single-colour vector
artworks converted from SVG to Compose `ImageVector`. The conversion keeps the
original geometry; the only modifications are the uniform extra stroke applied
so every glyph matches the rest of the UI, and the colour, which is left to the
`tint` of each `Icon`.

### Solar Icon Set

- Upstream: https://github.com/480-Design/Solar-Icon-Set — https://solar-icons.dev
- Author: 480 Design (Damir Tuarshe)
- Licence: Creative Commons Attribution 4.0 International (CC BY 4.0)
  https://creativecommons.org/licenses/by/4.0/
- Used: the "Linear", "Outline" and "Bold" styles.
- Modifications: SVG converted to Compose `ImageVector`; paths preserved,
  stroke widened uniformly, colour left to the caller's tint.

### Lucide

- Upstream: https://lucide.dev — https://github.com/lucide-icons/lucide
- Licence: ISC License
  https://github.com/lucide-icons/lucide/blob/main/LICENSE
- Used for the glyphs Solar does not carry (plus, check, close, puzzle,
  paintbrush, pointer, signal, wifi, eye-off, blend, list actions, waves,
  search).

### Phosphor Icons

- Upstream: https://phosphoricons.com — https://github.com/phosphor-icons/core
- Licence: MIT License
  https://github.com/phosphor-icons/core/blob/main/LICENSE
- Used for the home glyph (`Home`).

### Material Symbols

- Upstream: https://fonts.google.com/icons
- Licence: Apache License 2.0
  https://www.apache.org/licenses/LICENSE-2.0
- Used for `blur_on`, `blur_off`, `motion_photos_off`, `music_off` and the
  filled `heart_broken`.

### Shared drawables (`sharedUi/src/commonMain/composeResources/drawable`)

`ic_output_buds.xml` and `ic_output_speaker.xml`, the audio-output glyphs, are
Solar's "Airbuds" and "Speaker" (Bold), converted from SVG to Android vector
drawables under the same licence and terms as above.

The app carries no Apple SF Symbols: the former SF Symbols dependency and every
glyph derived from it have been replaced with the sets listed here.
