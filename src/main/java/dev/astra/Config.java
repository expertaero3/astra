package dev.astra;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

public class Config {
    public static Config get = new Config();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("astra.json");

    public Set<String> enabled = new HashSet<>(List.of("watermark", "fps", "coords", "keys", "discord"));
    public Map<String, int[]> pos = new HashMap<>();
    public String nick = "";
    public String discordAppId = "";
    public int time = 6000;

    public static boolean on(String id) { return get.enabled.contains(id); }

    public static void load() {
        try {
            if (Files.exists(FILE)) get = new GsonBuilder().create().fromJson(Files.readString(FILE), Config.class);
        } catch (Exception e) { System.err.println("[ASTRA] config: " + e); }
    }

    public static void save() {
        try { Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(get)); }
        catch (Exception e) { System.err.println("[ASTRA] config: " + e); }
    }
}
