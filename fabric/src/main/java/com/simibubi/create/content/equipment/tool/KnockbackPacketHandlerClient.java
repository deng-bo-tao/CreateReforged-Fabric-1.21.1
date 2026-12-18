package com.simibubi.create.content.equipment.tool;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class KnockbackPacketHandlerClient {
	public static void handle(float yRot, float strength) {
		if (Minecraft.getInstance().player != null) {
			CardboardSwordItem.knockback(Minecraft.getInstance().player, strength, yRot);
		}
	}
}
