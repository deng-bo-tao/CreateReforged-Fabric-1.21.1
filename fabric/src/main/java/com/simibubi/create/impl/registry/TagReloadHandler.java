package com.simibubi.create.impl.registry;

public class TagReloadHandler {
	public static void register(Runnable invalidate) {
		// The fork does not hook Fabric tag reloading here; registry providers stay valid.
	}
}
