package minex.acoustickey.client.gui;

import minex.acoustickey.client.AcoustiKeyClient;
import minex.acoustickey.client.gui.widgets.ScrollablePackList;
import minex.acoustickey.client.gui.widgets.VolumeSlider;
import minex.acoustickey.config.AcoustiKeyConfig;
import minex.acoustickey.sound.SoundPackManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
//? if >=26.3
import com.mojang.blaze3d.Blaze3D;
//? elif >=1.21.9
import net.minecraft.util.Util;
//? else
//import net.minecraft.Util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class AcoustiKeyScreen extends Screen {

	private static final int PAD = 14;
	private static final int GAP = 12;
	private static final int SECTION_H = 18;

	private static final int PANEL_BG = 0xF010101C;
	private static final int PANEL_ACCENT = 0xFF4444CC;
	private static final int SUBPANEL_BG = 0xFF141420;
	private static final int SUBPANEL_BORDER = 0xFF333355;
	private static final int TEXT_DIM = 0xFF888899;
	private static final int TEXT_LABEL = 0xFF88BBFF;

	private final Screen parent;
	private final AcoustiKeyConfig config;

	private ScrollablePackList keyboardList;
	private ScrollablePackList mouseList;
	private VolumeSlider keyboardVolume;
	private VolumeSlider mouseVolume;
	private Button muteBtn;
	private Button keyUpBtn;
	private Button mouseBtn;
	private Button randomBtn;

	private int panelX;
	private int panelW;
	private Component statusMessage = null;
	private long statusUntil = 0;

	public AcoustiKeyScreen(Screen parent) {
		super(tr("title"));
		this.parent = parent;
		this.config = SoundPackManager.getInstance().getConfig();
	}

	@Override
	protected void init() {
		int maxPanelW = 520;
		panelW = Math.min(maxPanelW, this.width - 80);
		panelX = (this.width - panelW) / 2;

		int innerX = panelX + PAD;
		int innerW = panelW - PAD * 2;
		int listW = (innerW - GAP) / 2;
		int listY = 50;
		int listH = 210;

		keyboardList = new ScrollablePackList(
			innerX, listY, listW, listH,
			SoundPackManager.getInstance().getKeyboardPacks(),
			SoundPackManager.getInstance().getCurrentKeyboardPack(),
			pack -> SoundPackManager.getInstance().setCurrentKeyboardPack(pack)
		);
		this.addRenderableWidget(keyboardList);

		mouseList = new ScrollablePackList(
			innerX + listW + GAP, listY, listW, listH,
			SoundPackManager.getInstance().getMousePacks(),
			SoundPackManager.getInstance().getCurrentMousePack(),
			pack -> SoundPackManager.getInstance().setCurrentMousePack(pack)
		);
		this.addRenderableWidget(mouseList);

		int volY = listY + listH + 30;
		int volW = listW - 80;
		keyboardVolume = new VolumeSlider(innerX + 80, volY, volW, 18,
			"acoustickey.keyboard", config.keyboardVolume, val -> {
				config.keyboardVolume = val;
				config.save();
			});
		this.addRenderableWidget(keyboardVolume);

		mouseVolume = new VolumeSlider(innerX + listW + GAP + 80, volY, volW, 18,
			"acoustickey.mouse", config.mouseVolume, val -> {
				config.mouseVolume = val;
				config.save();
			});
		this.addRenderableWidget(mouseVolume);

		int btnY = volY + 32;
		int btnW = (listW - 4) / 2;
		int btnH = 22;

		muteBtn = Button.builder(toggleLabel("mute", config.muted), btn -> {
			SoundPackManager.getInstance().resetKeys();
			config.muted = !config.muted;
			config.save();
			btn.setMessage(toggleLabel("mute", config.muted));
		}).pos(innerX, btnY).size(btnW, btnH).build();
		this.addRenderableWidget(muteBtn);

		keyUpBtn = Button.builder(toggleLabel("up", config.keyUpEnabled), btn -> {
			config.keyUpEnabled = !config.keyUpEnabled;
			config.save();
			btn.setMessage(toggleLabel("up", config.keyUpEnabled));
		}).pos(innerX + btnW + 4, btnY).size(btnW, btnH).build();
		this.addRenderableWidget(keyUpBtn);

		mouseBtn = Button.builder(toggleLabel("mouse", config.mouseSoundsEnabled), btn -> {
			config.mouseSoundsEnabled = !config.mouseSoundsEnabled;
			config.save();
			btn.setMessage(toggleLabel("mouse", config.mouseSoundsEnabled));
		}).pos(innerX + listW + GAP, btnY).size(btnW, btnH).build();
		this.addRenderableWidget(mouseBtn);

		randomBtn = Button.builder(toggleLabel("random", config.randomSoundsEnabled), btn -> {
			config.randomSoundsEnabled = !config.randomSoundsEnabled;
			config.save();
			btn.setMessage(toggleLabel("random", config.randomSoundsEnabled));
		}).pos(innerX + listW + GAP + btnW + 4, btnY).size(btnW, btnH).build();
		this.addRenderableWidget(randomBtn);

		this.addRenderableWidget(Button.builder(toggleLabel("vary", config.varyKeySounds), btn -> {
			config.varyKeySounds = !config.varyKeySounds;
			config.save();
			btn.setMessage(toggleLabel("vary", config.varyKeySounds));
		}).pos(innerX, btnY + 24).size(listW, btnH).build());

		this.addRenderableWidget(Button.builder(toggleLabel("fallback", config.missingKeyFallback), btn -> {
			config.missingKeyFallback = !config.missingKeyFallback;
			config.save();
			btn.setMessage(toggleLabel("fallback", config.missingKeyFallback));
		}).pos(innerX + listW + GAP, btnY + 24).size(listW, btnH).build());

		int footerY = this.height - 50;
		int footBtnW = 88;
		this.addRenderableWidget(Button.builder(tr("refresh"), btn -> {
			SoundPackManager.getInstance().reloadPacks();
			this.refreshLists();
		}).pos(innerX, footerY).size(footBtnW, 22).build());

		this.addRenderableWidget(Button.builder(tr("folder"), btn -> {
			openSoundpackFolder();
		}).pos(innerX + footBtnW + 6, footerY).size(footBtnW + 30, 22).build());

		this.addRenderableWidget(Button.builder(tr("done"), btn -> this.onClose())
			.pos(panelX + panelW - PAD - footBtnW, footerY)
			.size(footBtnW, 22)
			.build());

		PackDropHandler.attach();
	}

	public void onPacksDropped(int installed, int total) {
		if (installed > 0) {
			SoundPackManager.getInstance().reloadPacks();
			this.refreshLists();
			this.statusMessage = tr("installed", installed, total);
		} else {
			this.statusMessage = tr("invalid");
		}
		this.statusUntil = System.currentTimeMillis() + 4000;
	}

	private void refreshLists() {
		this.removeWidget(keyboardList);
		this.removeWidget(mouseList);
		int innerX = panelX + PAD;
		int innerW = panelW - PAD * 2;
		int listW = (innerW - GAP) / 2;
		int listY = 50;
		int listH = 210;

		keyboardList = new ScrollablePackList(
			innerX, listY, listW, listH,
			SoundPackManager.getInstance().getKeyboardPacks(),
			SoundPackManager.getInstance().getCurrentKeyboardPack(),
			pack -> SoundPackManager.getInstance().setCurrentKeyboardPack(pack)
		);
		this.addRenderableWidget(keyboardList);

		mouseList = new ScrollablePackList(
			innerX + listW + GAP, listY, listW, listH,
			SoundPackManager.getInstance().getMousePacks(),
			SoundPackManager.getInstance().getCurrentMousePack(),
			pack -> SoundPackManager.getInstance().setCurrentMousePack(pack)
		);
		this.addRenderableWidget(mouseList);
	}

	private static String bindName(net.minecraft.client.KeyMapping key, String fallback) {
		return key != null ? key.getTranslatedKeyMessage().getString() : fallback;
	}

	private static Component tr(String key, Object... args) {
		return Component.translatable("acoustickey." + key, args);
	}

	private static Component toggleLabel(String name, boolean on) {
		return tr("toggle", tr(name), tr(on ? "on" : "off")
				.copy().withStyle(on ? net.minecraft.ChatFormatting.GREEN : net.minecraft.ChatFormatting.RED));
	}

	private void openSoundpackFolder() {
		Path kbDir = Minecraft.getInstance().gameDirectory.toPath()
					.resolve("config/acoustickey/soundpacks");
		try {
			Files.createDirectories(kbDir);
			// Use Minecraft's own folder-opening mechanism so it opens in the file manager.
			//? if >=26.3
			Blaze3D.openPath(kbDir);
			//? elif >=1.21
			//Util.getPlatform().openPath(kbDir);
			//? else
			//Util.getPlatform().openFile(kbDir.toFile());
		} catch (IOException e) {
			//? if >=26.1 {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player != null) {
				mc.player.sendSystemMessage(tr("error"));
			}
			//?} else {
			//Minecraft.getInstance().gui.setOverlayMessage(tr("error"), false);
			//?}
		}
	}

	//? if >=26.4 {
	@Override
	public void extractRenderState(GuiGraphicsExtractor ctx) {
		renderPanel(ctx);
		super.extractRenderState(ctx);
		renderContent(ctx);
	}
	//?} elif >=26.1 {
	/*@Override
	public void extractRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
		renderPanel(ctx);
		super.extractRenderState(ctx, mouseX, mouseY, delta);
		renderContent(ctx);
	}
	*///?} else {
	/*@Override
	public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
		renderPanel(ctx);
		super.render(ctx, mouseX, mouseY, delta);
		renderContent(ctx);
	}
	*///?}

	private void renderPanel(GuiGraphicsExtractor ctx) {
		ctx.fill(panelX, 0, panelX + panelW, this.height, PANEL_BG);
		ctx.fill(panelX, 0, panelX + 1, this.height, PANEL_ACCENT);
		ctx.fill(panelX + panelW - 1, 0, panelX + panelW, this.height, PANEL_ACCENT);
	}

	private void renderContent(GuiGraphicsExtractor ctx) {
		int innerX = panelX + PAD;
		int innerW = panelW - PAD * 2;
		int listW = (innerW - GAP) / 2;
		int listY = 50;

		ctx.centeredText(this.font,
			tr("title"),
			panelX + panelW / 2, 12, 0xFFFFFFFF);
		ctx.centeredText(this.font,
			tr("subtitle"),
			panelX + panelW / 2, 26, TEXT_DIM);

		ctx.text(this.font,
			tr("keyboard_packs"),
			innerX, listY - 14, TEXT_LABEL);
		ctx.text(this.font,
			tr("mouse_packs"),
			innerX + listW + GAP, listY - 14, TEXT_LABEL);

		int volY = listY + 210 + 30;
		ctx.text(this.font,
			tr("volume"),
			innerX, volY - 14, TEXT_LABEL);

		int btnY = volY + 32;
		ctx.text(this.font,
			tr("behavior"),
			innerX, btnY - 14, TEXT_LABEL);

		String kbName = SoundPackManager.getInstance().getCurrentKeyboardPack() != null
			? SoundPackManager.getInstance().getCurrentKeyboardPack().getDisplayName() : tr("none").getString();
		String mName = SoundPackManager.getInstance().getCurrentMousePack() != null
			? SoundPackManager.getInstance().getCurrentMousePack().getDisplayName() : tr("none").getString();

		ctx.fill(panelX + PAD, this.height - 18, panelX + panelW - PAD, this.height - 17, 0x33FFFFFF);
		if (statusMessage != null && System.currentTimeMillis() < statusUntil) {
			ctx.centeredText(this.font,
				statusMessage,
				panelX + panelW / 2, this.height - 28, 0xFFFFDD55);
		}
		ctx.centeredText(this.font,
			tr("footer", bindName(AcoustiKeyClient.getGuiKey(), "K"), bindName(AcoustiKeyClient.getMuteKey(), "M"), kbName, mName),
			panelX + panelW / 2, this.height - 14, TEXT_DIM);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		if (this.minecraft != null) {
			//? if >=26.2
			this.minecraft.gui.setScreen(parent);
			//? else
			//this.minecraft.setScreen(parent);
		}
	}
}
