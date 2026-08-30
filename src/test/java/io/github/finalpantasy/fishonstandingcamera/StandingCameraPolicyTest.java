package io.github.finalpantasy.fishonstandingcamera;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;

final class StandingCameraPolicyTest {
    @Test
    void keepsCameraStandingForFirstPersonSneakingWithFishingRod() {
        assertTrue(shouldKeepStandingCamera(true, true, false, true, true, true));
    }

    @Test
    void activatesImmediatelyFromSneakInputBeforeCrouchingPoseUpdates() {
        assertTrue(shouldKeepStandingCamera(true, true, true, false, true, true));
    }

    @Test
    void leavesCameraVanillaWhenFeatureIsDisabled() {
        assertFalse(shouldKeepStandingCamera(false, true, true, true, true, true));
    }

    @Test
    void leavesCameraVanillaWhenPlayerIsNotSneaking() {
        assertFalse(shouldKeepStandingCamera(true, true, false, false, true, true));
    }

    @Test
    void leavesThirdPersonCameraVanilla() {
        assertFalse(shouldKeepStandingCamera(true, false, false, true, true, true));
    }

    @Test
    void leavesCameraVanillaWithoutRodUnderDefaultScope() {
        assertFalse(shouldKeepStandingCamera(true, true, false, true, false, true));
    }

    @Test
    void supportsOptionalAllItemsScope() {
        assertTrue(shouldKeepStandingCamera(true, true, false, true, false, false));
    }

    private static boolean shouldKeepStandingCamera(
            boolean enabled,
            boolean firstPerson,
            boolean sneakInputActive,
            boolean crouchingPose,
            boolean holdingFishingRod,
            boolean onlyWhileHoldingFishingRod) {
        try {
            Class<?> policy = Class.forName("io.github.finalpantasy.fishonstandingcamera.StandingCameraPolicy");
            Method method = policy.getDeclaredMethod(
                    "shouldKeepStandingCamera",
                    boolean.class,
                    boolean.class,
                    boolean.class,
                    boolean.class,
                    boolean.class,
                    boolean.class);
            return (boolean) method.invoke(
                    null,
                    enabled,
                    firstPerson,
                    sneakInputActive,
                    crouchingPose,
                    holdingFishingRod,
                    onlyWhileHoldingFishingRod);
        } catch (ClassNotFoundException exception) {
            throw new AssertionError("StandingCameraPolicy is not implemented yet", exception);
        } catch (NoSuchMethodException | IllegalAccessException exception) {
            throw new AssertionError("StandingCameraPolicy has the wrong API", exception);
        } catch (InvocationTargetException exception) {
            throw new AssertionError("StandingCameraPolicy threw unexpectedly", exception.getCause());
        }
    }
}
