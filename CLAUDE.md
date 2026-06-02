# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build

```bash
./gradlew jar
```

The output jar is placed in `build/libs/MultiPlug-<version>.jar`. Deploy by copying it into a Paper server's `plugins/` directory.

To build with a specific version for a tagged release:
```bash
./gradlew jar -Pversion=1.0.0
```

There are no tests in this project.

## Architecture

MultiPlug is a Paper/Bukkit Minecraft plugin (Java 21, targeting API 1.21) for the server `play.wumato.de`. Built with Gradle (Kotlin DSL).

**Entry point:** [MultiPlug.java](src/main/java/de/wumato/multiplug/MultiPlug.java) — extends `JavaPlugin`. Registers event listeners, schedules the announcement timer, and wires up the `/mp` command executor on `onEnable()`. `reloadConfiguration()` is called both on startup and via `/mp reload` to apply all config changes without restarting the server.

**Command handling:** [commands/MultiPlugCommand.java](src/main/java/de/wumato/multiplug/commands/MultiPlugCommand.java) — implements both `CommandExecutor` and `TabCompleter`. Handles all `/mp <action>` subcommands: `announcement`, `motd`, `proxrespawn`, `reload`, `version`. The `proxrespawn` subcommand dispatches to `reload` and `info` actions (both gated by `mp.reload`).

**Event listener:** [listeners/PlayerLoginListener.java](src/main/java/de/wumato/multiplug/listeners/PlayerLoginListener.java) — sends the MOTD to players on join.

**Utilities:** [util/MessageUtil.java](src/main/java/de/wumato/multiplug/util/MessageUtil.java) — translates `&` legacy color codes from config values into Adventure `Component` objects via `LegacyComponentSerializer`.

**Config:** `src/main/resources/config.yml` defines `MOTD`, `announcement.message`, `announcement.minutes`, and the `proximity-respawn` section. `plugin.yml` uses Gradle `processResources` filtering so `${version}` is injected at build time.

**Permission node:** `mp.reload` is the only non-default permission (not under `mp.*`); all other `/mp` actions are `op`-default via `mp.*`.

### ProximityRespawn module (`de.wumato.multiplug.proxrespawn`)

Overrides the vanilla respawn location with a random safe surface point near the player's death location.

| Class | Role |
|---|---|
| [WorldConfig.java](src/main/java/de/wumato/multiplug/proxrespawn/WorldConfig.java) | Immutable POJO holding all per-world settings (`enabled`, `maxRadius`, `minRadius`, `nearbyThreshold`, `maxAttempts`, `notifyPlayer`, `notifyMessage`). |
| [ProximityRespawnConfigManager.java](src/main/java/de/wumato/multiplug/proxrespawn/ProximityRespawnConfigManager.java) | Reads the `proximity-respawn` section from the plugin config; builds global defaults and a `Map<worldName, WorldConfig>` for overrides. `load()` is called on startup and reload. |
| [LocationFinder.java](src/main/java/de/wumato/multiplug/proxrespawn/LocationFinder.java) | Static utility. Loops up to `maxAttempts` times picking a random angle+distance from the death point, checks safety (lava surface, ocean water, solid body space, world border), and returns the first passing `Location` or `null`. |
| [listeners/RespawnListener.java](src/main/java/de/wumato/multiplug/proxrespawn/listeners/RespawnListener.java) | `MONITOR` `PlayerDeathEvent` stores death location in a `Map<UUID, Location>`; `NORMAL` `PlayerRespawnEvent` runs permission + world-enabled + nearby-threshold checks, delegates to `LocationFinder`, and overrides the event location; `MONITOR` `PlayerQuitEvent` clears stale entries. |

**Player permission:** `mp.proxrespawn` (default `true` — all players). Admin access via `mp.reload`.
