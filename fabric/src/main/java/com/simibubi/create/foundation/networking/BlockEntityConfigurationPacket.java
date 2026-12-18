package com.simibubi.create.foundation.networking;

import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.utility.AdventureUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class BlockEntityConfigurationPacket<BE extends SyncedBlockEntity> extends SimplePacketBase {

	protected BlockPos pos;

	public BlockEntityConfigurationPacket(RegistryFriendlyByteBuf buffer) {
		pos = buffer.readBlockPos();
		readSettings(buffer);
	}

	public BlockEntityConfigurationPacket(BlockPos pos) {
		this.pos = pos;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void write(RegistryFriendlyByteBuf buffer) {
		// Packets ported from 6.0.10.4 carry a standard StreamCodec instead of writeSettings.
		try {
			java.lang.reflect.Field field = getClass().getDeclaredField("STREAM_CODEC");
			StreamCodec<RegistryFriendlyByteBuf, Object> codec =
				(StreamCodec<RegistryFriendlyByteBuf, Object>) field.get(null);
			codec.encode(buffer, this);
			return;
		} catch (NoSuchFieldException ignored) {
			// Existing fork packet: use the original buffer protocol.
		} catch (IllegalAccessException e) {
			throw new RuntimeException(e);
		}
		buffer.writeBlockPos(pos);
		writeSettings(buffer);
	}

	@SuppressWarnings("unchecked")
	@Override
	public boolean handle(Context context) {
		context.enqueueWork(() -> {
			ServerPlayer player = context.getSender();
			if (player == null || player.isSpectator() || AdventureUtil.isAdventure(player))
				return;
			Level world = player.level();
			if (world == null || !world.isLoaded(pos))
				return;
			if (!player.canInteractWithBlock(pos, maxRange()))
				return;
			BlockEntity blockEntity = world.getBlockEntity(pos);
			if (blockEntity instanceof SyncedBlockEntity) {
				applySettings(player, (BE) blockEntity);
				if (!causeUpdate())
					return;
				((SyncedBlockEntity) blockEntity).sendData();
				blockEntity.setChanged();
			}
		});
		return true;
	}

	protected int maxRange() {
		return 20;
	}

	protected void writeSettings(RegistryFriendlyByteBuf buffer) {
	}

	protected void readSettings(RegistryFriendlyByteBuf buffer) {
	}

	protected void applySettings(ServerPlayer player, BE be) {
		applySettings(be);
	}

	protected boolean causeUpdate() {
		return true;
	}

	protected void applySettings(BE be) {
	}

}
