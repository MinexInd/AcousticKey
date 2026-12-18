package minex.acoustickey.client.gui;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import minex.acoustickey.AcoustiKey;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
//? if >=26.3 {
import org.lwjgl.sdl.SDL_Event;
import org.lwjgl.sdl.SDL_EventFilterI;
import org.lwjgl.sdl.SDLEvents;
//?} else {
/*import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWDropCallback;
import org.lwjgl.glfw.GLFWDropCallbackI;
*///?}

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Installs soundpacks dropped onto the game window while the settings screen is
 * open. Accepts pack folders or .zip archives; the pack decides whether it is a
 * keyboard or mouse pack by the keys it defines.
 *
 * 26.3+ uses SDL (event watch), older versions use GLFW (drop callback).
 */
public final class PackDropHandler {
	private static boolean installed;

	//? if >=26.3 {
	private static final SDL_EventFilterI SDL_WATCH = (userdata, eventPtr) -> {
		SDL_Event event = SDL_Event.create(eventPtr);
		if (event.type() == SDLEvents.SDL_EVENT_DROP_FILE) {
			String name = readString(event.drop().data());
			if (!name.isEmpty()) {
				handleDropped(List.of(Path.of(name)));
			}
		}
		return true;
	};
	//?} else {
	/*private static GLFWDropCallbackI glfwCallback;
	*///?}

	private PackDropHandler() {}

	public static void attach() {
		if (installed) {
			return;
		}
		installed = true;
		//? if >=26.3 {
		SDLEvents.SDL_AddEventWatch(SDL_WATCH, 0L);
		//?} else {
		/*glfwCallback = (window, count, names) -> {
			List<Path> dropped = new ArrayList<>();
			for (int i = 0; i < count; i++) {
				String name = GLFWDropCallback.getName(names, i);
				if (name != null) {
					dropped.add(Path.of(name));
				}
			}
			handleDropped(dropped);
		};
		GLFW.glfwSetDropCallback(GLFW.glfwGetCurrentContext(), glfwCallback);
		*///?}
	}

	private static String readString(ByteBuffer data) {
		ByteBuffer buffer = data.duplicate();
		int end = buffer.position();
		while (end < buffer.limit() && buffer.get(end) != 0) {
			end++;
		}
		byte[] bytes = new byte[end - buffer.position()];
		buffer.get(bytes);
		return new String(bytes, StandardCharsets.UTF_8);
	}

	private static void handleDropped(List<Path> dropped) {
		Minecraft mc = Minecraft.getInstance();
		AcoustiKeyScreen screen;
		//? if >=26.2
		screen = mc.gui.screen() instanceof AcoustiKeyScreen s ? s : null;
		//? else
		//screen = mc.screen instanceof AcoustiKeyScreen s ? s : null;
		if (screen == null) {
			return;
		}

		int installed = 0;
		for (Path path : dropped) {
			installed += install(path);
		}
		screen.onPacksDropped(installed, dropped.size());
	}

	private static int install(Path dropped) {
		try {
			Path folder = dropped;
			if (Files.isRegularFile(folder) && folder.getFileName().toString().toLowerCase().endsWith(".zip")) {
				folder = extractZip(folder);
			}
			if (!Files.isDirectory(folder)) {
				return 0;
			}
			folder = findPackRoot(folder, 3);
			if (folder == null) {
				return 0;
			}

			Path base = looksLikeMousePack(folder) ? mousePacksDir() : keyboardPacksDir();
			Files.createDirectories(base);
			Path target = uniqueDir(base, sanitize(folder.getFileName().toString()));
			copyTree(folder, target);
			AcoustiKey.LOGGER.info("Installed dropped soundpack into {}", target);
			return 1;
		} catch (IOException e) {
			AcoustiKey.LOGGER.warn("Failed to install dropped soundpack {}", dropped, e);
			return 0;
		}
	}

	private static Path keyboardPacksDir() {
		return FabricLoader.getInstance().getConfigDir().resolve("acoustickey/soundpacks");
	}

	private static Path mousePacksDir() {
		return FabricLoader.getInstance().getConfigDir().resolve("acoustickey/mousepacks");
	}

	// A pack can arrive wrapped in extra folders (zip roots, "my-pack/pack/...").
	private static Path findPackRoot(Path dir, int depth) {
		if (Files.exists(dir.resolve("config.json"))) {
			return dir;
		}
		if (depth <= 0) {
			return null;
		}
		try (Stream<Path> children = Files.list(dir)) {
			List<Path> dirs = children.filter(Files::isDirectory).toList();
			if (dirs.size() == 1) {
				return findPackRoot(dirs.get(0), depth - 1);
			}
		} catch (IOException ignored) {
		}
		return null;
	}

	// Mouse packs define only mouse keys: V1 numeric codes ("1", ..., "01" for
	// release) or V2 W3C names (MouseLeft, Button4, WheelUp, ...).
	private static boolean looksLikeMousePack(Path folder) {
		JsonObject root = readConfig(folder);
		if (root == null) {
			return false;
		}
		if (root.has("soundpack_type") && root.get("soundpack_type").isJsonPrimitive()) {
			String type = root.get("soundpack_type").getAsString();
			if (type.equalsIgnoreCase("Mouse")) {
				return true;
			}
			if (type.equalsIgnoreCase("Keyboard")) {
				return false;
			}
		}
		JsonObject defines = null;
		if (root.has("defines") && root.get("defines").isJsonObject()) {
			defines = root.getAsJsonObject("defines");
		} else if (root.has("definitions") && root.get("definitions").isJsonObject()) {
			defines = root.getAsJsonObject("definitions");
		}
		if (defines == null || defines.keySet().isEmpty()) {
			return false;
		}
		for (String key : defines.keySet()) {
			boolean mouseKey = key.matches("0?[1-9]")
						|| key.startsWith("Mouse")
						|| key.startsWith("Button")
						|| key.startsWith("Wheel");
			if (!mouseKey) {
				return false;
			}
		}
		return true;
	}

	private static JsonObject readConfig(Path folder) {
		Path config = folder.resolve("config.json");
		if (!Files.exists(config)) {
			return null;
		}
		try {
			return JsonParser.parseString(Files.readString(config)).getAsJsonObject();
		} catch (Exception e) {
			return null;
		}
	}

	private static Path extractZip(Path zip) throws IOException {
		Path dir = Files.createTempDirectory("acoustickey-drop");
		try (InputStream in = Files.newInputStream(zip); ZipInputStream zis = new ZipInputStream(in)) {
			ZipEntry entry;
			while ((entry = zis.getNextEntry()) != null) {
				Path target = dir.resolve(entry.getName()).normalize();
				if (!target.startsWith(dir)) {
					continue; // zip slip
				}
				if (entry.isDirectory()) {
					Files.createDirectories(target);
				} else {
					Files.createDirectories(target.getParent());
					Files.copy(zis, target, StandardCopyOption.REPLACE_EXISTING);
				}
			}
		}
		return dir;
	}

	private static void copyTree(Path src, Path dst) throws IOException {
		try (Stream<Path> walk = Files.walk(src)) {
			for (Path path : walk.toList()) {
				Path target = dst.resolve(src.relativize(path));
				if (Files.isDirectory(path)) {
					Files.createDirectories(target);
				} else {
					Files.createDirectories(target.getParent());
					Files.copy(path, target, StandardCopyOption.REPLACE_EXISTING);
				}
			}
		}
	}

	private static Path uniqueDir(Path base, String name) {
		Path target = base.resolve(name);
		int i = 2;
		while (Files.exists(target)) {
			target = base.resolve(name + "-" + i++);
		}
		return target;
	}

	private static String sanitize(String name) {
		String clean = name.replaceAll("[^A-Za-z0-9._-]", "_");
		return clean.isEmpty() ? "dropped-pack" : clean;
	}
}
