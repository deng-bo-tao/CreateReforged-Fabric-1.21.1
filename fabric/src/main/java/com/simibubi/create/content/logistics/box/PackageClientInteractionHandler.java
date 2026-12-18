package com.simibubi.create.content.logistics.box;

import com.simibubi.create.foundation.mixin.accessor.MinecraftAccessor;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

@Environment(EnvType.CLIENT)
public class PackageClientInteractionHandler {

	// In vanilla, punching an entity doesnt reset the attack timer. This leads to
	// accidentally breaking blocks behind an armorstand or package when punching it
	// in creative mode

	public static void init() {
		AttackEntityCallback.EVENT.register((player, level, hand, target, hitResult) -> {
			if (!level.isClientSide())
				return InteractionResult.PASS;
			Minecraft mc = Minecraft.getInstance();
			if (player != mc.player)
				return InteractionResult.PASS;
			if (!(target instanceof PackageEntity))
				return InteractionResult.PASS;
			((MinecraftAccessor) mc).create$setMissTime(10);
			return InteractionResult.PASS;
		});
	}

}
