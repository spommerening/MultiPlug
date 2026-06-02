package de.wumato.multiplug.proxrespawn;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

import java.util.Random;

public final class LocationFinder {

    private static final Random RANDOM = new Random();

    private LocationFinder() {}

    public static Location findSafeLocation(Location deathLoc, WorldConfig config) {
        World world = deathLoc.getWorld();
        if (world == null) return null;

        var border = world.getWorldBorder();
        double halfSize = border.getSize() / 2.0;
        Location borderCenter = border.getCenter();
        double minBX = borderCenter.getX() - halfSize;
        double maxBX = borderCenter.getX() + halfSize;
        double minBZ = borderCenter.getZ() - halfSize;
        double maxBZ = borderCenter.getZ() + halfSize;

        int minRadius = config.getMinRadius();
        int maxRadius = config.getMaxRadius();

        for (int attempt = 0; attempt < config.getMaxAttempts(); attempt++) {
            double angle = RANDOM.nextDouble() * 2 * Math.PI;
            double distance = minRadius + RANDOM.nextDouble() * (maxRadius - minRadius);

            double x = deathLoc.getX() + distance * Math.cos(angle);
            double z = deathLoc.getZ() + distance * Math.sin(angle);

            // Reject if outside world border
            if (x < minBX || x > maxBX || z < minBZ || z > maxBZ) continue;

            int ix = (int) Math.floor(x);
            int iz = (int) Math.floor(z);

            // Y = highest solid block + 1 (surface only, no cave spawns)
            int highestY = world.getHighestBlockYAt(ix, iz);
            int spawnY = highestY + 1;

            Material surface = world.getBlockAt(ix, highestY, iz).getType();

            // Reject if surface is lava
            if (surface == Material.LAVA) continue;

            // Reject if surface is water surrounded by water on all 8 neighbours (ocean detection)
            if (surface == Material.WATER && isSurroundedByWater(world, ix, highestY, iz)) continue;

            // Reject if player body space (feet + head) is not passable
            if (!world.getBlockAt(ix, spawnY, iz).isPassable()) continue;
            if (!world.getBlockAt(ix, spawnY + 1, iz).isPassable()) continue;

            return new Location(world, x, spawnY, z);
        }

        return null;
    }

    private static boolean isSurroundedByWater(World world, int x, int y, int z) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) continue;
                if (world.getBlockAt(x + dx, y, z + dz).getType() != Material.WATER) return false;
            }
        }
        return true;
    }
}
