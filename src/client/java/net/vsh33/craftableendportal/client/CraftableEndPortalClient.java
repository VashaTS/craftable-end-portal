package net.vsh33.craftableendportal.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.vsh33.craftableendportal.block.entity.ModBlockEntities;
import net.vsh33.craftableendportal.client.book.GuideBookScreen;
import net.vsh33.craftableendportal.client.render.CraftedEndPortalRenderer;
import net.vsh33.craftableendportal.item.GuideBookScreens;

public class CraftableEndPortalClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockEntityRendererRegistry.register(ModBlockEntities.CRAFTED_END_PORTAL, context -> new CraftedEndPortalRenderer());
		// The guide book item opens the illustrated guidebook screen.
		GuideBookScreens.setOpener(() -> {
			net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
			minecraft.gui.setScreen(new GuideBookScreen());
		});
	}
}
