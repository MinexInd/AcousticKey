package minex.acoustickey.sound;

import java.util.HashMap;
import java.util.Map;

public class KeycodeMapper {

	private static final Map<Integer, Integer> GLFW_TO_JS = new HashMap<>();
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
		// Numpad 0-9
		for (int i = 0; i < 10; i++) {
			GLFW_TO_JS.put(320 + i, 96 + i);
		}
		GLFW_TO_JS.put(330, 110);  // KP_DECIMAL
		GLFW_TO_JS.put(331, 111);  // KP_DIVIDE
		GLFW_TO_JS.put(332, 106);  // KP_MULTIPLY
		GLFW_TO_JS.put(333, 109);  // KP_SUBTRACT
		GLFW_TO_JS.put(334, 107);  // KP_ADD
		// Modifiers
		GLFW_TO_JS.put(340, 16);   // LEFT_SHIFT
		GLFW_TO_JS.put(341, 17);   // LEFT_CONTROL
		GLFW_TO_JS.put(342, 18);   // LEFT_ALT
	}

	public static int glfwToJs(int glfwKeyCode) {
		return GLFW_TO_JS.getOrDefault(glfwKeyCode, glfwKeyCode);
	}

	// Mechvibes V2 names keys with the W3C KeyboardEvent.code
	// (KeyA, Digit1, Space...) and mouse buttons as MouseLeft/MouseRight/...
	// This maps them onto the JS keycodes the V1 packs already use.
	static {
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

		W3C_TO_JS.put("MouseLeft", "1");
		W3C_TO_JS.put("MouseRight", "2");
		W3C_TO_JS.put("MouseMiddle", "3");
		W3C_TO_JS.put("Mouse4", "4");
		W3C_TO_JS.put("Mouse5", "5");
	}

	public static String jsFromW3c(String w3cCode) {
		return W3C_TO_JS.get(w3cCode);
	}
}
