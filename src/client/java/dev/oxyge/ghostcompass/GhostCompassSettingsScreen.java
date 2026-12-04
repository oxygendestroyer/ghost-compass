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
    private Component status = Component.empty();

    public GhostCompassSettingsScreen(Screen parent) {
        super(Component.literal("Ghost Compass 설정"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = width / 2;
        colorInput = addRenderableWidget(new EditBox(
                font, center - 121, 71, 125, 20, Component.literal("선 색상 (#RRGGBB)")
        ));
        colorInput.setMaxLength(7);
        colorInput.setHint(Component.literal("#RRGGBB"));
        colorInput.setValue(GhostCompassClient.formatLineColor());
        addRenderableWidget(Button.builder(Component.literal("적용"), button -> applyColor())
                .bounds(center + 42, 71, 80, 20)
                .build());

        lineWidthInput = addRenderableWidget(new EditBox(
                font, center - 91, 132, 100, 20, Component.literal("픽셀")
        ));
        lineWidthInput.setMaxLength(5);
        setLineWidthInputValue();
        addRenderableWidget(Button.builder(Component.literal("−"), button -> adjustLineWidth(-WIDTH_STEP))
                .bounds(center - 130, 132, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustLineWidth(WIDTH_STEP))
                .bounds(center + 17, 132, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("적용"), button -> applyLineWidth())
                .bounds(center + 57, 132, 73, 20).build());

        yDifferenceInput = addRenderableWidget(new EditBox(
                font, center - 91, 211, 100, 20, Component.literal("블록")
        ));
        yDifferenceInput.setMaxLength(6);
        setYDifferenceInputValue();
        addRenderableWidget(Button.builder(Component.literal("−"), button -> adjustYDifference(-HEIGHT_STEP))
                .bounds(center - 130, 211, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustYDifference(HEIGHT_STEP))
                .bounds(center + 17, 211, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("적용"), button -> applyYDifference())
                .bounds(center + 57, 211, 73, 20).build());

        angleWeightInput = addRenderableWidget(new EditBox(
                font, center - 91, 290, 100, 20, Component.literal("가중치")
        ));
        angleWeightInput.setMaxLength(6);
        setAngleWeightInputValue();
        addRenderableWidget(Button.builder(Component.literal("−"), button -> adjustAngleWeight(-ANGLE_WEIGHT_STEP))
                .bounds(center - 130, 290, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustAngleWeight(ANGLE_WEIGHT_STEP))
                .bounds(center + 17, 290, 32, 20).build());
        addRenderableWidget(Button.builder(Component.literal("적용"), button -> applyAngleWeight())
                .bounds(center + 57, 290, 73, 20).build());

        addRenderableWidget(Button.builder(Component.literal("완료"), button -> onClose())
                .bounds(center - 100, height - 34, 200, 20)
                .build());
        setInitialFocus(colorInput);
    }

    private void applyColor() {
        if (!GhostCompassClient.isValidLineColorHex(colorInput.getValue())) {
            showError("#RRGGBB 형식의 6자리 색상을 입력하세요.");
            return;
        }
        if (!GhostCompassClient.setLineColorHex(colorInput.getValue())) {
            showError("색상을 설정 파일에 저장하지 못했습니다.");
            return;
        }
        colorInput.setValue(GhostCompassClient.formatLineColor());
        clearStatus();
    }

    private void adjustLineWidth(float amount) {
        if (GhostCompassClient.setLineWidthPixels(GhostCompassClient.getLineWidthPixels() + amount)) {
            setLineWidthInputValue();
            clearStatus();
        } else {
            showError("선 굵기를 저장하지 못했습니다.");
        }
    }

    private void adjustYDifference(double amount) {
        if (GhostCompassClient.setMaxVerticalDifference(GhostCompassClient.getMaxVerticalDifference() + amount)) {
            setYDifferenceInputValue();
            clearStatus();
        } else {
            showError("Y 차이를 저장하지 못했습니다.");
        }
    }

    private void adjustAngleWeight(double amount) {
        if (GhostCompassClient.setViewAngleWeight(GhostCompassClient.getViewAngleWeight() + amount)) {
            setAngleWeightInputValue();
            clearStatus();
        } else {
            showError("각도 가중치를 저장하지 못했습니다.");
        }
    }

    private void applyLineWidth() {
        Double value = parseNumber(lineWidthInput.getValue());
        if (value == null || value < 1.0 || value > 8.0) {
            showError("선 굵기는 1~8 px 사이로 입력하세요.");
            return;
        }
        if (GhostCompassClient.setLineWidthPixels(value.floatValue())) {
            setLineWidthInputValue();
            clearStatus();
        } else {
            showError("선 굵기를 저장하지 못했습니다.");
        }
    }

    private void applyYDifference() {
        Double value = parseNumber(yDifferenceInput.getValue());
        if (value == null || value < 0.5 || value > 10.0) {
            showError("Y 차이는 0.5~10 블록 사이로 입력하세요.");
            return;
        }
        if (GhostCompassClient.setMaxVerticalDifference(value)) {
            setYDifferenceInputValue();
            clearStatus();
        } else {
            showError("Y 차이를 저장하지 못했습니다.");
        }
    }

    private void applyAngleWeight() {
        Double value = parseNumber(angleWeightInput.getValue());
        if (value == null || value < 0.0 || value > 6.0) {
            showError("각도 가중치는 0~6 사이로 입력하세요. 0이면 거리만 계산합니다.");
            return;
        }
        if (GhostCompassClient.setViewAngleWeight(value)) {
            setAngleWeightInputValue();
            clearStatus();
        } else {
            showError("각도 가중치를 저장하지 못했습니다.");
        }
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

    private void showError(String message) {
        status = Component.literal(message);
    }

    private void clearStatus() {
        status = Component.empty();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int center = width / 2;
        graphics.centeredText(font, Component.literal("선 색상"), center, 53, 0xFFFFFFFF);
        graphics.fill(center + 12, 71, center + 32, 91, GhostCompassClient.getLineColor());
        graphics.outline(center + 11, 70, 22, 22, 0xFFFFFFFF);

        graphics.centeredText(font, Component.literal("선 굵기 (px)"), center, 115, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("플레이어와 고스트의 최대 Y 차이 (블록)"), center, 194, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("시야 각도 가중치: 0은 거리만, 높을수록 앞쪽 우선"), center, 273, 0xFFFFFFFF);
        if (!status.getString().isEmpty()) {
            graphics.centeredText(font, status, center, 330, 0xFFFF7070);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
