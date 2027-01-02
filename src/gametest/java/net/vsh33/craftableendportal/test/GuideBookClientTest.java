package net.vsh33.craftableendportal.test;

import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.Minecraft;
import net.vsh33.craftableendportal.client.book.GuideBookContents;
import net.vsh33.craftableendportal.client.book.GuideBookScreen;

/**
 * Client test: opens the guide book with the use key, clicks every link, Home and Back with the real left mouse
 * button, checks the page changes, checks that the text fits in every language, and takes screenshots.
 */
public class GuideBookClientTest implements FabricClientGameTest {
	static final Path OUT = Path.of(System.getProperty("cep.bookShots", "/workspace/cep-guidebook/shots"));
	/** Left button: 1 on 26.3+, 0 on 26.2. */
	static final int LEFT = Integer.getInteger("cep.bookButton", 0);
	static int failures = 0;
	static int checks = 0;

	record Spot(double x, double y, boolean action) {
	}

	static List<Spot> spots(ClientGameTestContext context) {
		return context.computeOnClient(mc -> {
			List<Spot> out = new ArrayList<>();
			if (!(mc.gui.screen() instanceof GuideBookScreen s)) {
				return out;
			}
			try {
				Field f = GuideBookScreen.class.getDeclaredField("hotspots");
				f.setAccessible(true);
				for (Object h : (List<?>) f.get(s)) {
					Class<?> c = h.getClass();
					Field fx = c.getDeclaredField("x");
					Field fy = c.getDeclaredField("y");
					Field fw = c.getDeclaredField("w");
					Field fh = c.getDeclaredField("h");
					Field fa = c.getDeclaredField("action");
					for (Field ff : new Field[] {fx, fy, fw, fh, fa}) {
						ff.setAccessible(true);
					}
					out.add(new Spot(fx.getInt(h) + fw.getInt(h) / 2.0, fy.getInt(h) + fh.getInt(h) / 2.0, fa.get(h) != null));
				}
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
			return out;
		});
	}

	static String where(ClientGameTestContext context) {
		return context.computeOnClient(mc -> mc.gui.screen() instanceof GuideBookScreen s ? s.location().toString() : "screen=" + mc.gui.screen());
	}

	static void moveToGui(ClientGameTestContext context, double gx, double gy) {
		double[] pos = context.computeOnClient(mc -> {
			double scale = mc.getWindow().getGuiScale();
			return new double[] {gx * scale, gy * scale};
		});
		context.getInput().setCursorPos(pos[0], pos[1]);
		context.waitTicks(2);
	}

	static void shot(ClientGameTestContext context, String name) {
		moveToGui(context, 2, 2);
		context.waitTicks(3);
		context.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix().withSize(1280, 720).withDestinationDir(OUT));
	}

	interface Setup {
		void setup(GuideBookScreen s);
	}

	static void open(ClientGameTestContext context, Setup setup) {
		context.runOnClient(mc -> mc.gui.setScreen(new GuideBookScreen()));
		context.waitForScreen(GuideBookScreen.class);
		context.waitTicks(3);
		if (setup != null) {
			context.runOnClient(mc -> setup.setup((GuideBookScreen) mc.gui.screen()));
			context.waitTicks(3);
		}
		moveToGui(context, 2, 2);
		context.waitTicks(2);
	}

	static void click(ClientGameTestContext context, double gx, double gy) {
		moveToGui(context, gx, gy);
		context.getInput().pressMouse(LEFT);
		context.waitTicks(4);
	}

	static void expect(String label, String before, String after, String wanted) {
		checks++;
		boolean ok = wanted == null ? (!after.equals(before) && after.startsWith("Location")) : after.equals(wanted);
		if (!ok) {
			failures++;
		}
		System.out.println("BOOKTEST " + label + ": " + before + " -> " + after + (ok ? " OK" : " FAILED (wanted " + wanted + ")"));
	}

	/** Click every actionable hotspot on the page opened by setup; each must change the location (except no-op Home/Back on the front page). */
	static void checkPage(ClientGameTestContext context, String label, Setup setup) {
		open(context, setup);
		List<Spot> all = spots(context);
		int n = 0;
		for (Spot sp : all) {
			if (sp.action()) {
				n++;
			}
		}
		System.out.println("BOOKTEST " + label + ": " + n + " clickable hotspots of " + all.size());
		for (int i = 0; i < all.size(); i++) {
			if (!all.get(i).action()) {
				continue;
			}
			open(context, setup);
			String before = where(context);
			click(context, all.get(i).x(), all.get(i).y());
			String after = where(context);
			checks++;
			boolean noopOk = label.startsWith("front page") && before.equals(INDEX) && isNavIcon(context, all.get(i));
			boolean ok = (!after.equals(before) && after.startsWith("Location")) || noopOk;
			if (!ok) {
				failures++;
			}
			System.out.println("BOOKTEST " + label + " hotspot#" + i + " at " + (int) all.get(i).x() + "," + (int) all.get(i).y()
					+ ": " + before + " -> " + after + (noopOk ? " OK (no-op on front page)" : ok ? " OK" : " FAILED"));
		}
	}

	static final String INDEX = GuideBookContents.Location.index().toString();

	static String entry(String id) {
		return GuideBookContents.Location.entry(id).toString();
	}

	/** Back / Home icons sit at the bottom of the book (below the pages). */
	static boolean isNavIcon(ClientGameTestContext context, Spot sp) {
		int top = context.computeOnClient(mc -> (mc.getWindow().getGuiScaledHeight() - GuideBookScreen.BOOK_H) / 2);
		return sp.y() > top + 165;
	}

	static double[] navIcon(ClientGameTestContext context, boolean home) {
		return context.computeOnClient(mc -> {
			int left = (mc.getWindow().getGuiScaledWidth() - GuideBookScreen.BOOK_W) / 2;
			int top = (mc.getWindow().getGuiScaledHeight() - GuideBookScreen.BOOK_H) / 2;
			return new double[] {left + (home ? 138 : 102) + 8, top + 174 + 8};
		});
	}

	static void setLanguage(ClientGameTestContext context, String code) {
		context.runOnClient(mc -> {
			mc.getLanguageManager().setSelected(code);
			mc.options.languageCode = code;
		});
		CompletableFuture<Void> reload = context.computeOnClient(Minecraft::reloadResourcePacks);
		context.waitFor(mc -> reload.isDone(), 30 * 20);
		context.runOnClient(mc -> mc.gui.setScreen(null));
		context.waitFor(mc -> mc.gui.overlay() == null, 30 * 20);
		context.waitTicks(20);
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			TestServerContext server = world.getServer();
			server.runCommand("time set 6000");
			server.runCommand("gamemode survival @a");
			context.runOnClient(mc -> mc.getWindow().setWindowed(1280, 720));
			context.waitTicks(20);
			setLanguage(context, "en_us");

			server.runCommand("item replace entity @p hotbar.0 with craftableendportal:guide_book");
			context.waitTicks(5);
			context.getInput().holdKey(o -> o.keyUse);
			context.waitTicks(3);
			context.getInput().releaseKey(o -> o.keyUse);
			context.waitTicks(10);
			System.out.println("BOOKTEST opened by use key: " + where(context) + " left button=" + LEFT);
			checks++;
			if (!where(context).equals(INDEX)) {
				failures++;
				System.out.println("BOOKTEST use key did not open the guide book FAILED");
			}
			shot(context, "front-en");

			// Contents link on the front page -> frame entry (recipe page), with a real left click.
			open(context, null);
			List<Spot> front = spots(context);
			Spot firstLink = null;
			for (Spot sp : front) {
				if (sp.action() && !isNavIcon(context, sp)) {
					firstLink = sp;
					break;
				}
			}
			String before = where(context);
			click(context, firstLink.x(), firstLink.y());
			expect("contents link (first)", before, where(context), entry("frame"));
			shot(context, "recipe-frame-en");

			// Cross-link "Building a Portal" on the frame entry.
			List<Spot> frameSpots = spots(context);
			Spot cross = null;
			for (Spot sp : frameSpots) {
				if (sp.action() && !isNavIcon(context, sp)) {
					cross = sp;
					break;
				}
			}
			before = where(context);
			click(context, cross.x(), cross.y());
			expect("cross-link on frame entry", before, where(context), entry("building"));
			shot(context, "building-en");

			// Back returns to the frame entry, Home returns to the front page.
			double[] back = navIcon(context, false);
			before = where(context);
			click(context, back[0], back[1]);
			expect("Back", before, where(context), entry("frame"));
			before = where(context);
			click(context, back[0], back[1]);
			expect("Back again", before, where(context), INDEX);
			// navigate again, then Home
			click(context, firstLink.x(), firstLink.y());
			click(context, cross.x(), cross.y());
			double[] home = navIcon(context, true);
			before = where(context);
			click(context, home[0], home[1]);
			expect("Home", before, where(context), INDEX);

			// Next / previous page buttons (vanilla widgets) for comparison.
			open(context, null);
			int[] lp = context.computeOnClient(mc -> new int[] {(mc.getWindow().getGuiScaledWidth() - GuideBookScreen.BOOK_W) / 2, (mc.getWindow().getGuiScaledHeight() - GuideBookScreen.BOOK_H) / 2});
			before = where(context);
			click(context, lp[0] + 256 - 41 + 11, lp[1] + 172 + 6);
			expect("next page button", before, where(context), entry("frame"));
			before = where(context);
			click(context, lp[0] + 18 + 11, lp[1] + 172 + 6);
			expect("previous page button", before, where(context), INDEX);

			// Every clickable hotspot on every page.
			checkPage(context, "front page (contents + recipe)", null);
			for (GuideBookContents.Entry e : GuideBookContents.create().entries()) {
				checkPage(context, "entry " + e.id(), s -> s.openEntry(e.id()));
			}
			checkPage(context, "back/home after navigation", s -> {
				s.openEntry("frame");
				s.openEntry("building");
			});

			for (String[] lang : new String[][] {{"en_us", "en"}, {"pl_pl", "pl"}, {"zh_cn", "zh"}, {"de_de", "de"}, {"fr_fr", "fr"}}) {
				if (!lang[0].equals("en_us")) {
					setLanguage(context, lang[0]);
				}
				try {
					context.runOnClient(mc -> GuideBookScreen.assertContentsFit(mc.font, lang[0]));
					System.out.println("BOOKTEST text fits in " + lang[0]);
				} catch (AssertionError e) {
					failures++;
					System.out.println("BOOKTEST " + e.getMessage());
				}
				open(context, null);
				shot(context, "front-" + lang[1]);
				for (GuideBookContents.Entry e : GuideBookContents.create().entries()) {
					open(context, s -> s.openEntry(e.id()));
					shot(context, e.id() + "-" + lang[1]);
				}
			}
			System.out.println("BOOKTEST SUMMARY checks=" + checks + " failures=" + failures);
			if (failures > 0) {
				throw new AssertionError(failures + " guide book clicks did not respond");
			}
		}
	}
}
