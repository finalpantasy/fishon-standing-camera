package io.github.finalpantasy.fishonstandingcamera.update;

import java.net.URI;

public record AvailableUpdate(
        String installedVersion, String availableVersion, URI releaseUri) {}
