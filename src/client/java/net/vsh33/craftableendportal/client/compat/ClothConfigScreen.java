package net.vsh33.craftableendportal.client.compat;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.vsh33.craftableendportal.config.CraftableEndPortalConfig;

public final class ClothConfigScreen {
	private ClothConfigScreen() {
	}

	public static Screen create(Screen parent) {
		ConfigBuilder builder = ConfigBuilder.create()
			.setParentScreen(parent)
			.setTitle(Component.translatable("config.craftableendportal.title"));
		ConfigCategory category = builder.getOrCreateCategory(Component.translatable("config.craftableendportal.category"));
		ConfigEntryBuilder entries = builder.entryBuilder();
		category.addEntry(entries.startIntSlider(
				Component.translatable("config.craftableendportal.max_portal_size"),
				CraftableEndPortalConfig.maxPortalSize(),
				1,
				10
			)
			.setDefaultValue(10)
			.setSaveConsumer(CraftableEndPortalConfig::setMaxPortalSize)
			.build());
		builder.setSavingRunnable(CraftableEndPortalConfig::save);
		return builder.build();
	}
}
