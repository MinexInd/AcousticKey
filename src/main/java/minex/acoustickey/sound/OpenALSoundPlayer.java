package minex.acoustickey.sound;

import minex.acoustickey.AcoustiKey;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OpenALSoundPlayer {

	// One canonical output format so every voice can be mixed together.
	static final int SAMPLE_RATE = 44100;
	private static final AudioFormat OUTPUT =
				new AudioFormat(SAMPLE_RATE, 16, 2, true, false);
	private static final int FRAME_BYTES = 4; // stereo 16-bit
	private static final int CHUNK_FRAMES = 441; // 10 ms, keeps latency low
	private static final int MAX_VOICES = 24;
	private static final int FADE_IN_FRAMES = (int) (SAMPLE_RATE * 0.002);
	private static final int FADE_OUT_FRAMES = (int) (SAMPLE_RATE * 0.005);

	private static volatile Map<String, byte[]> audioCache = new ConcurrentHashMap<>();
	private static final ExecutorService executor = Executors.newFixedThreadPool(4, r -> {
		Thread t = new Thread(r, "AcoustiKey-Audio");
		t.setDaemon(true);
		return t;
	});

	// Voices play on top of each other like a real keyboard: the mixer adds
	// them, and the oldest one fades out when the pool is full instead of
	// cutting anything abruptly.
	private static final class Voice {
		final byte[] pcm;
		int pos;
		float volume;
		int fadeIn = FADE_IN_FRAMES;
		int fadeOut = FADE_OUT_FRAMES;
		volatile boolean stopping;

		Voice(byte[] pcm, float volume) {
			this.pcm = pcm;
			this.volume = volume;
		}
	}

	private static final Object LOCK = new Object();
	private static final List<Voice> voices = new ArrayList<>();
	private static final List<Voice> pending = new ArrayList<>();
	private static volatile boolean running = true;
	private static boolean initialized = false;

	public static void initialize() {
		if (initialized) {
			return;
		}
		initialized = true;
		Thread playback = new Thread(OpenALSoundPlayer::playbackLoop, "AcoustiKey-Playback");
		playback.setDaemon(true);
		playback.start();
		AcoustiKey.LOGGER.info("Sound system initialized");
	}

	public static void shutdown() {
		executor.shutdownNow();
		running = false;
		synchronized (LOCK) {
			pending.clear();
			voices.clear();
			LOCK.notifyAll();
		}
	}

	// Workers keep their own cache generation so a late decode cannot repopulate a refreshed pack.
	static void invalidate() {
		synchronized (LOCK) {
			audioCache = new ConcurrentHashMap<>();
			pending.clear();
			voices.clear();
		}
	}

	static int cachedFrames(String path) {
		byte[] pcm = audioCache.get(path);
		return pcm == null ? -1 : pcm.length / FRAME_BYTES;
	}

	public static void preload(String filePath) {
		if (filePath == null || audioCache.containsKey(filePath)) {
			return;
		}
		var cache = audioCache;
		executor.submit(() -> cache.computeIfAbsent(filePath, OpenALSoundPlayer::loadFullAudio));
	}

	public static void playSound(String filePath, float volume) {
		playSlice(filePath, volume, null);
	}

	public static void playSound(String filePath, float volume, int[] sprite) {
		SoundPack.Slice slice = SoundPack.Slice.of(sprite[0], (double) sprite[0] + sprite[1]);
		if (slice != null) playSlice(filePath, volume, slice);
	}

	static void playSlice(String filePath, float volume, SoundPack.Slice sprite) {
		if (!initialized) {
			initialize();
		}

		var cache = audioCache;
		executor.submit(() -> {
			byte[] fullPcm = cache.computeIfAbsent(filePath, OpenALSoundPlayer::loadFullAudio);
			if (fullPcm == null || fullPcm.length == 0) {
				return;
			}

			if (sprite != null) {
				fullPcm = sliceAudio(fullPcm, sprite);
				if (fullPcm.length == 0) return;
			}

			synchronized (LOCK) {
				if (cache != audioCache) return;
				pending.add(new Voice(fullPcm, volume));
				LOCK.notifyAll();
			}
		});
	}

	private static void playbackLoop() {
		SourceDataLine line;
		try {
			line = AudioSystem.getSourceDataLine(OUTPUT);
			line.open(OUTPUT, CHUNK_FRAMES * FRAME_BYTES * 8);
			line.start();
		} catch (Exception e) {
			AcoustiKey.LOGGER.warn("Could not open audio output", e);
			return;
		}

		byte[] chunk = new byte[CHUNK_FRAMES * FRAME_BYTES];
		float[] mix = new float[CHUNK_FRAMES * 2];

		while (running) {
			List<Voice> active;
			synchronized (LOCK) {
				while (running && voices.isEmpty() && pending.isEmpty()) {
					try {
						LOCK.wait();
					} catch (InterruptedException e) {
						closeQuietly(line);
						return;
					}
				}
				if (!running) {
					break;
				}
				voices.addAll(pending);
				pending.clear();
				while (voices.size() > MAX_VOICES) {
					voices.remove(0).stopping = true;
				}
				active = new ArrayList<>(voices);
			}

			Arrays.fill(mix, 0f);
			for (Voice voice : active) {
				mixVoice(voice, mix);
			}

			synchronized (LOCK) {
				voices.removeIf(v -> v.pos >= v.pcm.length);
			}

			for (int i = 0; i < mix.length; i++) {
				int sample = Math.round(mix[i] * 32767f);
				sample = Math.max(-32768, Math.min(32767, sample));
				chunk[i * 2] = (byte) sample;
				chunk[i * 2 + 1] = (byte) (sample >> 8);
			}
			line.write(chunk, 0, chunk.length);
		}

		line.stop();
		closeQuietly(line);
	}

	private static void mixVoice(Voice voice, float[] mix) {
		byte[] pcm = voice.pcm;
		int frames = Math.min(CHUNK_FRAMES, (pcm.length - voice.pos) / FRAME_BYTES);
		for (int frame = 0; frame < frames; frame++) {
			float gain = voice.volume;
			if (voice.fadeIn > 0) {
				gain *= 1f - (voice.fadeIn / (float) FADE_IN_FRAMES);
				voice.fadeIn--;
			}
			if (voice.stopping && voice.fadeOut > 0) {
				gain *= voice.fadeOut / (float) FADE_OUT_FRAMES;
				voice.fadeOut--;
			}
			int offset = voice.pos + frame * FRAME_BYTES;
			for (int ch = 0; ch < 2; ch++) {
				short sample = (short) ((pcm[offset + ch * 2] & 0xFF) | (pcm[offset + ch * 2 + 1] << 8));
				mix[frame * 2 + ch] += (sample / 32768f) * gain;
			}
		}
		voice.pos += frames * FRAME_BYTES;
		if (voice.stopping && voice.fadeOut <= 0) {
			voice.pos = pcm.length;
		}
	}

	private static void closeQuietly(SourceDataLine line) {
		if (line != null) {
			try {
				line.stop();
				line.close();
			} catch (Throwable ignored) {
			}
		}
	}

	private static byte[] loadFullAudio(String filePath) {
		try {
			byte[] rawData;

			if (filePath.startsWith("assets/")) {
				ClassLoader cl = OpenALSoundPlayer.class.getClassLoader();
				try (InputStream is = cl.getResourceAsStream(filePath)) {
					if (is == null) {
						// Resource does not exist - skip instead of synthesizing a tone.
						return null;
					}
					rawData = is.readAllBytes();
				}
			} else {
				Path path = Path.of(filePath);
				if (!Files.exists(path)) {
					// File does not exist - skip instead of synthesizing a tone.
					return null;
				}
				rawData = Files.readAllBytes(path);
			}

			if (rawData == null || rawData.length == 0) {
				return null;
			}

			String lower = filePath.toLowerCase();
			try {
				byte[] pcm;
				AudioFormat sourceFormat;
				if (lower.endsWith(".ogg")) {
					OggDecoder.DecodedAudio decoded = OggDecoder.decode(new ByteArrayInputStream(rawData));
					pcm = decoded.pcmData;
					sourceFormat = decoded.format;
				} else {
					AudioInputStream audioStream = AudioSystem.getAudioInputStream(new ByteArrayInputStream(rawData));
					sourceFormat = audioStream.getFormat();
					// MP3/FLAC arrive encoded - convert them to PCM first.
					if (sourceFormat.getEncoding() != AudioFormat.Encoding.PCM_SIGNED
								&& sourceFormat.getEncoding() != AudioFormat.Encoding.PCM_UNSIGNED) {
						AudioFormat[] targets = AudioSystem.getTargetFormats(AudioFormat.Encoding.PCM_SIGNED, sourceFormat);
						AudioFormat pcmFormat = targets.length > 0 ? targets[0]
									: new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, sourceFormat.getSampleRate(), 16,
											sourceFormat.getChannels(), sourceFormat.getChannels() * 2,
											sourceFormat.getSampleRate(), false);
						AudioInputStream converted = AudioSystem.getAudioInputStream(pcmFormat, audioStream);
						audioStream.close();
						audioStream = converted;
						sourceFormat = converted.getFormat();
					}
					pcm = audioStream.readAllBytes();
					audioStream.close();
				}
				return toOutputFormat(pcm, sourceFormat);
			} catch (Exception e) {
				AcoustiKey.LOGGER.warn("Failed to decode {}: {}", filePath, e.getMessage());
				return null;
			}
		} catch (Exception e) {
			AcoustiKey.LOGGER.warn("Failed to load audio: {}", filePath, e);
			return null;
		}
	}

	// Converts any PCM to 16-bit stereo at the output rate so voices can mix.
	private static byte[] toOutputFormat(byte[] pcm, AudioFormat format) {
		if (format.getSampleSizeInBits() % 8 != 0) {
			return null;
		}
		int bytesPerSample = format.getSampleSizeInBits() / 8;
		int srcChannels = Math.max(1, format.getChannels());
		int srcFrameBytes = bytesPerSample * srcChannels;
		int srcFrames = pcm.length / srcFrameBytes;
		if (srcFrames == 0) {
			return null;
		}

		boolean bigEndian = format.isBigEndian();
		boolean unsigned = format.getEncoding() == AudioFormat.Encoding.PCM_UNSIGNED;
		double ratio = format.getSampleRate() / (double) SAMPLE_RATE;
		int outFrames = (int) Math.ceil(srcFrames / ratio);
		byte[] out = new byte[outFrames * FRAME_BYTES];

		for (int frame = 0; frame < outFrames; frame++) {
			double srcPos = frame * ratio;
			int i0 = Math.min((int) srcPos, srcFrames - 1);
			int i1 = Math.min(i0 + 1, srcFrames - 1);
			double frac = srcPos - i0;

			for (int ch = 0; ch < 2; ch++) {
				int srcCh = Math.min(ch, srcChannels - 1);
				float a = readSample(pcm, i0, srcCh, bytesPerSample, srcChannels, bigEndian, unsigned);
				float b = readSample(pcm, i1, srcCh, bytesPerSample, srcChannels, bigEndian, unsigned);
				float value = (float) (a + (b - a) * frac);
				short sample = (short) Math.max(-32768, Math.min(32767, Math.round(value * 32767f)));
				int offset = frame * FRAME_BYTES + ch * 2;
				out[offset] = (byte) sample;
				out[offset + 1] = (byte) (sample >> 8);
			}
		}
		return out;
	}

	private static float readSample(byte[] pcm, int frame, int channel, int bytesPerSample,
				int channels, boolean bigEndian, boolean unsigned) {
		int offset = (frame * channels + channel) * bytesPerSample;
		int value = 0;
		if (bigEndian) {
			for (int i = 0; i < bytesPerSample; i++) {
				value = (value << 8) | (pcm[offset + i] & 0xFF);
			}
		} else {
			for (int i = bytesPerSample - 1; i >= 0; i--) {
				value = (value << 8) | (pcm[offset + i] & 0xFF);
			}
		}
		int bits = bytesPerSample * 8;
		if (unsigned) {
			value -= 1 << (bits - 1);
		} else if (bits < 32) {
			// sign-extend
			int shift = 32 - bits;
			value = (value << shift) >> shift;
		}
		return value / (float) (1 << (bits - 1));
	}

	static byte[] sliceAudio(byte[] pcm, SoundPack.Slice slice) {
		int frames = pcm.length / FRAME_BYTES;
		if (slice.start() < 0 || slice.start() >= frames || slice.end() <= slice.start()) return new byte[0];
		return Arrays.copyOfRange(pcm, slice.start() * FRAME_BYTES, Math.min(slice.end(), frames) * FRAME_BYTES);
	}
}
