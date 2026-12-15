package minex.acoustickey.client.mixin;

import minex.acoustickey.sound.SoundPackManager;
import net.minecraft.client.MouseHandler;
//? if >=1.21.9
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
	//? if >=1.21.9 {
	@Inject(method = "onButton", at = @At("HEAD"), cancellable = false)
	private void acoustickey$onMouseButton(long window, MouseButtonInfo input, int action, CallbackInfo ci) {
		if (window != net.minecraft.client.Minecraft.getInstance().getWindow().handle()) {
			return;
		}

		SoundPackManager manager = SoundPackManager.getInstance();
		if (action == 1) {
			manager.playMouseDown(normalizeButton(input.button()));
		} else if (action == 0) {
			manager.playMouseUp(normalizeButton(input.button()));
		}
	}
	//?} else {
	/*@Inject(method = "onPress", at = @At("HEAD"), cancellable = false)
	private void acoustickey$onMouseButton(long window, int button, int action, int modifiers, CallbackInfo ci) {
		if (window != net.minecraft.client.Minecraft.getInstance().getWindow().getWindow()) {
			return;
		}

		SoundPackManager manager = SoundPackManager.getInstance();
		if (action == 1) {
			manager.playMouseDown(button);
		} else if (action == 0) {
			manager.playMouseUp(button);
		}
	}
	*///?}

	// SDL numbers the mouse buttons 1-based (left=1, middle=2, right=3), while
	// soundpack keys follow the old GLFW numbering (left=0, right=1, middle=2).
	//? if >=26.3 {
	private static int normalizeButton(int sdl) {
		return switch (sdl) {
			case 1 -> 0;
			case 3 -> 1;
			case 2 -> 2;
			case 4 -> 3;
			case 5 -> 4;
			default -> sdl;
		};
	}
	//?} else {
	/*private static int normalizeButton(int button) {
		return button;
	}
	*///?}
}
