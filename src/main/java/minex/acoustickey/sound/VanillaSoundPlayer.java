package minex.acoustickey.sound;

import net.minecraft.sounds.SoundEvent;

// The client installs a real playback implementation; on a dedicated server
// this stays a no-op so the common source set has no client imports.
public final class VanillaSoundPlayer {
	public interface Playback {
		void play(SoundEvent event, float volume);
	}

	private static Playback playback = (event, volume) -> {};

	private VanillaSoundPlayer() {}

	public static void setPlayback(Playback implementation) {
		playback = implementation;
	}

	public static void play(SoundEvent event, float volume) {
		playback.play(event, volume);
	}
}
