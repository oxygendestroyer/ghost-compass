package dev.oxyge.ghosttracer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public final class GhostTracerSettingsScreen extends Screen {
    private static final float WIDTH_STEP = 0.5F;
    private static final double HEIGHT_STEP = 0.5;
    private static final double ANGLE_WEIGHT_STEP = 0.5;

    private final Screen parent;
    private EditBox colorInput;
    private EditBox lineWidthInput;
    private EditBox yDifferenceInput;
    private EditBox angleWeightInput;

    public GhostTracerSettingsScreen(Screen parent) {
        super(Component.literal("Ghost Tracer Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = width / 2;
        colorInput = addRenderableWidget(new EditBox(
                font, center - 77, 71, 125, 20, Component.literal("Line color (#RRGGBB)")
        ));
        colorInput.setMaxLength(7);
        colorInput.setHint(Component.literal("#RRGGBB"));
        colorInput.setValue(GhostTracerClient.formatLineColor());
        colorInput.setResponder(value -> {
            if (GhostTracerClient.isValidLineColorHex(value)) {
                GhostTracerClient.setLineColorHex(value);
            }
        });

        lineWidthInput = addRenderableWidget(new EditBox(
                font, center - 51, 132, 100, 20, Component.literal("Pixels")
        ));
        lineWidthInput.setMaxLength(5);
        setLineWidthInputValue();
        lineWidthInput.setResponder(value -> {
            Double parsed = parseNumber(value);
            if (parsed != null && parsed >= 1.0 && parsed <= 8.0) {
                GhostTracerClient.setLineWidthPixels(parsed.floatValue());
            }
        });
        addRenderableWidget(Button.builder(Component.literal("−"), button -> adjustLineWidth(-WIDTH_STEP))
                .bounds(center - 90, 132, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustLineWidth(WIDTH_STEP))
                .bounds(center + 57, 132, 32, 20).build());

        yDifferenceInput = addRenderableWidget(new EditBox(
                font, center - 51, 211, 100, 20, Component.literal("Blocks")
        ));
        yDifferenceInput.setMaxLength(6);
        setYDifferenceInputValue();
        yDifferenceInput.setResponder(value -> {
            Double parsed = parseNumber(value);
            if (parsed != null && parsed >= 0.5 && parsed <= 10.0) {
                GhostTracerClient.setMaxVerticalDifference(parsed);
            }
        });
        addRenderableWidget(Button.builder(Component.literal("−"), button -> adjustYDifference(-HEIGHT_STEP))
                .bounds(center - 90, 211, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustYDifference(HEIGHT_STEP))
                .bounds(center + 57, 211, 32, 20).build());

        angleWeightInput = addRenderableWidget(new EditBox(
                font, center - 51, 290, 100, 20, Component.literal("Weight")
        ));
        angleWeightInput.setMaxLength(6);
        setAngleWeightInputValue();
        angleWeightInput.setResponder(value -> {
            Double parsed = parseNumber(value);
            if (parsed != null && parsed >= 0.0 && parsed <= 6.0) {
                GhostTracerClient.setViewAngleWeight(parsed);
            }
        });
        addRenderableWidget(Button.builder(Component.literal("−"), button -> adjustAngleWeight(-ANGLE_WEIGHT_STEP))
                .bounds(center - 90, 290, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustAngleWeight(ANGLE_WEIGHT_STEP))
                .bounds(center + 57, 290, 32, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(center - 100, height - 34, 200, 20)
                .build());
        setInitialFocus(colorInput);
    }

    private void adjustLineWidth(float amount) {
        GhostTracerClient.setLineWidthPixels(GhostTracerClient.getLineWidthPixels() + amount);
        setLineWidthInputValue();
    }

    private void adjustYDifference(double amount) {
        GhostTracerClient.setMaxVerticalDifference(GhostTracerClient.getMaxVerticalDifference() + amount);
        setYDifferenceInputValue();
    }

    private void adjustAngleWeight(double amount) {
        GhostTracerClient.setViewAngleWeight(GhostTracerClient.getViewAngleWeight() + amount);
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
        lineWidthInput.setValue(String.format(Locale.ROOT, "%.1f", GhostTracerClient.getLineWidthPixels()));
    }

    private void setYDifferenceInputValue() {
        yDifferenceInput.setValue(String.format(Locale.ROOT, "%.1f", GhostTracerClient.getMaxVerticalDifference()));
    }

    private void setAngleWeightInputValue() {
        angleWeightInput.setValue(String.format(Locale.ROOT, "%.1f", GhostTracerClient.getViewAngleWeight()));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int center = width / 2;
        graphics.centeredText(font, Component.literal("Line color"), center, 53, 0xFFFFFFFF);
        graphics.fill(center + 56, 71, center + 76, 91, GhostTracerClient.getLineColor());
        graphics.outline(center + 55, 70, 22, 22, 0xFFFFFFFF);

        graphics.centeredText(font, Component.literal("Line width (px)"), center, 115, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Maximum player-to-ghost Y difference (blocks)"), center, 194, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("View-angle weight: 0 = distance only; higher values favor ghosts ahead"), center, 273, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        MinecraftScreenCompat.setScreen(minecraft, parent);
    }
}
