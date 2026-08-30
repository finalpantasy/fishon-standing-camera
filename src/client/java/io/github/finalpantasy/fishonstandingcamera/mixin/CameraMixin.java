package io.github.finalpantasy.fishonstandingcamera.mixin;

import io.github.finalpantasy.fishonstandingcamera.FishOnStandingCameraClient;
import io.github.finalpantasy.fishonstandingcamera.StandingCameraConfig;
import io.github.finalpantasy.fishonstandingcamera.StandingCameraPolicy;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    private Entity entity;

    @Shadow
    private float eyeHeight;

    @Shadow
    private float eyeHeightOld;

    @Inject(method = "setup", at = @At("HEAD"))
    private void fishonStandingCamera$pinHeightForRenderFrame(
            Level level,
            Entity setupEntity,
            boolean detached,
            boolean mirrored,
            float partialTick,
            CallbackInfo callbackInfo) {
        if (setupEntity instanceof LocalPlayer player && fishonStandingCamera$shouldKeepStanding(player)) {
            fishonStandingCamera$setStandingHeight(player);
        }
    }

    @Redirect(
            method = "tick",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/Camera;eyeHeight:F",
                    opcode = Opcodes.PUTFIELD))
    private void fishonStandingCamera$replaceInterpolatedHeight(Camera camera, float vanillaEyeHeight) {
        if (entity instanceof LocalPlayer player && fishonStandingCamera$shouldKeepStanding(player)) {
            fishonStandingCamera$setStandingHeight(player);
            return;
        }

        eyeHeight = vanillaEyeHeight;
    }

    private boolean fishonStandingCamera$shouldKeepStanding(LocalPlayer player) {
        Minecraft minecraft = Minecraft.getInstance();
        StandingCameraConfig config = FishOnStandingCameraClient.config();
        boolean holdingFishingRod = player.getMainHandItem().is(Items.FISHING_ROD)
                || player.getOffhandItem().is(Items.FISHING_ROD);
        boolean sneakInputActive = minecraft.options.keyShift.isDown() || player.isShiftKeyDown();

        return StandingCameraPolicy.shouldKeepStandingCamera(
                config.enabled(),
                minecraft.options.getCameraType().isFirstPerson(),
                sneakInputActive,
                player.isCrouching(),
                holdingFishingRod,
                config.onlyWhileHoldingFishingRod());
    }

    private void fishonStandingCamera$setStandingHeight(LocalPlayer player) {
        float standingEyeHeight = player.getEyeHeight(Pose.STANDING);
        eyeHeightOld = standingEyeHeight;
        eyeHeight = standingEyeHeight;
    }
}
