package minex.acoustickey.sound;

import java.util.HashMap;
import java.util.Map;

public class KeycodeMapper {

	// GLFW key codes -> JS keycodes (Mechvibes V1 defines use JS keycodes).
	private static final Map<Integer, Integer> GLFW_TO_JS = new HashMap<>();
	// SDL scancodes (26.3+, after the SDL migration) -> JS keycodes.
	private static final Map<Integer, Integer> SDL_TO_JS = new HashMap<>();
	private static final Map<String, String> W3C_TO_JS = new HashMap<>();

	static {
		// Letters A-Z (65-90) and numbers 0-9 (48-57) are the same in GLFW and JS
		// Space (32) is also the same

		// Special keys that differ
		GLFW_TO_JS.put(256, 27);   // ESCAPE
		GLFW_TO_JS.put(257, 13);   // ENTER
		GLFW_TO_JS.put(258, 9);    // TAB
		GLFW_TO_JS.put(259, 8);    // BACKSPACE
		GLFW_TO_JS.put(260, 45);   // INSERT
		GLFW_TO_JS.put(261, 46);   // DELETE
		GLFW_TO_JS.put(262, 39);   // RIGHT
		GLFW_TO_JS.put(263, 37);   // LEFT
		GLFW_TO_JS.put(264, 40);   // DOWN
		GLFW_TO_JS.put(265, 38);   // UP
		GLFW_TO_JS.put(266, 33);   // PAGE_UP
		GLFW_TO_JS.put(267, 34);   // PAGE_DOWN
		GLFW_TO_JS.put(268, 36);   // HOME
		GLFW_TO_JS.put(269, 35);   // END
		GLFW_TO_JS.put(280, 20);   // CAPS_LOCK
		GLFW_TO_JS.put(281, 145);  // SCROLL_LOCK
		GLFW_TO_JS.put(282, 144);  // NUM_LOCK
		GLFW_TO_JS.put(283, 44);   // PRINT_SCREEN
		GLFW_TO_JS.put(284, 19);   // PAUSE
		// F1-F12
		for (int i = 0; i < 12; i++) {
			GLFW_TO_JS.put(290 + i, 112 + i);
		}
		// Punctuation
		GLFW_TO_JS.put(39, 222);   // APOSTROPHE
		GLFW_TO_JS.put(44, 188);   // COMMA
		GLFW_TO_JS.put(45, 189);   // MINUS
		GLFW_TO_JS.put(46, 190);   // PERIOD
		GLFW_TO_JS.put(47, 191);   // SLASH
		GLFW_TO_JS.put(59, 186);   // SEMICOLON
		GLFW_TO_JS.put(61, 187);   // EQUAL
		GLFW_TO_JS.put(91, 219);   // LEFT_BRACKET
		GLFW_TO_JS.put(92, 220);   // BACKSLASH
		GLFW_TO_JS.put(93, 221);   // RIGHT_BRACKET
		GLFW_TO_JS.put(96, 192);   // GRAVE
		// Numpad 0-9
		for (int i = 0; i < 10; i++) {
			GLFW_TO_JS.put(320 + i, 96 + i);
		}
		GLFW_TO_JS.put(330, 110);  // KP_DECIMAL
		GLFW_TO_JS.put(331, 111);  // KP_DIVIDE
		GLFW_TO_JS.put(332, 106);  // KP_MULTIPLY
		GLFW_TO_JS.put(333, 109);  // KP_SUBTRACT
		GLFW_TO_JS.put(334, 107);  // KP_ADD
		GLFW_TO_JS.put(335, 13);   // KP_ENTER
		// Modifiers
		GLFW_TO_JS.put(340, 16);   // LEFT_SHIFT
		GLFW_TO_JS.put(341, 17);   // LEFT_CONTROL
		GLFW_TO_JS.put(342, 18);   // LEFT_ALT
		GLFW_TO_JS.put(344, 16);   // RIGHT_SHIFT
		GLFW_TO_JS.put(345, 17);   // RIGHT_CONTROL
		GLFW_TO_JS.put(346, 18);   // RIGHT_ALT
		GLFW_TO_JS.put(347, 91);   // LEFT_SUPER
		GLFW_TO_JS.put(348, 93);   // MENU

		// SDL scancodes: SDL_SCANCODE_A=4 .. SDL_SCANCODE_Z=29, 1=30 .. 0=39
		for (int i = 0; i < 26; i++) {
			SDL_TO_JS.put(4 + i, 65 + i);
		}
		for (int i = 0; i < 9; i++) {
			SDL_TO_JS.put(30 + i, 49 + i);   // 1-9
		}
		SDL_TO_JS.put(39, 48);   // 0
		SDL_TO_JS.put(40, 13);   // RETURN
		SDL_TO_JS.put(41, 27);   // ESCAPE
		SDL_TO_JS.put(42, 8);    // BACKSPACE
		SDL_TO_JS.put(43, 9);    // TAB
		SDL_TO_JS.put(44, 32);   // SPACE
		SDL_TO_JS.put(45, 189);  // MINUS
		SDL_TO_JS.put(46, 187);  // EQUALS
		SDL_TO_JS.put(47, 219);  // LEFTBRACKET
		SDL_TO_JS.put(48, 221);  // RIGHTBRACKET
		SDL_TO_JS.put(49, 220);  // BACKSLASH
		SDL_TO_JS.put(51, 186);  // SEMICOLON
		SDL_TO_JS.put(52, 222);  // APOSTROPHE
		SDL_TO_JS.put(53, 192);  // GRAVE
		SDL_TO_JS.put(54, 188);  // COMMA
		SDL_TO_JS.put(55, 190);  // PERIOD
		SDL_TO_JS.put(56, 191);  // SLASH
		SDL_TO_JS.put(57, 20);   // CAPSLOCK
		for (int i = 0; i < 12; i++) {
			SDL_TO_JS.put(58 + i, 112 + i);  // F1-F12
		}
		SDL_TO_JS.put(70, 44);   // PRINTSCREEN
		SDL_TO_JS.put(71, 145);  // SCROLLLOCK
		SDL_TO_JS.put(72, 19);   // PAUSE
		SDL_TO_JS.put(73, 45);   // INSERT
		SDL_TO_JS.put(74, 36);   // HOME
		SDL_TO_JS.put(75, 33);   // PAGEUP
		SDL_TO_JS.put(76, 46);   // DELETE
		SDL_TO_JS.put(77, 35);   // END
		SDL_TO_JS.put(78, 34);   // PAGEDOWN
		SDL_TO_JS.put(79, 39);   // RIGHT
		SDL_TO_JS.put(80, 37);   // LEFT
		SDL_TO_JS.put(81, 40);   // DOWN
		SDL_TO_JS.put(82, 38);   // UP
		SDL_TO_JS.put(83, 144);  // NUMLOCKCLEAR
		SDL_TO_JS.put(84, 111);  // KP_DIVIDE
		SDL_TO_JS.put(85, 106);  // KP_MULTIPLY
		SDL_TO_JS.put(86, 109);  // KP_MINUS
		SDL_TO_JS.put(87, 107);  // KP_PLUS
		SDL_TO_JS.put(88, 13);   // KP_ENTER
		for (int i = 0; i < 9; i++) {
			SDL_TO_JS.put(89 + i, 97 + i);   // KP_1 .. KP_9
		}
		SDL_TO_JS.put(98, 96);   // KP_0
		SDL_TO_JS.put(99, 110);  // KP_PERIOD
		SDL_TO_JS.put(224, 17);  // LCTRL
		SDL_TO_JS.put(225, 16);  // LSHIFT
		SDL_TO_JS.put(226, 18);  // LALT
		SDL_TO_JS.put(227, 91);  // LGUI
		SDL_TO_JS.put(228, 17);  // RCTRL
		SDL_TO_JS.put(229, 16);  // RSHIFT
		SDL_TO_JS.put(230, 18);  // RALT
		SDL_TO_JS.put(231, 92);  // RGUI

		// Mechvibes V2 names keys with the W3C KeyboardEvent.code
		// (KeyA, Digit1, Space...) and mouse buttons as MouseLeft/MouseRight/...
		for (char c = 'A'; c <= 'Z'; c++) {
			W3C_TO_JS.put("Key" + c, String.valueOf(65 + (c - 'A')));
		}
		for (int d = 0; d <= 9; d++) {
			W3C_TO_JS.put("Digit" + d, String.valueOf(48 + d));
			W3C_TO_JS.put("Numpad" + d, String.valueOf(96 + d));
		}
		for (int i = 0; i < 12; i++) {
			W3C_TO_JS.put("F" + (i + 1), String.valueOf(112 + i));
		}
		W3C_TO_JS.put("Enter", "13");
		W3C_TO_JS.put("NumpadEnter", "13");
		W3C_TO_JS.put("Escape", "27");
		W3C_TO_JS.put("Tab", "9");
		W3C_TO_JS.put("Backspace", "8");
		W3C_TO_JS.put("Space", "32");
		W3C_TO_JS.put("CapsLock", "20");
		W3C_TO_JS.put("NumLock", "144");
		W3C_TO_JS.put("ScrollLock", "145");
		W3C_TO_JS.put("PrintScreen", "44");
		W3C_TO_JS.put("Pause", "19");
		W3C_TO_JS.put("Insert", "45");
		W3C_TO_JS.put("Delete", "46");
		W3C_TO_JS.put("Home", "36");
		W3C_TO_JS.put("End", "35");
		W3C_TO_JS.put("PageUp", "33");
		W3C_TO_JS.put("PageDown", "34");
		W3C_TO_JS.put("ArrowLeft", "37");
		W3C_TO_JS.put("ArrowUp", "38");
		W3C_TO_JS.put("ArrowRight", "39");
		W3C_TO_JS.put("ArrowDown", "40");
		W3C_TO_JS.put("ShiftLeft", "16");
		W3C_TO_JS.put("ShiftRight", "16");
		W3C_TO_JS.put("ControlLeft", "17");
		W3C_TO_JS.put("ControlRight", "17");
		W3C_TO_JS.put("AltLeft", "18");
		W3C_TO_JS.put("AltRight", "18");
		W3C_TO_JS.put("Comma", "188");
		W3C_TO_JS.put("Period", "190");
		W3C_TO_JS.put("Semicolon", "186");
		W3C_TO_JS.put("Quote", "222");
		W3C_TO_JS.put("Backquote", "192");
		W3C_TO_JS.put("Backslash", "220");
		W3C_TO_JS.put("BracketLeft", "219");
		W3C_TO_JS.put("BracketRight", "221");
		W3C_TO_JS.put("Slash", "191");
		W3C_TO_JS.put("Minus", "189");
		W3C_TO_JS.put("Equal", "187");
		W3C_TO_JS.put("NumpadAdd", "107");
		W3C_TO_JS.put("NumpadSubtract", "109");
		W3C_TO_JS.put("NumpadMultiply", "106");
		W3C_TO_JS.put("NumpadDivide", "111");
		W3C_TO_JS.put("NumpadDecimal", "110");
		W3C_TO_JS.put("MetaLeft", "91");
		W3C_TO_JS.put("MetaRight", "92");
		W3C_TO_JS.put("ContextMenu", "93");
		W3C_TO_JS.put("MouseLeft", "1");
		W3C_TO_JS.put("MouseRight", "2");
		W3C_TO_JS.put("MouseMiddle", "3");
		W3C_TO_JS.put("Mouse4", "4");
		W3C_TO_JS.put("Mouse5", "5");
	}

	// V1 merges these into a single JS key. Keep both recordings when V2 supplies both sides.
	static String distinctKey(int physical) {
		//? if >=26.3 {
		return switch (physical) {
			case 229 -> "ShiftRight";
			case 228 -> "ControlRight";
			case 230 -> "AltRight";
			case 88 -> "NumpadEnter";
			case 101 -> "93";
			case 103 -> "NumpadEqual";
			case 100 -> "IntlBackslash";
			case 135 -> "IntlRo";
			case 137 -> "IntlYen";
			default -> null;
		};
		//?} else {
		/*return switch (physical) {
			case 344 -> "ShiftRight";
			case 345 -> "ControlRight";
			case 346 -> "AltRight";
			case 335 -> "NumpadEnter";
			case 343 -> "91";
			case 347 -> "92";
			case 336 -> "NumpadEqual";
			case 161 -> "IntlBackslash";
			default -> null;
		};
		*///?}
	}

	public static int toJs(int keyCode) {
		//? if >=26.3
		return SDL_TO_JS.getOrDefault(keyCode, keyCode);
		//? else
		//return GLFW_TO_JS.getOrDefault(keyCode, keyCode);
	}

	public static String jsFromW3c(String w3cCode) {
		return W3C_TO_JS.get(w3cCode);
	}
}
