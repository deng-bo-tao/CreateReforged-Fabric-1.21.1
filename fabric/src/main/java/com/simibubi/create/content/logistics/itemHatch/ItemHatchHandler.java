package com.simibubi.create.content.logistics.itemHatch;

import com.simibubi.create.AllBlocks;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class ItemHatchHandler {
	public static InteractionResult useOnItemHatchIgnoresSneak(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
		if (AllBlocks.ITEM_HATCH.has(level.getBlockState(hitResult.getBlockPos())))
			return InteractionResult.SUCCESS;
		return InteractionResult.PASS;
	}
}
