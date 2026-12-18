package com.simibubi.create.content.logistics.box;

import com.simibubi.create.foundation.utility.VecHelper;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class PackageDestroyPacketHandlerClient {
	public static void handle(Vec3 location, ItemStack box) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) return;
		Vec3 motion = VecHelper.offsetRandomly(Vec3.ZERO, level.getRandom(), .125f);
		Vec3 pos = location.add(motion.scale(4));
		level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, box), pos.x, pos.y,
			pos.z, motion.x, motion.y, motion.z);
	}
}
