package io.github.finalpantasy.fishonstandingcamera;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

final class StandingCameraConfigTest {
    @TempDir
    Path tempDirectory;

    @Test
    void createsNarrowSafeDefaultsWhenConfigIsMissing() throws Exception {
        Path configPath = tempDirectory.resolve("fishon-standing-camera.properties");

        Object config = load(configPath);

        assertTrue(booleanAccessor(config, "enabled"));
        assertTrue(booleanAccessor(config, "onlyWhileHoldingFishingRod"));
        assertTrue(Files.exists(configPath));
    }

    @Test
    void honorsExplicitAllItemsScopeAndDisabledState() throws Exception {
        Path configPath = tempDirectory.resolve("fishon-standing-camera.properties");
        Files.writeString(configPath, "enabled=false\nonlyWhileHoldingFishingRod=false\n");

        Object config = load(configPath);

        assertFalse(booleanAccessor(config, "enabled"));
        assertFalse(booleanAccessor(config, "onlyWhileHoldingFishingRod"));
    }

    @Test
    void treatsInvalidValuesAsSafeDefaults() throws Exception {
        Path configPath = tempDirectory.resolve("fishon-standing-camera.properties");
        Files.writeString(configPath, "enabled=maybe\nonlyWhileHoldingFishingRod=wat\n");

        Object config = load(configPath);

        assertTrue(booleanAccessor(config, "enabled"));
        assertTrue(booleanAccessor(config, "onlyWhileHoldingFishingRod"));
    }

    private static Object load(Path path) {
        try {
            Class<?> configClass = Class.forName("io.github.finalpantasy.fishonstandingcamera.StandingCameraConfig");
            Method load = configClass.getDeclaredMethod("load", Path.class);
            return load.invoke(null, path);
        } catch (ClassNotFoundException exception) {
            throw new AssertionError("StandingCameraConfig is not implemented yet", exception);
        } catch (NoSuchMethodException | IllegalAccessException exception) {
            throw new AssertionError("StandingCameraConfig has the wrong API", exception);
        } catch (InvocationTargetException exception) {
            throw new AssertionError("StandingCameraConfig load failed", exception.getCause());
        }
    }

    private static boolean booleanAccessor(Object config, String methodName) {
        try {
            return (boolean) config.getClass().getDeclaredMethod(methodName).invoke(config);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("StandingCameraConfig is missing " + methodName, exception);
        }
    }
}
