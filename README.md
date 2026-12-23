# AcousticKey

> Every key press, now with a thock.

A client-only Fabric mod that plays mechanical keyboard and mouse sounds as you type and click. No server install and no background program - drop it in `mods/` and your membrane keyboard sounds like a custom build.

Supports **Minecraft 1.20 through 26.4.1** on Fabric.

---

## Why AcousticKey?

Most "keyboard sound" solutions require a separate desktop application running alongside Minecraft that competes for your audio device. AcousticKey runs inside the game and reads key and mouse input events directly from the game engine to play the sounds.

---

## Controls

Both hotkeys are standard Minecraft binds, rebindable under **Options → Controls → AcousticKey**:

| Action | Default | Notes |
| :--- | :--- | :--- |
| **Open Settings** | `K` | Opens settings menu |
| **Toggle Mute** | `M` | Instantly toggles audio |

The footer of the settings screen displays your current keybinds (e.g. `J = GUI │ N = Mute`) at all times.

---

## Settings

- **Pack Lists:** Click to switch packs - applies on the next key press. Scrollable.
- **Volume:** Separate sliders for keyboard and mouse audio (0-100%).
- **Mute:** Instant master mute without resetting volume levels.
- **Key-Up:** An extra release sound when keys are unpressed (disabled by default).
- **Mouse:** Toggle mouse click sounds independently of keyboard sounds.
- **Random:** Plays a random key sound to eliminate repetitive audio fatigue.
- **Refresh:** Rescans the soundpacks folders after adding new packs.
- **Open Folder:** Opens the soundpacks directory in your file manager.

All preferences are stored in `.minecraft/config/acoustickey.json`:

```json
{
  "keyboardPackId": "default-aula-f75",
  "varyKeySounds": true,
  "missingKeyFallback": false,
  "mousePackId": "default-mouse",
  "keyboardVolume": 80,
  "mouseVolume": 80,
  "muted": false,
  "keyUpEnabled": false,
  "mouseSoundsEnabled": true,
  "randomSoundsEnabled": false
}
```

---

## Soundpacks

### Included Packs

New installations start with AULA F75 for a more varied typing sound.
Saved selections are preserved. The F75 and Rainy75 packs include separate release
samples. Enable Key-Up to hear them.

- `default-aula-f75` - **AULA F75 – Leobog Ice Vein Balanced**, by boran (CC BY 4.0)
- `default-rainy75` - **Rainy75 – Violet Natural Return**, by boran (CC BY 4.0)
- `default-keyboard` - **Aula F65 with Greywood v3 switches**, by boran
- `default-mouse` - **Logitech G Pro**, by Nqdv

See [SOUND-CREDITS.md](SOUND-CREDITS.md) for sources and licenses. F65 and G Pro remain CC0.

> **Heads-up for existing users:** the previously bundled Mechvibes recordings (Cherry MX Blue/Brown/Red, EG Oreo) were removed because their licenses did not permit redistribution. You can still download any Mechvibes pack from [mechvibes.com](https://mechvibes.com/sound-packs) and load it into AcousticKey yourself - V1 and V2 formats both work.

### Adding Custom Soundpacks

Any Mechvibes-format pack works: the classic **V1** format (`defines` + `sound`) and the newer **V2** format (`definitions` + `timing`), including mouse packs (`MouseLeft`, `MouseRight`, ...).

1. Press `K` → **Open Folder** (or open `.minecraft/config/acoustickey/soundpacks/`).
2. Add a folder containing a `config.json` and its audio files.
3. Click **Refresh** in-game.

Or simply **drag & drop** a pack folder or `.zip` onto the game window while the settings screen is open - it installs into the right folder (keyboard or mouse, detected from the pack) and the list refreshes itself.

Want more packs? Browse and download at **[mechvibes.com/sound-packs](https://mechvibes.com/sound-packs)**.

> **Supported Formats:** `ogg`, `wav`, `aiff`, `au`, `mp3` and `flac`. Anything else (e.g. `m4a`) is skipped silently.

### Directory Structure

Keyboard and mouse soundpacks are stored separately:

```text
.minecraft/
└─ config/
   ├─ acoustickey.json
   └─ acoustickey/
      ├─ soundpacks/      <-- Keyboard packs
      │  ├─ default-keyboard/
      │  └─ my-pack/
      └─ mousepacks/      <-- Mouse packs
         ├─ default-mouse/
         └─ my-mouse/
```

---

## Installation

### Prerequisites

- **Fabric Loader** and **Fabric API**
- **Java** 17 for 1.20.x, 21 for 1.21.x, 25 for 26.x

### Setup Steps

1. Install [Fabric Loader](https://fabricmc.net/use/) for your game version.
2. Place `fabric-api.jar` into your `.minecraft/mods/` directory.
3. Place the matching AcousticKey jar into your `.minecraft/mods/` directory:

| File | Minecraft |
| :--- | :--- |
| `acoustickey-*+1.20.1.jar` | 1.20 - 1.20.1 |
| `acoustickey-*+1.20.2.jar` | 1.20.2 |
| `acoustickey-*+1.20.4.jar` | 1.20.3 - 1.20.4 |
| `acoustickey-*+1.20.6.jar` | 1.20.5 - 1.20.6 |
| `acoustickey-*+1.21.jar` | 1.21 - 1.21.1 |
| `acoustickey-*+1.21.4.jar` | 1.21.2 - 1.21.4 |
| `acoustickey-*+1.21.8.jar` | 1.21.5 - 1.21.8 |
| `acoustickey-*+1.21.11.jar` | 1.21.11 |
| `acoustickey-*+26.1.2.jar` | 26.1.x |
| `acoustickey-*+26.2.jar` | 26.2.x |
| `acoustickey-*+26.3.jar` | 26.3.x |
| `acoustickey-*+26.4.jar` | 26.4 |
| `acoustickey-*+26.4.1.jar` | 26.4.1+ |

4. Launch Minecraft.

---

## FAQ

### Can I rebind the menu or mute key?

Yes. Go to **Esc → Options → Controls → AcousticKey**, select the action, and press your desired key.

### Why is there no sound playing?

1. Press `M` to make sure mute is not active.
2. Check both volume sliders in the `K` menu.
3. Open your selected pack's directory and make sure the audio files are a supported format (`ogg`, `wav`, `aiff`, `au`, `mp3`, `flac`).
4. Switch to a bundled pack (such as `default-keyboard`) to see if the problem is pack-specific.

### Why are mouse clicks silent while keyboard keys work?

Make sure **Mouse: ON** is selected in the control panel, and that your active mouse pack has valid audio files. Switching to `default-mouse` resolves missing audio problems.

### A key makes no sound

Not every pack defines every key. Try a bundled pack; if the key is silent there too, it isn't mapped yet.

---

## Credits

- [MechVibes](https://github.com/hainguyents13/mechvibes/) - original soundpack framework
- [MechVibes++](https://github.com/PyroCalzone/MechVibesPlusPlus) - extended soundpack specification & editor
- AULA F75 and Rainy75 by **boran** (CC BY 4.0)
- Bundled CC0 sounds by **boran** (Aula F65) and **Nqdv** (Logitech G Pro) via the Mechvibes library
- Audio decoding: JOrbis (OGG), MP3SPI/JLayer/Tritonus (MP3), jFLAC (FLAC)
- Built using OpenAL for low-latency playback

## Per-key recordings

**Vary key sounds** defaults to on. A single-file V2 keyboard pack may supply
optional takes using the [Mechvibes #231 proposal](https://github.com/hainguyents13/mechvibes/pull/231).
This is an open proposal. Each interval is [start, end) in milliseconds.

```json
{"definition_method":"single","audio_file":"audio.ogg","definitions":{
  "KeyW":{"timing":[[0,60],[70,115]],"variants":[{"timing":[[130,189],[200,249]]}]}
}}
```

The base participates equally. Two or three recordings exclude the last one,
four or more exclude the last two. Turning variation off selects the base on
the next press. Random chooses another key from the pack first (possibly the
same key), then variation chooses a take for that key. Key-Up uses the paired
release if present. Press-only V2 sprites stay silent on release. The bundled
F65 has no variants. Mouse and multi-file definitions ignore variants.

**Missing key fallback** is off by default. For an unmapped keyboard key it
uses the first defined letter A–Z in the selected pack, or stays silent if
there is none. Random takes priority. Malformed V2 sprite timings are skipped.
Slices ending past the decoded file are clipped. Empty slices never play the
whole file. Individual files without timing still play in full.
