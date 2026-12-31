package net.vsh33.craftableendportal.portal;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.vsh33.craftableendportal.block.CraftedEndPortalBlock;
import net.vsh33.craftableendportal.block.ModBlocks;
import net.vsh33.craftableendportal.block.entity.CraftedEndPortalBlockEntity;
import net.vsh33.craftableendportal.config.CraftableEndPortalConfig;

public final class PortalManager {
	private static final ThreadLocal<Boolean> DEACTIVATING = ThreadLocal.withInitial(() -> false);
	private static final List<Wave> WAVES = new ArrayList<>();

	private PortalManager() {
	}

	public static void tryActivateNear(ServerLevel level, BlockPos origin) {
		int range = CraftableEndPortalConfig.maxPortalSize() + 2;
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dx = -range; dx <= range; dx++) {
			for (int dy = -range; dy <= range; dy++) {
				for (int dz = -range; dz <= range; dz++) {
					cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
					tryActivate(level, cursor.immutable());
				}
			}
		}
	}

	public static void tryActivate(ServerLevel level, BlockPos pos) {
		FluidState fluid = level.getFluidState(pos);
		if (!fluid.is(FluidTags.LAVA) || !fluid.isSource()) {
			return;
		}
		Optional<PortalDetector.PortalMatch> match = PortalDetector.find(
			new LevelWorldView(level, false),
			pos.getX(),
			pos.getY(),
			pos.getZ(),
			CraftableEndPortalConfig.maxPortalSize()
		);
		if (match.isEmpty()) {
			return;
		}
		light(level, match.get());
	}

	private static void light(ServerLevel level, PortalDetector.PortalMatch match) {
		boolean[] hasSource = {false};
		match.forEachInterior((x, y, z) -> {
			FluidState fluid = level.getFluidState(new BlockPos(x, y, z));
			if (fluid.is(FluidTags.LAVA) && fluid.isSource()) {
				hasSource[0] = true;
			}
		});
		if (!hasSource[0]) {
			return;
		}

		Direction.Axis axis = switch (match.plane()) {
			case HORIZONTAL -> Direction.Axis.Y;
			case VERTICAL_XY -> Direction.Axis.Z;
			case VERTICAL_ZY -> Direction.Axis.X;
		};
		BlockState portalState = ModBlocks.CRAFTED_END_PORTAL.defaultBlockState().setValue(CraftedEndPortalBlock.AXIS, axis);
		BlockPos min = new BlockPos(match.minX(), match.minY(), match.minZ());
		BlockPos max = new BlockPos(match.maxX(), match.maxY(), match.maxZ());
		match.forEachInterior((x, y, z) -> {
			BlockPos interior = new BlockPos(x, y, z);
			level.setBlock(interior, portalState, 3);
			BlockEntity blockEntity = level.getBlockEntity(interior);
			if (blockEntity instanceof CraftedEndPortalBlockEntity portal) {
				portal.setBounds(min, max);
			}
		});
		BlockPos soundPos = new BlockPos(
			(match.minX() + match.maxX()) / 2,
			(match.minY() + match.maxY()) / 2,
			(match.minZ() + match.maxZ()) / 2
		);
		level.playSound(null, soundPos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.0F, 1.0F);
	}

	public static void deactivateNear(ServerLevel level, BlockPos origin) {
		if (DEACTIVATING.get()) {
			return;
		}
		int range = CraftableEndPortalConfig.maxPortalSize() + 2;
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (int dx = -range; dx <= range; dx++) {
			for (int dy = -range; dy <= range; dy++) {
				for (int dz = -range; dz <= range; dz++) {
					cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
					if (level.getBlockState(cursor).is(ModBlocks.CRAFTED_END_PORTAL)) {
						deactivateFromPortal(level, cursor.immutable());
						return;
					}
				}
			}
		}
	}

	public static void deactivateFromPortal(ServerLevel level, BlockPos start) {
		if (DEACTIVATING.get()) {
			return;
		}
		Set<BlockPos> portalBlocks = new HashSet<>();
		BlockEntity startBe = level.getBlockEntity(start);
		if (startBe instanceof CraftedEndPortalBlockEntity portal && !portal.min().equals(BlockPos.ZERO)) {
			collectFromBounds(level, portal.min(), portal.max(), portalBlocks);
		}
		if (portalBlocks.isEmpty()) {
			floodPortal(level, start, portalBlocks);
			for (Direction direction : Direction.values()) {
				floodPortal(level, start.relative(direction), portalBlocks);
			}
		}
		if (portalBlocks.isEmpty() && !level.getBlockState(start).is(ModBlocks.CRAFTED_END_PORTAL)) {
			return;
		}
		DEACTIVATING.set(true);
		try {
			for (BlockPos pos : portalBlocks) {
				if (level.getBlockState(pos).is(ModBlocks.CRAFTED_END_PORTAL)) {
					level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
				}
			}
			if (level.getBlockState(start).is(ModBlocks.CRAFTED_END_PORTAL)) {
				level.setBlock(start, Blocks.AIR.defaultBlockState(), 3);
			}
		} finally {
			DEACTIVATING.set(false);
		}
	}

	private static void collectFromBounds(ServerLevel level, BlockPos min, BlockPos max, Set<BlockPos> out) {
		for (int x = min.getX(); x <= max.getX(); x++) {
			for (int y = min.getY(); y <= max.getY(); y++) {
				for (int z = min.getZ(); z <= max.getZ(); z++) {
					BlockPos pos = new BlockPos(x, y, z);
					if (level.getBlockState(pos).is(ModBlocks.CRAFTED_END_PORTAL)) {
						out.add(pos);
					}
				}
			}
		}
	}

	private static void floodPortal(ServerLevel level, BlockPos start, Set<BlockPos> out) {
		if (!level.getBlockState(start).is(ModBlocks.CRAFTED_END_PORTAL)) {
			return;
		}
		Queue<BlockPos> queue = new ArrayDeque<>();
		queue.add(start.immutable());
		while (!queue.isEmpty()) {
			BlockPos pos = queue.remove();
			if (!out.add(pos)) {
				continue;
			}
			for (Direction direction : Direction.values()) {
				BlockPos next = pos.relative(direction);
				if (level.getBlockState(next).is(ModBlocks.CRAFTED_END_PORTAL)) {
					queue.add(next);
				}
			}
		}
	}

	public static void retarget(ServerLevel level, BlockPos portalPos, Player player, BlockPos destination) {
		BlockEntity blockEntity = level.getBlockEntity(portalPos);
		if (!(blockEntity instanceof CraftedEndPortalBlockEntity portal)) {
			return;
		}
		Set<BlockPos> blocks = new HashSet<>();
		if (!portal.min().equals(BlockPos.ZERO)) {
			collectFromBounds(level, portal.min(), portal.max(), blocks);
		} else {
			floodPortal(level, portalPos, blocks);
		}
		for (BlockPos pos : blocks) {
			BlockEntity other = level.getBlockEntity(pos);
			if (other instanceof CraftedEndPortalBlockEntity crafted) {
				crafted.setDestination(destination);
			}
		}
		level.playSound(null, portalPos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1.0F, 1.2F);
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendOverlayMessage(Component.translatable(
				"message.craftableendportal.retargeted",
				destination.getX(),
				destination.getY(),
				destination.getZ()
			));
		}
		Vec3 from = player.getEyePosition().add(player.getLookAngle().scale(0.4));
		Vec3 to = Vec3.atCenterOf(portalPos);
		WAVES.add(new Wave(level, from, to, 0));
	}

	public static void tickWaves() {
		Iterator<Wave> iterator = WAVES.iterator();
		while (iterator.hasNext()) {
			Wave wave = iterator.next();
			wave.age++;
			spawnVortexSlice(wave);
			if (wave.age >= Wave.DURATION_TICKS) {
				iterator.remove();
			}
		}
	}

	private static void spawnVortexSlice(Wave wave) {
		Vec3 delta = wave.to.subtract(wave.from);
		Vec3 axis = delta.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 1.0, 0.0) : delta.normalize();
		Vec3 ortho = axis.cross(new Vec3(0.0, 1.0, 0.0));
		if (ortho.lengthSqr() < 1.0E-4) {
			ortho = axis.cross(new Vec3(1.0, 0.0, 0.0));
		}
		ortho = ortho.normalize();
		Vec3 ortho2 = axis.cross(ortho).normalize();

		double head = Math.min(1.0, wave.age / (double) Wave.DURATION_TICKS);
		DustParticleOptions green = new DustParticleOptions(0x33FF66, 1.15F);
		DustColorTransitionOptions sparkle = new DustColorTransitionOptions(0x33FF66, 0xB6FFD0, 0.9F);

		for (int trail = 0; trail < 4; trail++) {
			double t = head - trail * 0.06;
			if (t < 0.0) {
				continue;
			}
			Vec3 center = wave.from.lerp(wave.to, t);
			double radius = 0.08 + t * 1.22;
			double spin = t * Math.PI * 6.0 + wave.age * 0.55;
			for (int arm = 0; arm < 3; arm++) {
				double angle = spin + arm * (Math.PI * 2.0 / 3.0);
				Vec3 offset = ortho.scale(Math.cos(angle) * radius).add(ortho2.scale(Math.sin(angle) * radius));
				double x = center.x + offset.x;
				double y = center.y + offset.y;
				double z = center.z + offset.z;
				wave.level.sendParticles(green, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
				if (trail == 0 && arm == 0) {
					wave.level.sendParticles(sparkle, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
					wave.level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
				}
			}
		}
	}

	private static final class Wave {
		private static final int DURATION_TICKS = 14;
		private final ServerLevel level;
		private final Vec3 from;
		private final Vec3 to;
		private int age;

		private Wave(ServerLevel level, Vec3 from, Vec3 to, int age) {
			this.level = level;
			this.from = from;
			this.to = to;
			this.age = age;
		}
	}
}
