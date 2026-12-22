# Abyssal Tide

**Underwater boss fight** · Independent portfolio project · [Repository](https://github.com/softlys/abyssal-tide)

A deep-water ambush encounter with a bubble tell, oxygen drain and a collectible breathing charm.

![Asset preview](../art/items.gif)

*Preview of the mod artwork. A gameplay capture is still pending.*

## Role and design

Project scope covers gameplay design, server-side implementation, resource production and regression testing. This is a personal project with no employment or production deployment claim.

Anchor by crouching on the seabed. This blocks the initial surge, extra oxygen drain and inward pull. Cover also stops the current. Normal drowning and guardian attacks still apply, so decide when to leave cover to attack.

## Engineering decision

Constant pulling gave swimmers little control. A single predicate now considers footing, stance and line of sight for both the ambush and later pulses. Peaceful worlds reject a ritual before spending the caller.

The implementation targets Minecraft Java 1.20.1 with Java 17, Forge 47.4.20, Gradle 8.8 and the GameTest framework. See [the implementation and tests](../src/main/java/dev/softlys/abyssal_tide/AbyssalTide.java) for the exact rules.

## Evidence

The Forge GameTest server passed all three required tests. See [QA_REPORT.md](../QA_REPORT.md) for what was checked, and [the audit](AUDIT.md) for constraints and follow-up work.
