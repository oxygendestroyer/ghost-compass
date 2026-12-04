package dev.oxyge.ghostcompass;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public final class GhostCompassSettingsScreen extends Screen {
    private static final float WIDTH_STEP = 0.5F;
    private static final double HEIGHT_STEP = 0.5;
    private static final double ANGLE_WEIGHT_STEP = 0.5;

    private final Screen parent;
    private EditBox colorInput;
    private EditBox lineWidthInput;
    private EditBox yDifferenceInput;
    private EditBox angleWeightInput;

    public GhostCompassSettingsScreen(Screen parent) {
        super(Component.literal("Ghost Compass Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = width / 2;
        colorInput = addRenderableWidget(new EditBox(
                font, center - 121, 71, 125, 20, Component.literal("Line color (#RRGGBB)")
        ));
        colorInput.setMaxLength(7);
        colorInput.setHint(Component.literal("#RRGGBB"));
        colorInput.setValue(GhostCompassClient.formatLineColor());
        colorInput.setResponder(value -> {
            if (GhostCompassClient.isValidLineColorHex(value)) {
                GhostCompassClient.setLineColorHex(value);
            }
        });

        lineWidthInput = addRenderableWidget(new EditBox(
                font, center - 91, 132, 100, 20, Component.literal("Pixels")
        ));
        lineWidthInput.setMaxLength(5);
        setLineWidthInputValue();
        lineWidthInput.setResponder(value -> {
            Double parsed = parseNumber(value);
            if (parsed != null && parsed >= 1.0 && parsed <= 8.0) {
                GhostCompassClient.setLineWidthPixels(parsed.floatValue());
            }
        });
        addRenderableWidget(Button.builder(Component.literal("−"), button -> adjustLineWidth(-WIDTH_STEP))
                .bounds(center - 130, 132, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustLineWidth(WIDTH_STEP))
                .bounds(center + 17, 132, 32, 20).build());

        yDifferenceInput = addRenderableWidget(new EditBox(
                font, center - 91, 211, 100, 20, Component.literal("Blocks")
        ));
        yDifferenceInput.setMaxLength(6);
        setYDifferenceInputValue();
        yDifferenceInput.setResponder(value -> {
            Double parsed = parseNumber(value);
            if (parsed != null && parsed >= 0.5 && parsed <= 10.0) {
                GhostCompassClient.setMaxVerticalDifference(parsed);
            }
        });
        addRenderableWidget(Button.builder(Component.literal("−"), button -> adjustYDifference(-HEIGHT_STEP))
                .bounds(center - 130, 211, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustYDifference(HEIGHT_STEP))
                .bounds(center + 17, 211, 32, 20).build());

        angleWeightInput = addRenderableWidget(new EditBox(
                font, center - 91, 290, 100, 20, Component.literal("Weight")
        ));
        angleWeightInput.setMaxLength(6);
        setAngleWeightInputValue();
        angleWeightInput.setResponder(value -> {
            Double parsed = parseNumber(value);
            if (parsed != null && parsed >= 0.0 && parsed <= 6.0) {
                GhostCompassClient.setViewAngleWeight(parsed);
            }
        });
        addRenderableWidget(Button.builder(Component.literal("−"), button -> adjustAngleWeight(-ANGLE_WEIGHT_STEP))
                .bounds(center - 130, 290, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustAngleWeight(ANGLE_WEIGHT_STEP))
                .bounds(center + 17, 290, 32, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(center - 100, height - 34, 200, 20)
                .build());
        setInitialFocus(colorInput);
    }

    private void adjustLineWidth(float amount) {
        GhostCompassClient.setLineWidthPixels(GhostCompassClient.getLineWidthPixels() + amount);
        setLineWidthInputValue();
    }

    private void adjustYDifference(double amount) {
        GhostCompassClient.setMaxVerticalDifference(GhostCompassClient.getMaxVerticalDifference() + amount);
        setYDifferenceInputValue();
    }

    private void adjustAngleWeight(double amount) {
        GhostCompassClient.setViewAngleWeight(GhostCompassClient.getViewAngleWeight() + amount);
        setAngleWeightInputValue();
    }

    private static Double parseNumber(String text) {
        try {
            double value = Double.parseDouble(text.trim());
            return Double.isFinite(value) ? value : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private void setLineWidthInputValue() {
        lineWidthInput.setValue(String.format(Locale.ROOT, "%.1f", GhostCompassClient.getLineWidthPixels()));
    }

    private void setYDifferenceInputValue() {
        yDifferenceInput.setValue(String.format(Locale.ROOT, "%.1f", GhostCompassClient.getMaxVerticalDifference()));
    }

    private void setAngleWeightInputValue() {
        angleWeightInput.setValue(String.format(Locale.ROOT, "%.1f", GhostCompassClient.getViewAngleWeight()));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int center = width / 2;
        graphics.centeredText(font, Component.literal("Line color"), center, 53, 0xFFFFFFFF);
        graphics.fill(center + 12, 71, center + 32, 91, GhostCompassClient.getLineColor());
        graphics.outline(center + 11, 70, 22, 22, 0xFFFFFFFF);

        graphics.centeredText(font, Component.literal("Line width (px)"), center, 115, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Maximum player-to-ghost Y difference (blocks)"), center, 194, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("View-angle weight: 0 = distance only; higher values favor ghosts ahead"), center, 273, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
