package de.wumato.multiplug.proxrespawn.listeners;

import de.wumato.multiplug.MultiPlug;
import de.wumato.multiplug.proxrespawn.LocationFinder;
import de.wumato.multiplug.proxrespawn.ProximityRespawnConfigManager;
import de.wumato.multiplug.proxrespawn.WorldConfig;
import de.wumato.multiplug.util.MessageUtil;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class RespawnListener implements Listener {

    private final MultiPlug plugin;
    private final ProximityRespawnConfigManager configManager;
    // Stores death location per player; cleared on respawn or quit
    private final Map<UUID, Location> deathLocations = new HashMap<>();

    public RespawnListener(MultiPlug plugin, ProximityRespawnConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        deathLocations.put(event.getEntity().getUniqueId(), event.getEntity().getLocation().clone());
    }

    @EventHandler(priority = EventPriority.NORMAL)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        var player = event.getPlayer();
        Location deathLoc = deathLocations.remove(player.getUniqueId());
        if (deathLoc == null) return;

        if (!player.hasPermission("mp.proxrespawn")) return;

        String worldName = deathLoc.getWorld() != null ? deathLoc.getWorld().getName() : "";
        WorldConfig worldConfig = configManager.getWorldConfig(worldName);

        if (!worldConfig.isEnabled()) return;

        // If natural respawn is close to the death point, use vanilla behaviour
        Location naturalRespawn = event.getRespawnLocation();
        if (deathLoc.getWorld() != null
                && naturalRespawn.getWorld() != null
                && deathLoc.getWorld().equals(naturalRespawn.getWorld())) {
            if (deathLoc.distance(naturalRespawn) <= worldConfig.getNearbyThreshold()) return;
        }

        Location safeLocation = LocationFinder.findSafeLocation(deathLoc, worldConfig);

        if (safeLocation == null) {
            plugin.getLogger().fine("ProximityRespawn: no safe location found for " + player.getName() + ", using vanilla respawn.");
            return;
        }

        event.setRespawnLocation(safeLocation);

        if (worldConfig.isNotifyPlayer()) {
            player.sendMessage(MessageUtil.colorComponent(worldConfig.getNotifyMessage()));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        deathLocations.remove(event.getPlayer().getUniqueId());
    }
}
