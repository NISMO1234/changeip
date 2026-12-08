package com.example.changeip;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ChangeIpConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean enabled = true;
    public boolean proxyEnabled = true;
    public boolean randomMode = false;
    public boolean showTooltip = true;
    public String label = "Change IP";
    public String anchor = "TOP_RIGHT";
    public int offsetX = 5;
    public int offsetY = 5;
    public int width = 80;
    public List<String> proxies = new ArrayList<>();
    public int index = -1;

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("changeip.json");
    }

    public static ChangeIpConfig load() {
        try {
            if (Files.exists(path())) {
                ChangeIpConfig c = GSON.fromJson(Files.readString(path()), ChangeIpConfig.class);
                if (c != null) return c;
            }
        } catch (Exception e) {
            ChangeIpClient.LOG.error("Could not read config", e);
        }
        ChangeIpConfig c = new ChangeIpConfig();
        c.save();
        return c;
    }

    public void save() {
        try {
            Files.writeString(path(), GSON.toJson(this));
        } catch (Exception e) {
            ChangeIpClient.LOG.error("Could not save config", e);
        }
    }

    public ProxyEntry current() {
        if (index < 0 || index >= proxies.size()) return null;
        return ProxyEntry.parse(proxies.get(index));
    }
}
