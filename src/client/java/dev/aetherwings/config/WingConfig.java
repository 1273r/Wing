package dev.aetherwings.config;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class WingConfig {
    private static final String[] PALETTE_NAMES = {
            "Celestial", "Abyss", "Inferno", "Ethereal"
    };
    private static final int[] PALETTE_TINTS = {
            0xFFFFFFFF,
            0xFFB99BFF,
            0xFFFF936B,
            0xFFB6E8FF
    };
    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("aether-wings.properties");

    public static boolean enabled = true;
    public static int palette = 0;

    private WingConfig() {
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
            enabled = Boolean.parseBoolean(properties.getProperty("enabled", "true"));
            palette = parsePalette(properties.getProperty("palette", "0"));
        } catch (IOException exception) {
            System.err.println("[Aether Wings] Could not read config: " + exception.getMessage());
        }
    }

    public static void toggle() {
        enabled = !enabled;
        save();
    }

    public static void cyclePalette() {
        palette = (palette + 1) % PALETTE_NAMES.length;
        save();
    }

    public static String paletteName() {
        return PALETTE_NAMES[palette];
    }

    public static int tint() {
        return PALETTE_TINTS[palette];
    }

    private static int parsePalette(String value) {
        try {
            return Math.floorMod(Integer.parseInt(value), PALETTE_NAMES.length);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Properties properties = new Properties();
            properties.setProperty("enabled", Boolean.toString(enabled));
            properties.setProperty("palette", Integer.toString(palette));
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "Aether Wings client settings");
            }
        } catch (IOException exception) {
            System.err.println("[Aether Wings] Could not save config: " + exception.getMessage());
        }
    }
}
