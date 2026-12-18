package com.simibubi.create.content.logistics.box;

import com.simibubi.create.foundation.networking.SimplePacketBase;
import com.tterrag.registrate.fabric.EnvExecutor;

import net.fabricmc.api.EnvType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class PackageDestroyPacket extends SimplePacketBase {
	private final Vec3 location;
	private final ItemStack box;

	public PackageDestroyPacket(Vec3 location, ItemStack box) {
		this.location = location;
		this.box = box;
	}

	public PackageDestroyPacket(RegistryFriendlyByteBuf buffer) {
		this.location = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
		this.box = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
	}

	@Override
	public void write(RegistryFriendlyByteBuf buffer) {
		buffer.writeDouble(location.x);
		buffer.writeDouble(location.y);
		buffer.writeDouble(location.z);
		ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, box);
	}

	@Override
	public boolean handle(Context context) {
		context.enqueueWork(() -> EnvExecutor.runWhenOn(EnvType.CLIENT, () -> () -> PackageDestroyPacketHandlerClient.handle(location, box)));
		return true;
	}
}
