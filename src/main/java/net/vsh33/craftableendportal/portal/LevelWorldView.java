package net.vsh33.craftableendportal.portal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.vsh33.craftableendportal.block.CraftedEndPortalFrameBlock;
import net.vsh33.craftableendportal.block.ModBlocks;

public final class LevelWorldView implements PortalDetector.WorldView {
	private final Level level;
	private final boolean allowPortalBlocks;

	public LevelWorldView(Level level, boolean allowPortalBlocks) {
		this.level = level;
		this.allowPortalBlocks = allowPortalBlocks;
	}

	@Override
	public boolean isFrame(int x, int y, int z) {
		return level.getBlockState(new BlockPos(x, y, z)).is(ModBlocks.CRAFTED_END_PORTAL_FRAME);
	}

	@Override
	public PortalDetector.Facing facing(int x, int y, int z) {
		BlockState state = level.getBlockState(new BlockPos(x, y, z));
		if (!(state.getBlock() instanceof CraftedEndPortalFrameBlock)) {
			return null;
		}
		Direction direction = state.getValue(CraftedEndPortalFrameBlock.FACING);
		return PortalDetector.Facing.valueOf(direction.name());
	}

	@Override
	public boolean isInteriorFill(int x, int y, int z) {
		BlockPos pos = new BlockPos(x, y, z);
		BlockState state = level.getBlockState(pos);
		if (state.isAir() || state.getFluidState().is(FluidTags.LAVA)) {
			return true;
		}
		return allowPortalBlocks && state.is(ModBlocks.CRAFTED_END_PORTAL);
	}
}
