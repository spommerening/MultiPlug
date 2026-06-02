package de.wumato.multiplug;

import de.wumato.multiplug.commands.MultiPlugCommand;
import de.wumato.multiplug.listeners.PlayerLoginListener;
import de.wumato.multiplug.proxrespawn.ProximityRespawnConfigManager;
import de.wumato.multiplug.proxrespawn.listeners.RespawnListener;
import de.wumato.multiplug.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class MultiPlug extends JavaPlugin {

    private int announcementTaskId;
    private ProximityRespawnConfigManager proximityRespawnConfigManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        proximityRespawnConfigManager = new ProximityRespawnConfigManager(this);

        getServer().getPluginManager().registerEvents(new PlayerLoginListener(this), this);
        getServer().getPluginManager().registerEvents(new RespawnListener(this, proximityRespawnConfigManager), this);
        startAnnouncementTimer();

        var mpCommand = getCommand("mp");
        if (mpCommand != null) {
            var executor = new MultiPlugCommand(this, proximityRespawnConfigManager);
            mpCommand.setExecutor(executor);
            mpCommand.setTabCompleter(executor);
        }

        getLogger().info("MultiPlug v" + getDescription().getVersion() + " enabled.");
    }

    @Override
    public void onDisable() {
        getServer().getScheduler().cancelTask(announcementTaskId);
        getLogger().info("MultiPlug disabled.");
    }

    public void reloadConfiguration() {
        reloadConfig();
        proximityRespawnConfigManager.load();
        getServer().getScheduler().cancelTask(announcementTaskId);
        startAnnouncementTimer();
    }

    private void startAnnouncementTimer() {
        int ticks = getConfig().getInt("announcement.minutes") * 60 * 20;
        announcementTaskId = getServer().getScheduler().scheduleSyncRepeatingTask(this, () -> {
            String msg = getConfig().getString("announcement.message", "");
            for (var player : Bukkit.getServer().getOnlinePlayers()) {
                player.sendMessage(MessageUtil.colorComponent(msg));
            }
        }, ticks, ticks);
    }
}
