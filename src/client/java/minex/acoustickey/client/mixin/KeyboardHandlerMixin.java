package minex.acoustickey.client.mixin;

import minex.acoustickey.sound.SoundPackManager;
import net.minecraft.client.KeyboardHandler;
//? if >=1.21.9
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
	//? if >=1.21.9 {
	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = false)
	private void acoustickey$onKey(long window, int action, KeyEvent input, CallbackInfo ci) {
		if (window != net.minecraft.client.Minecraft.getInstance().getWindow().handle()) {
			return;
		}

		SoundPackManager manager = SoundPackManager.getInstance();
		if (!net.minecraft.client.Minecraft.getInstance().isWindowActive()) {
			manager.resetKeys();
			return;
		}
		if (action == 1) {
			minex.acoustickey.client.AcoustiKeyClient.titlePress(input);
			manager.playKeyDown(input.key());
		} else if (action == 0) {
			manager.playKeyUp(input.key());
		}
	}
	//?} else {
	/*@Inject(method = "keyPress", at = @At("HEAD"), cancellable = false)
	private void acoustickey$onKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
		if (window != net.minecraft.client.Minecraft.getInstance().getWindow().getWindow()) {
			return;
		}

		SoundPackManager manager = SoundPackManager.getInstance();
		if (!net.minecraft.client.Minecraft.getInstance().isWindowActive()) {
			manager.resetKeys();
			return;
		}
		if (action == 1) {
			minex.acoustickey.client.AcoustiKeyClient.titlePress(key, scancode);
			manager.playKeyDown(key);
		} else if (action == 0) {
			manager.playKeyUp(key);
		}
	}
	*///?}
}
