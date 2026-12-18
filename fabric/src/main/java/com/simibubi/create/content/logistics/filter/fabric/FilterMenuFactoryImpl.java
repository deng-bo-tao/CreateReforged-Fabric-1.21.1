package com.simibubi.create.content.logistics.filter.fabric;

import com.simibubi.create.content.logistics.filter.AttributeFilterMenu;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.content.logistics.filter.FilterMenu;
import io.github.fabricators_of_create.porting_lib_ufo.util.NetworkHooks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class FilterMenuFactoryImpl {

	public static AbstractContainerMenu createFilterMenu(int id, Inventory inv, Player player) {
		return FilterMenu.create(id, inv, player.getMainHandItem());
	}

	public static AbstractContainerMenu createAttributeFilterMenu(int id, Inventory inv, Player player) {
		return AttributeFilterMenu.create(id, inv, player.getMainHandItem());
	}

	public static AbstractContainerMenu createPackageFilterMenu(int id, Inventory inv, Player player) {
		return null;
	}

	public static void openFilterMenu(ServerPlayer player, FilterItem filterItem, ItemStack heldItem) {
		NetworkHooks.openScreen(player, filterItem, buf -> {
			ItemStack.STREAM_CODEC.encode(buf, heldItem);
		});
	}
}
