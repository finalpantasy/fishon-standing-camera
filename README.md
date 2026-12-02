# FishOn Standing Camera

An unofficial, client-only Fabric mod for Minecraft 1.21.11. While FishOnMC uses Sneak for fishing tension, it keeps the first-person camera at standing eye height.

Sneak still reaches the game. The player crouches normally; movement, collision, ledge protection, posture, and networking stay active.

## Install or update

Requires Minecraft 1.21.11, Fabric Loader 0.19.3 or newer, Fabric API 0.141.6+1.21.11 (tested), and Java 21. Install it on the client only.

Download the [1.1.0 release jar](https://github.com/finalpantasy/fishon-standing-camera/releases/tag/v1.1.0). Remove older FishOn Standing Camera jars, place the new one in the selected instance's mods folder, and restart Minecraft.

After the first world or server join in a game launch, the mod checks GitHub for a newer stable release and shows a clickable local message. It never downloads or installs a jar. Replace the jar manually to update.

## Configuration and behavior

The first client launch creates config/fishon-standing-camera.properties:

```properties
enabled=true
onlyWhileHoldingFishingRod=true
```

Set enabled=false to restore vanilla camera behavior. Set onlyWhileHoldingFishingRod=false to keep the camera upright while crouching with any item. By default, the change applies only in first person while crouching with a fishing rod in either hand; third-person view remains vanilla.

The mod cancels or fabricates no inputs or packets. It changes only the local first-person camera's interpolated eye height. It is not affiliated with FishOnMC, Mojang, or Microsoft.

## Build and license

Use Java 21:

```powershell
.\gradlew.bat clean test build --no-daemon
```

The remapped mod is written to build/libs. FishOn Standing Camera is MIT licensed. The maintainer directed the behavior, safety constraints, testing, and release decisions; coding tools assisted implementation and validation.
