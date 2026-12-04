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
    private final EditBox[] colorInputs = new EditBox[3];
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
        String[] colorLabels = {"Nearest", "2nd nearest", "3rd nearest"};
        int[] colorRows = {59, 88, 117};
        for (int i = 0; i < colorInputs.length; i++) {
            final int rank = i;
            EditBox colorInput = addRenderableWidget(new EditBox(
                    font, center - 82, colorRows[i], 125, 20, Component.literal(colorLabels[i] + " line color")
            ));
            colorInputs[i] = colorInput;
            colorInput.setMaxLength(7);
            colorInput.setHint(Component.literal("#RRGGBB"));
            colorInput.setValue(GhostTracerClient.formatLineColor(i));
            colorInput.setResponder(value -> {
                if (GhostTracerClient.isValidLineColorHex(value)) {
                    GhostTracerClient.setLineColorHex(rank, value);
                }
            });
        }

        lineWidthInput = addRenderableWidget(new EditBox(
                font, center - 51, 185, 100, 20, Component.literal("Pixels")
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
                .bounds(center - 90, 185, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustLineWidth(WIDTH_STEP))
                .bounds(center + 57, 185, 32, 20).build());

        yDifferenceInput = addRenderableWidget(new EditBox(
                font, center - 51, 255, 100, 20, Component.literal("Blocks")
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
                .bounds(center - 90, 255, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustYDifference(HEIGHT_STEP))
                .bounds(center + 57, 255, 32, 20).build());

        angleWeightInput = addRenderableWidget(new EditBox(
                font, center - 51, 325, 100, 20, Component.literal("Weight")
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
                .bounds(center - 90, 325, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustAngleWeight(ANGLE_WEIGHT_STEP))
                .bounds(center + 57, 325, 32, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(center - 100, height - 34, 200, 20)
                .build());
        setInitialFocus(colorInputs[0]);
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
        graphics.centeredText(font, Component.literal("Tracer colors (nearest to farthest; darker = closer)"), center, 40, 0xFFFFFFFF);
        String[] colorLabels = {"Nearest", "2nd nearest", "3rd nearest"};
        int[] colorRows = {59, 88, 117};
        for (int i = 0; i < colorRows.length; i++) {
            graphics.centeredText(font, Component.literal(colorLabels[i]), center - 126, colorRows[i] + 6, 0xFFFFFFFF);
            graphics.fill(center + 50, colorRows[i], center + 70, colorRows[i] + 20, GhostTracerClient.getLineColor(i));
            graphics.outline(center + 49, colorRows[i] - 1, 22, 22, 0xFFFFFFFF);
        }

        graphics.centeredText(font, Component.literal("Line width (px)"), center, 167, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Maximum player-to-ghost Y difference (blocks)"), center, 237, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("View-angle weight: 0 = distance only; higher values favor ghosts ahead"), center, 307, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
