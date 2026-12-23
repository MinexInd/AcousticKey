package minex.acoustickey.sound;

import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

public final class SoundChecks {
	static SoundPack parse(String json, boolean mouse) {
		return SoundPackLoader.parseConfig(JsonParser.parseString(json).getAsJsonObject(), "test", "test", ".", mouse);
	}

	@org.junit.Test
	public void variationHistoryAndPairing() {
		for (int count = 1; count <= 6; count++) {
			KeyPlayback keys = new KeyPlayback(new Random(42));
			SoundPack pack = new SoundPack("test", "test", ".", SoundPack.DefineType.SINGLE,
					false, false, new HashMap<>());
			List<SoundPack.Take> takes = new ArrayList<>();
			for (int i = 0; i < count; i++) {
				takes.add(new SoundPack.Take(new SoundPack.Slice(i, i+1), new SoundPack.Slice(i+10, i+11)));
			}
			for (String key : List.of("87", "69")) {
				pack.getDefines().put(key, "test.wav");
				pack.putTakes(key, takes);
			}
			int prev = -1, last = -1;
			boolean aba = false;
			for (int i = 0; i < 500; i++) {
				var w = keys.press(1, pack, "87", true);
				var e = keys.press(2, pack, "69", true);
				int n = w.take().press().start();
				assert count == 1 || n != last;
				assert count < 4 || n != prev;
				aba |= n == prev;
				prev = last;
				last = n;
				assert keys.release(1) == w && keys.release(1) == null;
				assert keys.release(2) == e && e.take().release().start() == e.take().press().start() + 10;
			}
			assert count != 3 || aba;
			assert keys.press(1, pack, "87", false).take() == takes.get(0);
			keys.reset();
			assert keys.release(1) == null;
		}
	}

	@org.junit.Test
	public void variantParsing() {
		String json = """
				{"audio_file":"test.wav","definitions":{"KeyW":{"timing":[[0,1]],"variants":[
				  null,{},{"timing":[[0,1]]},{"timing":[[1,2],[3,4]]},{"timing":[[1,2]]}]}}}
				""";
		assert parse(json, false).takes("87").size() == 2;
		assert parse(json, true).takes("87").size() == 1;
		assert parse(json, false).takes("87").get(0).release() == null;
	}

	@org.junit.Test
	public void invalidTiming() {
		for (String invalid : List.of("null", "[]", "[[1,1]]", "[[-1,1]]", "[[2,1]]", "[[0,1],[2,3],[4,5]]",
				"[[0,1e400]]", "[[NaN,3]]", "[[0,Infinity]]", "[[0,1],null]", "[[1]]")) {
			assert SoundPackLoader.parseTake(JsonParser.parseString("{\"timing\":" + invalid + "}").getAsJsonObject()) == null;
		}
	}

	@org.junit.Test
	public void pcmBounds() {
		var pcm = new byte[400];
		pcm[40] = 77;
		var sample = OpenALSoundPlayer.sliceAudio(pcm, new SoundPack.Slice(10, 11));
		assert sample.length == 4 && sample[0] == 77;
		assert OpenALSoundPlayer.sliceAudio(pcm, new SoundPack.Slice(99, Integer.MAX_VALUE)).length == 4;
		assert OpenALSoundPlayer.sliceAudio(pcm, new SoundPack.Slice(100, 101)).length == 0;
		assert SoundPack.Slice.of(0.5, 1.5).start() == 22;
	}

	@org.junit.Test
	public void randomReleaseAndReset() {
		var pack = parse("""
				{"audio_file":"test.wav","definitions":{"KeyW":{"timing":[[0,1],[2,3]]},
				  "KeyE":{"timing":[[3,4],[4,5]]},"ShiftLeft":{"timing":[[6,7]]},"ShiftRight":{"timing":[[7,8]]}}}
				""", false);
		assert pack.getDefines().size() == 4;
		var keys = new KeyPlayback(new Random(7));
		var seen = new java.util.HashSet<String>();
		for (int i = 0; i < 50; i++) {
			var selection = keys.select(999, pack, true, true, true);
			seen.add(selection.key());
			assert selection == keys.release(999);
		}
		assert seen.size() == 4;
		assert keys.select(999, pack, false, true, true).key().equals("69");
		keys.reset();
		assert keys.release(999) == null;
		assert keys.select(999, pack, false, false, true) == null;
	}

	@org.junit.Test
	public void legacyAndFallback() {
		var v1 = parse("""
				{"key_define_type":"single","sound":"a.wav","defines":{"65":[10,20],"32":[0,10]}}
				""", false);
		assert v1.getSprite("65")[1] == 20;
		assert v1.resolveKey("87", false).equals("87");
		assert v1.resolveKey("87", true).equals("65");
		assert v1.resolveKey("32", true).equals("32");
		var multi = parse("""
				{"definition_method":"multi","definitions":{"KeyW":{"audio_file":"w.wav"}}}
				""", false);
		assert multi.takes("87") == null && multi.getSoundPath("87").endsWith("w.wav");
		var keyboard = new KeyPlayback(new Random(1));
		keyboard.press(1, v1, "65", false);
		assert keyboard.press(1, multi, "87", false) == keyboard.release(1);
		assert keyboard.release(1) == null;
	}
}
