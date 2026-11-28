package com.sidebyside.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sidebyside.view.Monitors;
import com.sidebyside.view.SplitLayout;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

public final class SideBySideConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final SideBySideConfig INSTANCE = load();

    private SplitLayout layout = SplitLayout.HORIZONTAL;
    private int[] playerMonitors = {0, 0, 0, 0};
    private Map<String, String> p2Keys = new HashMap<>();
    private String p2Input = "KEYS_ALT";
    private int p2Device;

    public static SideBySideConfig get() {
        return INSTANCE;
    }

    public SplitLayout layout() {
        return this.layout;
    }

    public void setLayout(SplitLayout layout) {
        this.layout = layout;
        save();
    }

    public int playerMonitor(int index) {
        if (this.playerMonitors == null || index < 0 || index >= this.playerMonitors.length) {
            return 0;
        }
        int count = Monitors.count();
        if (count < 1) {
            return 0;
        }
        return Math.min(Math.max(this.playerMonitors[index], 0), count - 1);
    }

    public void setPlayerMonitor(int index, int monitor) {
        if (this.playerMonitors == null || index < 0 || index >= this.playerMonitors.length) {
            return;
        }
        this.playerMonitors[index] = monitor;
        save();
    }

    public Map<String, String> p2Keys() {
        if (this.p2Keys == null) {
            this.p2Keys = new HashMap<>();
        }
        return this.p2Keys;
    }

    public void setP2Keys(Map<String, String> keys) {
        this.p2Keys = new HashMap<>(keys);
        save();
    }

    public String p2Input() {
        return this.p2Input == null ? "KEYS_ALT" : this.p2Input;
    }

    public void setP2Input(String input) {
        this.p2Input = input;
        save();
    }

    public int p2Device() {
        return Math.max(this.p2Device, 0);
    }

    public void setP2Device(int device) {
        this.p2Device = Math.max(device, 0);
        save();
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("sidebyside.json");
    }

    private static SideBySideConfig load() {
        try (Reader reader = Files.newBufferedReader(path())) {
            SideBySideConfig config = GSON.fromJson(reader, SideBySideConfig.class);
            if (config != null && config.layout != null) {
                return config;
            }
        } catch (Exception ignored) {
        }
        return new SideBySideConfig();
    }

    private static void save() {
        try (Writer writer = Files.newBufferedWriter(path())) {
            GSON.toJson(INSTANCE, writer);
        } catch (Exception ignored) {
        }
    }
}
