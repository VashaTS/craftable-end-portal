package net.vsh33.craftableendportal.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.vsh33.craftableendportal.portal.PortalManager;

/**
 * Crafted End portal frame. Always looks filled, because the Eye of Ender is in the recipe.
 * Placement matches a piston: FACING is the opposite of the player's nearest look direction,
 * so the eye face points toward the player.
 */
public class CraftedEndPortalFrameBlock extends DirectionalBlock {
	private static final VoxelShape SHAPE_UP = Shapes.or(Block.column(16.0, 0.0, 13.0), Block.column(8.0, 13.0, 16.0));
	private static final VoxelShape SHAPE_DOWN = Shapes.or(Block.column(16.0, 3.0, 16.0), Block.column(8.0, 0.0, 3.0));
	private static final VoxelShape SHAPE_NORTH = Shapes.or(Block.box(0.0, 0.0, 3.0, 16.0, 16.0, 16.0), Block.box(4.0, 4.0, 0.0, 12.0, 12.0, 3.0));
	private static final VoxelShape SHAPE_SOUTH = Shapes.or(Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 13.0), Block.box(4.0, 4.0, 13.0, 12.0, 12.0, 16.0));
	private static final VoxelShape SHAPE_WEST = Shapes.or(Block.box(3.0, 0.0, 0.0, 16.0, 16.0, 16.0), Block.box(0.0, 4.0, 4.0, 3.0, 12.0, 12.0));
	private static final VoxelShape SHAPE_EAST = Shapes.or(Block.box(0.0, 0.0, 0.0, 13.0, 16.0, 16.0), Block.box(13.0, 4.0, 4.0, 16.0, 12.0, 12.0));

	public static final MapCodec<CraftedEndPortalFrameBlock> CODEC = simpleCodec(CraftedEndPortalFrameBlock::new);

	public CraftedEndPortalFrameBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
	}

	@Override
	protected MapCodec<? extends DirectionalBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return switch (state.getValue(FACING)) {
			case UP -> SHAPE_UP;
			case DOWN -> SHAPE_DOWN;
			case NORTH -> SHAPE_NORTH;
			case SOUTH -> SHAPE_SOUTH;
			case WEST -> SHAPE_WEST;
			case EAST -> SHAPE_EAST;
		};
	}

	@Override
	protected boolean useShapeForLightOcclusion(BlockState state) {
		return true;
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
			PortalManager.tryActivateNear(serverLevel, pos);
		}
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		PortalManager.deactivateNear(level, pos);
		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
	}

	@Override
	protected boolean isPathfindable(BlockState state, PathComputationType type) {
		return false;
	}
}
