package net.vsh33.craftableendportal.client.book;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.vsh33.craftableendportal.block.ModBlocks;
import net.vsh33.craftableendportal.item.ModItems;

/**
 * Entries and embedded recipe layouts for the Custom End Portals guide book.
 * <p>
 * Minecraft 26.x does not sync the full {@code RecipeManager} to the client (only
 * recipe-book displays and property sets), so the grids are embedded here. They
 * match the recipe JSON in the data pack exactly.
 */
public final class GuideBookContents {
	public enum Section {
		INDEX,
		ENTRY
	}

	public record Location(Section section, String entryId) {
		public static Location index() {
			return new Location(Section.INDEX, null);
		}

		public static Location entry(String id) {
			return new Location(Section.ENTRY, id);
		}
	}

	/** A 3x3 crafting grid. Shaped recipes keep their layout; shapeless ones list the ingredients from the top left. */
	public record RecipeGrid(boolean shaped, List<ItemStack> slots, ItemStack result) {
	}

	public record Link(Component label, Location target) {
	}

	/**
	 * One topic. The left page shows the icon, title, body and see-also links; the right page shows the
	 * recipes, or {@code details} text when the entry has no recipe.
	 */
	public record Entry(String id, ItemStack icon, Component title, Component body, Component details, List<RecipeGrid> recipes, List<Link> links) {
	}

	private final List<Entry> entries;
	private final List<Location> readingOrder;

	private GuideBookContents(List<Entry> entries, List<Location> readingOrder) {
		this.entries = entries;
		this.readingOrder = readingOrder;
	}

	public static GuideBookContents create() {
		ItemStack frame = new ItemStack(ModBlocks.CRAFTED_END_PORTAL_FRAME);
		ItemStack selector = new ItemStack(ModItems.END_LOCATION_SELECTOR);
		List<Entry> entries = List.of(
				entry("frame", frame, null,
						List.of(shaped(frame,
								rod(), eye(), rod(),
								bricks(), new ItemStack(Items.END_CRYSTAL), bricks(),
								bricks(), bricks(), bricks())),
						List.of(link("building"))),
				entry("building", frame, Component.translatable("book.craftableendportal.page.building.details"),
						List.of(),
						List.of(link("lighting"))),
				entry("lighting", new ItemStack(Items.LAVA_BUCKET), Component.translatable("book.craftableendportal.page.lighting.details"),
						List.of(),
						List.of(link("selector"), link("destinations"))),
				entry("selector", selector, null,
						List.of(shaped(selector,
								purpur(), eye(), purpur(),
								purpur(), new ItemStack(Items.DIAMOND), purpur(),
								ItemStack.EMPTY, rod(), ItemStack.EMPTY)),
						List.of(link("destinations"))),
				entry("destinations", selector, Component.translatable("book.craftableendportal.page.destinations.details"),
						List.of(),
						List.of(link("selector"), link("lighting"))),
				entry("config", new ItemStack(Items.REDSTONE), Component.translatable("book.craftableendportal.page.config.details"),
						List.of(),
						List.of()));

		List<Location> order = new ArrayList<>();
		order.add(Location.index());
		for (Entry entry : entries) {
			order.add(Location.entry(entry.id()));
		}
		return new GuideBookContents(entries, List.copyOf(order));
	}

	public List<Entry> entries() {
		return entries;
	}

	public List<Location> readingOrder() {
		return readingOrder;
	}

	public RecipeGrid guideBookRecipe() {
		List<ItemStack> slots = emptySlots();
		slots.set(0, new ItemStack(Items.BOOK));
		slots.set(1, new ItemStack(Items.ENDER_EYE));
		return new RecipeGrid(false, List.copyOf(slots), new ItemStack(ModItems.GUIDE_BOOK));
	}

	public Entry entry(String id) {
		for (Entry entry : entries) {
			if (entry.id().equals(id)) {
				return entry;
			}
		}
		return null;
	}

	public int indexOf(Location location) {
		for (int i = 0; i < readingOrder.size(); i++) {
			if (same(readingOrder.get(i), location)) {
				return i;
			}
		}
		return 0;
	}

	public static boolean same(Location a, Location b) {
		if (a.section() != b.section()) {
			return false;
		}
		if (a.entryId() == null) {
			return b.entryId() == null;
		}
		return a.entryId().equals(b.entryId());
	}

	private static Entry entry(String id, ItemStack icon, Component details, List<RecipeGrid> recipes, List<Link> links) {
		return new Entry(
				id,
				icon,
				Component.translatable("book.craftableendportal.entry." + id),
				Component.translatable("book.craftableendportal.page." + id),
				details,
				recipes,
				links);
	}

	private static Link link(String id) {
		return new Link(Component.translatable("book.craftableendportal.entry." + id), Location.entry(id));
	}

	private static ItemStack rod() {
		return new ItemStack(Items.END_ROD);
	}

	private static ItemStack eye() {
		return new ItemStack(Items.ENDER_EYE);
	}

	private static ItemStack bricks() {
		return new ItemStack(Items.END_STONE_BRICKS);
	}

	private static ItemStack purpur() {
		return new ItemStack(Items.PURPUR_BLOCK);
	}

	private static RecipeGrid shaped(ItemStack result, ItemStack... slots) {
		return new RecipeGrid(true, List.of(slots), result);
	}

	private static List<ItemStack> emptySlots() {
		List<ItemStack> slots = new ArrayList<>(9);
		for (int i = 0; i < 9; i++) {
			slots.add(ItemStack.EMPTY);
		}
		return slots;
	}
}
