package com.simibubi.create.foundation.resources;

import java.nio.file.Files;
import java.nio.file.Path;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * In-game screen explaining how to add an official Create 1.21.1 resource pack archive.
 *
 * TODO (Future): Make this menu customizable via client config / resourcepack:
 * - Configurable titles, instructions, and color schemes
 * - Configurable action buttons (custom URLs, button labels, optional download mirrors)
 * - "Do not show again" persistent checkbox or config flag
 * - Full localization support via translatable Components (e.g. create.gui.assets_notice.*)
 */
public class AssetRedirectScreen extends Screen {
	private final Screen parent;

	public AssetRedirectScreen(Screen parent) {
		super(Component.literal("Create Reforged fa移植版：资源包提示"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		super.init();
		int btnWidth = 260;
		int btnHeight = 20;
		int centerX = this.width / 2;
		int startY = this.height / 2 + 10;

		// Open Resource Packs folder
		this.addRenderableWidget(Button.builder(Component.literal("打开 resourcepacks 文件夹"), btn -> {
			try {
				Path rp = FabricLoader.getInstance().getGameDir().resolve("resourcepacks");
				Files.createDirectories(rp);
				Util.getPlatform().openFile(rp.toFile());
			} catch (Exception ignored) {
			}
		}).bounds(centerX - btnWidth / 2, startY, btnWidth, btnHeight).build());

		// Continue to game
		this.addRenderableWidget(Button.builder(Component.literal("继续进入游戏"), btn -> {
			if (this.minecraft != null) {
				this.minecraft.setScreen(this.parent);
			}
		}).bounds(centerX - btnWidth / 2, startY + 26, btnWidth, btnHeight).build());
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		this.renderMenuBackground(guiGraphics);
		guiGraphics.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xD0101010);
		super.render(guiGraphics, mouseX, mouseY, partialTick);

		guiGraphics.drawCenteredString(this.font, Component.literal("Create Reforged fa移植版"), this.width / 2, this.height / 2 - 75, 0xFFFFAA00);
		guiGraphics.drawCenteredString(this.font, Component.literal("为遵守 Create 的资源许可，本模组不包含官方模型、贴图与音效。"), this.width / 2, this.height / 2 - 50, 0xFFFFFFFF);
		guiGraphics.drawCenteredString(this.font, Component.literal("请将官方 Create 1.21.1 的资源包 jar 放入 resourcepacks 文件夹。"), this.width / 2, this.height / 2 - 35, 0xFFAAAAAA);
		guiGraphics.drawCenteredString(this.font, Component.literal("任何官方 Create 1.21.1 jar 都可以直接作为完整资源包使用。"), this.width / 2, this.height / 2 - 20, 0xFF55FF55);
	}

	@Override
	public void onClose() {
		if (this.minecraft != null) {
			this.minecraft.setScreen(this.parent);
		}
	}
}
