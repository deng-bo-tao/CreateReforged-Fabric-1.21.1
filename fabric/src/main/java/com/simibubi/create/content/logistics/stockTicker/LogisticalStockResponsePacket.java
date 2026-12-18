package com.simibubi.create.content.logistics.stockTicker;

import java.util.List;

import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.foundation.networking.SimplePacketBase;

import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class LogisticalStockResponsePacket extends SimplePacketBase {
	public static final StreamCodec<RegistryFriendlyByteBuf, LogisticalStockResponsePacket> STREAM_CODEC = StreamCodec.composite(
		ByteBufCodecs.BOOL, LogisticalStockResponsePacket::lastPacket,
		BlockPos.STREAM_CODEC, LogisticalStockResponsePacket::pos,
		CatnipStreamCodecBuilders.list(BigItemStack.STREAM_CODEC), LogisticalStockResponsePacket::items,
		LogisticalStockResponsePacket::new
	);

	private final boolean lastPacket;
	private final BlockPos pos;
	private final List<BigItemStack> items;

	public LogisticalStockResponsePacket(boolean lastPacket, BlockPos pos, List<BigItemStack> items) {
		this.lastPacket = lastPacket;
		this.pos = pos;
		this.items = items;
	}

	public boolean lastPacket() {
		return lastPacket;
	}

	public BlockPos pos() {
		return pos;
	}

	public List<BigItemStack> items() {
		return items;
	}

	@Override
	public void write(RegistryFriendlyByteBuf buffer) {
		STREAM_CODEC.encode(buffer, this);
	}

	@Override
	public boolean handle(Context context) {
		context.enqueueWork(() -> {
			ClientLevel level = Minecraft.getInstance().level;
			if (level != null && level.getBlockEntity(pos) instanceof StockTickerBlockEntity stbe)
				stbe.receiveStockPacket(items, lastPacket);
		});
		return true;
	}
}
