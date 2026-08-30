package io.github.finalpantasy.fishonstandingcamera;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public record StandingCameraConfig(boolean enabled, boolean onlyWhileHoldingFishingRod) {
    private static final StandingCameraConfig DEFAULTS = new StandingCameraConfig(true, true);

    public static StandingCameraConfig load(Path path) {
        if (Files.notExists(path)) {
            DEFAULTS.save(path);
            return DEFAULTS;
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            properties.load(input);
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to read " + path, exception);
        }

        return new StandingCameraConfig(
                parseBoolean(properties.getProperty("enabled"), DEFAULTS.enabled),
                parseBoolean(
                        properties.getProperty("onlyWhileHoldingFishingRod"),
                        DEFAULTS.onlyWhileHoldingFishingRod));
    }

    public void save(Path path) {
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(enabled));
        properties.setProperty(
                "onlyWhileHoldingFishingRod",
                Boolean.toString(onlyWhileHoldingFishingRod));

        try {
            Files.createDirectories(path.getParent());
            try (OutputStream output = Files.newOutputStream(path)) {
                properties.store(
                        output,
                        "FishOn Standing Camera - preserves real Sneak while keeping the fishing camera upright");
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to write " + path, exception);
        }
    }

    private static boolean parseBoolean(String value, boolean fallback) {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        return fallback;
    }
}
