package com.simibubi.create.content.kinetics.chainConveyor;

import java.util.Collection;
import java.util.HashSet;
import java.util.UUID;

import com.simibubi.create.foundation.networking.SimplePacketBase;
import com.tterrag.registrate.fabric.EnvExecutor;

import net.fabricmc.api.EnvType;
import net.minecraft.network.RegistryFriendlyByteBuf;

public class ClientboundChainConveyorRidingPacket extends SimplePacketBase {

	private final Collection<UUID> uuids;

	public ClientboundChainConveyorRidingPacket(Collection<UUID> uuids) {
		this.uuids = uuids;
	}

	public ClientboundChainConveyorRidingPacket(RegistryFriendlyByteBuf buffer) {
		int size = buffer.readVarInt();
		this.uuids = new HashSet<>(size);
		for (int i = 0; i < size; i++) {
			uuids.add(buffer.readUUID());
		}
	}

	@Override
	public void write(RegistryFriendlyByteBuf buffer) {
		buffer.writeVarInt(uuids.size());
		for (UUID uuid : uuids) {
			buffer.writeUUID(uuid);
		}
	}

	@Override
	public boolean handle(Context context) {
		context.enqueueWork(() -> EnvExecutor.runWhenOn(EnvType.CLIENT, () -> () -> ClientboundChainConveyorPacketHandlerClient.handle(uuids)));
		return true;
	}
}
