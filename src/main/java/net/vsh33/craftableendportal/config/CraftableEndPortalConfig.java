package net.vsh33.craftableendportal.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.vsh33.craftableendportal.CraftableEndPortal;

public final class CraftableEndPortalConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("craftableendportal.json");
	private static Data data = new Data();

	private CraftableEndPortalConfig() {
	}

	public static void load() {
		if (Files.exists(PATH)) {
			try (Reader reader = Files.newBufferedReader(PATH)) {
				Data loaded = GSON.fromJson(reader, Data.class);
				if (loaded != null) {
					data = loaded;
				}
			} catch (IOException e) {
				CraftableEndPortal.LOGGER.warn("Failed to read config, using defaults", e);
			}
		}
		data.clamp();
		save();
	}

	public static void save() {
		data.clamp();
		try {
			Files.createDirectories(PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(PATH)) {
				GSON.toJson(data, writer);
			}
		} catch (IOException e) {
			CraftableEndPortal.LOGGER.warn("Failed to write config", e);
		}
	}

	public static int maxPortalSize() {
		return data.maxPortalSize;
	}

	public static void setMaxPortalSize(int size) {
		data.maxPortalSize = size;
		data.clamp();
	}

	public static Data data() {
		return data;
	}

	public static final class Data {
		public int maxPortalSize = 10;

		public void clamp() {
			if (maxPortalSize < 1) {
				maxPortalSize = 1;
			}
			if (maxPortalSize > 10) {
				maxPortalSize = 10;
			}
		}
	}
}
