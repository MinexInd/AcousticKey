package minex.acoustickey.client;

import minex.acoustickey.AcoustiKey;
import minex.acoustickey.client.gui.AcoustiKeyScreen;
import minex.acoustickey.config.AcoustiKeyConfig;
import minex.acoustickey.sound.SoundPackManager;
import minex.acoustickey.sound.VanillaSoundPlayer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import com.mojang.blaze3d.platform.InputConstants;
//? if >=26.4
import net.minecraft.core.Holder;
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

	public static KeyMapping getGuiKey() { return guiKey; }
	public static KeyMapping getMuteKey() { return muteKey; }

	@Override
	public void onInitializeClient() {
		AcoustiKeyConfig config = AcoustiKeyConfig.load();
		SoundPackManager.getInstance().init(config);

		VanillaSoundPlayer.setPlayback((event, volume) -> {
			//? if >=26.4
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(event), 1.0f, volume));
			//? else
			//Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(event, 1.0f, volume));
		});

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
			if (guiKey.consumeClick()) {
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
			if (muteKey.consumeClick()) {
				SoundPackManager manager = SoundPackManager.getInstance();
				manager.getConfig().muted = !manager.getConfig().muted;
				manager.getConfig().save();
			}
		});
	}
}
