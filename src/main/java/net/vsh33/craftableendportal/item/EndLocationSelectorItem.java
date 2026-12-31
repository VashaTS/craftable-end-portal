package net.vsh33.craftableendportal.item;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.vsh33.craftableendportal.block.ModBlocks;
import net.vsh33.craftableendportal.component.ModComponents;
import net.vsh33.craftableendportal.component.SavedEndLocation;
import net.vsh33.craftableendportal.portal.PortalManager;

public class EndLocationSelectorItem extends Item {
	public EndLocationSelectorItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		return saveOrFail(level, player, player.getItemInHand(hand));
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		Player player = context.getPlayer();
		if (player == null) {
			return InteractionResult.PASS;
		}
		ItemStack stack = context.getItemInHand();
		BlockPos clicked = context.getClickedPos();
		BlockState state = level.getBlockState(clicked);
		if (state.is(ModBlocks.CRAFTED_END_PORTAL)) {
			SavedEndLocation saved = stack.get(ModComponents.SAVED_END_LOCATION);
			if (saved == null) {
				if (!level.isClientSide()) {
					player.sendOverlayMessage(Component.translatable("message.craftableendportal.no_location"));
				}
				return InteractionResult.SUCCESS;
			}
			if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
				PortalManager.retarget(serverLevel, clicked, player, saved.pos());
			}
			return InteractionResult.SUCCESS;
		}
		return saveOrFail(level, player, stack);
	}

	private static InteractionResult saveOrFail(Level level, Player player, ItemStack stack) {
		if (level.dimension() != Level.END) {
			if (!level.isClientSide()) {
				player.sendOverlayMessage(Component.translatable("message.craftableendportal.only_end"));
			}
			return InteractionResult.SUCCESS;
		}
		BlockPos pos = player.blockPosition();
		if (!level.isClientSide()) {
			stack.set(ModComponents.SAVED_END_LOCATION, new SavedEndLocation(pos));
			player.sendOverlayMessage(Component.translatable("message.craftableendportal.saved", pos.getX(), pos.getY(), pos.getZ()));
			level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.4F);
			if (level instanceof ServerLevel serverLevel) {
				serverLevel.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 12, 0.3, 0.4, 0.3, 0.02);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void appendHoverText(
		ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag
	) {
		SavedEndLocation saved = itemStack.get(ModComponents.SAVED_END_LOCATION);
		if (saved == null) {
			builder.accept(Component.translatable("item.craftableendportal.end_location_selector.none"));
		} else {
			BlockPos pos = saved.pos();
			builder.accept(Component.translatable("item.craftableendportal.end_location_selector.saved", pos.getX(), pos.getY(), pos.getZ()));
		}
	}
}
