package minex.acoustickey.sound;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

// Pack-like entries that play vanilla sound events instead of bundled audio,
// so users get usable sounds without shipping any Mojang assets.
public final class VanillaSoundPacks {
	private static final int[] KEY_CODES = {
		8, 9, 13, 16, 17, 18, 19, 20, 27, 32, 33, 34, 35, 36, 37, 38, 39, 40, 44, 45, 46,
		91, 92, 93,
		186, 187, 188, 189, 190, 191, 192, 219, 220, 221, 222,
		48, 49, 50, 51, 52, 53, 54, 55, 56, 57,
		65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90,
		96, 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 107, 109, 110, 111,
		112, 113, 114, 115, 116, 117, 118, 119, 120, 121, 122, 123,
		144, 145
	};

	private VanillaSoundPacks() {}

	public static List<SoundPack> keyboard() {
		List<SoundPack> packs = new ArrayList<>();
		packs.add(createKeyboard("vanilla-wood", "Vanilla: Wood Click", SoundEvents.WOODEN_BUTTON_CLICK_ON));
		packs.add(createKeyboard("vanilla-stone", "Vanilla: Stone Click", SoundEvents.STONE_BUTTON_CLICK_ON));
		return packs;
	}

	public static List<SoundPack> mouse() {
		List<SoundPack> packs = new ArrayList<>();
		SoundPack pack = new SoundPack("vanilla-mouse", "Vanilla: Stone Click", "",
					SoundPack.DefineType.INDIVIDUAL, false, false, new HashMap<>());
		for (String button : new String[]{"1", "2", "3", "4", "5"}) {
			pack.setSoundEvent(button, SoundEvents.STONE_BUTTON_CLICK_ON);
		}
		packs.add(pack);
		return packs;
	}

	private static SoundPack createKeyboard(String id, String name, SoundEvent event) {
		SoundPack pack = new SoundPack(id, name, "",
					SoundPack.DefineType.INDIVIDUAL, false, false, new HashMap<>());
		for (int key : KEY_CODES) {
			pack.setSoundEvent(String.valueOf(key), event);
		}
		return pack;
	}
}
