package dev.oxyge.ghostcompass.mixin;

import dev.oxyge.ghostcompass.GhostCompassClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    private static final float GHOST_COMPASS$LINE_WIDTH_PIXELS = 3.0F;

    @Inject(method = "submitEntities", at = @At("TAIL"))
    private void ghostCompass$renderTracer(
            PoseStack poseStack,
            LevelRenderState renderState,
            SubmitNodeCollector collector,
            CallbackInfo ci
    ) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.screen != null) {
            return;
        }

        Creeper ghost = GhostCompassClient.findNearestGhost(client);
        if (ghost == null) {
            return;
        }

        CameraRenderState camera = renderState.cameraRenderState;
        Vec3 cameraPosition = camera.pos;
        Vec3 cameraForward = Vec3.directionFromRotation(camera.xRot, camera.yRot).normalize();
        Vec3 start = cameraForward.scale(0.5);
        Vec3 end = ghost.getEyePosition(client.getDeltaTracker().getGameTimeDeltaPartialTick(false))
                .subtract(cameraPosition);
        Vec3 lineDirection = end.subtract(start).normalize();
        Vec3 side = lineDirection.cross(cameraForward);
        if (side.lengthSqr() < 1.0e-8) {
            side = lineDirection.cross(new Vec3(0.0, 1.0, 0.0));
        }
        if (side.lengthSqr() < 1.0e-8) {
            side = new Vec3(1.0, 0.0, 0.0);
        }
        side = side.normalize();

        double verticalFov = Math.toRadians(client.options.fov().get());
        double pixelScale = Math.tan(verticalFov / 2.0)
                * GHOST_COMPASS$LINE_WIDTH_PIXELS
                / Math.max(1, client.getWindow().getHeight());
        double startHalfWidth = Math.max(0.001, Math.max(0.1, start.dot(cameraForward)) * pixelScale);
        double endHalfWidth = Math.max(0.001, Math.max(0.1, end.dot(cameraForward)) * pixelScale);
        Vec3 startOffset = side.scale(startHalfWidth);
        Vec3 endOffset = side.scale(endHalfWidth);
        int color = GhostCompassClient.getLineColor();

        collector.submitCustomGeometry(new PoseStack(), RenderTypes.debugQuads(), (pose, vertices) -> {
            addVertex(vertices, pose, start.subtract(startOffset), color);
            addVertex(vertices, pose, end.subtract(endOffset), color);
            addVertex(vertices, pose, end.add(endOffset), color);
            addVertex(vertices, pose, start.add(startOffset), color);
        });
    }

    private static void addVertex(VertexConsumer vertices, PoseStack.Pose pose, Vec3 point, int color) {
        vertices.addVertex(pose, (float) point.x, (float) point.y, (float) point.z).setColor(color);
    }
}
