package minex.acoustickey.sound;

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
	private static Path packDir(String name) {
		return FabricLoader.getInstance().getConfigDir().resolve("acoustickey").resolve(name);
	}

	private static final Set<String> DEFAULT_KEYBOARD_FOLDERS = Set.of(
		"default-aula-f75", "default-rainy75", "default-keyboard", "default-mouse");
	private static final Set<String> DEFAULT_MOUSE_FOLDERS = Set.of("default-mouse");

	public static List<SoundPack> loadKeyboardPacks() {
		List<SoundPack> packs = new ArrayList<>();
		packs.addAll(loadDefaultPacks(false));
		packs.addAll(loadPacks(packDir("soundpacks"), DEFAULT_KEYBOARD_FOLDERS, false));
		return packs;
	}

	public static List<SoundPack> loadMousePacks() {
		List<SoundPack> packs = new ArrayList<>();
		packs.addAll(loadDefaultPacks(true));
		packs.addAll(loadPacks(packDir("mousepacks"), DEFAULT_MOUSE_FOLDERS, true));
		return packs;
	}

	private static List<SoundPack> loadDefaultPacks(boolean isMouse) {
		List<SoundPack> packs = new ArrayList<>();
		String[] defaultPacks = isMouse
					? new String[]{"default-mouse"}
					: new String[]{"default-aula-f75", "default-rainy75", "default-keyboard"};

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

		try (BufferedReader reader = new BufferedReader(new InputStreamReader(configStream, java.nio.charset.StandardCharsets.UTF_8))) {
			JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
			String folderName = resourcePath.replaceAll("/+$", "").replaceAll(".*/", "").replaceFirst("^default-", "");
			String packId = "default-" + folderName;
			return parseConfig(root, packId, "Default Pack", resourcePath, packId.equals("default-mouse"));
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
					SoundPack pack = loadPack(dir, isMouse);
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

	private static SoundPack loadPack(Path dir, boolean mouse) {
		Path configPath = dir.resolve("config.json");
		if (!Files.exists(configPath)) {
			return null;
		}

		try {
			String json = Files.readString(configPath);
			JsonObject root = JsonParser.parseString(json).getAsJsonObject();
			String folderName = dir.getFileName().toString();
			return parseConfig(root, "custom-" + folderName, folderName, dir.toString(), mouse);
		} catch (Exception e) {
			AcoustiKey.LOGGER.warn("Failed to parse config.json in {}", dir, e);
			return null;
		}
	}

	// Both the old Mechvibes format (defines/sound/key_define_type) and the V2
	// format (definitions/audio_file/definition_method) end up as one SoundPack.
	static SoundPack parseConfig(JsonObject root, String packId, String fallbackName, String absolutePath, boolean mouse) {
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
			return parseV2(root, definitions, mouse, packId, name, absolutePath, includesNumpad, compatibility);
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

	private static SoundPack parseV2(JsonObject root, JsonObject definitions, boolean mouse, String packId, String name,
				String absolutePath, boolean includesNumpad, boolean compatibility) {
		String method = getStringOrDefault(root, "definition_method", "single");
		String mainFile = getStringOrDefault(root, "audio_file", "");
		SoundPack.DefineType defineType = "multi".equals(method)
					? SoundPack.DefineType.INDIVIDUAL
					: SoundPack.DefineType.SINGLE;

		Map<String, String> defines = new HashMap<>();
		SoundPack pack = new SoundPack(packId, name, absolutePath, defineType, includesNumpad, compatibility, defines);

		pack.markV2();
		for (Map.Entry<String, JsonElement> entry : definitions.entrySet()) {
			String code = entry.getKey();
			String key = KeycodeMapper.jsFromW3c(code);
			if (!mouse) {
				key = switch (code) {
					case "IntlBackslash", "IntlRo", "IntlYen", "NumpadEqual" -> code;
					case "ShiftRight", "ControlRight", "AltRight" ->
							definitions.has(code.replace("Right", "Left")) ? code : key;
					case "NumpadEnter" -> definitions.has("Enter") ? code : key;
					default -> key;
				};
			}
			if (key == null || !entry.getValue().isJsonObject()) {
				continue;
			}
			JsonObject def = entry.getValue().getAsJsonObject();
			if (def.has("audio_file") && !def.get("audio_file").isJsonPrimitive()) continue;
			String file = getStringOrDefault(def, "audio_file", mainFile);
			if (file.isEmpty()) {
				continue;
			}
			if (defineType == SoundPack.DefineType.INDIVIDUAL && !def.has("timing")) {
				defines.put(key, file);
				continue;
			}
			SoundPack.Take base = parseTake(def);
			if (base == null) continue;
			defines.put(key, file);
			List<SoundPack.Take> takes = new ArrayList<>();
			takes.add(base);
			if (!mouse && method.equals("single") && def.has("variants") && def.get("variants").isJsonArray()) {
				Set<SoundPack.Slice> seen = new java.util.HashSet<>();
				seen.add(base.press());
				for (JsonElement item : def.getAsJsonArray("variants")) {
					if (!item.isJsonObject()) continue;
					SoundPack.Take take = parseTake(item.getAsJsonObject());
					if (take != null && seen.add(take.press())) takes.add(take);
				}
			}
			pack.putTakes(key, takes);
		}
		return pack;
	}

	static SoundPack.Take parseTake(JsonObject def) {
		JsonElement value = def.get("timing");
		if (value == null || !value.isJsonArray()) return null;
		JsonArray timing = value.getAsJsonArray();
		if (timing.size() < 1 || timing.size() > 2) return null;
		SoundPack.Slice press = slice(timing.get(0));
		SoundPack.Slice release = timing.size() == 2 ? slice(timing.get(1)) : null;
		if (press == null || (timing.size() == 2 && release == null)) return null;
		return new SoundPack.Take(press, release);
	}

	private static SoundPack.Slice slice(JsonElement element) {
		if (!element.isJsonArray()) return null;
		JsonArray pair = element.getAsJsonArray();
		if (pair.size() != 2) return null;
		for (JsonElement n : pair) {
			if (!n.isJsonPrimitive() || !n.getAsJsonPrimitive().isNumber()) return null;
		}
		return SoundPack.Slice.of(pair.get(0).getAsDouble(), pair.get(1).getAsDouble());
	}

	private static String getStringOrDefault(JsonObject obj, String key, String defaultValue) {
		return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : defaultValue;
	}

	private static boolean getBooleanOrDefault(JsonObject obj, String key, boolean defaultValue) {
		return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsBoolean() : defaultValue;
	}
}
