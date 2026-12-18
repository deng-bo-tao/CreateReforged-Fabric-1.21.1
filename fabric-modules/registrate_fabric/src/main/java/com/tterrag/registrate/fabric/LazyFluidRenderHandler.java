package com.tterrag.registrate.fabric;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import com.mojang.blaze3d.platform.NativeImage;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;

@Environment(EnvType.CLIENT)
public class LazyFluidRenderHandler extends SimpleFluidRenderHandler {
	private static final Map<ResourceLocation, TextureAtlasSprite> PLACEHOLDERS = new ConcurrentHashMap<>();
	private volatile boolean resolved;

	public LazyFluidRenderHandler(ResourceLocation stillTexture, ResourceLocation flowingTexture) {
		super(stillTexture, flowingTexture);
	}

	public LazyFluidRenderHandler(ResourceLocation stillTexture, ResourceLocation flowingTexture, @Nullable ResourceLocation overlayTexture, int tint) {
		super(stillTexture, flowingTexture, overlayTexture, tint);
	}

	@Override
	public TextureAtlasSprite[] getFluidSprites(@Nullable BlockAndTintGetter view, @Nullable BlockPos pos, FluidState state) {
		if (!this.resolved) {
			this.tryResolveSprites();
		}
		if (!this.resolved) {
			this.sprites[0] = placeholder(this.stillTexture);
			this.sprites[1] = placeholder(this.flowingTexture);
			if (this.sprites.length > 2 && this.overlayTexture != null) {
				this.sprites[2] = placeholder(this.overlayTexture);
			}
		}
		return this.sprites;
	}

	@Override
	public void reloadTextures(TextureAtlas atlas) {
		this.resolved = false;
		super.reloadTextures(atlas);
		if (this.sprites[0] != null
				&& this.sprites[1] != null
				&& this.stillTexture.equals(this.sprites[0].contents().name())
				&& this.flowingTexture.equals(this.sprites[1].contents().name())) {
			this.resolved = true;
		}
	}

	private void tryResolveSprites() {
		try {
			Minecraft minecraft = Minecraft.getInstance();
			if (minecraft == null) {
				return;
			}
			TextureAtlas atlas = (TextureAtlas) minecraft.getTextureManager().getTexture(InventoryMenu.BLOCK_ATLAS);
			if (atlas != null) {
				this.reloadTextures(atlas);
			}
		} catch (Throwable ignored) {
		}
	}

	private static TextureAtlasSprite placeholder(ResourceLocation texture) {
		return PLACEHOLDERS.computeIfAbsent(texture, LazyFluidRenderHandler::createPlaceholder);
	}

	private static TextureAtlasSprite createPlaceholder(ResourceLocation texture) {
		NativeImage image = new NativeImage(16, 16, false);
		SpriteContents contents = new SpriteContents(texture, new FrameSize(16, 16), image, ResourceMetadata.EMPTY);
		return new PlaceholderSprite(contents);
	}

	private static final class PlaceholderSprite extends TextureAtlasSprite {
		private PlaceholderSprite(SpriteContents contents) {
			super(InventoryMenu.BLOCK_ATLAS, contents, 16, 16, 0, 0);
		}

		@Override public float getU0() { return 0.0F; }
		@Override public float getU1() { return 0.0F; }
		@Override public float getV0() { return 0.0F; }
		@Override public float getV1() { return 0.0F; }
	}
}
