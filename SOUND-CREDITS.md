# Sound Credits

All bundled sound packs are from the Mechvibes sound pack library, filtered to
**CC0 1.0 Universal** (public domain dedication). CC0 does not require
attribution - the pack authors are credited here because they deserve it.

Library: https://mechvibes.com/sound-packs?license=CC0
License text: https://creativecommons.org/publicdomain/zero/1.0/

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
