package com.simibubi.create.content.logistics.redstoneRequester;

import com.simibubi.create.foundation.networking.SimplePacketBase;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class RedstoneRequesterEffectPacket extends SimplePacketBase {
	public static final StreamCodec<ByteBuf, RedstoneRequesterEffectPacket> STREAM_CODEC = StreamCodec.composite(
		BlockPos.STREAM_CODEC, RedstoneRequesterEffectPacket::pos,
		ByteBufCodecs.BOOL, RedstoneRequesterEffectPacket::success,
		RedstoneRequesterEffectPacket::new
	);

	private final BlockPos pos;
	private final boolean success;

	public RedstoneRequesterEffectPacket(BlockPos pos, boolean success) {
		this.pos = pos;
		this.success = success;
	}

	public BlockPos pos() {
		return pos;
	}

	public boolean success() {
		return success;
	}

	@Override
	public void write(RegistryFriendlyByteBuf buffer) {
		STREAM_CODEC.encode(buffer, this);
	}

	@Override
	public boolean handle(Context context) {
		context.enqueueWork(() -> {
			if (Minecraft.getInstance().level != null
				&& Minecraft.getInstance().level.getBlockEntity(pos) instanceof RedstoneRequesterBlockEntity plbe)
				plbe.playEffect(success);
		});
		return true;
	}
}
