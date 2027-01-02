package net.vsh33.craftableendportal.item;

import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.vsh33.craftableendportal.CraftableEndPortal;

public final class ModItems {
	public static final Item END_LOCATION_SELECTOR = register(
		"end_location_selector",
		EndLocationSelectorItem::new,
		new Item.Properties().stacksTo(1)
	);

	/** Guide book: opens the illustrated Custom End Portals guidebook on right-click. */
	public static final Item GUIDE_BOOK = register(
		"guide_book",
		GuideBookItem::new,
		new Item.Properties().stacksTo(16)
	);

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, CraftableEndPortal.id(name));
		Item item = factory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	public static void initialize() {
	}

	private ModItems() {
	}
}
