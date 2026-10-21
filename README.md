# FishOn Standing Camera

[![Support me on Ko-fi](https://img.shields.io/badge/Ko--fi-buy%20me%20a%20coffee-FF5E5B?logo=ko-fi&logoColor=white)](https://ko-fi.com/finalpantasy)

An unofficial client-only Fabric mod for Minecraft 1.21.11. It keeps the first-person camera at standing
eye height while FishOnMC uses the vanilla Sneak action for fishing tension.

It does **not** disable Sneak. FishOnMC still receives the real input, the player still crouches, and
movement, collision, ledge protection, posture, and networking remain unchanged.

This project is not affiliated with or endorsed by FishOnMC, Mojang, or Microsoft.

## Behavior preview

| Behavior while holding Sneak with a fishing rod | Vanilla client | With FishOn Standing Camera |
| --- | ---: | ---: |
| First-person camera lowers | Yes | **No** |
| FishOn tension control receives Sneak | Yes | **Yes** |
| Player remains genuinely crouched | Yes | **Yes** |
| Movement, collision, and ledge protection remain active | Yes | **Yes** |
| Sneak packets sent to the server | Yes | **Yes** |

The camera correction is applied during every rendered camera frame, avoiding the one-frame crouch dip
that occurs when correction is performed only during Minecraft's 20 Hz camera tick.

## Installation

1. Install Fabric Loader for Minecraft 1.21.11.
2. Download `fishon-standing-camera-1.1.0.jar` from the latest GitHub release.
3. Put the JAR in the selected Minecraft instance's `mods` folder.
4. Remove older copies of FishOn Standing Camera so exactly one version remains.
5. Restart Minecraft.

Fabric API is used for configuration initialization and should remain installed in the FishOnMC client.

## Configuration

The client creates `config/fishon-standing-camera.properties`:

```properties
enabled=true
onlyWhileHoldingFishingRod=true
```

- `enabled=false` restores vanilla camera behavior.
- `onlyWhileHoldingFishingRod=true` is the recommended FishOnMC-safe default.
- `onlyWhileHoldingFishingRod=false` keeps the first-person camera upright during all crouching.

## Update notifications

After the first world or server join in each Minecraft launch, the mod makes one anonymous HTTPS request
to GitHub for the latest stable FishOn Standing Camera release. If a newer version exists, it shows one
clickable local chat message linking to that release. Failures stay out of chat.

The request contains no Minecraft username, server address, world details, gameplay data, machine
identifier, or telemetry. The mod never downloads or installs an update automatically.

## FishOn visual suite

The three projects work independently and are designed to complement one another:

- [Rustic Fantasy 128 — Fish Only](https://github.com/finalpantasy/fishonmc-rustic-fantasy-128)
  replaces the fish artwork.
- [FishOn Fish Scale](https://github.com/finalpantasy/fishon-fish-scale)
  renders dropped catches at their recorded physical length.
- **FishOn Standing Camera** keeps the first-person view upright while using Sneak for fishing tension.

## Technical safety boundary

- Client-only; it does not need to be installed on the server.
- Does not cancel or remap Sneak input.
- Does not alter player pose, movement speed, collision, or ledge protection.
- Does not suppress or fabricate network packets.
- Its only network access is the disclosed once-per-launch GitHub update check; it sends no telemetry.
- Changes only the local first-person camera's interpolated eye height.
- By default, activates only while crouching in first person with a fishing rod in either hand.
- Third-person rendering and crouching without a fishing rod remain vanilla.

## Compatibility

- Minecraft 1.21.11
- Fabric Loader 0.19.3 or newer compatible release
- Java 21
- Fabric API 0.141.6+1.21.11 tested

## Build

Use the Java 21 runtime bundled with the Minecraft Launcher:

```powershell
$env:JAVA_HOME = 'C:\Program Files (x86)\Minecraft Launcher\runtime\java-runtime-delta\windows-x64\java-runtime-delta'
.\gradlew.bat clean test build --no-daemon
```

The remapped mod is written to `build/libs/fishon-standing-camera-1.1.0.jar`.

## Development disclosure

`finalpantasy` directed the behavior, safety constraints, testing, and release decisions. OpenAI coding
tools assisted with implementation, debugging, documentation, and validation.

## License

Released under the [MIT License](LICENSE).

## Support

Free hobby project. If it helps you, you can [buy me a coffee on Ko-fi](https://ko-fi.com/finalpantasy). Thank you!
