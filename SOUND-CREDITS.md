# Sound Credits

All bundled sound packs are built from works released under **CC0 1.0 Universal**
(public domain dedication). CC0 does not require attribution - the authors are
credited here because they deserve it.

License text: https://creativecommons.org/publicdomain/zero/1.0/

## default-keyboard

- **"Keyboard Soundpack #1 [Typing and Single Keystrokes]"** by **unicaegames**
- Source: https://opengameart.org/content/keyboard-soundpack-1-typing-and-single-keystrokes
- License: CC0 1.0
- Recorded on a Cherry KC 1000 with a Shure SM7B, post-processed with iZotope Neutron 2.
- Changes: the 32 single-keypress recordings were converted from WAV to OGG Vorbis
  and mapped to JavaScript keycodes (several keys share a sample).

## default-mouse

- **"mouse click"** by **LFA**
- Source: https://opengameart.org/content/mouse-click
- License: CC0 1.0
- Changes: converted from WAV to OGG Vorbis; the right and middle button sounds
  are pitch-shifted variants of the same recording.

## Notes

These packs replaced earlier bundled Mechvibes recordings (Cherry MX Blue/Brown/
Red, EG Oreo) whose licenses did not permit redistribution. Mechvibes-format
sound packs you add yourself are unaffected - AcousticKey still loads them from
the soundpacks folder.

## Decoder libraries

Bundled (nested jars) for MP3/FLAC playback, all LGPL like the existing JOrbis:

- JOrbis (OGG Vorbis) - `com.googlecode.soundlibs:jorbis`
- MP3SPI + JLayer + Tritonus Share (MP3) - `com.googlecode.soundlibs:mp3spi`,
  `com.googlecode.soundlibs:jlayer`, `com.googlecode.soundlibs:tritonus-share`
- jFLAC (FLAC) - `org.jflac:jflac-codec`

Each library's license text ships with its jar and can be found at the
coordinates above on Maven Central.
