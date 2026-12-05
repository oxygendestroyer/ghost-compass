package dev.oxyge.ghosttracer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import com.mojang.brigadier.arguments.StringArgumentType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

public final class GhostTracerClient implements ClientModInitializer {
    private static final double SEARCH_RADIUS = 512.0;
    private static final int DEFAULT_LINE_COLOR = 0xFF40E8FF;
    private static final float DEFAULT_LINE_WIDTH_PIXELS = 3.0F;
    private static final double DEFAULT_MAX_VERTICAL_DIFFERENCE = 4.0;
    private static final double DEFAULT_VIEW_ANGLE_WEIGHT = 3.0;
    private static final float MIN_LINE_WIDTH_PIXELS = 1.0F;
    private static final float MAX_LINE_WIDTH_PIXELS = 8.0F;
    private static final double MIN_MAX_VERTICAL_DIFFERENCE = 0.5;
    private static final double MAX_MAX_VERTICAL_DIFFERENCE = 10.0;
    private static final double MIN_VIEW_ANGLE_WEIGHT = 0.0;
    private static final double MAX_VIEW_ANGLE_WEIGHT = 6.0;
    private static final Path CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("ghost-tracer.properties");
    private static final Path LEGACY_CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("ghost-compass.properties");
    private static volatile int lineColor = DEFAULT_LINE_COLOR;
    private static volatile float lineWidthPixels = DEFAULT_LINE_WIDTH_PIXELS;
    private static volatile double maxVerticalDifference = DEFAULT_MAX_VERTICAL_DIFFERENCE;
    private static volatile double viewAngleWeight = DEFAULT_VIEW_ANGLE_WEIGHT;

    @Override
    public void onInitializeClient() {
        loadSettings();
        ClientSendMessageEvents.ALLOW_COMMAND.register(command -> {
            String normalized = command.startsWith("/") ? command.substring(1) : command;
            if (!normalized.trim().equalsIgnoreCase("ghosttracer")) {
                return true;
            }

            Minecraft client = Minecraft.getInstance();
            client.execute(() -> MinecraftScreenCompat.setScreen(client, new GhostTracerSettingsScreen(null)));
            return false;
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommands.literal("ghosttracer")
                        .executes(context -> {
                            Minecraft client = context.getSource().getClient();
                            client.execute(() -> MinecraftScreenCompat.setScreen(client, new GhostTracerSettingsScreen(null)));
                            return 1;
                        })
                        .then(ClientCommands.literal("color")
                                .executes(context -> {
                                    context.getSource().sendFeedback(Component.literal(
                                            "Ghost Tracer line color: #" + formatColor(lineColor)
                                                    + " (change with /ghosttracer color #RRGGBB)"
                                    ));
                                    return 1;
                                })
                                .then(ClientCommands.argument("hex", StringArgumentType.word())
                                        .executes(context -> setLineColor(
                                                context.getSource(),
                                                StringArgumentType.getString(context, "hex")
                                        ))))));
    }

    public static Creeper findNearestGhost(Minecraft client, Vec3 viewDirection) {
        if (client.player == null || client.level == null || !isInDwarvenMines(client)) {
            return null;
        }

        var player = client.player;
        Vec3 playerEye = player.getEyePosition();
        Vec3 normalizedView = viewDirection.normalize();
        AABB searchArea = player.getBoundingBox().inflate(SEARCH_RADIUS);
        Creeper nearest = null;
        double nearestScore = Double.POSITIVE_INFINITY;

        for (Creeper creeper : client.level.getEntitiesOfClass(
                Creeper.class,
                searchArea,
                candidate -> candidate.isAlive()
                        && candidate.getY() < 100.0
                        && Math.abs(candidate.getY() - player.getY()) < maxVerticalDifference
        )) {
            double distanceSquared = player.distanceToSqr(creeper);
            Vec3 toGhost = creeper.getEyePosition(1.0F).subtract(playerEye);
            double alignment = toGhost.lengthSqr() < 1.0e-8
                    ? 1.0
                    : Math.clamp(normalizedView.dot(toGhost.normalize()), -1.0, 1.0);
            double offViewPenalty = (1.0 - alignment) * 0.5;
            double score = distanceSquared * (1.0 + viewAngleWeight * offViewPenalty);
            if (score < nearestScore) {
                nearest = creeper;
                nearestScore = score;
            }
        }

        return nearest;
    }

    public static int getLineColor() {
        return lineColor;
    }

    public static float getLineWidthPixels() {
        return lineWidthPixels;
    }

    public static double getMaxVerticalDifference() {
        return maxVerticalDifference;
    }

    public static double getViewAngleWeight() {
        return viewAngleWeight;
    }

    public static String formatLineColor() {
        return "#" + formatColor(lineColor);
    }

    public static boolean isValidLineColorHex(String input) {
        String hex = input.startsWith("#") ? input.substring(1) : input;
        return hex.matches("(?i)[0-9a-f]{6}");
    }

    public static boolean setLineColorHex(String input) {
        String hex = input.startsWith("#") ? input.substring(1) : input;
        if (!isValidLineColorHex(input)) {
            return false;
        }
        lineColor = 0xFF000000 | Integer.parseInt(hex, 16);
        return saveSettings();
    }

    public static boolean setLineWidthPixels(float value) {
        lineWidthPixels = Math.clamp(value, MIN_LINE_WIDTH_PIXELS, MAX_LINE_WIDTH_PIXELS);
        return saveSettings();
    }

    public static boolean setMaxVerticalDifference(double value) {
        maxVerticalDifference = Math.clamp(value, MIN_MAX_VERTICAL_DIFFERENCE, MAX_MAX_VERTICAL_DIFFERENCE);
        return saveSettings();
    }

    public static boolean setViewAngleWeight(double value) {
        viewAngleWeight = Math.clamp(value, MIN_VIEW_ANGLE_WEIGHT, MAX_VIEW_ANGLE_WEIGHT);
        return saveSettings();
    }

    private static int setLineColor(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, String input) {
        if (!isValidLineColorHex(input)) {
            source.sendError(Component.literal("Use a six-digit RGB color, for example /ghosttracer color #40E8FF"));
            return 0;
        }
        if (!setLineColorHex(input)) {
            source.sendError(Component.literal("The color changed, but saving the config failed."));
            return 0;
        }
        source.sendFeedback(Component.literal("Ghost Tracer line color set to " + formatLineColor()));
        return 1;
    }

    private static void loadSettings() {
        Path settingsFile = Files.exists(CONFIG_FILE) ? CONFIG_FILE : LEGACY_CONFIG_FILE;
        if (!Files.exists(settingsFile)) {
            return;
        }
        try {
            Properties properties = new Properties();
            try (var reader = Files.newBufferedReader(settingsFile)) {
                properties.load(reader);
            }
            String hex = properties.getProperty("lineColor", "").trim().replace("#", "");
            if (hex.matches("(?i)[0-9a-f]{6}")) {
                lineColor = 0xFF000000 | Integer.parseInt(hex, 16);
            }
            lineWidthPixels = parseFloat(
                    properties.getProperty("lineWidthPixels"),
                    DEFAULT_LINE_WIDTH_PIXELS,
                    MIN_LINE_WIDTH_PIXELS,
                    MAX_LINE_WIDTH_PIXELS
            );
            maxVerticalDifference = parseDouble(
                    properties.getProperty("maxVerticalDifference"),
                    DEFAULT_MAX_VERTICAL_DIFFERENCE,
                    MIN_MAX_VERTICAL_DIFFERENCE,
                    MAX_MAX_VERTICAL_DIFFERENCE
            );
            viewAngleWeight = parseDouble(
                    properties.getProperty("viewAngleWeight"),
                    DEFAULT_VIEW_ANGLE_WEIGHT,
                    MIN_VIEW_ANGLE_WEIGHT,
                    MAX_VIEW_ANGLE_WEIGHT
            );
        } catch (IOException ignored) {
            lineColor = DEFAULT_LINE_COLOR;
            lineWidthPixels = DEFAULT_LINE_WIDTH_PIXELS;
            maxVerticalDifference = DEFAULT_MAX_VERTICAL_DIFFERENCE;
            viewAngleWeight = DEFAULT_VIEW_ANGLE_WEIGHT;
        }
    }

    private static float parseFloat(String value, float defaultValue, float minimum, float maximum) {
        try {
            return Math.clamp(Float.parseFloat(value), minimum, maximum);
        } catch (NumberFormatException | NullPointerException ignored) {
            return defaultValue;
        }
    }

    private static double parseDouble(String value, double defaultValue, double minimum, double maximum) {
        try {
            return Math.clamp(Double.parseDouble(value), minimum, maximum);
        } catch (NumberFormatException | NullPointerException ignored) {
            return defaultValue;
        }
    }

    private static boolean saveSettings() {
        Properties properties = new Properties();
        properties.setProperty("lineColor", formatLineColor());
        properties.setProperty("lineWidthPixels", Float.toString(lineWidthPixels));
        properties.setProperty("maxVerticalDifference", Double.toString(maxVerticalDifference));
        properties.setProperty("viewAngleWeight", Double.toString(viewAngleWeight));
        try {
            Files.createDirectories(CONFIG_FILE.getParent());
            try (var writer = Files.newBufferedWriter(CONFIG_FILE)) {
                properties.store(writer, "Ghost Tracer settings");
            }
            return true;
        } catch (IOException ignored) {
            return false;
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
