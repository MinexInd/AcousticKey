# Sound Credits

Sound packs from the Mechvibes library retain their own licenses.
The original Aula F65 and Logitech G Pro recordings are CC0.

## default-aula-f75

- **AULA F75 • Leobog Ice Vein Balanced** by **boran**
- Pack page: https://mechvibes.com/sound-packs/aula-f75-leobog-ice-vein-balanced
- Mechvibes library pack: `mv-0f8b854d020543e58baa534f9bc60df4`
- License: [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)
- Unmodified config.json and audio.wav.

## default-rainy75

- **Rainy75 • Violet Natural Return** by **boran**
- Pack page: https://mechvibes.com/sound-packs/rainy75-violet-natural-return
- Mechvibes library pack: `mv-d9cb42b46d124f5ca929749603f7ec15`
- License: [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)
- Unmodified config.json and audio.wav.

## default-keyboard

- **"Aula F65 with Greywood v3 Switch"** by **boran**
- Pack page: https://mechvibes.com/sound-packs/aula-f65-with-greywood-v3-switch
- Mechvibes library pack: `mv-f337e5cefa6046c1b53a16aafcf1277c`
- License: CC0 1.0 (https://creativecommons.org/publicdomain/zero/1.0/)
- Unmodified pack (config.json + audio.ogg).

## default-mouse

- **"Logitech G Pro"** by **Nqdv**
- Pack page: https://mechvibes.com/sound-packs/satisfying-mouse
- Mechvibes library pack: `mv-993764d7fcde46128cfb44e87beead20`
- License: CC0 1.0 (https://creativecommons.org/publicdomain/zero/1.0/)
- Unmodified pack (config.json + two OGG recordings).

## Notes

These packs replaced earlier bundled recordings (Mechvibes Cherry MX Blue/
Brown/Red and EG Oreo) whose licenses did not permit redistribution.
Mechvibes-format sound packs you add yourself are unaffected - AcousticKey
loads them from the soundpacks folder.

## Decoder libraries

Bundled (nested jars) for MP3/FLAC playback, all LGPL like the existing JOrbis:

- JOrbis (OGG Vorbis) - `com.googlecode.soundlibs:jorbis`
- MP3SPI + JLayer + Tritonus Share (MP3) - `com.googlecode.soundlibs:mp3spi`,
  `com.googlecode.soundlibs:jlayer`, `com.googlecode.soundlibs:tritonus-share`
- jFLAC (FLAC) - `org.jflac:jflac-codec`

Each library's license text ships with its jar and can be found at the
coordinates above on Maven Central.
