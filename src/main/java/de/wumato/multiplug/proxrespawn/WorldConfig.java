package de.wumato.multiplug.proxrespawn;

public final class WorldConfig {

    private final boolean enabled;
    private final int maxRadius;
    private final int minRadius;
    private final int nearbyThreshold;
    private final int maxAttempts;
    private final boolean notifyPlayer;
    private final String notifyMessage;

    public WorldConfig(boolean enabled, int maxRadius, int minRadius, int nearbyThreshold,
                       int maxAttempts, boolean notifyPlayer, String notifyMessage) {
        this.enabled = enabled;
        this.maxRadius = maxRadius;
        this.minRadius = minRadius;
        this.nearbyThreshold = nearbyThreshold;
        this.maxAttempts = maxAttempts;
        this.notifyPlayer = notifyPlayer;
        this.notifyMessage = notifyMessage;
    }

    public boolean isEnabled() { return enabled; }
    public int getMaxRadius() { return maxRadius; }
    public int getMinRadius() { return minRadius; }
    public int getNearbyThreshold() { return nearbyThreshold; }
    public int getMaxAttempts() { return maxAttempts; }
    public boolean isNotifyPlayer() { return notifyPlayer; }
    public String getNotifyMessage() { return notifyMessage; }
}
