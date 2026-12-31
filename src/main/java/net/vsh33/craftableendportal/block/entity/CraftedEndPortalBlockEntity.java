package net.vsh33.craftableendportal.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.vsh33.craftableendportal.block.CraftedEndPortalBlock;
import org.jspecify.annotations.Nullable;

public class CraftedEndPortalBlockEntity extends BlockEntity {
	private BlockPos min = BlockPos.ZERO;
	private BlockPos max = BlockPos.ZERO;
	private @Nullable BlockPos destination;

	public CraftedEndPortalBlockEntity(BlockPos worldPosition, BlockState blockState) {
		super(ModBlockEntities.CRAFTED_END_PORTAL, worldPosition, blockState);
	}

	public void setBounds(BlockPos min, BlockPos max) {
		this.min = min.immutable();
		this.max = max.immutable();
		this.setChanged();
	}

	public BlockPos min() {
		return min;
	}

	public BlockPos max() {
		return max;
	}

	public @Nullable BlockPos destination() {
		return destination;
	}

	public void setDestination(@Nullable BlockPos destination) {
		this.destination = destination == null ? null : destination.immutable();
		this.setChanged();
	}

	public boolean shouldRenderFace(Direction direction) {
		Direction.Axis axis = this.getBlockState().getValue(CraftedEndPortalBlock.AXIS);
		return direction.getAxis() == axis;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.store("min", BlockPos.CODEC, min);
		output.store("max", BlockPos.CODEC, max);
		output.storeNullable("destination", BlockPos.CODEC, destination);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.min = input.read("min", BlockPos.CODEC).orElse(BlockPos.ZERO);
		this.max = input.read("max", BlockPos.CODEC).orElse(BlockPos.ZERO);
		this.destination = input.read("destination", BlockPos.CODEC).orElse(null);
	}
}
