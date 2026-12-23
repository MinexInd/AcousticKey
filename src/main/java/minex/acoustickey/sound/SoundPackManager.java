package minex.acoustickey.sound;

import minex.acoustickey.AcoustiKey;
import minex.acoustickey.config.AcoustiKeyConfig;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SoundPackManager {
	private static SoundPackManager instance;
	private AcoustiKeyConfig config;
	private List<SoundPack> keyboardPacks = new ArrayList<>();
	private List<SoundPack> mousePacks = new ArrayList<>();
	private SoundPack currentKeyboardPack;
	private SoundPack currentMousePack;

	private final KeyPlayback playback = new KeyPlayback(new java.util.Random());

	public void resetKeys() {
		playback.reset();
	}

	private SoundPackManager() {}

	public static SoundPackManager getInstance() {
		if (instance == null) {
			instance = new SoundPackManager();
		}
		return instance;
	}

	public void init(AcoustiKeyConfig config) {
		this.config = config;
		OpenALSoundPlayer.initialize();
		reloadPacks();
	}

	public void reloadPacks() {
		resetKeys();
		currentKeyboardPack = null;
		currentMousePack = null;
		OpenALSoundPlayer.invalidate();
		keyboardPacks = SoundPackLoader.loadKeyboardPacks();
		mousePacks = SoundPackLoader.loadMousePacks();

		if (!keyboardPacks.isEmpty()) {
			currentKeyboardPack = keyboardPacks.stream()
						.filter(p -> p.getPackId().equals(config.keyboardPackId))
						.findFirst()
						.orElse(keyboardPacks.get(0));
			if (!currentKeyboardPack.getPackId().equals(config.keyboardPackId)) {
				config.keyboardPackId = currentKeyboardPack.getPackId();
				config.save();
			}
		}

		if (!mousePacks.isEmpty()) {
			currentMousePack = mousePacks.stream()
						.filter(p -> p.getPackId().equals(config.mousePackId))
						.findFirst()
						.orElse(mousePacks.get(0));
			if (!currentMousePack.getPackId().equals(config.mousePackId)) {
				config.mousePackId = currentMousePack.getPackId();
				config.save();
			}
		}

		AcoustiKey.LOGGER.info("Loaded {} keyboard packs and {} mouse packs",
					keyboardPacks.size(), mousePacks.size());

		preloadPackSounds(currentKeyboardPack);
		preloadPackSounds(currentMousePack);
	}

	private void preloadPackSounds(SoundPack pack) {
		if (pack == null) {
			return;
		}
		Set<String> relatives = new HashSet<>(pack.getDefines().values());
		for (String relative : relatives) {
			OpenALSoundPlayer.preload(pack.resolvePath(relative));
		}
	}

	public void playKeyDown(int keyCode) {
		if (config.muted || currentKeyboardPack == null) {
			playback.release(keyCode);
			return;
		}

		playKeyboardSound(playback.select(keyCode, currentKeyboardPack, config.randomSoundsEnabled,
				config.missingKeyFallback, config.varyKeySounds), false);
	}

	public void playKeyUp(int keyCode) {
		KeyPlayback.Selection selection = playback.release(keyCode);
		if (!config.muted && config.keyUpEnabled) playKeyboardSound(selection, true);
	}

	private void playKeyboardSound(KeyPlayback.Selection selection, boolean release) {
		if (selection == null || selection.pack() != currentKeyboardPack) return;
		String soundKey = selection.key();
		String soundPath = currentKeyboardPack.getSoundPath(soundKey);
		if (soundPath == null) return;
		float vol = config.keyboardVolume / 100.0f;
		if (selection.take() != null) {
			SoundPack.Slice slice = release ? selection.take().release() : selection.take().press();
			if (slice != null) OpenALSoundPlayer.playSlice(soundPath, vol, slice);
			return;
		}
		int[] sprite = release ? currentKeyboardPack.getReleaseSprite(soundKey) : null;
		if (sprite == null) {
			sprite = currentKeyboardPack.getSprite(soundKey);
		}
		if (sprite != null) {
			OpenALSoundPlayer.playSound(soundPath, vol, sprite);
			return;
		}
		OpenALSoundPlayer.playSound(soundPath, vol);
	}

	public void playMouseDown(int button) {
		if (config.muted || !config.mouseSoundsEnabled || currentMousePack == null) {
			return;
		}
		playMouseSound(mouseKeyCandidates(button, false), config.mouseVolume, false);
	}

	public void playMouseUp(int button) {
		if (config.muted || !config.mouseSoundsEnabled || currentMousePack == null) {
			return;
		}
		playMouseSound(mouseKeyCandidates(button, true), config.mouseVolume, true);
	}

	// Maps a raw Minecraft mouse button to the sound pack keys. MechVibes++ packs
	// use 1=left/2=right/3=middle and a leading "0" for the release (e.g. "01").
	// Falls back to the raw button code for legacy packs that use "0"/"1"/"2",
	// then to the press key so V2 packs can play their release segment.
	private java.util.List<String> mouseKeyCandidates(int button, boolean release) {
		int mechVibesCode = button + 1;
		java.util.List<String> candidates = new java.util.ArrayList<>();
		candidates.add(release ? "0" + mechVibesCode : String.valueOf(mechVibesCode));
		candidates.add(String.valueOf(button));
		if (release) {
			candidates.add(String.valueOf(mechVibesCode));
		}
		return candidates;
	}

	private void playMouseSound(java.util.List<String> soundKeys, int volume, boolean release) {
		for (String soundKey : soundKeys) {
			String soundPath = currentMousePack.getSoundPath(soundKey);
			if (soundPath == null) {
				continue;
			}
			float vol = volume / 100.0f;
			List<SoundPack.Take> takes = currentMousePack.takes(soundKey);
			if (takes != null) {
				SoundPack.Take base = takes.get(0);
				SoundPack.Slice slice = release ? base.release() : base.press();
				if (release && slice == null && soundKey.startsWith("0")) slice = base.press();
				if (slice == null) continue;
				OpenALSoundPlayer.playSlice(soundPath, vol, slice);
				return;
			}
			int[] sprite = release ? currentMousePack.getReleaseSprite(soundKey) : null;
			if (release && sprite == null) {
				// No dedicated release segment: only legacy release keys ("01", "0")
				// replay the press sound. The base button key stays silent on release,
				// otherwise every click would play twice.
				if (!soundKey.startsWith("0")) {
					continue;
				}
				sprite = currentMousePack.getSprite(soundKey);
			} else if (sprite == null) {
				sprite = currentMousePack.getSprite(soundKey);
			}
			if (sprite != null) {
				OpenALSoundPlayer.playSound(soundPath, vol, sprite);
				return;
			}
			OpenALSoundPlayer.playSound(soundPath, vol);
			return;
		}
	}

	public List<SoundPack> getKeyboardPacks() {
		return keyboardPacks;
	}

	public List<SoundPack> getMousePacks() {
		return mousePacks;
	}

	public SoundPack getCurrentKeyboardPack() {
		return currentKeyboardPack;
	}

	public SoundPack getCurrentMousePack() {
		return currentMousePack;
	}

	public void setCurrentKeyboardPack(SoundPack pack) {
		resetKeys();
		OpenALSoundPlayer.invalidate();
		preloadPackSounds(currentMousePack);
		this.currentKeyboardPack = pack;
		if (pack != null) {
			config.keyboardPackId = pack.getPackId();
			config.save();
			preloadPackSounds(pack);
		}
	}

	public void setCurrentMousePack(SoundPack pack) {
		OpenALSoundPlayer.invalidate();
		preloadPackSounds(currentKeyboardPack);
		this.currentMousePack = pack;
		if (pack != null) {
			config.mousePackId = pack.getPackId();
			config.save();
			preloadPackSounds(pack);
		}
	}

	public AcoustiKeyConfig getConfig() {
		return config;
	}
}
