package dev.oxyge.ghosttracer.mixin;

import dev.oxyge.ghosttracer.GhostTracerClient;
import dev.oxyge.ghosttracer.MinecraftScreenCompat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Inject(method = "submitEntities", at = @At("TAIL"))
    private void ghostCompass$renderTracer(
            PoseStack poseStack,
            LevelRenderState renderState,
            SubmitNodeCollector collector,
            CallbackInfo ci
    ) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || MinecraftScreenCompat.hasScreen(client)) {
            return;
        }

        CameraRenderState camera = renderState.cameraRenderState;
        Vec3 cameraPosition = camera.pos;
        Vec3 cameraForward = Vec3.directionFromRotation(camera.xRot, camera.yRot).normalize();
        Creeper ghost = GhostTracerClient.findNearestGhost(client, cameraForward);
        if (ghost == null) {
            return;
        }

        CameraRay cameraRay = getCameraRay(client, camera);
        Vec3 start = cameraRay.start();
        Vec3 renderedCameraForward = cameraRay.forward();
        Vec3 end = ghost.getEyePosition(client.getDeltaTracker().getGameTimeDeltaPartialTick(false))
                .subtract(cameraPosition);
        Vec3 lineDirection = end.subtract(start).normalize();
        Vec3 side = lineDirection.cross(renderedCameraForward);
        if (side.lengthSqr() < 1.0e-8) {
            side = lineDirection.cross(new Vec3(0.0, 1.0, 0.0));
        }
        if (side.lengthSqr() < 1.0e-8) {
            side = new Vec3(1.0, 0.0, 0.0);
        }
        side = side.normalize();

        double verticalFov = Math.toRadians(client.options.fov().get());
        double pixelScale = Math.tan(verticalFov / 2.0)
                * GhostTracerClient.getLineWidthPixels()
                / Math.max(1, client.getWindow().getHeight());
        double startHalfWidth = Math.max(0.001, Math.max(0.1, start.dot(renderedCameraForward)) * pixelScale);
        double endHalfWidth = Math.max(0.001, Math.max(0.1, end.dot(renderedCameraForward)) * pixelScale);
        Vec3 startOffset = side.scale(startHalfWidth);
        Vec3 endOffset = side.scale(endHalfWidth);
        int color = GhostTracerClient.getLineColor();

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

    private static CameraRay getCameraRay(Minecraft client, CameraRenderState camera) {
        PoseStack cameraShake = new PoseStack();
        CameraEntityRenderState entity = camera.entityRenderState;
        if (entity != null) {
            applyHurtTilt(cameraShake, client, entity);
            if (client.options.bobView().get() && entity.isPlayer) {
                applyViewBobbing(cameraShake, entity);
            }
        }

        Matrix4f inverseView = new Matrix4f(camera.viewRotationMatrix)
                .mul(cameraShake.last().pose())
                .invert();
        Vector3f start = inverseView.transformPosition(new Vector3f(0.0F, 0.0F, -0.5F));
        Vector3f forward = inverseView.transformDirection(new Vector3f(0.0F, 0.0F, -1.0F)).normalize();
        return new CameraRay(
                new Vec3(start.x, start.y, start.z),
                new Vec3(forward.x, forward.y, forward.z)
        );
    }

    private static void applyHurtTilt(PoseStack poseStack, Minecraft client, CameraEntityRenderState entity) {
        if (!entity.isLiving) {
            return;
        }

        if (entity.isDeadOrDying) {
            float deathTime = Math.min(entity.deathTime, 20.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(40.0F - 8000.0F / (deathTime + 200.0F)));
        }

        if (entity.hurtTime < 0.0F || entity.hurtDuration <= 0) {
            return;
        }

        float hurt = entity.hurtTime / entity.hurtDuration;
        hurt = (float) Math.sin(hurt * hurt * hurt * hurt * Math.PI);
        float hurtDirection = entity.hurtDir;
        poseStack.mulPose(Axis.YP.rotationDegrees(-hurtDirection));
        float tilt = (float) (-hurt * 14.0 * client.options.damageTiltStrength().get());
        poseStack.mulPose(Axis.ZP.rotationDegrees(tilt));
        poseStack.mulPose(Axis.YP.rotationDegrees(hurtDirection));
    }

    private static void applyViewBobbing(PoseStack poseStack, CameraEntityRenderState entity) {
        float walkDistance = entity.backwardsInterpolatedWalkDistance;
        float bob = entity.bob;
        float phase = walkDistance * Mth.PI;
        poseStack.translate(
                Mth.sin(phase) * bob * 0.5F,
                -Math.abs(Mth.cos(phase) * bob),
                0.0F
        );
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(phase) * bob * 3.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(Math.abs(Mth.cos(phase - 0.2F) * bob) * 5.0F));
    }

    private record CameraRay(Vec3 start, Vec3 forward) {}
}
