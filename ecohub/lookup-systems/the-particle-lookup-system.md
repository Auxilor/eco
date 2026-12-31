---
title: The Particle Lookup System
sidebar_position: 5
---

## What is the Particle Lookup System?
In Minecraft, there are more particles than meet the eye. While there are the [default particles](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Particle.html), there are also colored particles. The particle lookup system exists to give a unified way of getting both default and these custom colored particles.

## Keys Explained
Particle keys are much simpler than entity or item keys. There are no arguments, no modifiers, nothing like that. (After all, they're just particles). Instead, there are two ways of specifying a particle:

Default particle names, such as `magic`, `end_rod`, etc. You can find a list of all default particles [here](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Particle.html).

Colored particles, written as a type followed by a colon and its options, e.g. `rgb:0faab5`. The available types are listed below. You can pass in any valid hex code, with or without a leading `#`.

## Colored Particles

<!-- scanned-args: particle -->

Arguments in `<>` are needed, and arguments in `[]` are optional.

## Particles That Need Data

Some default particles can't be spawned by name alone, because Minecraft requires extra data to render them. `dust`, `dust_color_transition`, and `entity_effect` need a color, and particles like `block`, `item`, and `falling_dust` need a block or item.

Writing one of these as a plain name (e.g. `particle: dust`) does nothing. Use the colored types above instead. Particles that need a block or item are not currently supported.

