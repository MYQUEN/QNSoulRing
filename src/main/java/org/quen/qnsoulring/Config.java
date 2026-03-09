package org.quen.qnsoulring;

import eos.moe.dragoncore.api.CoreAPI;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public final class Config {
    public static YamlConfiguration config;
    public static YamlConfiguration message;

    public static void reload() {
        try {
            CoreAPI.unregisterKey(config.getString("key"));
        } catch (NullPointerException ignored) {
        }
        if (!new File(QNSoulRing.main.getDataFolder(), "config.yml").exists()) QNSoulRing.main.saveResource("config.yml", false);
        config = YamlConfiguration.loadConfiguration(new File(QNSoulRing.main.getDataFolder(), "config.yml"));
        if (!new File(QNSoulRing.main.getDataFolder(), "message.yml").exists()) QNSoulRing.main.saveResource("message.yml", false);
        message = YamlConfiguration.loadConfiguration(new File(QNSoulRing.main.getDataFolder(), "message.yml"));
        CoreAPI.registerKey(config.getString("key"));
    }
}
