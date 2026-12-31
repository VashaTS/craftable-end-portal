package net.vsh33.craftableendportal.block;

import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.vsh33.craftableendportal.CraftableEndPortal;

public final class ModBlocks {
	public static final Block CRAFTED_END_PORTAL_FRAME = register(
		"crafted_end_portal_frame",
		CraftedEndPortalFrameBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_GREEN)
			.instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.BASEDRUM)
			.sound(BlockSoundSets.GLASS)
			.lightLevel(state -> 1)
			.strength(40.0F, 1200.0F)
			.requiresCorrectToolForDrops()
			.pushReaction(PushReaction.PUSH_PULL),
		true
	);

	public static final Block CRAFTED_END_PORTAL = register(
		"crafted_end_portal",
		CraftedEndPortalBlock::new,
		BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_BLACK)
			.noCollision()
			.noOcclusion()
			.replaceable()
			.lightLevel(state -> 15)
			.strength(-1.0F, 3600000.0F)
			.noLootTable()
			.pushReaction(PushReaction.IMMOVEABLE),
		false
	);

	private static Block register(
		String name,
		Function<BlockBehaviour.Properties, Block> blockFactory,
		BlockBehaviour.Properties properties,
		boolean shouldRegisterItem
	) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, CraftableEndPortal.id(name));
		Block block = blockFactory.apply(properties.setId(blockKey));

		if (shouldRegisterItem) {
			ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, CraftableEndPortal.id(name));
			BlockItem blockItem = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
			Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);
		}

		return Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
	}

	public static void initialize() {
	}

	private ModBlocks() {
	}
}
