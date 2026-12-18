package com.simibubi.create.content.kinetics.chainConveyor;

import java.util.Collection;
import java.util.UUID;

import com.simibubi.create.foundation.render.PlayerSkyhookRenderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ClientboundChainConveyorPacketHandlerClient {
	public static void handle(Collection<UUID> uuids) {
		PlayerSkyhookRenderer.updatePlayerList(uuids);
	}
}
