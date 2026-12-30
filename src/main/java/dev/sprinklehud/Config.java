package dev.sprinklehud;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

final class Config {
	enum Feature {
		FPS("FPS"), PING("Ping"), COORDS("Coordinates"), DIRECTION("Direction"),
		CPS("CPS"), KEYS("Keystrokes"), ARMOR("Armor durability"), CLOCK("Clock");

		final String label;
		boolean on = true;

		Feature(String label) { this.label = label; }
	}

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("sprinklehud.properties");

	static void load() {
		if (!Files.exists(FILE)) return;
		try (var in = Files.newInputStream(FILE)) {
			var p = new Properties();
			p.load(in);
			for (var f : Feature.values()) f.on = Boolean.parseBoolean(p.getProperty(f.name(), "true"));
		} catch (IOException | IllegalArgumentException e) {
			System.err.println("SprinkleHUD: could not read config: " + e);
		}
	}

	static void save() {
		var p = new Properties();
		for (var f : Feature.values()) p.setProperty(f.name(), Boolean.toString(f.on));
		try (var out = Files.newOutputStream(FILE)) {
			p.store(out, null);
		} catch (IOException e) {
			System.err.println("SprinkleHUD: could not save config: " + e);
		}
	}
}
