package net.vsh33.craftableendportal.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.EndPortalRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;
import net.vsh33.craftableendportal.block.CraftedEndPortalBlock;
import net.vsh33.craftableendportal.block.entity.CraftedEndPortalBlockEntity;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public class CraftedEndPortalRenderer implements BlockEntityRenderer<CraftedEndPortalBlockEntity, CraftedEndPortalRenderer.State> {
	private static final Vector3fc FROM = new Vector3f(0.0F, 0.0F, 0.0F);
	private static final Vector3fc TO = new Vector3f(1.0F, 1.0F, 1.0F);
	private static final Map<Direction, List<Vector3fc>> FACES = Util.makeEnumMap(
		Direction.class,
		direction -> {
			FaceInfo faceInfo = FaceInfo.fromFacing(direction);
			return List.of(
				faceInfo.getVertexInfo(0).select(FROM, TO),
				faceInfo.getVertexInfo(1).select(FROM, TO),
				faceInfo.getVertexInfo(2).select(FROM, TO),
				faceInfo.getVertexInfo(3).select(FROM, TO)
			);
		}
	);

	public static class State extends EndPortalRenderState {
		public Direction.Axis axis = Direction.Axis.Y;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(
		CraftedEndPortalBlockEntity blockEntity,
		State state,
		float partialTicks,
		Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
	) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		state.facesToShow.clear();
		state.axis = blockEntity.getBlockState().getValue(CraftedEndPortalBlock.AXIS);
		for (Direction direction : Direction.values()) {
			if (blockEntity.shouldRenderFace(direction)) {
				state.facesToShow.add(direction);
			}
		}
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		poseStack.pushPose();
		switch (state.axis) {
			case Y -> {
				poseStack.translate(0.0F, 0.375F, 0.0F);
				poseStack.scale(1.0F, 0.375F, 1.0F);
			}
			case X -> {
				poseStack.translate(0.375F, 0.0F, 0.0F);
				poseStack.scale(0.375F, 1.0F, 1.0F);
			}
			case Z -> {
				poseStack.translate(0.0F, 0.0F, 0.375F);
				poseStack.scale(1.0F, 1.0F, 0.375F);
			}
		}
		if (!state.facesToShow.isEmpty()) {
			submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.endPortal(), (pose, buffer) -> {
				for (Direction direction : state.facesToShow) {
					for (Vector3fc faceVertex : FACES.get(direction)) {
						buffer.addVertex(pose, faceVertex);
					}
				}
			});
		}
		poseStack.popPose();
	}
}
