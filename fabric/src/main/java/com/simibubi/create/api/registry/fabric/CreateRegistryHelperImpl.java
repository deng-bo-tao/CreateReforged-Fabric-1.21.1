package com.simibubi.create.api.registry.fabric;

import com.mojang.serialization.Lifecycle;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public class CreateRegistryHelperImpl {

	@SuppressWarnings("unchecked")
	public static <T> Registry<T> register(ResourceKey<Registry<T>> key, boolean hasIntrusiveHolders, Runnable onBakeCallback) {
		FabricRegistryBuilder<T, MappedRegistry<T>> builder;
		if (hasIntrusiveHolders) {
			MappedRegistry<T> registry = new MappedRegistry<>(key, Lifecycle.stable(), true);
			builder = FabricRegistryBuilder.from(registry);
		} else {
			builder = FabricRegistryBuilder.createSimple(key);
		}
		builder.attribute(RegistryAttribute.SYNCED);
		Registry<T> result = builder.buildAndRegister();
		if (onBakeCallback != null) {
			onBakeCallback.run();
		}
		return result;
	}
}
