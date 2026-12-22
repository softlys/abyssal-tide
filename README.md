# Abyssal Tide

A deep-water ambush encounter with a bubble tell, oxygen drain and a collectible breathing charm.

[Download the Forge JAR](https://github.com/softlys/abyssal-tide/releases/download/v1.1.0/abyssal_tide-1.1.0.jar) · [Java source and tests](src/main/java/dev/softlys/abyssal_tide/AbyssalTide.java)

![Abyssal Tide art](art/items.gif)

[Technical audit](docs/AUDIT.md) · [Design case](docs/CASE_STUDY.md) · [Test record](QA_REPORT.md) · [Release notes](CHANGELOG.md)

## What's new in 1.1

Anchor by crouching on the seabed. This blocks the initial surge, extra oxygen drain and inward pull. Cover also stops the current. Normal drowning and guardian attacks still apply, so decide when to leave cover to attack.

## Play

Use **Minecraft Java 1.20.1**, **Forge 47.4.20** and Java 17. Copy the JAR into the mods directory of your Forge profile. For multiplayer install the same version on the server and clients. Try it in a new test world first. This mod runs independently and requires no other gameplay mods. Replace any previous version before launching.

Below Y=30, use a Tide Caller on the side of a submerged block. The adjacent block must contain water. Use a spacious, dark underwater cavern. The ritual summons a dormant 120-health guardian and consumes the caller in survival. No arena blocks are changed.

Bubbles mark the sleeping boss. You have five seconds to retreat. After that, a survival player within five blocks triggers the ambush. A direct hit bypasses the delay. A proximity wake pushes exposed swimmers away once before normal guardian combat. Attacking early skips the initial push. Within ten blocks the current pulls swimmers inward and consumes ten extra air units every half second unless they have Water Breathing or Conduit Power. Rapid ascent inflicts Mining Fatigue II.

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

The first build downloads Forge and the official mappings. The reobfuscated mod is in `build/libs/abyssal_tide-1.1.0.jar`. The GameTest server uses the included 5 × 5 fixture. See the QA report for coverage and outstanding playtests.

## Art and sound

The preview above uses the shipped pixel artwork. The editable palette, layer coordinates and three-note score are in [art/source](art/source). The mod loads its finished resources from [src/main/resources](src/main/resources). See the [contribution guide](CONTRIBUTING.md) to regenerate them.
