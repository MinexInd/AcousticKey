package minex.acoustickey.sound;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import minex.acoustickey.AcoustiKey;
import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public class SoundPackLoader {
	private static final Gson GSON = new Gson();

	private static final Path CUSTOM_PACKS_DIR = FabricLoader.getInstance()
				.getConfigDir()
			.resolve("acoustickey/soundpacks");

	private static final Path MOUSE_CUSTOM_PACKS_DIR = FabricLoader.getInstance()
				.getConfigDir()
			.resolve("acoustickey/mousepacks");

	private static final Set<String> DEFAULT_KEYBOARD_FOLDERS = Set.of(
		"default-keyboard", "default-mouse");
	private static final Set<String> DEFAULT_MOUSE_FOLDERS = Set.of("default-mouse");

	public static List<SoundPack> loadKeyboardPacks() {
		List<SoundPack> packs = new ArrayList<>();
		packs.addAll(loadDefaultPacks(false));
		packs.addAll(loadPacks(CUSTOM_PACKS_DIR, DEFAULT_KEYBOARD_FOLDERS, false));
		packs.addAll(VanillaSoundPacks.keyboard());
		return packs;
	}

	public static List<SoundPack> loadMousePacks() {
		List<SoundPack> packs = new ArrayList<>();
		packs.addAll(loadDefaultPacks(true));
		packs.addAll(loadPacks(MOUSE_CUSTOM_PACKS_DIR, DEFAULT_MOUSE_FOLDERS, true));
		packs.addAll(VanillaSoundPacks.mouse());
		return packs;
	}

	private static List<SoundPack> loadDefaultPacks(boolean isMouse) {
		List<SoundPack> packs = new ArrayList<>();
		String[] defaultPacks = isMouse
					? new String[]{"default-mouse"}
					: new String[]{"default-keyboard"};

		for (String packName : defaultPacks) {
			String resourcePath = "assets/acoustickey/soundpacks/" + packName + "/";
			try {
				SoundPack pack = loadDefaultPack(resourcePath);
				if (pack != null) {
					packs.add(pack);
				}
			} catch (Exception e) {
				AcoustiKey.LOGGER.warn("Failed to load default pack: {}", packName, e);
			}
		}
		return packs;
	}

	private static SoundPack loadDefaultPack(String resourcePath) {
		String configPath = resourcePath + "config.json";
		ClassLoader cl = AcoustiKey.class.getClassLoader();
		InputStream configStream = cl.getResourceAsStream(configPath);
		if (configStream == null) {
			return null;
		}

		try (BufferedReader reader = new BufferedReader(new InputStreamReader(configStream))) {
			JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
			String folderName = resourcePath.replaceAll("/+$", "").replaceAll(".*/", "").replaceFirst("^default-", "");
			String packId = "default-" + folderName;
			return parseConfig(root, packId, "Default Pack", resourcePath);
		} catch (Exception e) {
			AcoustiKey.LOGGER.warn("Failed to parse default pack config: {}", resourcePath, e);
			return null;
		}
	}

	private static List<SoundPack> loadPacks(Path baseDir, Set<String> skipFolders, boolean isMouse) {
		List<SoundPack> packs = new ArrayList<>();

		if (!Files.exists(baseDir)) {
			try {
				Files.createDirectories(baseDir);
			} catch (IOException e) {
				AcoustiKey.LOGGER.warn("Failed to create packs directory: {}", baseDir, e);
			}
			return packs;
		}

		try (Stream<Path> dirs = Files.list(baseDir)) {
			dirs.filter(Files::isDirectory)
						.filter(dir -> !skipFolders.contains(dir.getFileName().toString()))
						.forEach(dir -> {
				try {
					SoundPack pack = loadPack(dir);
					if (pack != null) {
						packs.add(pack);
					}
				} catch (Exception e) {
					AcoustiKey.LOGGER.warn("Failed to load pack from {}", dir, e);
				}
			});
		} catch (IOException e) {
			AcoustiKey.LOGGER.warn("Failed to list packs in {}", baseDir, e);
		}

		return packs;
	}

	private static SoundPack loadPack(Path dir) {
		Path configPath = dir.resolve("config.json");
		if (!Files.exists(configPath)) {
			return null;
		}

		try {
			String json = Files.readString(configPath);
			JsonObject root = JsonParser.parseString(json).getAsJsonObject();
			String folderName = dir.getFileName().toString();
			return parseConfig(root, "custom-" + folderName, folderName, dir.toString());
		} catch (Exception e) {
			AcoustiKey.LOGGER.warn("Failed to parse config.json in {}", dir, e);
			return null;
		}
	}

	// Both the old Mechvibes format (defines/sound/key_define_type) and the V2
	// format (definitions/audio_file/definition_method) end up as one SoundPack.
	private static SoundPack parseConfig(JsonObject root, String packId, String fallbackName, String absolutePath) {
		String name = getStringOrDefault(root, "name", fallbackName);
		boolean includesNumpad = getBooleanOrDefault(root, "includes_numpad", false);
		boolean compatibility = getBooleanOrDefault(root, "compatibility", false);

		JsonObject definitions = null;
		if (root.has("definitions") && root.get("definitions").isJsonObject()) {
			definitions = root.getAsJsonObject("definitions");
		} else if (root.has("defs") && root.get("defs").isJsonObject()) {
			definitions = root.getAsJsonObject("defs");
		}
		if (definitions != null) {
			return parseV2(root, definitions, packId, name, absolutePath, includesNumpad, compatibility);
		}

		String keyDefineType = getStringOrDefault(root, "key_define_type", "individual");
		SoundPack.DefineType defineType = "single".equals(keyDefineType)
					? SoundPack.DefineType.SINGLE
					: SoundPack.DefineType.INDIVIDUAL;

		JsonObject definesJson = root.getAsJsonObject("defines");
		Map<String, String> defines = new HashMap<>();
		if (definesJson != null) {
			for (Map.Entry<String, JsonElement> entry : definesJson.entrySet()) {
				JsonElement el = entry.getValue();
				if (el.isJsonPrimitive()) {
					defines.put(entry.getKey(), el.getAsString());
				} else if (el.isJsonArray() && defineType == SoundPack.DefineType.SINGLE) {
					JsonArray arr = el.getAsJsonArray();
					if (arr.size() == 2 && arr.get(0).isJsonPrimitive() && arr.get(1).isJsonPrimitive()) {
						defines.put(entry.getKey(), getStringOrDefault(root, "sound", ""));
					}
				}
			}
		}

		SoundPack pack = new SoundPack(packId, name, absolutePath, defineType, includesNumpad, compatibility, defines);

		if (defineType == SoundPack.DefineType.SINGLE && definesJson != null) {
			for (Map.Entry<String, JsonElement> entry : definesJson.entrySet()) {
				JsonElement el = entry.getValue();
				if (el.isJsonArray()) {
					JsonArray arr = el.getAsJsonArray();
					if (arr.size() == 2) {
						pack.setSpriteDefine(entry.getKey(), arr.get(0).getAsInt(), arr.get(1).getAsInt());
					}
				}
			}
		}

		return pack;
	}

	private static SoundPack parseV2(JsonObject root, JsonObject definitions, String packId, String name,
				String absolutePath, boolean includesNumpad, boolean compatibility) {
		String method = getStringOrDefault(root, "definition_method", "single");
		String mainFile = getStringOrDefault(root, "audio_file", "");
		SoundPack.DefineType defineType = "multi".equals(method)
					? SoundPack.DefineType.INDIVIDUAL
					: SoundPack.DefineType.SINGLE;

		Map<String, String> defines = new HashMap<>();
		Map<String, int[]> press = new HashMap<>();
		Map<String, int[]> release = new HashMap<>();

		for (Map.Entry<String, JsonElement> entry : definitions.entrySet()) {
			String key = KeycodeMapper.jsFromW3c(entry.getKey());
			if (key == null || !entry.getValue().isJsonObject()) {
				continue;
			}
			JsonObject def = entry.getValue().getAsJsonObject();
			String file = getStringOrDefault(def, "audio_file", mainFile);
			if (file.isEmpty()) {
				continue;
			}
			defines.put(key, file);

			JsonElement timingEl = def.get("timing");
			if (timingEl == null || !timingEl.isJsonArray()) {
				continue;
			}
			JsonArray timing = timingEl.getAsJsonArray();
			// One segment = press. Two = press + release. More play nothing (V2 spec).
			if (timing.size() == 1) {
				int[] pressSlice = slice(timing.get(0));
				if (pressSlice != null) {
					press.put(key, pressSlice);
				}
			} else if (timing.size() == 2) {
				int[] pressSlice = slice(timing.get(0));
				int[] releaseSlice = slice(timing.get(1));
				if (pressSlice != null) {
					press.put(key, pressSlice);
				}
				if (releaseSlice != null) {
					release.put(key, releaseSlice);
				}
			}
		}

		SoundPack pack = new SoundPack(packId, name, absolutePath, defineType, includesNumpad, compatibility, defines);
		for (Map.Entry<String, int[]> entry : press.entrySet()) {
			pack.setSpriteDefine(entry.getKey(), entry.getValue()[0], entry.getValue()[1]);
		}
		for (Map.Entry<String, int[]> entry : release.entrySet()) {
			pack.setReleaseSpriteDefine(entry.getKey(), entry.getValue()[0], entry.getValue()[1]);
		}
		return pack;
	}

	// [start_ms, end_ms] -> [start_ms, duration_ms], the form the player slices with.
	private static int[] slice(JsonElement element) {
		if (!element.isJsonArray()) {
			return null;
		}
		JsonArray pair = element.getAsJsonArray();
		if (pair.size() != 2 || !pair.get(0).isJsonPrimitive() || !pair.get(1).isJsonPrimitive()) {
			return null;
		}
		int start = pair.get(0).getAsInt();
		int end = pair.get(1).getAsInt();
		return new int[]{start, Math.max(0, end - start)};
	}

	private static String getStringOrDefault(JsonObject obj, String key, String defaultValue) {
		return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : defaultValue;
	}

	private static boolean getBooleanOrDefault(JsonObject obj, String key, boolean defaultValue) {
		return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsBoolean() : defaultValue;
	}
}
