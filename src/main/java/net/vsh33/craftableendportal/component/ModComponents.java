package net.vsh33.craftableendportal.component;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.vsh33.craftableendportal.CraftableEndPortal;

public final class ModComponents {
	public static final DataComponentType<SavedEndLocation> SAVED_END_LOCATION = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE,
		CraftableEndPortal.id("saved_end_location"),
		DataComponentType.<SavedEndLocation>builder()
			.persistent(SavedEndLocation.CODEC)
			.networkSynchronized(SavedEndLocation.STREAM_CODEC)
			.build()
	);

	private ModComponents() {
	}

	public static void initialize() {
	}
}
