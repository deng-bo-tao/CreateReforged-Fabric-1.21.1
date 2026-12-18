package com.simibubi.create.content.logistics.packagePort;

import com.simibubi.create.foundation.networking.SimplePacketBase;
import com.simibubi.create.infrastructure.config.AllConfigs;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public class PackagePortPlacementPacket extends SimplePacketBase {
	public static final StreamCodec<RegistryFriendlyByteBuf, PackagePortPlacementPacket> STREAM_CODEC = StreamCodec.composite(
		PackagePortTarget.STREAM_CODEC, PackagePortPlacementPacket::target,
		BlockPos.STREAM_CODEC, PackagePortPlacementPacket::pos,
		PackagePortPlacementPacket::new
	);

	private final PackagePortTarget target;
	private final BlockPos pos;

	public PackagePortPlacementPacket(PackagePortTarget target, BlockPos pos) {
		this.target = target;
		this.pos = pos;
	}

	public PackagePortTarget target() {
		return target;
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
			ServerPlayer player = context.getSender();
			if (player == null)
				return;
			Level world = player.level();
			if (world == null || !world.isLoaded(pos))
				return;
			BlockEntity blockEntity = world.getBlockEntity(pos);
			if (!(blockEntity instanceof PackagePortBlockEntity ppbe))
				return;
			if (!target.canSupport(ppbe))
				return;

			Vec3 targetLocation = target.getExactTargetLocation(ppbe, world, pos);
			if (targetLocation == Vec3.ZERO || !targetLocation.closerThan(Vec3.atBottomCenterOf(pos),
				AllConfigs.server().logistics.packagePortRange.get() + 2))
				return;

			target.setup(ppbe, world, pos);
			ppbe.target = target;
			ppbe.notifyUpdate();
			ppbe.use(player);
		});
		return true;
	}

	public static class ClientBoundRequest extends SimplePacketBase {
		public static final StreamCodec<ByteBuf, ClientBoundRequest> STREAM_CODEC = BlockPos.STREAM_CODEC
			.map(ClientBoundRequest::new, ClientBoundRequest::pos);

		private final BlockPos pos;

		public ClientBoundRequest(BlockPos pos) {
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
				ClientLevel level = Minecraft.getInstance().level;
				if (level != null)
					PackagePortTargetSelectionHandler.flushSettings(pos);
			});
			return true;
		}
	}
}
