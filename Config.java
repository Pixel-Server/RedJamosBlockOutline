package dev.blockoutline;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("blockoutline.json");
    private static Config instance;

    public boolean enabled = true;
    public float width = 2.5f;
    public int color = 0x000000;
    public boolean topOnly = false;
    public boolean seeThrough = true;

    public static Config get() {
        if (instance == null) load();
        return instance;
    }

    private static void load() {
        try {
            if (Files.exists(FILE)) instance = GSON.fromJson(Files.readString(FILE), Config.class);
        } catch (IOException | RuntimeException e) {
            System.err.println("[Block Outline] Could not read config: " + e.getMessage());
        }
        if (instance == null) instance = new Config();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(get()));
        } catch (IOException e) {
            System.err.println("[Block Outline] Could not save config: " + e.getMessage());
        }
    }

    public static void reset() {
        instance = new Config();
        save();
    }
}
