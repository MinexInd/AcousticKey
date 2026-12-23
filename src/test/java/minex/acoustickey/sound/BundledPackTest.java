package minex.acoustickey.sound;

import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class BundledPackTest {
	@Test
	public void keyboardRecordings() throws Exception {
		check("default-aula-f75", 108, 642);
		check("default-rainy75", 108, 108);
	}

	private void check(String id, int keys, int recordings) throws IOException, InterruptedException {
		String folder = "assets/acoustickey/soundpacks/" + id + "/";
		SoundPack pack;
		try (var stream = getClass().getClassLoader().getResourceAsStream(folder + "config.json")) {
			assertNotNull(stream);
			var root = com.google.gson.JsonParser.parseString(
					new String(stream.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
			pack = SoundPackLoader.parseConfig(root, id, id, folder, false);
		}
		assertEquals(keys, pack.getDefines().size());
		String path = pack.getSoundPath("87");
		OpenALSoundPlayer.preload(path);
		for (int i = 0; i < 500 && OpenALSoundPlayer.cachedFrames(path) < 0; i++) Thread.sleep(10);
		int frames = OpenALSoundPlayer.cachedFrames(path);
		assertTrue(frames > 0);
		int count = 0;
		for (String key : pack.getDefines().keySet()) {
			assertEquals(path, pack.getSoundPath(key));
			for (var take : pack.takes(key)) {
				assertTrue(take.press().end() <= frames);
				assertNotNull(take.release());
				assertTrue(take.release().end() <= frames);
				count++;
			}
		}
		assertEquals(recordings, count);
		OpenALSoundPlayer.invalidate();
		assertEquals(-1, OpenALSoundPlayer.cachedFrames(path));
	}
}
