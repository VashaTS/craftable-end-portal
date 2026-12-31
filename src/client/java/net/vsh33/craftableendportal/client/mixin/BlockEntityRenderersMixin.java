package net.vsh33.craftableendportal.client.mixin;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.WritableRegistry;
import net.vsh33.craftableendportal.block.entity.ModBlockEntities;
import net.vsh33.craftableendportal.client.render.CraftedEndPortalRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderers.class)
public class BlockEntityRenderersMixin {
	@Inject(method = "bootstrap", at = @At("TAIL"))
	private static void craftableendportal$registerPortalRenderer(
		WritableRegistry<BlockEntityRendererProvider<?, ?>> registry,
		CallbackInfo ci
	) {
		BlockEntityRenderers.register(registry, ModBlockEntities.CRAFTED_END_PORTAL, context -> new CraftedEndPortalRenderer());
	}
}
