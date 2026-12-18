package com.simibubi.create.content.kinetics.steamEngine;

import com.jozufozu.flywheel.api.MaterialManager;
import com.jozufozu.flywheel.api.instance.DynamicInstance;
import com.jozufozu.flywheel.backend.instancing.blockentity.BlockEntityInstance;
import com.jozufozu.flywheel.core.Materials;
import com.jozufozu.flywheel.core.materials.model.ModelData;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.utility.AngleHelper;

import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;

public class SteamEngineInstance extends BlockEntityInstance<SteamEngineBlockEntity> implements DynamicInstance {

	protected final ModelData piston;
	protected final ModelData linkage;
	protected final ModelData connector;

	public SteamEngineInstance(MaterialManager materialManager, SteamEngineBlockEntity blockEntity) {
		super(materialManager, blockEntity);

		piston = materialManager.defaultSolid()
				.material(Materials.TRANSFORMED)
				.getModel(AllPartialModels.ENGINE_PISTON, blockState)
				.createInstance();
		linkage = materialManager.defaultSolid()
				.material(Materials.TRANSFORMED)
				.getModel(AllPartialModels.ENGINE_LINKAGE, blockState)
				.createInstance();
		connector = materialManager.defaultSolid()
				.material(Materials.TRANSFORMED)
				.getModel(AllPartialModels.ENGINE_CONNECTOR, blockState)
				.createInstance();
	}

	@Override
	public void beginFrame() {
		Float angle = blockEntity.getTargetAngle();
		if (angle == null) {
			piston.setEmptyTransform();
			linkage.setEmptyTransform();
			connector.setEmptyTransform();
			return;
		}

		Direction facing = SteamEngineBlock.getFacing(blockState);
		Axis facingAxis = facing.getAxis();
		Axis axis = Axis.Y;

		PoweredShaftBlockEntity shaft = blockEntity.getShaft();
		if (shaft != null)
			axis = KineticBlockEntityRenderer.getRotationAxisOf(shaft);

		boolean roll90 = facingAxis.isHorizontal() && axis == Axis.Y || facingAxis.isVertical() && axis == Axis.Z;
		float piston = 0.375F * Mth.sin(angle) - Mth.sqrt(Mth.square(0.875F) - Mth.square(0.375F) * Mth.square(Mth.cos(angle)));
		float distance = Mth.sqrt(Mth.square(piston - 0.375F * Mth.sin(angle)));
		float angle2 = (float) Math.acos(distance / 0.875F) * (Mth.cos(angle) >= 0.0F ? 1.0F : -1.0F);

		transformed(this.piston, facing, roll90)
			.translate(0, piston + 1.25F, 0);

		transformed(linkage, facing, roll90)
			.centre()
			.translate(0, 1, 0)
			.unCentre()
			.translate(0, piston + 1.25F, 0)
			.translate(0, 0.25F, 0.5F)
			.rotateXRadians(angle2)
			.translate(0, -0.25F, -0.5F);

		transformed(connector, facing, roll90)
			.translate(0, 2, 0)
			.centre()
			.rotateXRadians(-(angle + 1.5707964F))
			.unCentre();
	}

	protected ModelData transformed(ModelData modelData, Direction facing, boolean roll90) {
		return modelData.loadIdentity()
			.translate(getInstancePosition())
			.centre()
			.rotateY(AngleHelper.horizontalAngle(facing))
			.rotateX(AngleHelper.verticalAngle(facing) + 90)
			.rotateY(roll90 ? -90 : 0)
			.unCentre();
	}

	@Override
	public void updateLight() {
		relight(pos, piston, linkage, connector);
	}

	@Override
	protected void remove() {
		piston.delete();
		linkage.delete();
		connector.delete();
	}

}
