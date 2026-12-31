package net.vsh33.craftableendportal.portal;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.EndPlatformFeature;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.vsh33.craftableendportal.block.entity.CraftedEndPortalBlockEntity;
import org.jspecify.annotations.Nullable;

public final class PortalTeleporter {
	private PortalTeleporter() {
	}

	public static @Nullable TeleportTransition destination(ServerLevel currentLevel, Entity entity, BlockPos portalEntryPos) {
		ServerLevel end = currentLevel.getServer().getLevel(Level.END);
		if (end == null) {
			return null;
		}

		BlockPos custom = customDestination(currentLevel, portalEntryPos);
		if (custom != null) {
			if (!isSafe(end, custom)) {
				PortalManager.deactivateFromPortal(currentLevel, portalEntryPos);
				if (entity instanceof ServerPlayer player) {
					player.sendOverlayMessage(Component.translatable("message.craftableendportal.unsafe"));
				}
				return null;
			}
			return new TeleportTransition(
				end,
				Vec3.atBottomCenterOf(custom),
				Vec3.ZERO,
				entity.getYRot(),
				entity.getXRot(),
				Relative.union(Relative.DELTA, Set.of()),
				TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)
			);
		}

		BlockPos spawnBlockPos = ServerLevel.END_SPAWN_POINT;
		Vec3 spawnPos = Vec3.atBottomCenterOf(spawnBlockPos);
		EndPlatformFeature.createEndPlatform(end, BlockPos.containing(spawnPos).below(), true);
		if (entity instanceof ServerPlayer) {
			spawnPos = spawnPos.subtract(0.0, 1.0, 0.0);
		}
		return new TeleportTransition(
			end,
			spawnPos,
			Vec3.ZERO,
			Direction.WEST.toYRot(),
			0.0F,
			Relative.union(Relative.DELTA, Set.of(Relative.X_ROT)),
			TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)
		);
	}

	private static @Nullable BlockPos customDestination(ServerLevel level, BlockPos portalEntryPos) {
		BlockEntity blockEntity = level.getBlockEntity(portalEntryPos);
		if (blockEntity instanceof CraftedEndPortalBlockEntity portal) {
			return portal.destination();
		}
		return null;
	}

	public static boolean isSafe(ServerLevel level, BlockPos dest) {
		BlockPos floorPos = dest.below();
		BlockState floor = level.getBlockState(floorPos);
		if (!floor.isFaceSturdy(level, floorPos, Direction.UP)) {
			return false;
		}
		return isFree(level, dest) && isFree(level, dest.above());
	}

	private static boolean isFree(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (state.isSuffocating(level, pos)) {
			return false;
		}
		return state.getCollisionShape(level, pos).isEmpty() || state.canBeReplaced();
	}
}
