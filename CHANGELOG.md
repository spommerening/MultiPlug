# Changelog

All notable changes to MultiPlug are documented here.

---

## [1.0.0] — unreleased

### Changed

- Migrated build system from Maven to Gradle (Kotlin DSL).
- Switched from Spigot/Bukkit API to [Paper](https://papermc.io/) API 1.21.
- Replaced legacy `ChatColor` usage with the Adventure text API (`Component`, `LegacyComponentSerializer`).
- Reorganised source into subpackages: `commands`, `listeners`, `util`.
- Combined `CommandExecutor` and `TabCompleter` into a single class.
- Main plugin class is now `final`; command wiring is null-safe.

### Removed

- `/mp ores` command and associated `ores.radius` config key.

### License

- Switched from GPL-3.0 to MIT.

---

## [0.2] — previous release

- Announcement timer with configurable message and interval.
- MOTD displayed on player join.
- `/mp announcement`, `/mp motd`, `/mp version`, `/mp reload`, `/mp ores` commands.
