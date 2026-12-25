package com.misanthropy.splattered;

import com.google.gson.GsonBuilder;
import com.mojang.logging.LogUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

public final class SplatteredConfig {
    public static SplatteredConfig current = new SplatteredConfig();

    public boolean enabled = true;
    public boolean reducedVisuals;
    public boolean mild;
    public boolean gibs = true;
    public int stainLifetimeSeconds = 360;
    public int gibLifetimeSeconds = 21;
    public boolean cachedGore = true;
    public List<String> blacklist = List.of();

    public static void load() {
        var path = FabricLoader.getInstance().getConfigDir().resolve("splattered-client.json");
        var gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            if (Files.notExists(path)) {
                Files.writeString(path, gson.toJson(current));
                return;
            }
            var config = gson.fromJson(Files.readString(path), SplatteredConfig.class);
            if (config == null || config.blacklist == null || config.blacklist.stream().anyMatch(id -> id == null || ResourceLocation.tryParse(id.replace("*", "x")) == null)) {
                throw new IllegalArgumentException("Invalid Splattered configuration or blacklist");
            }
            config.stainLifetimeSeconds = Math.max(1, Math.min(3600, config.stainLifetimeSeconds));
            config.gibLifetimeSeconds = Math.max(1, Math.min(21, config.gibLifetimeSeconds));
            current = config;
            BloodTypes.clearCache();
        } catch (IOException | RuntimeException e) {
            LogUtils.getLogger().error("Could not read {}", path, e);
        }
    }

    public static boolean blacklisted(ResourceLocation id) {
        return !current.blacklist.isEmpty() && (current.blacklist.contains(id.toString()) || current.blacklist.contains(id.getNamespace() + ":*"));
    }
}
