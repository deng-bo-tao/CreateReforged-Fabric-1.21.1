package com.simibubi.create.content.equipment.tool;

import com.simibubi.create.foundation.networking.SimplePacketBase;
import com.tterrag.registrate.fabric.EnvExecutor;

import net.fabricmc.api.EnvType;
import net.minecraft.network.RegistryFriendlyByteBuf;

public class KnockbackPacket extends SimplePacketBase {

	private final float yRot;
	private final float strength;

	public KnockbackPacket(float yRot, float strength) {
		this.yRot = yRot;
		this.strength = strength;
	}

	public KnockbackPacket(RegistryFriendlyByteBuf buffer) {
		this.yRot = buffer.readFloat();
		this.strength = buffer.readFloat();
	}

	@Override
	public void write(RegistryFriendlyByteBuf buffer) {
		buffer.writeFloat(yRot);
		buffer.writeFloat(strength);
	}

	@Override
	public boolean handle(Context context) {
		context.enqueueWork(() -> EnvExecutor.runWhenOn(EnvType.CLIENT, () -> () -> KnockbackPacketHandlerClient.handle(yRot, strength)));
		return true;
	}

}
