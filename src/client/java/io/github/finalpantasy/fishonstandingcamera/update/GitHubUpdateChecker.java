package io.github.finalpantasy.fishonstandingcamera.update;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import org.slf4j.Logger;

public final class GitHubUpdateChecker {
    private static final int MAX_RESPONSE_BYTES = 65_536;
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(5);

    private final String modId;
    private final String modName;
    private final String owner;
    private final String repository;
    private final Logger logger;
    private final URI endpoint;
    private final HttpClient httpClient;
    private final OneShotGate gate = new OneShotGate();

    private GitHubUpdateChecker(
            String modId, String modName, String owner, String repository, Logger logger) {
        this.modId = modId;
        this.modName = modName;
        this.owner = owner;
        this.repository = repository;
        this.logger = logger;
        this.endpoint = URI.create(
                "https://api.github.com/repos/%s/%s/releases/latest".formatted(owner, repository));
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    public static void register(
            String modId, String modName, String owner, String repository, Logger logger) {
        GitHubUpdateChecker checker =
                new GitHubUpdateChecker(modId, modName, owner, repository, logger);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> checker.check(client));
    }

    private void check(Minecraft client) {
        if (!gate.tryStart()) {
            return;
        }

        Optional<String> installedVersion = FabricLoader.getInstance()
                .getModContainer(modId)
                .map(container -> container.getMetadata().getVersion().getFriendlyString());
        if (installedVersion.isEmpty()) {
            logger.warn("Update check skipped: installed version metadata is unavailable");
            return;
        }

        HttpRequest request = HttpRequest.newBuilder(endpoint)
                .timeout(REQUEST_TIMEOUT)
                .header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .header("User-Agent", modId + "-update-checker")
                .GET()
                .build();

        httpClient
                .sendAsync(request, HttpResponse.BodyHandlers.ofByteArray())
                .thenAccept(response -> handleResponse(client, installedVersion.get(), response))
                .exceptionally(error -> {
                    logger.warn("Update check failed: {}", rootCause(error).getClass().getSimpleName());
                    return null;
                });
    }

    private void handleResponse(
            Minecraft client, String installedVersion, HttpResponse<byte[]> response) {
        if (response.statusCode() != 200) {
            logger.warn("Update check skipped: GitHub returned HTTP {}", response.statusCode());
            return;
        }
        byte[] body = response.body();
        if (body == null || body.length > MAX_RESPONSE_BYTES) {
            logger.warn("Update check skipped: GitHub response was empty or too large");
            return;
        }

        String json = new String(body, StandardCharsets.UTF_8);
        Optional<AvailableUpdate> update =
                StableUpdatePolicy.find(installedVersion, json, owner, repository);
        if (update.isEmpty()) {
            logger.debug("No newer trusted stable release was found");
            return;
        }

        client.execute(() -> showNotice(client, update.get()));
    }

    private void showNotice(Minecraft client, AvailableUpdate update) {
        if (client.player == null) {
            logger.debug("Update notice skipped because the player left before the check completed");
            return;
        }

        Component notice = Component.literal(UpdateNoticeText.message(modName, update))
                .withStyle(style -> style.withColor(ChatFormatting.AQUA)
                        .withUnderlined(true)
                        .withClickEvent(new ClickEvent.OpenUrl(update.releaseUri()))
                        .withHoverEvent(new HoverEvent.ShowText(
                                Component.literal(UpdateNoticeText.hover(modName)))));
        client.player.displayClientMessage(notice, false);
    }

    private static Throwable rootCause(Throwable error) {
        Throwable current = error;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current;
    }
}
