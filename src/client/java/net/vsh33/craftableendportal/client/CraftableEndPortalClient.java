package net.vsh33.craftableendportal.client;

import net.fabricmc.api.ClientModInitializer;

public class CraftableEndPortalClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Block entity renderers are registered from the client mixin during
		// BlockEntityRenderers.bootstrap, before the client registry freezes.
	}
}
