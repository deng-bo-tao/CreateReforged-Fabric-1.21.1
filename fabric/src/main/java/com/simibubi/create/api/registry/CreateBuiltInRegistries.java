package com.simibubi.create.api.registry;

import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType;
import com.simibubi.create.content.logistics.packagePort.PackagePortTargetType;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/**
 * Static registries added by Create (fabric).
 *
 * @see CreateRegistries
 */
public class CreateBuiltInRegistries {
	public static final Registry<ItemAttributeType> ITEM_ATTRIBUTE_TYPE = simple(CreateRegistries.ITEM_ATTRIBUTE_TYPE);
	public static final Registry<PackagePortTargetType> PACKAGE_PORT_TARGET_TYPE = simple(CreateRegistries.PACKAGE_PORT_TARGET_TYPE);

	private static <T> Registry<T> simple(ResourceKey<Registry<T>> key) {
		return register(key, false, () -> {});
	}

	private static <T> Registry<T> register(ResourceKey<Registry<T>> key, boolean hasIntrusiveHolders, Runnable onBakeCallback) {
		return com.simibubi.create.api.registry.fabric.CreateRegistryHelperImpl.register(key, hasIntrusiveHolders, onBakeCallback);
	}

	private CreateBuiltInRegistries() {
		throw new AssertionError("This class should not be instantiated");
	}
}
