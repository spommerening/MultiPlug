package de.wumato.multiplug.proxrespawn;

import de.wumato.multiplug.MultiPlug;
import org.bukkit.configuration.ConfigurationSection;

import java.util.HashMap;
import java.util.Map;

public final class ProximityRespawnConfigManager {

    private static final String SECTION = "proximity-respawn";

    private final MultiPlug plugin;
    private WorldConfig defaults;
    private final Map<String, WorldConfig> worldOverrides = new HashMap<>();

    public ProximityRespawnConfigManager(MultiPlug plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        worldOverrides.clear();

        ConfigurationSection root = plugin.getConfig().getConfigurationSection(SECTION);
        ConfigurationSection defaultsSection = root != null ? root.getConfigurationSection("defaults") : null;
        defaults = readConfig(defaultsSection, hardcodedDefaults());

        if (root != null) {
            ConfigurationSection worldsSection = root.getConfigurationSection("worlds");
            if (worldsSection != null) {
                for (String worldName : worldsSection.getKeys(false)) {
                    ConfigurationSection ws = worldsSection.getConfigurationSection(worldName);
                    worldOverrides.put(worldName, readConfig(ws, defaults));
                }
            }
        }
    }

    public WorldConfig getWorldConfig(String worldName) {
        return worldOverrides.getOrDefault(worldName, defaults);
    }

    public WorldConfig getDefaults() {
        return defaults;
    }

    public Map<String, WorldConfig> getWorldOverrides() {
        return Map.copyOf(worldOverrides);
    }

    private WorldConfig readConfig(ConfigurationSection section, WorldConfig fallback) {
        return new WorldConfig(
            getBool(section, "enabled", fallback.isEnabled()),
            getInt(section, "max-radius", fallback.getMaxRadius()),
            getInt(section, "min-radius", fallback.getMinRadius()),
            getInt(section, "nearby-threshold", fallback.getNearbyThreshold()),
            getInt(section, "max-attempts", fallback.getMaxAttempts()),
            getBool(section, "notify-player", fallback.isNotifyPlayer()),
            getString(section, "notify-message", fallback.getNotifyMessage())
        );
    }

    private static WorldConfig hardcodedDefaults() {
        return new WorldConfig(true, 1000, 0, 1000, 10, true,
            "&eYou have been respawned near your death location.");
    }

    private boolean getBool(ConfigurationSection s, String key, boolean def) {
        return (s != null && s.contains(key)) ? s.getBoolean(key, def) : def;
    }

    private int getInt(ConfigurationSection s, String key, int def) {
        return (s != null && s.contains(key)) ? s.getInt(key, def) : def;
    }

    private String getString(ConfigurationSection s, String key, String def) {
        return (s != null && s.contains(key)) ? s.getString(key, def) : def;
    }
}
