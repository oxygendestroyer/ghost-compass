package dev.oxyge.ghostcompass.mixin;

import dev.oxyge.ghostcompass.GhostCompassClient;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    private static final int GHOST_COMPASS$LINE_COLOR = 0xFF40E8FF;
    private static final float GHOST_COMPASS$LINE_WIDTH = 2.5F;

    @Inject(method = "extractLevel", at = @At("TAIL"))
    private void ghostCompass$renderTracer(DeltaTracker deltaTracker, Camera camera, float tickDelta, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.screen != null) {
            return;
        }

        Creeper ghost = GhostCompassClient.findNearestGhost(client);
        if (ghost == null) {
            return;
        }

        Vec3 lineStart = camera.position().add(new Vec3(camera.forwardVector()).scale(0.5));
        Vec3 ghostPosition = ghost.getEyePosition(tickDelta);

        try (Gizmos.TemporaryCollection ignored = ((LevelRenderer) (Object) this).collectPerFrameGizmos()) {
            Gizmos.line(lineStart, ghostPosition, GHOST_COMPASS$LINE_COLOR, GHOST_COMPASS$LINE_WIDTH)
                    .setAlwaysOnTop();
        }
    }
}
