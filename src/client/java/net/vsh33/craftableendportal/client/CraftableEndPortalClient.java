package net.vsh33.craftableendportal.client;

import net.fabricmc.api.ClientModInitializer;
import net.vsh33.craftableendportal.client.book.GuideBookScreen;
import net.vsh33.craftableendportal.item.GuideBookScreens;

public class CraftableEndPortalClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Block entity renderers are registered from the client mixin during
		// BlockEntityRenderers.bootstrap, before the client registry freezes.

		// The guide book item opens the illustrated guidebook screen.
		GuideBookScreens.setOpener(() -> {
			net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
			minecraft.gui.setScreen(new GuideBookScreen());
		});
	}
}
