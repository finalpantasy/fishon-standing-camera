package io.github.finalpantasy.fishonstandingcamera;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

final class ModMetadataTest {
    @Test
    void metadataRestrictsModToClientAndMinecraft12111() throws Exception {
        String metadata = resource("/fabric.mod.json");

        assertTrue(metadata.contains("\"environment\": \"client\""));
        assertTrue(metadata.contains("\"minecraft\": \"~1.21.11\""));
        assertTrue(metadata.contains("\"fabric-api\": \">=0.141.6+1.21.11\""));
        assertTrue(metadata.contains("fishon-standing-camera.client.mixins.json"));
    }

    @Test
    void mixinConfigurationTargetsOnlyClientCameraCode() throws Exception {
        String mixins = resource("/fishon-standing-camera.client.mixins.json");

        assertTrue(mixins.contains("io.github.finalpantasy.fishonstandingcamera.mixin"));
        assertTrue(mixins.contains("CameraMixin"));
        assertTrue(mixins.contains("\"required\": true"));
    }

    private static String resource(String name) throws IOException {
        try (InputStream input = ModMetadataTest.class.getResourceAsStream(name)) {
            if (input == null) {
                throw new AssertionError(name + " has not been created yet");
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
