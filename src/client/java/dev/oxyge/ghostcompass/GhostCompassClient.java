package dev.oxyge.ghostcompass;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.AABB;
import com.mojang.brigadier.arguments.StringArgumentType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public final class GhostCompassClient implements ClientModInitializer {
    private static final double SEARCH_RADIUS = 512.0;
    private static final double MAX_VERTICAL_DIFFERENCE = 4.0;
    private static final int DEFAULT_LINE_COLOR = 0xFF40E8FF;
    private static final Path CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("ghost-compass.properties");
    private static volatile int lineColor = DEFAULT_LINE_COLOR;

    @Override
    public void onInitializeClient() {
        loadLineColor();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommands.literal("ghostcompass")
                        .then(ClientCommands.literal("color")
                                .executes(context -> {
                                    context.getSource().sendFeedback(Component.literal(
                                            "Ghost Compass line color: #" + formatColor(lineColor)
                                                    + " (change with /ghostcompass color #RRGGBB)"
                                    ));
                                    return 1;
                                })
                                .then(ClientCommands.argument("hex", StringArgumentType.word())
                                        .executes(context -> setLineColor(
                                                context.getSource(),
                                                StringArgumentType.getString(context, "hex")
                                        ))))));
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
                candidate -> candidate.isAlive()
                        && candidate.getY() < 100.0
                        && Math.abs(candidate.getY() - player.getY()) < MAX_VERTICAL_DIFFERENCE
        )) {
            double distanceSquared = player.distanceToSqr(creeper);
            if (distanceSquared < nearestDistanceSquared) {
                nearest = creeper;
                nearestDistanceSquared = distanceSquared;
            }
        }

        return nearest;
    }

    public static int getLineColor() {
        return lineColor;
    }

    private static int setLineColor(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, String input) {
        String hex = input.startsWith("#") ? input.substring(1) : input;
        if (!hex.matches("(?i)[0-9a-f]{6}")) {
            source.sendError(Component.literal("Use a six-digit RGB color, for example /ghostcompass color #40E8FF"));
            return 0;
        }

        int rgb;
        try {
            rgb = Integer.parseInt(hex, 16);
        } catch (NumberFormatException exception) {
            source.sendError(Component.literal("Invalid color. Use a six-digit RGB value such as #40E8FF."));
            return 0;
        }

        lineColor = 0xFF000000 | rgb;
        try {
            Files.createDirectories(CONFIG_FILE.getParent());
            Files.writeString(CONFIG_FILE, "lineColor=#" + formatColor(lineColor) + System.lineSeparator());
        } catch (IOException exception) {
            source.sendError(Component.literal("Color changed for this session, but saving the config failed."));
            return 0;
        }

        source.sendFeedback(Component.literal("Ghost Compass line color set to #" + formatColor(lineColor)));
        return 1;
    }

    private static void loadLineColor() {
        if (!Files.exists(CONFIG_FILE)) {
            return;
        }
        try {
            String value = Files.readString(CONFIG_FILE).trim();
            if (value.startsWith("lineColor=")) {
                String hex = value.substring("lineColor=".length()).trim().replace("#", "");
                if (hex.matches("(?i)[0-9a-f]{6}")) {
                    lineColor = 0xFF000000 | Integer.parseInt(hex, 16);
                }
            }
        } catch (IOException | NumberFormatException ignored) {
            lineColor = DEFAULT_LINE_COLOR;
        }
    }

    private static String formatColor(int color) {
        return String.format(Locale.ROOT, "%06X", color & 0xFFFFFF);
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
