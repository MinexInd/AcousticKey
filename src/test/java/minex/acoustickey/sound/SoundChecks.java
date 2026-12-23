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
}
