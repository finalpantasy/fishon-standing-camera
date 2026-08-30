# GitHub Update Checker Design

## Scope

Add a client-only update checker to FishOn Standing Camera and FishOn Fish Scale. Each mod checks its own GitHub repository independently and notifies the local player when a newer stable release is available. The checker never downloads, installs, or modifies files.

This design applies to:

- `finalpantasy/fishon-standing-camera`
- `finalpantasy/fishon-fish-scale`

The Rustic Fantasy resource pack and unpublished workspace experiments are outside this scope.

## User experience

The first time the client joins a world or server during a Minecraft launch, each installed mod starts one background update check. If GitHub reports a stable version newer than the installed version, that mod posts one local chat message containing:

- the mod name;
- the installed and available versions;
- a clickable link to the matching GitHub release.

The message appears at most once per mod per Minecraft launch. Equal versions, older releases, prereleases, network failures, rate limits, invalid responses, and timeouts do not create chat messages.

## Architecture

Each repository owns a small update-checking package with four responsibilities:

1. A release client asynchronously requests GitHub's latest stable release endpoint with Java's HTTP client, a short timeout, and a descriptive user-agent.
2. A response parser extracts the release tag and release-page URL from the JSON response.
3. Version comparison normalizes a leading `v` and compares numeric release segments without treating malformed versions as updates.
4. A client notifier schedules the result back onto Minecraft's client thread and constructs the clickable local chat component.

The mod's client initializer registers a first-join callback. A process-local guard starts the checker once and suppresses duplicate checks after disconnects or server changes. The network operation never blocks the render or networking thread.

The two repositories keep separate copies of the small component. This avoids adding a shared runtime dependency or coupling either mod's releases to the other repository.

## Data and trust boundaries

The request is an unauthenticated HTTPS GET to the mod's public GitHub Releases API endpoint. It includes no Minecraft username, server address, world details, gameplay data, machine identifier, or telemetry. The response is treated as untrusted: parsing is bounded, malformed data fails closed, and a clickable URL is accepted only when it is HTTPS and belongs to the expected `github.com/finalpantasy/<repository>/releases/` path.

The checker performs no automatic download or installation. It does not touch the mods directory, configuration, player state, packets, inputs, rendering decisions, or server behavior.

FishOn Fish Scale's README must replace the existing blanket "no network requests" statement with the exact once-per-launch GitHub check and its privacy boundary. FishOn Standing Camera's README must disclose the same behavior. Fabric metadata and dependency declarations must remain accurate after the lifecycle callback is added.

## Failure handling

HTTP errors, redirects outside the trusted release path, timeouts, interrupted requests, invalid JSON, missing fields, and unparseable versions produce a concise log entry and no player-facing error. An update notice is shown only after a complete, trusted, newer-version result.

## Verification

Each repository adds deterministic unit tests for:

- leading-`v` normalization and numeric version ordering;
- equal, older, and newer release decisions;
- malformed versions and malformed JSON failing closed;
- prerelease responses not creating stable update notices;
- trusted and untrusted release URLs;
- the once-per-launch guard;
- notification content containing the mod name, both versions, and the release link.

Both repositories must pass their full Gradle test and build tasks. The built JAR metadata and contents will be inspected to confirm the installed version, client-only environment, declared dependencies, and update-checker classes. Publishing new GitHub releases remains a separate explicitly approved action.
