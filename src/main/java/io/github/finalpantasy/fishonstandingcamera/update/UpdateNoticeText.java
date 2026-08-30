package io.github.finalpantasy.fishonstandingcamera.update;

import java.util.Objects;

public final class UpdateNoticeText {
    private UpdateNoticeText() {}

    public static String message(String modName, AvailableUpdate update) {
        Objects.requireNonNull(modName, "modName");
        Objects.requireNonNull(update, "update");
        return "%s %s is available (installed %s) — click to download"
                .formatted(modName, update.availableVersion(), update.installedVersion());
    }

    public static String hover(String modName) {
        Objects.requireNonNull(modName, "modName");
        return "Open the %s GitHub release".formatted(modName);
    }
}
