package net.vsh33.craftableendportal.item;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.vsh33.craftableendportal.CraftableEndPortal;
import net.vsh33.craftableendportal.block.ModBlocks;

public final class ModCreativeTabs {
	public static final ResourceKey<CreativeModeTab> GROUP_KEY = ResourceKey.create(
		Registries.CREATIVE_MODE_TAB,
		CraftableEndPortal.id("craftableendportal_group")
	);

	public static final CreativeModeTab GROUP = FabricCreativeModeTab.builder()
		.icon(() -> new ItemStack(ModBlocks.CRAFTED_END_PORTAL_FRAME.asItem()))
		.title(Component.translatable("itemgroup.craftableendportal.craftableendportal_group"))
		.displayItems((params, output) -> {
			output.accept(ModBlocks.CRAFTED_END_PORTAL_FRAME.asItem());
			output.accept(ModItems.END_LOCATION_SELECTOR);
			output.accept(ModItems.GUIDE_BOOK);
		})
		.build();

	public static void initialize() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, GROUP_KEY, GROUP);
	}

	private ModCreativeTabs() {
	}
}
