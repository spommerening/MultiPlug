# MultiPlug

A lightweight [Paper](https://papermc.io/) plugin for Minecraft 1.21.x that provides a configurable message of the day, recurring announcements, and a proximity-respawn system that drops players back near their death location instead of sending them to world spawn or their bed.

---

## Features

- **MOTD on join** — sends a configurable welcome message to each player the moment they connect
- **Recurring announcements** — broadcasts a message to all online players on a fixed interval; restarts automatically when config is reloaded
- **Proximity respawn** — on death, teleports the player to a random safe surface location near the death point instead of vanilla spawn; per-world configuration with fallback to vanilla when the player is already close to their bed/anchor/world-spawn
- **Hot-reload** — `/mp reload` applies all config changes without restarting the server
- **`&` color code support** — all messages support standard Bukkit `&` color codes and multi-line formatting

---

## Requirements

| Requirement | Version |
|---|---|
| Minecraft (Java Edition) | 1.21.x |
| Server software | [Paper](https://papermc.io/downloads/paper) 1.21.x or newer |
| Java | 21 or newer |

Spigot and CraftBukkit are **not** supported — the plugin uses Paper APIs.

---

## Installation

1. Download the latest `MultiPlug-x.x.jar` from the [Releases](../../releases) page.
2. Drop it into your server's `plugins/` folder.
3. Restart the server. A `config.yml` is generated automatically under `plugins/MultiPlug/`.
4. Edit `config.yml` to your liking and run `/mp reload` — no restart needed.

---

## Configuration

**`plugins/MultiPlug/config.yml`**

```yaml
MOTD: |
  &f=====================================================
  &c MultiPlug MOTD Sample
  &f=====================================================

announcement:
  message: |
    &eThis is an announcement sample:
    &eIt can consist of multiple lines.
  minutes: 30

proximity-respawn:
  defaults:
    enabled: true
    max-radius: 1000       # furthest blocks from death point to search
    min-radius: 0          # closest blocks (0 = can spawn at death point)
    nearby-threshold: 1000 # if natural respawn is within this distance, use vanilla
    max-attempts: 10       # candidate locations tried before falling back to vanilla
    notify-player: true
    notify-message: "&eYou have been respawned near your death location."
  worlds:
    # Disable in the End:
    # world_the_end:
    #   enabled: false
    # Shorter radius in the Nether:
    # world_nether:
    #   max-radius: 200
    #   nearby-threshold: 200
```

All messages support standard `&` color codes (`&a`, `&c`, `&e`, `&f`, …) and multi-line content via YAML block scalars (`|`).

### ProximityRespawn safe-location rules

A candidate spawn point is rejected when:
- The surface block is **lava**.
- The surface block is **water** and all 8 surrounding blocks at the same height are also water (open ocean/deep water detection).
- Either of the two blocks at the player's feet/head position is solid (would suffocate the player).
- The X/Z coordinates fall outside the **world border**.

---

## Commands & Permissions

### Commands

| Command | Description |
|---|---|
| `/mp motd` | Displays the current MOTD in chat. |
| `/mp announcement` | Displays the current announcement text in chat. |
| `/mp version` | Shows the installed plugin version. |
| `/mp reload` | Reloads `config.yml` (all settings) and restarts the announcement timer. Requires `mp.reload`. |
| `/mp proxrespawn reload` | Reloads ProximityRespawn settings from `config.yml`. Requires `mp.reload`. |
| `/mp proxrespawn info` | Shows active ProximityRespawn defaults and world overrides. Requires `mp.reload`. |

### Permissions

| Permission node | Default | Description |
|---|---|---|
| `mp.*` | OP | Access to `/mp motd`, `/mp announcement`, and `/mp version`. |
| `mp.motd` | — | Display current MOTD. |
| `mp.announcement` | — | Display current announcement text. |
| `mp.version` | — | Display plugin version. |
| `mp.reload` | — | Reload all configuration, and access to `/mp proxrespawn` subcommands (not included in `mp.*`). |
| `mp.proxrespawn` | **true** (all players) | Enables proximity-respawn for the player. |

---

## Building from source

### Prerequisites

- **Java 21 JDK** — [Eclipse Temurin](https://adoptium.net/) is recommended.
- No other tools required; the Gradle wrapper (`gradlew`) downloads everything else automatically.

### Steps

```bash
# Clone the repository
git clone https://github.com/wumato/MultiPlug.git
cd MultiPlug

# Build the JAR (Linux / macOS)
./gradlew jar

# Build the JAR (Windows)
gradlew.bat jar
```

The compiled plugin will be placed at:

```
build/libs/MultiPlug-1.0.0.jar
```

---

## License

This project is released under the [MIT License](LICENSE).
