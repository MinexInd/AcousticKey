# AcousticKey

A client-side Fabric mod that plays mechanical keyboard and mouse sounds as you type and click in Minecraft. It runs directly inside the game, no separate desktop app running in the background, and no server install required.

Supports **Minecraft 1.20 through 26.4.1** on Fabric.

---

## Keybinds

You can rebind both keys in **Options → Controls → AcousticKey**:

| Action | Default | Description |
| :--- | :--- | :--- |
| **Open Settings** | `K` | Opens the AcousticKey menu |
| **Toggle Mute** | `M` | Mutes or unmutes all mod sounds |

Your current keybinds also show up in the footer of the settings screen (for example, `J = GUI │ N = Mute`).

## Settings & Features

- **Pack Lists:** Click any pack to switch to it immediately.
- **Volume:** Separate sliders for keyboard and mouse volume.
- **Mute:** Quick mute toggle.
- **Key-Up:** Plays a separate release sound when you let go of a key (off by default).
- **Mouse:** Turn mouse click sounds on or off independently.
- **Random:** Picks a random key sound on each press so repeated keys don't sound identical.
- **Refresh:** Reloads the soundpacks folders after you drop new packs in.
- **Open Folder:** Opens your soundpacks directory in your file manager.

Settings are saved to `.minecraft/config/acoustickey.json`:

```json
{
  "keyboardPackId": "default-keyboard",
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

AcousticKey comes with two CC0 (public domain) packs from the [Mechvibes sound pack library](https://mechvibes.com):

- `default-keyboard` — **Aula F65 with Greywood v3 switches**, by boran
- `default-mouse` — **Logitech G Pro**, by Nqdv

> **Note for existing users:** The older bundled Mechvibes recordings (Cherry MX Blue/Brown/Red, EG Oreo) were removed because their licenses don't allow redistribution. You can still download any pack from [mechvibes.com](https://mechvibes.com) and add it yourself—both V1 and V2 formats are supported.

### Adding Custom Packs

Every Mechvibes format pack are compatible, including classic **V1** packs (`defines` + `sound`), newer **V2** packs (`definitions` + `timing`), and mouse packs (`MouseLeft`, `MouseRight`, etc.).

1. Press `K` in-game and click **Open Folder** (or go to `.minecraft/config/acoustickey/soundpacks/`).
2. Drop in a pack folder containing its `config.json` and audio files.
3. Click **Refresh** in the settings screen.

You can also **drag and drop** a pack folder or `.zip` directly onto the Minecraft window while the AcousticKey menu is open.
You can browse and download more packs at **[mechvibes.com](https://mechvibes.com)**.

> **Supported audio formats:** `ogg`, `wav`, `aiff`, `au`, `mp3`, and `flac`. Other formats (like `m4a`) are ignored.

### Folder Layout

Keyboard and mouse packs live in separate subfolders:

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

1. Install [Fabric Loader](https://fabricmc.net) for your Minecraft version (requires **Java 17** for 1.20.x, **Java 21** for 1.21.x, or **Java 25** for 26.x).
2. Put **Fabric API** into your `.minecraft/mods/` folder.
3. Put the matching **AcousticKey** jar into `.minecraft/mods/` and launch the game.

---

## FAQ

**Can I change the menu or mute keys?**  
Yes, go to **Esc → Options → Controls → AcousticKey** and rebind them to whatever you want.

**Why isn't any sound playing?**  
- Press `M` to make sure you didn't accidentally mute the mod.
- Check both volume sliders in the `K` menu.
- Make sure the pack's audio files are in a supported format (`ogg`, `wav`, `aiff`, `au`, `mp3`, `flac`).
- Try switching back to `default-keyboard` to check if the issue is just with a custom pack.

**Keyboard sounds work, why are mouse clicks silent?**  
Make sure **Mouse: ON** is toggled in the settings screen and that your active mouse pack has valid audio files. Switching to `default-mouse` is an easy way to test.

**Why doesn't a specific key make a sound?**  
Not every sound pack maps every single key. Test with `default-keyboard`—if it's silent there too, that key isn't mapped in the pack.

---

## Credits

- [MechVibes](https://github.com/hainguyents13/mechvibes/) - original soundpack framework
- [MechVibes++](https://github.com/PyroCalzone/MechVibesPlusPlus) - extended soundpack specification & editor
- Bundled CC0 sounds by **boran** (Aula F65) and **Nqdv** (Logitech G Pro) via the Mechvibes library
- Audio decoding: JOrbis (OGG), MP3SPI/JLayer/Tritonus (MP3), jFLAC (FLAC)
- Playback powered by OpenAL
