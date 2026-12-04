package dev.oxyge.ghostcompass;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class GhostCompassClient implements ClientModInitializer {
    private static final int LINE_COLOR = 0xFF40E8FF;
    private static final int LINE_SIZE = 2;
    private static final double SEARCH_RADIUS = 512.0;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("ghost_compass", "nearest_ghost"),
                GhostCompassClient::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.screen != null || !isInDwarvenMines(client)) {
            return;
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

        if (nearest == null) {
            return;
        }

        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        Vec3 target = nearest.getEyePosition(partialTick).subtract(player.getEyePosition(partialTick));
        Vec3 forward = player.getViewVector(partialTick).normalize();

        double horizontalLength = Math.sqrt(forward.x * forward.x + forward.z * forward.z);
        Vec3 right = horizontalLength < 1.0e-6
                ? new Vec3(1.0, 0.0, 0.0)
                : new Vec3(forward.z / horizontalLength, 0.0, -forward.x / horizontalLength);
        Vec3 up = new Vec3(
                forward.y * right.z,
                forward.z * right.x - forward.x * right.z,
                -forward.y * right.x
        );

        double cameraX = dot(target, right);
        double cameraY = dot(target, up);
        double cameraZ = dot(target, forward);
        if (cameraZ <= 1.0e-4) {
            return;
        }

        int width = client.getWindow().getGuiScaledWidth();
        int height = client.getWindow().getGuiScaledHeight();
        double centerX = width / 2.0;
        double centerY = height / 2.0;
        double verticalFov = Math.toRadians(client.options.fov().get());
        double focalLength = height / (2.0 * Math.tan(verticalFov / 2.0));

        double targetX = centerX + cameraX / cameraZ * focalLength;
        double targetY = centerY - cameraY / cameraZ * focalLength;
        drawClippedLine(graphics, centerX, centerY, targetX, targetY, width, height);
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

    private static double dot(Vec3 first, Vec3 second) {
        return first.x * second.x + first.y * second.y + first.z * second.z;
    }

    private static void drawClippedLine(
            GuiGraphicsExtractor graphics,
            double startX,
            double startY,
            double targetX,
            double targetY,
            int width,
            int height
    ) {
        double dx = targetX - startX;
        double dy = targetY - startY;
        if (Math.abs(dx) < 0.5 && Math.abs(dy) < 0.5) {
            graphics.fill((int) startX - 1, (int) startY - 1, (int) startX + 2, (int) startY + 2, LINE_COLOR);
            return;
        }

        double clip = 1.0;
        if (dx > 0.0) {
            clip = Math.min(clip, (width - 1.0 - startX) / dx);
        } else if (dx < 0.0) {
            clip = Math.min(clip, (0.0 - startX) / dx);
        }
        if (dy > 0.0) {
            clip = Math.min(clip, (height - 1.0 - startY) / dy);
        } else if (dy < 0.0) {
            clip = Math.min(clip, (0.0 - startY) / dy);
        }

        double endX = startX + dx * clip;
        double endY = startY + dy * clip;
        int steps = Math.max(1, (int) Math.ceil(Math.max(Math.abs(endX - startX), Math.abs(endY - startY))));

        for (int step = 0; step <= steps; step++) {
            double progress = step / (double) steps;
            int x = (int) Math.round(startX + (endX - startX) * progress);
            int y = (int) Math.round(startY + (endY - startY) * progress);
            graphics.fill(x - LINE_SIZE / 2, y - LINE_SIZE / 2, x + (LINE_SIZE + 1) / 2, y + (LINE_SIZE + 1) / 2, LINE_COLOR);
        }
    }
}
