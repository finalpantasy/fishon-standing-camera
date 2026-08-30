package io.github.finalpantasy.fishonstandingcamera.update;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;
import org.junit.jupiter.api.Test;

final class UpdateNoticeTextTest {
    @Test
    void namesTheModBothVersionsAndTheAction() {
        AvailableUpdate update = new AvailableUpdate(
                "1.0.1",
                "1.1.0",
                URI.create("https://github.com/finalpantasy/fishon-standing-camera/releases/tag/v1.1.0"));

        assertEquals(
                "FishOn Standing Camera 1.1.0 is available (installed 1.0.1) — click to download",
                UpdateNoticeText.message("FishOn Standing Camera", update));
        assertEquals(
                "Open the FishOn Standing Camera GitHub release",
                UpdateNoticeText.hover("FishOn Standing Camera"));
    }
}
