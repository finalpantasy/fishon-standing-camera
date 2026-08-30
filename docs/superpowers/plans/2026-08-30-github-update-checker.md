# FishOn Standing Camera GitHub Update Checker Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship FishOn Standing Camera 1.1.0 with a once-per-launch, clickable in-game notice when a newer stable GitHub release exists.

**Architecture:** Pure main-source classes parse and validate GitHub release JSON, compare numeric stable versions, and enforce the one-shot gate. A client-source adapter performs one asynchronous GitHub request after the first world join and schedules a local chat component on Minecraft's client thread.

**Tech Stack:** Java 21, Fabric Loader 0.19.3, Fabric API 0.141.6+1.21.11, Minecraft 1.21.11, Gson, JDK `HttpClient`, JUnit 5, Gradle/Loom.

## Global Constraints

- Check only `https://api.github.com/repos/finalpantasy/fishon-standing-camera/releases/latest`.
- Show at most one notice per Minecraft process and only for a strictly newer stable numeric version.
- Trust clickable URLs only under `https://github.com/finalpantasy/fishon-standing-camera/releases/`.
- Send no Minecraft identity, server, world, gameplay, machine, or telemetry data.
- Never download, install, or modify a mod automatically.
- Fail silently in chat; write only a concise log entry for errors.
- Preserve all camera, Sneak, pose, movement, collision, and networking behavior.

---

### Task 1: Pure release decision and one-shot gate

**Files:**
- Create: `src/main/java/io/github/finalpantasy/fishonstandingcamera/update/AvailableUpdate.java`
- Create: `src/main/java/io/github/finalpantasy/fishonstandingcamera/update/StableUpdatePolicy.java`
- Create: `src/main/java/io/github/finalpantasy/fishonstandingcamera/update/OneShotGate.java`
- Test: `src/test/java/io/github/finalpantasy/fishonstandingcamera/update/StableUpdatePolicyTest.java`
- Test: `src/test/java/io/github/finalpantasy/fishonstandingcamera/update/OneShotGateTest.java`

**Interfaces:**
- Produces: `record AvailableUpdate(String installedVersion, String availableVersion, URI releaseUri)`.
- Produces: `StableUpdatePolicy.find(String installedVersion, String responseJson, String owner, String repository): Optional<AvailableUpdate>`.
- Produces: `OneShotGate.tryStart(): boolean`.

- [ ] **Step 1: Write failing policy tests**

Cover leading-`v` normalization, newer/equal/older versions, prerelease and draft flags, malformed JSON/version data, missing fields, and trusted versus foreign release URLs. A valid fixture is:

```java
String json = """
        {"tag_name":"v1.1.0","html_url":"https://github.com/finalpantasy/fishon-standing-camera/releases/tag/v1.1.0","prerelease":false,"draft":false}
        """;
assertEquals("1.1.0", StableUpdatePolicy.find("1.0.1", json, "finalpantasy", "fishon-standing-camera").orElseThrow().availableVersion());
```

- [ ] **Step 2: Run the focused tests and confirm the missing-type failure**

Run: `./gradlew.bat test --tests "*StableUpdatePolicyTest" --tests "*OneShotGateTest" --no-daemon`

Expected: compilation fails because the new production types do not exist.

- [ ] **Step 3: Implement the minimal pure classes**

`StableUpdatePolicy.find` must parse with Gson, reject payloads over 65,536 characters, require `prerelease=false` and `draft=false`, normalize one leading `v`, accept one or more dot-separated non-negative integer segments, compare missing trailing segments as zero, and validate the HTTPS host and expected release-path prefix. `OneShotGate` wraps an `AtomicBoolean` and returns `compareAndSet(false, true)`.

- [ ] **Step 4: Run the focused tests**

Run: `./gradlew.bat test --tests "*StableUpdatePolicyTest" --tests "*OneShotGateTest" --no-daemon`

Expected: all focused tests pass.

- [ ] **Step 5: Commit the pure decision layer**

```powershell
git add src/main/java/io/github/finalpantasy/fishonstandingcamera/update src/test/java/io/github/finalpantasy/fishonstandingcamera/update
git commit -m "feat: add stable release update policy"
```

### Task 2: Asynchronous first-join check and clickable chat notice

**Files:**
- Create: `src/client/java/io/github/finalpantasy/fishonstandingcamera/update/GitHubUpdateChecker.java`
- Modify: `src/client/java/io/github/finalpantasy/fishonstandingcamera/FishOnStandingCameraClient.java`
- Modify: `src/main/resources/fabric.mod.json`
- Modify: `src/test/java/io/github/finalpantasy/fishonstandingcamera/ModMetadataTest.java`

**Interfaces:**
- Consumes: `StableUpdatePolicy.find(...)`, `AvailableUpdate`, and `OneShotGate.tryStart()`.
- Produces: `GitHubUpdateChecker.register(String modId, String modName, String owner, String repository, Logger logger): void`.

- [ ] **Step 1: Extend the metadata test first**

Assert that `fabric.mod.json` declares `"fabric-api": ">=0.141.6+1.21.11"`, because the first-join lifecycle event is now a runtime dependency.

- [ ] **Step 2: Run the metadata test and confirm it fails**

Run: `./gradlew.bat test --tests "*ModMetadataTest" --no-daemon`

Expected: failure because the Fabric API dependency is not yet declared.

- [ ] **Step 3: Add the client adapter and registration**

Register `ClientPlayConnectionEvents.JOIN`; use a `OneShotGate`; resolve the installed friendly version from `FabricLoader`; issue `HttpClient.sendAsync` with a five-second request timeout, `Accept: application/vnd.github+json`, `X-GitHub-Api-Version: 2022-11-28`, and `User-Agent: fishon-standing-camera-update-checker`; accept only HTTP 200 and UTF-8 response bodies no larger than 65,536 bytes. On a valid update, call `client.execute` and display a local aqua clickable component using `ClickEvent.OpenUrl` and `HoverEvent.ShowText`. Log failures without posting chat errors.

Call registration from `onInitializeClient` after loading configuration:

```java
GitHubUpdateChecker.register(
        "fishon-standing-camera",
        "FishOn Standing Camera",
        "finalpantasy",
        "fishon-standing-camera",
        LOGGER);
```

- [ ] **Step 4: Run tests and compile the client source set**

Run: `./gradlew.bat test build --no-daemon`

Expected: all tests pass and both remapped JARs build.

- [ ] **Step 5: Commit the client integration**

```powershell
git add src/client src/main/resources/fabric.mod.json src/test/java/io/github/finalpantasy/fishonstandingcamera/ModMetadataTest.java
git commit -m "feat: notify players about stable updates"
```

### Task 3: Release metadata, disclosure, and artifact verification

**Files:**
- Modify: `gradle.properties`
- Modify: `README.md`
- Modify: `CHANGELOG.md`
- Modify: `SHA256SUMS.txt`

**Interfaces:**
- Consumes: the verified Task 2 implementation.
- Produces: local release candidate `fishon-standing-camera-1.1.0.jar` and matching sources/checksums.

- [ ] **Step 1: Update release-facing files**

Set `mod_version=1.1.0`; update installation/build filenames; document the single anonymous GitHub request, clickable notice, silent failure behavior, and lack of automatic downloads; add a 1.1.0 changelog entry.

- [ ] **Step 2: Run the clean release build**

Run: `./gradlew.bat clean test build --no-daemon`

Expected: all tests pass and `build/libs/fishon-standing-camera-1.1.0.jar` plus the sources JAR exist.

- [ ] **Step 3: Regenerate and verify checksums**

Use `Get-FileHash -Algorithm SHA256` for the playable and sources JARs, write the two lowercase hashes and filenames to `SHA256SUMS.txt`, and independently read them back against fresh hashes.

- [ ] **Step 4: Inspect the final JAR**

Confirm the processed `fabric.mod.json` reports version 1.1.0, client-only environment, Minecraft 1.21.11, and Fabric API dependency; confirm the update classes are present and no unexpected artifacts are included.

- [ ] **Step 5: Commit the release candidate**

```powershell
git add gradle.properties README.md CHANGELOG.md SHA256SUMS.txt
git commit -m "chore: prepare standing camera 1.1.0"
```

- [ ] **Step 6: Stop before external publication**

Report local commit IDs and verification evidence. Do not push, tag, or create a GitHub release without explicit approval.
