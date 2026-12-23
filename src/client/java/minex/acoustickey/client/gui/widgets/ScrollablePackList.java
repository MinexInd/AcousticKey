package minex.acoustickey.client.gui.widgets;

import minex.acoustickey.sound.SoundPack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
//? if >=1.21.9
import net.minecraft.client.input.MouseButtonEvent;

import java.util.List;
import java.util.function.Consumer;

public class ScrollablePackList extends AbstractWidget {
	private static final int ITEM_HEIGHT = 30;
	private static final int SCROLLBAR_W = 6;
	private static final int ITEM_PAD = 10;

	private final List<SoundPack> packs;
	private final Consumer<SoundPack> onSelect;
	private int scrollOffset = 0;
	private SoundPack selected;
	private SoundPack tooltipPack;

	private static final int BG = 0xFF141420;
	private static final int SCROLLBAR_BG = 0xFF1A1A28;
	private static final int SCROLLBAR_FG = 0xFF7777BB;
	private static final int HOVER = 0x14FFFFFF;
	private static final int SELECTED_FILL = 0x33FFDD55;
	private static final int SELECTED_BAR = 0xFFDD55;
	private static final int TEXT_MAIN = 0xFFE0E0E0;
	private static final int TEXT_DIM = 0xFF888899;
	private static final int TEXT_SEL = 0xFFFFE899;

	public ScrollablePackList(int x, int y, int width, int height,
				List<SoundPack> packs, SoundPack selected, Consumer<SoundPack> onSelect) {
		super(x, y, width, height, Component.empty());
		this.packs = packs;
		this.selected = selected;
		this.onSelect = onSelect;
		setSelected(selected);
	}

	public void setSelected(SoundPack pack) {
		this.selected = pack;
		if (pack != null) {
			int idx = packs.indexOf(pack);
			if (idx >= 0) {
				int targetCenter = idx * ITEM_HEIGHT + ITEM_HEIGHT / 2;
				if (targetCenter < scrollOffset + ITEM_HEIGHT) {
					scrollOffset = Math.max(0, targetCenter - ITEM_HEIGHT / 2);
				} else if (targetCenter > scrollOffset + height - ITEM_HEIGHT) {
					scrollOffset = Math.min(getMaxScroll(), targetCenter - height + ITEM_HEIGHT / 2);
				}
			}
		}
	}

	public SoundPack getSelected() {
		return selected;
	}

	private int getMaxScroll() {
		return Math.max(0, packs.size() * ITEM_HEIGHT - (height - 2));
	}

	//? if <1.20.2 {
	/*public boolean mouseScrolled(double x, double y, double amount) {
		return mouseScrolled(x, y, 0, amount);
	}
	*///?}

	//? if >=1.21.9 {
	@Override
	public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
		return move(event.key());
	}
	//?} else {
	/*@Override
	public boolean keyPressed(int key, int scan, int modifiers) {
		return move(key);
	}
	*///?}

	private boolean move(int key) {
		//? if >=26.3
		int up = 82, down = 81; // SDL scancodes
		//? else
		//int up = 265, down = 264; // GLFW
		if (!isFocused() || packs.isEmpty() || (key != up && key != down)) return false;
		int index = packs.indexOf(selected) + (key == up ? -1 : 1);
		setSelected(packs.get(Math.max(0, Math.min(index, packs.size() - 1))));
		onSelect.accept(selected);
		return true;
	}

	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (!isMouseOver(mouseX, mouseY)) {
			return false;
		}
		int max = getMaxScroll();
		int step = ITEM_HEIGHT;
		scrollOffset = Math.max(0, Math.min(max, scrollOffset - (int) Math.signum(verticalAmount) * step));
		return true;
	}

	//? if >=1.21.9 {
	public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
		return selectAt(click.x(), click.y(), isLeft(click));
	}
	//?} else {
	/*public boolean mouseClicked(double mouseX, double mouseY, int button) {
		return selectAt(mouseX, mouseY, button == 0);
	}
	*///?}

	//? if >=26.3 {
	private static boolean isLeft(MouseButtonEvent click) {
		return click.buttonInfo().button() == 1;
	}
	//?} elif >=1.21.9 {
	/*private static boolean isLeft(MouseButtonEvent click) {
		return click.button() == 0;
	}
	*///?}

	private boolean selectAt(double mouseX, double mouseY, boolean leftClick) {
		if (!isMouseOver(mouseX, mouseY) || !leftClick) {
			return false;
		}
		int innerY = (int) mouseY - getY() + scrollOffset;
		int idx = innerY / ITEM_HEIGHT;
		if (idx >= 0 && idx < packs.size()) {
			selected = packs.get(idx);
			onSelect.accept(selected);
			return true;
		}
		return false;
	}

	//? if >=26.4 {
	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor ctx) {
		renderList(ctx, ctx.mouseX(), ctx.mouseY());
	}
	//?} elif >=26.1 {
	/*@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float deltaTicks) {
		renderList(ctx, mouseX, mouseY);
	}
	*///?} else {
	/*@Override
	protected void renderWidget(GuiGraphics ctx, int mouseX, int mouseY, float deltaTicks) {
		renderList(ctx, mouseX, mouseY);
	}
	*///?}

	private void renderList(GuiGraphicsExtractor ctx, int mouseX, int mouseY) {
		int x = getX();
		int y = getY();
		int w = getWidth();
		int h = getHeight();

		ctx.fill(x, y, x + w, y + h, BG);

		if (packs.isEmpty()) {
			ctx.centeredText(Minecraft.getInstance().font, Component.translatable("acoustickey.empty"),
					x + w / 2, y + h / 2 - 4, TEXT_DIM);
		}

		int sbX = x + w - SCROLLBAR_W;
		ctx.fill(sbX, y + 1, sbX + SCROLLBAR_W, y + h - 1, SCROLLBAR_BG);

		int max = getMaxScroll();
		if (max > 0 && packs.size() > 0) {
			int thumbH = Math.max(20, (int) ((h - 2) * ((float) (h - 2) / (packs.size() * ITEM_HEIGHT))));
			int thumbY = y + 1 + (int) ((h - 2 - thumbH) * ((float) scrollOffset / max));
			ctx.fill(sbX + 1, thumbY, sbX + SCROLLBAR_W - 1, thumbY + thumbH, SCROLLBAR_FG);
		}

		int innerW = w - SCROLLBAR_W - 1;
		ctx.enableScissor(x + 1, y + 1, x + innerW, y + h - 1);

		SoundPack hint = isFocused() ? selected : null;
		for (int i = scrollOffset / ITEM_HEIGHT; i < packs.size(); i++) {
			int entryY = y + i * ITEM_HEIGHT - scrollOffset;
			if (entryY >= y + h) break;
			SoundPack pack = packs.get(i);
			boolean hovered = mouseY >= y && mouseY < y + h && mouseX >= x && mouseX < x + innerW
					&& mouseY >= entryY && mouseY < entryY + ITEM_HEIGHT;
			if (hovered) hint = pack;
			boolean isSelected = pack == selected;
			renderEntry(ctx, pack, x, entryY, innerW, ITEM_HEIGHT, hovered, isSelected);
		}

		ctx.disableScissor();
		if (hint != tooltipPack) {
			tooltipPack = hint;
			setTooltip(hint == null ? null : net.minecraft.client.gui.components.Tooltip.create(
					Component.literal(hint.getDisplayName())));
		}

		ctx.fill(x, y, x + w, y + 1, isFocused() ? 0xFF88BBFF : 0xFF333355);
		ctx.fill(x, y + h - 1, x + w, y + h, 0xFF333355);
		ctx.fill(x, y, x + 1, y + h, 0xFF333355);
		ctx.fill(x + w - 1, y, x + w, y + h, 0xFF333355);
	}

	private void renderEntry(GuiGraphicsExtractor ctx, SoundPack pack, int x, int y, int w, int h,
                             boolean hovered, boolean selected) {
		if (selected) {
			ctx.fill(x + 1, y, x + w - SCROLLBAR_W, y + h, SELECTED_FILL);
			ctx.fill(x + 1, y, x + 4, y + h, SELECTED_BAR);
		} else if (hovered) {
			ctx.fill(x + 1, y, x + w - SCROLLBAR_W, y + h, HOVER);
		}

		String name = pack.getDisplayName();
		String typeTag = pack.getDefineType() == SoundPack.DefineType.SINGLE ? "sprite" : "files";
		int defineCount = pack.getDefines() != null ? pack.getDefines().size() : 0;

		int nameColor = selected ? TEXT_SEL : (hovered ? 0xFFFFFFFF : TEXT_MAIN);
		int dimColor = selected ? 0xCCFFE899 : TEXT_DIM;

		int textX = x + ITEM_PAD;
		int nameY = y + (h - 18) / 2;

		String prefix = selected ? "\u25B6 " : "";
		var font = Minecraft.getInstance().font;
		String line = prefix + name;
		int available = w - ITEM_PAD - 4;
		if (font.width(line) > available) {
			line = font.plainSubstrByWidth(line, available - font.width("...")) + "...";
		}
		ctx.text(font, Component.literal(line),
				textX, nameY, nameColor);

		ctx.text(Minecraft.getInstance().font,
				Component.translatable("acoustickey.count", Component.translatable("acoustickey." + typeTag), defineCount),
				textX, nameY + 11, dimColor);
	}

	@Override
	protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput builder) {
		if (selected != null) {
			builder.add(net.minecraft.client.gui.narration.NarratedElementType.TITLE,
					Component.literal(selected.getDisplayName()));
		}
	}
}
