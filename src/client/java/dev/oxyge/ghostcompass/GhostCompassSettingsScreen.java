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

    private final Screen parent;
    private EditBox colorInput;
    private Component status = Component.empty();
    private int statusColor = 0xFFFFFFFF;

    public GhostCompassSettingsScreen(Screen parent) {
        super(Component.literal("Ghost Compass 설정"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = width / 2;
        colorInput = addRenderableWidget(new EditBox(
                font,
                center - 125,
                74,
                160,
                20,
                Component.literal("선 색상 (#RRGGBB)")
        ));
        colorInput.setMaxLength(7);
        colorInput.setHint(Component.literal("#RRGGBB"));
        colorInput.setValue(GhostCompassClient.formatLineColor());

        addRenderableWidget(Button.builder(Component.literal("적용"), button -> applyColor())
                .bounds(center + 43, 74, 82, 20)
                .build());

        addRenderableWidget(Button.builder(Component.literal("−"), button -> adjustLineWidth(-WIDTH_STEP))
                .bounds(center - 72, 145, 40, 20)
                .build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustLineWidth(WIDTH_STEP))
                .bounds(center + 32, 145, 40, 20)
                .build());

        addRenderableWidget(Button.builder(Component.literal("−"), button -> adjustYDifference(-HEIGHT_STEP))
                .bounds(center - 72, 216, 40, 20)
                .build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> adjustYDifference(HEIGHT_STEP))
                .bounds(center + 32, 216, 40, 20)
                .build());

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(center - 100, height - 34, 200, 20)
                .build());
        setInitialFocus(colorInput);
    }

    private void applyColor() {
        if (!GhostCompassClient.isValidLineColorHex(colorInput.getValue())) {
            setStatus("#RRGGBB 형식의 6자리 색상을 입력하세요.", 0xFFFF7070);
            return;
        }
        if (GhostCompassClient.setLineColorHex(colorInput.getValue())) {
            colorInput.setValue(GhostCompassClient.formatLineColor());
            setStatus("색상을 저장했습니다.", 0xFF80FF80);
        } else {
            setStatus("색상은 변경됐지만 설정 파일에 저장하지 못했습니다.", 0xFFFF7070);
        }
    }

    private void adjustLineWidth(float amount) {
        boolean saved = GhostCompassClient.setLineWidthPixels(GhostCompassClient.getLineWidthPixels() + amount);
        setStatus(saved ? "선 굵기를 저장했습니다." : "설정을 저장하지 못했습니다.", saved ? 0xFF80FF80 : 0xFFFF7070);
    }

    private void adjustYDifference(double amount) {
        boolean saved = GhostCompassClient.setMaxVerticalDifference(
                GhostCompassClient.getMaxVerticalDifference() + amount
        );
        setStatus(saved ? "Y 차이 설정을 저장했습니다." : "설정을 저장하지 못했습니다.", saved ? 0xFF80FF80 : 0xFFFF7070);
    }

    private void setStatus(String message, int color) {
        status = Component.literal(message);
        statusColor = color;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int center = width / 2;
        graphics.centeredText(font, Component.literal("선 색상"), center, 56, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("선 굵기: " + String.format(Locale.ROOT, "%.1f px", GhostCompassClient.getLineWidthPixels())), center, 127, 0xFFFFFFFF);
        graphics.centeredText(font, Component.literal("플레이어와 고스트 Y 차이: " + String.format(Locale.ROOT, "%.1f 블록", GhostCompassClient.getMaxVerticalDifference())), center, 198, 0xFFFFFFFF);
        if (!status.getString().isEmpty()) {
            graphics.centeredText(font, status, center, 252, statusColor);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
