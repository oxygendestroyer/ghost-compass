package dev.oxyge.ghosttracer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public final class GhostTracerSettingsScreen extends Screen {
    private static final int MAX_LINE_COUNT = 10;
    private static final float WIDTH_STEP = 0.5F;
    private static final double HEIGHT_STEP = 0.5;
    private static final double ANGLE_WEIGHT_STEP = 0.5;

    private final Screen parent;
    private final EditBox[] colorInputs = new EditBox[MAX_LINE_COUNT];
    private EditBox lineCountInput;
    private EditBox lineWidthInput;
    private EditBox yDifferenceInput;
    private EditBox angleWeightInput;
    private boolean suppressInputUpdates;

    public GhostTracerSettingsScreen(Screen parent) {
        super(Component.literal("Ghost Tracer Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = width / 2;
        lineCountInput = addRenderableWidget(new EditBox(
                font, center - 50, 36, 100, 20, Component.literal("Number of tracer lines")
        ));
        lineCountInput.setMaxLength(2);
        lineCountInput.setValue(Integer.toString(GhostTracerClient.getLineCount()));
        lineCountInput.setResponder(value -> {
            try {
                int count = Integer.parseInt(value.trim());
                if (count >= 1 && count <= MAX_LINE_COUNT) {
                    GhostTracerClient.setLineCount(count);
                    updateColorInputs();
                }
            } catch (NumberFormatException ignored) {
                // Keep the current setting while the user edits the number.
            }
        });
        addRenderableWidget(Button.builder(Component.literal("−"), button -> adjustLineCount(-1))
                .bounds(center - 86, 36, 28, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustLineCount(1))
                .bounds(center + 58, 36, 28, 20).build());

        for (int i = 0; i < MAX_LINE_COUNT; i++) {
            final int rank = i;
            int columnCenter = center + (i < 5 ? -122 : 122);
            int row = i % 5;
            int y = 80 + row * 23;
            EditBox colorInput = addRenderableWidget(new EditBox(
                    font, columnCenter - 45, y, 120, 20, Component.literal(colorLabel(i) + " line color")
            ));
            colorInputs[i] = colorInput;
            colorInput.setMaxLength(7);
            colorInput.setHint(Component.literal("#RRGGBB"));
            colorInput.setValue(GhostTracerClient.formatLineColor(i));
            colorInput.setResponder(value -> {
                if (!suppressInputUpdates && rank < GhostTracerClient.getLineCount()
                        && GhostTracerClient.isValidLineColorHex(value)) {
                    GhostTracerClient.setLineColorHex(rank, value);
                }
            });
            colorInput.visible = i < GhostTracerClient.getLineCount();
        }

        lineWidthInput = addRenderableWidget(new EditBox(
                font, center - 51, 226, 100, 20, Component.literal("Pixels")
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
                .bounds(center - 90, 226, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustLineWidth(WIDTH_STEP))
                .bounds(center + 57, 226, 32, 20).build());

        yDifferenceInput = addRenderableWidget(new EditBox(
                font, center - 51, 291, 100, 20, Component.literal("Blocks")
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
                .bounds(center - 90, 291, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustYDifference(HEIGHT_STEP))
                .bounds(center + 57, 291, 32, 20).build());

        angleWeightInput = addRenderableWidget(new EditBox(
                font, center - 51, 356, 100, 20, Component.literal("Weight")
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
                .bounds(center - 90, 356, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustAngleWeight(ANGLE_WEIGHT_STEP))
                .bounds(center + 57, 356, 32, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(center - 100, height - 34, 200, 20)
                .build());
        setInitialFocus(lineCountInput);
    }

    private void adjustLineCount(int amount) {
        GhostTracerClient.setLineCount(GhostTracerClient.getLineCount() + amount);
        suppressInputUpdates = true;
        lineCountInput.setValue(Integer.toString(GhostTracerClient.getLineCount()));
        suppressInputUpdates = false;
        updateColorInputs();
    }

    private void updateColorInputs() {
        suppressInputUpdates = true;
        for (int i = 0; i < colorInputs.length; i++) {
            colorInputs[i].visible = i < GhostTracerClient.getLineCount();
            if (colorInputs[i].visible) {
                colorInputs[i].setValue(GhostTracerClient.formatLineColor(i));
            }
        }
        suppressInputUpdates = false;
    }

    private static String colorLabel(int rank) {
        return switch (rank) {
            case 0 -> "Nearest";
            case 1 -> "2nd nearest";
            case 2 -> "3rd nearest";
            default -> (rank + 1) + "th nearest";
        };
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
        graphics.centeredText(font, Component.literal("Number of tracer lines (1–10)"), center, 20, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Tracer colors (nearest first)"), center, 63, 0xFFFFFFFF);
        for (int i = 0; i < GhostTracerClient.getLineCount(); i++) {
            int columnCenter = center + (i < 5 ? -122 : 122);
            int y = 80 + (i % 5) * 23;
            graphics.centeredText(font, Component.literal(colorLabel(i)), columnCenter - 78, y + 6, 0xFFFFFFFF);
            graphics.fill(columnCenter + 83, y, columnCenter + 103, y + 20, GhostTracerClient.getLineColor(i));
            graphics.outline(columnCenter + 82, y - 1, 22, 22, 0xFFFFFFFF);
        }

        graphics.centeredText(font, Component.literal("Line width (px)"), center, 208, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("Maximum player-to-ghost Y difference (blocks)"), center, 273, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("View-angle weight: 0 = distance only; higher values favor ghosts ahead"), center, 338, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
