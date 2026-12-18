package com.simibubi.create.content.trains.station;

import com.simibubi.create.foundation.item.SmartInventory;

/**
 * Fabric-side compatibility implementation of a station package port.
 * The full train-mail transfer logic is not required for the block-side API used here.
 */
public class GlobalPackagePort {
	public String address = "";
	public io.github.fabricators_of_create.porting_lib_ufo.transfer.item.ItemStackHandler offlineBuffer = new io.github.fabricators_of_create.porting_lib_ufo.transfer.item.ItemStackHandler(18);
	public boolean primed = false;

	public void restoreOfflineBuffer(SmartInventory inventory) {
	}

	public void saveOfflineBuffer(SmartInventory inventory) {
	}
}
