package net.vsh33.craftableendportal.block.entity;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.vsh33.craftableendportal.CraftableEndPortal;
import net.vsh33.craftableendportal.block.ModBlocks;

public final class ModBlockEntities {
	public static final BlockEntityType<CraftedEndPortalBlockEntity> CRAFTED_END_PORTAL = Registry.register(
		BuiltInRegistries.BLOCK_ENTITY_TYPE,
		CraftableEndPortal.id("crafted_end_portal"),
		new BlockEntityType<>(CraftedEndPortalBlockEntity::new, java.util.Set.of(ModBlocks.CRAFTED_END_PORTAL))
	);

	private ModBlockEntities() {
	}

	public static void initialize() {
	}
}
