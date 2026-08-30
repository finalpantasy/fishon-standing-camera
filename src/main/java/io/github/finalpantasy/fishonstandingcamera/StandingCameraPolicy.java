package io.github.finalpantasy.fishonstandingcamera;

public final class StandingCameraPolicy {
    private StandingCameraPolicy() {
    }

    public static boolean shouldKeepStandingCamera(
            boolean enabled,
            boolean firstPerson,
            boolean sneakInputActive,
            boolean crouchingPose,
            boolean holdingFishingRod,
            boolean onlyWhileHoldingFishingRod) {
        return enabled
                && firstPerson
                && (sneakInputActive || crouchingPose)
                && (holdingFishingRod || !onlyWhileHoldingFishingRod);
    }
}
