package net.vsh33.craftableendportal;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.block.v1.FluidFlowEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.vsh33.craftableendportal.block.ModBlocks;
import net.vsh33.craftableendportal.block.entity.ModBlockEntities;
import net.vsh33.craftableendportal.component.ModComponents;
import net.vsh33.craftableendportal.config.CraftableEndPortalConfig;
import net.vsh33.craftableendportal.item.ModCreativeTabs;
import net.vsh33.craftableendportal.item.ModItems;
import net.vsh33.craftableendportal.portal.PortalManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CraftableEndPortal implements ModInitializer {
	public static final String MOD_ID = "craftableendportal";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		CraftableEndPortalConfig.load();
		ModComponents.initialize();
		ModBlocks.initialize();
		ModItems.initialize();
		ModBlockEntities.initialize();
		ModCreativeTabs.initialize();

		FluidFlowEvents.ALLOW.register((fluid, level, position) -> {
			if (level instanceof ServerLevel serverLevel && fluid.is(FluidTags.LAVA) && fluid.isSource()) {
				serverLevel.getServer().execute(() -> PortalManager.tryActivate(serverLevel, position.immutable()));
			}
			return true;
		});

		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			if (!level.isClientSide() && player.getItemInHand(hand).is(Items.LAVA_BUCKET) && level instanceof ServerLevel serverLevel) {
				BlockPos placePos = hitResult.getBlockPos().relative(hitResult.getDirection());
				serverLevel.getServer().execute(() -> {
					PortalManager.tryActivate(serverLevel, placePos);
					PortalManager.tryActivate(serverLevel, hitResult.getBlockPos());
				});
			}
			return InteractionResult.PASS;
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> PortalManager.tickWaves());

		LOGGER.info("Craftable End Portal loaded");
	}
}
