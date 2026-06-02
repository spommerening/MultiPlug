package de.wumato.multiplug.listeners;

import de.wumato.multiplug.MultiPlug;
import de.wumato.multiplug.util.MessageUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerLoginListener implements Listener {

    private final MultiPlug plugin;

    public PlayerLoginListener(MultiPlug plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        String motd = plugin.getConfig().getString("MOTD", "");
        if (!motd.isBlank()) {
            event.getPlayer().sendMessage(MessageUtil.colorComponent(motd));
        }
    }
}
