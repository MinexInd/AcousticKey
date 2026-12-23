package minex.acoustickey.client;

import minex.acoustickey.AcoustiKey;
import minex.acoustickey.client.gui.AcoustiKeyScreen;
import minex.acoustickey.config.AcoustiKeyConfig;
import minex.acoustickey.sound.SoundPackManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.resources.Identifier;

public class AcoustiKeyClient implements ClientModInitializer {
	//? if >=1.21.9 {
	private static final KeyMapping.Category CATEGORY =
			KeyMapping.Category.register(Identifier.fromNamespaceAndPath(AcoustiKey.MOD_ID, "keys"));
	//?} else {
	/*private static final String CATEGORY = "category.acoustickey.keys";
	*///?}
	private static KeyMapping guiKey;
	private static KeyMapping muteKey;
	private static boolean titleGui, titleMute;

	// Vanilla doesn't enqueue gameplay bindings on the title screen. Don't intercept chat or text fields.
	//? if >=1.21.9 {
	public static void titlePress(net.minecraft.client.input.KeyEvent event) {
	//?} else {
	/*public static void titlePress(int key, int scan) {
	*///?}
		var client = net.minecraft.client.Minecraft.getInstance();
		//? if >=26.2
		var screen = client.gui.screen();
		//? else
		//var screen = client.screen;
		if (!(screen instanceof net.minecraft.client.gui.screens.TitleScreen)) return;
		//? if >=1.21.9 {
		titleGui |= guiKey.matches(event);
		titleMute |= muteKey.matches(event);
		//?} else {
		/*titleGui |= guiKey.matches(key, scan);
		titleMute |= muteKey.matches(key, scan);
		*///?}
	}

	public static KeyMapping getGuiKey() { return guiKey; }
	public static KeyMapping getMuteKey() { return muteKey; }

	@Override
	public void onInitializeClient() {
		AcoustiKeyConfig config = AcoustiKeyConfig.load();
		SoundPackManager.getInstance().init(config);

		guiKey = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.acoustickey.gui",
				//? if >=26.3
				InputConstants.Type.KEYBOARD,
				//? else
				//InputConstants.Type.KEYSYM,
				InputConstants.KEY_K, CATEGORY)
		);
		muteKey = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.acoustickey.mute",
				//? if >=26.3
				InputConstants.Type.KEYBOARD,
				//? else
				//InputConstants.Type.KEYSYM,
				InputConstants.KEY_M, CATEGORY)
		);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (!client.isWindowActive()) SoundPackManager.getInstance().resetKeys();
			boolean open = guiKey.consumeClick() || titleGui;
			boolean mute = muteKey.consumeClick() || titleMute;
			titleGui = titleMute = false;
			if (open) {
				// Allow opening settings from any screen (menu, world, etc.) and avoid
				// stacking duplicate screens on repeated presses.
				//? if >=26.2 {
				if (client.gui.screen() == null || !(client.gui.screen() instanceof AcoustiKeyScreen)) {
					client.gui.setScreen(new AcoustiKeyScreen(client.gui.screen()));
				}
				//?} else {
				//if (client.screen == null || !(client.screen instanceof AcoustiKeyScreen)) {
				//	client.setScreen(new AcoustiKeyScreen(client.screen));
				//}
				//?}
			}
			if (mute) {
				SoundPackManager manager = SoundPackManager.getInstance();
				manager.resetKeys();
				manager.getConfig().muted = !manager.getConfig().muted;
				manager.getConfig().save();
			}
		});
	}
}
