package dev.oxyge.ghostcompass;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.AABB;

public final class GhostCompassClient implements ClientModInitializer {
    private static final double SEARCH_RADIUS = 512.0;

    @Override
    public void onInitializeClient() {
    }

    public static Creeper findNearestGhost(Minecraft client) {
        if (client.player == null || client.level == null || !isInDwarvenMines(client)) {
            return null;
        }

        var player = client.player;
        AABB searchArea = player.getBoundingBox().inflate(SEARCH_RADIUS);
        Creeper nearest = null;
        double nearestDistanceSquared = Double.POSITIVE_INFINITY;

        for (Creeper creeper : client.level.getEntitiesOfClass(
                Creeper.class,
                searchArea,
                candidate -> candidate.isAlive() && candidate.getY() < 100.0
        )) {
            double distanceSquared = player.distanceToSqr(creeper);
            if (distanceSquared < nearestDistanceSquared) {
                nearest = creeper;
                nearestDistanceSquared = distanceSquared;
            }
        }

        return nearest;
    }

    private static boolean isInDwarvenMines(Minecraft client) {
        if (client.getConnection() == null) {
            return false;
        }
        for (PlayerInfo info : client.getConnection().getOnlinePlayers()) {
            if (info == null || info.getTabListDisplayName() == null) {
                continue;
            }
            String line = info.getTabListDisplayName().getString().trim();
            if (line.equals("Area: Dwarven Mines")) {
                return true;
            }
        }
        return false;
    }
}
