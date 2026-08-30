package io.github.finalpantasy.fishonstandingcamera;

import io.github.finalpantasy.fishonstandingcamera.update.GitHubUpdateChecker;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FishOnStandingCameraClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("FishOn Standing Camera");
    private static final String CONFIG_FILE_NAME = "fishon-standing-camera.properties";
    private static volatile StandingCameraConfig config = new StandingCameraConfig(true, true);

    @Override
    public void onInitializeClient() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE_NAME);
        config = StandingCameraConfig.load(configPath);
        LOGGER.info(
                "Loaded: enabled={}, onlyWhileHoldingFishingRod={}",
                config.enabled(),
                config.onlyWhileHoldingFishingRod());
        GitHubUpdateChecker.register(
                "fishon-standing-camera",
                "FishOn Standing Camera",
                "finalpantasy",
                "fishon-standing-camera",
                LOGGER);
    }

    public static StandingCameraConfig config() {
        return config;
    }
}
