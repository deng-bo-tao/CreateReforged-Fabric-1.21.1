package com.simibubi.create.content.logistics.packagerLink;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.simibubi.create.foundation.networking.SimplePacketBase;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class WiFiEffectPacket extends SimplePacketBase {
	public static final StreamCodec<ByteBuf, WiFiEffectPacket> STREAM_CODEC = BlockPos.STREAM_CODEC
		.map(WiFiEffectPacket::new, WiFiEffectPacket::pos);

	private final BlockPos pos;

	public WiFiEffectPacket(BlockPos pos) {
		this.pos = pos;
	}

	public BlockPos pos() {
		return pos;
	}

	@Override
	public void write(RegistryFriendlyByteBuf buffer) {
		STREAM_CODEC.encode(buffer, this);
	}

	@Override
	public boolean handle(Context context) {
		context.enqueueWork(() -> {
			if (Minecraft.getInstance().level == null)
				return;
			BlockEntity blockEntity = Minecraft.getInstance().level.getBlockEntity(pos);
			if (blockEntity instanceof PackagerLinkBlockEntity plbe)
				plbe.playEffect();
			if (blockEntity instanceof StockTickerBlockEntity stbe)
				stbe.playEffect();
		});
		return true;
	}

	public static void send(Level level, BlockPos pos) {
		if (level instanceof ServerLevel serverLevel)
			AllPackets.sendToClientsAround(serverLevel, pos, 32, new WiFiEffectPacket(pos));
	}
}
