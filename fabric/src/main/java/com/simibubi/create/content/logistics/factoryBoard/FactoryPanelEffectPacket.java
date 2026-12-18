package com.simibubi.create.content.logistics.factoryBoard;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.networking.SimplePacketBase;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.state.BlockState;

public class FactoryPanelEffectPacket extends SimplePacketBase {
	public static final StreamCodec<ByteBuf, FactoryPanelEffectPacket> STREAM_CODEC = StreamCodec.composite(
		FactoryPanelPosition.STREAM_CODEC, FactoryPanelEffectPacket::fromPos,
		FactoryPanelPosition.STREAM_CODEC, FactoryPanelEffectPacket::toPos,
		ByteBufCodecs.BOOL, FactoryPanelEffectPacket::success,
		FactoryPanelEffectPacket::new
	);

	private final FactoryPanelPosition fromPos;
	private final FactoryPanelPosition toPos;
	private final boolean success;

	public FactoryPanelEffectPacket(FactoryPanelPosition fromPos, FactoryPanelPosition toPos, boolean success) {
		this.fromPos = fromPos;
		this.toPos = toPos;
		this.success = success;
	}

	public FactoryPanelPosition fromPos() {
		return fromPos;
	}

	public FactoryPanelPosition toPos() {
		return toPos;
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
			ClientLevel level = Minecraft.getInstance().level;
			if (level == null)
				return;
			BlockState blockState = level.getBlockState(fromPos.pos());
			if (!AllBlocks.FACTORY_GAUGE.has(blockState))
				return;
			FactoryPanelBehaviour panelBehaviour = FactoryPanelBehaviour.at(level, toPos);
			if (panelBehaviour != null) {
				panelBehaviour.bulb.setValue(1);
				FactoryPanelConnection connection = panelBehaviour.targetedBy.get(fromPos);
				if (connection != null)
					connection.success = success;
			}
		});
		return true;
	}
}
