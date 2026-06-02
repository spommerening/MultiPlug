package de.wumato.multiplug.commands;

import de.wumato.multiplug.MultiPlug;
import de.wumato.multiplug.proxrespawn.ProximityRespawnConfigManager;
import de.wumato.multiplug.proxrespawn.WorldConfig;
import de.wumato.multiplug.util.MessageUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.List;

public class MultiPlugCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = List.of("announcement", "motd", "proxrespawn", "reload", "version");
    private static final List<String> PROXRESPAWN_SUBCOMMANDS = List.of("info", "reload");

    private final MultiPlug plugin;
    private final ProximityRespawnConfigManager proximityRespawnConfigManager;

    public MultiPlugCommand(MultiPlug plugin, ProximityRespawnConfigManager proximityRespawnConfigManager) {
        this.plugin = plugin;
        this.proximityRespawnConfigManager = proximityRespawnConfigManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(Component.text("MultiPlug running!", NamedTextColor.AQUA));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                if (!player.hasPermission("mp.reload")) {
                    player.sendMessage(Component.text("No, you don't have permission.", NamedTextColor.RED));
                    return true;
                }
                plugin.reloadConfiguration();
                player.sendMessage(Component.text("Configuration reloaded.", NamedTextColor.GREEN));
            }
            case "version" -> player.sendMessage(Component.text(
                    "MultiPlug version " + plugin.getDescription().getVersion(), NamedTextColor.GREEN));
            case "motd" -> {
                player.sendMessage(Component.text("MultiPlug MOTD:", NamedTextColor.GREEN));
                player.sendMessage(MessageUtil.colorComponent(plugin.getConfig().getString("MOTD", "")));
            }
            case "announcement" -> {
                player.sendMessage(Component.text("MultiPlug Announcement:", NamedTextColor.GREEN));
                player.sendMessage(MessageUtil.colorComponent(
                        plugin.getConfig().getString("announcement.message", "")));
            }
            case "proxrespawn" -> handleProxRespawn(player, args);
            default -> player.sendMessage(Component.text("Action unknown to MultiPlug!", NamedTextColor.RED));
        }

        return true;
    }

    private void handleProxRespawn(Player player, String[] args) {
        if (!player.hasPermission("mp.reload")) {
            player.sendMessage(Component.text("No, you don't have permission.", NamedTextColor.RED));
            return;
        }

        if (args.length < 2) {
            player.sendMessage(Component.text("Usage: /mp proxrespawn <reload|info>", NamedTextColor.YELLOW));
            return;
        }

        switch (args[1].toLowerCase()) {
            case "reload" -> {
                plugin.reloadConfiguration();
                player.sendMessage(Component.text("ProximityRespawn configuration reloaded.", NamedTextColor.GREEN));
            }
            case "info" -> showProxRespawnInfo(player);
            default -> player.sendMessage(Component.text("Unknown subcommand. Use: reload, info", NamedTextColor.RED));
        }
    }

    private void showProxRespawnInfo(Player player) {
        player.sendMessage(Component.text("=== ProximityRespawn Info ===", NamedTextColor.GOLD));
        player.sendMessage(Component.text("Version: " + plugin.getDescription().getVersion(), NamedTextColor.AQUA));

        WorldConfig def = proximityRespawnConfigManager.getDefaults();
        player.sendMessage(Component.text("Defaults:", NamedTextColor.YELLOW));
        player.sendMessage(Component.text("  enabled:           " + def.isEnabled(), NamedTextColor.WHITE));
        player.sendMessage(Component.text("  max-radius:        " + def.getMaxRadius(), NamedTextColor.WHITE));
        player.sendMessage(Component.text("  min-radius:        " + def.getMinRadius(), NamedTextColor.WHITE));
        player.sendMessage(Component.text("  nearby-threshold:  " + def.getNearbyThreshold(), NamedTextColor.WHITE));
        player.sendMessage(Component.text("  max-attempts:      " + def.getMaxAttempts(), NamedTextColor.WHITE));
        player.sendMessage(Component.text("  notify-player:     " + def.isNotifyPlayer(), NamedTextColor.WHITE));

        var overrides = proximityRespawnConfigManager.getWorldOverrides();
        if (overrides.isEmpty()) {
            player.sendMessage(Component.text("World overrides: none", NamedTextColor.YELLOW));
        } else {
            player.sendMessage(Component.text("World overrides:", NamedTextColor.YELLOW));
            overrides.forEach((name, cfg) -> player.sendMessage(Component.text(
                "  " + name + ": enabled=" + cfg.isEnabled()
                    + ", max-radius=" + cfg.getMaxRadius()
                    + ", nearby-threshold=" + cfg.getNearbyThreshold(),
                NamedTextColor.WHITE)));
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return StringUtil.copyPartialMatches(args[0], SUBCOMMANDS, new ArrayList<>());
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("proxrespawn")) {
            return StringUtil.copyPartialMatches(args[1], PROXRESPAWN_SUBCOMMANDS, new ArrayList<>());
        }
        return List.of();
    }
}
