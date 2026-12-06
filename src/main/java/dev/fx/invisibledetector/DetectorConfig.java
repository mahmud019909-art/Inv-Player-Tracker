package dev.fx.invisibledetector;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persistent settings, stored as JSON in the Fabric config directory. */
public final class DetectorConfig {
	public static final String[] COLOR_NAMES = {"Red", "Green", "Cyan", "Yellow", "Magenta", "White", "Orange"};
	public static final int[] COLORS = {0xFFFF3030, 0xFF30FF60, 0xFF30E0FF, 0xFFFFE030, 0xFFFF40FF, 0xFFFFFFFF, 0xFFFF9020};
	public static final int[] DISTANCES = {32, 64, 96, 128};

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fx_invisible_player_detector.json");

	private static DetectorConfig instance = new DetectorConfig();

	public boolean enabled = true;
	public boolean outlines = true;
	public boolean names = true;
	public boolean distance = true;
	public boolean requireLineOfSight = false;
	public int colorIndex = 0;
	public int maxDistance = 64;
	public int scanIntervalTicks = 5;

	public static DetectorConfig get() {
		return instance;
	}

	public int color() {
		return COLORS[Math.floorMod(colorIndex, COLORS.length)];
	}

	public String colorName() {
		return COLOR_NAMES[Math.floorMod(colorIndex, COLOR_NAMES.length)];
	}

	public void cycleColor() {
		colorIndex = (colorIndex + 1) % COLORS.length;
	}

	public void cycleDistance() {
		int next = DISTANCES[0];
		for (int i = 0; i < DISTANCES.length; i++) {
			if (DISTANCES[i] == maxDistance) {
				next = DISTANCES[(i + 1) % DISTANCES.length];
				break;
			}
		}
		maxDistance = next;
	}

	public static void load() {
		if (Files.exists(FILE)) {
			try (Reader reader = Files.newBufferedReader(FILE)) {
				DetectorConfig loaded = GSON.fromJson(reader, DetectorConfig.class);
				if (loaded != null) {
					loaded.scanIntervalTicks = Math.max(1, Math.min(20, loaded.scanIntervalTicks));
					loaded.maxDistance = Math.max(8, Math.min(256, loaded.maxDistance));
					instance = loaded;
				}
			} catch (IOException | RuntimeException e) {
				FXInvisiblePlayerDetector.LOGGER.warn("Could not read config, using defaults", e);
			}
		}
		save();
	}

	public static void save() {
		try (Writer writer = Files.newBufferedWriter(FILE)) {
			GSON.toJson(instance, writer);
		} catch (IOException e) {
			FXInvisiblePlayerDetector.LOGGER.warn("Could not save config", e);
		}
	}
}
