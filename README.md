# Abyssal Tide

A deep-water ambush encounter with a bubble tell, oxygen drain and a collectible breathing charm.

[Download the Forge JAR](https://github.com/softlys/abyssal-tide/releases/download/v1.0.0/abyssal_tide-1.0.0.jar) · [Java source and tests](src/main/java/dev/softlys/abyssal_tide/AbyssalTide.java)

## Play

Use **Minecraft Java 1.20.1**, **Forge 47.4.20** and Java 17. Copy the JAR into the mods directory of your Forge profile. For multiplayer install the same version on the server and clients. Try it in a new test world first.

Below Y=30, use a Tide Caller on the side of a submerged block. The adjacent block must contain water. Use a spacious, dark underwater cavern. The ritual summons a dormant 120-health guardian and consumes the caller in survival. No arena blocks are changed.

Bubbles mark the sleeping boss. You have five seconds to retreat. After that, a survival player within five blocks triggers the ambush. A direct hit bypasses the delay. The boss wakes, pushes nearby swimmers away once and switches to normal guardian combat. Within ten blocks the current pulls swimmers inward and consumes ten extra air units every half second unless they have Water Breathing or Conduit Power. Rapid ascent inflicts Mining Fatigue II.

The Abyssal Pearl drops on death. Keep it in your off hand while submerged to maintain Night Vision and Water Breathing. Test on non-Peaceful difficulty. You can receive a test pearl with `/give @s abyssal_tide:abyssal_pearl`.

## Crafting

Use a shapeless recipe on a crafting table. Each line makes one item.

- **Tide Caller** — nautilus shell + prismarine shard + soul sand. Test with `/give @s abyssal_tide:tide_caller`.

## Build and verification

Install JDK 17 and Gradle 8.8. From the repository root run

```sh
gradle build
gradle runGameTestServer
```

The first build downloads Forge and the official mappings. The reobfuscated mod is in `build/libs/abyssal_tide-1.0.0.jar`. The GameTest server uses the included 5 × 5 fixture. Test cases include `ambushTransition`, `earlyAttack`. They exercise selected rules, not a complete multiplayer playthrough.
