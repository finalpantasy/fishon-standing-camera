package io.github.finalpantasy.fishonstandingcamera.update;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.math.BigInteger;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public final class StableUpdatePolicy {
    private static final int MAX_RESPONSE_CHARACTERS = 65_536;
    private static final Pattern VERSION_PATTERN = Pattern.compile("[0-9]+(?:\\.[0-9]+)*");
    private static final Pattern REPOSITORY_PART_PATTERN = Pattern.compile("[A-Za-z0-9_.-]+");

    private StableUpdatePolicy() {}

    public static Optional<AvailableUpdate> find(
            String installedVersion, String responseJson, String owner, String repository) {
        if (responseJson == null
                || responseJson.length() > MAX_RESPONSE_CHARACTERS
                || !validRepositoryPart(owner)
                || !validRepositoryPart(repository)) {
            return Optional.empty();
        }

        try {
            JsonElement root = JsonParser.parseString(responseJson);
            if (!root.isJsonObject()) {
                return Optional.empty();
            }

            JsonObject release = root.getAsJsonObject();
            if (!requiredFalse(release, "prerelease") || !requiredFalse(release, "draft")) {
                return Optional.empty();
            }

            Optional<String> tag = requiredString(release, "tag_name");
            Optional<String> page = requiredString(release, "html_url");
            Optional<NumericVersion> installed = NumericVersion.parse(installedVersion);
            Optional<NumericVersion> available = tag.flatMap(NumericVersion::parse);
            if (installed.isEmpty()
                    || available.isEmpty()
                    || available.get().compareTo(installed.get()) <= 0) {
                return Optional.empty();
            }

            Optional<URI> releaseUri = page.flatMap(value -> trustedReleaseUri(value, owner, repository));
            if (releaseUri.isEmpty()) {
                return Optional.empty();
            }

            return Optional.of(new AvailableUpdate(
                    installed.get().display(), available.get().display(), releaseUri.get()));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    private static boolean validRepositoryPart(String value) {
        return value != null && REPOSITORY_PART_PATTERN.matcher(value).matches();
    }

    private static boolean requiredFalse(JsonObject object, String fieldName) {
        JsonElement value = object.get(fieldName);
        return value != null
                && value.isJsonPrimitive()
                && value.getAsJsonPrimitive().isBoolean()
                && !value.getAsBoolean();
    }

    private static Optional<String> requiredString(JsonObject object, String fieldName) {
        JsonElement value = object.get(fieldName);
        if (value == null
                || !value.isJsonPrimitive()
                || !value.getAsJsonPrimitive().isString()) {
            return Optional.empty();
        }
        String text = value.getAsString();
        return text.isBlank() ? Optional.empty() : Optional.of(text);
    }

    private static Optional<URI> trustedReleaseUri(String value, String owner, String repository) {
        try {
            URI uri = URI.create(value);
            String expectedPathPrefix = "/" + owner + "/" + repository + "/releases/tag/";
            String rawPath = uri.getRawPath();
            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || uri.getHost() == null
                    || !"github.com".equals(uri.getHost().toLowerCase(Locale.ROOT))
                    || uri.getPort() != -1
                    || uri.getUserInfo() != null
                    || uri.getRawQuery() != null
                    || uri.getRawFragment() != null
                    || rawPath == null
                    || !rawPath.startsWith(expectedPathPrefix)
                    || rawPath.length() == expectedPathPrefix.length()) {
                return Optional.empty();
            }
            return Optional.of(uri);
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    private record NumericVersion(String display, List<BigInteger> segments)
            implements Comparable<NumericVersion> {
        static Optional<NumericVersion> parse(String raw) {
            if (raw == null) {
                return Optional.empty();
            }
            String normalized = raw.strip();
            if (normalized.startsWith("v") || normalized.startsWith("V")) {
                normalized = normalized.substring(1);
            }
            if (!VERSION_PATTERN.matcher(normalized).matches()) {
                return Optional.empty();
            }

            String[] parts = normalized.split("\\.");
            List<BigInteger> segments = new ArrayList<>(parts.length);
            for (String part : parts) {
                segments.add(new BigInteger(part));
            }
            return Optional.of(new NumericVersion(normalized, List.copyOf(segments)));
        }

        @Override
        public int compareTo(NumericVersion other) {
            int count = Math.max(segments.size(), other.segments.size());
            for (int index = 0; index < count; index++) {
                BigInteger left = index < segments.size() ? segments.get(index) : BigInteger.ZERO;
                BigInteger right = index < other.segments.size() ? other.segments.get(index) : BigInteger.ZERO;
                int comparison = left.compareTo(right);
                if (comparison != 0) {
                    return comparison;
                }
            }
            return 0;
        }
    }
}
