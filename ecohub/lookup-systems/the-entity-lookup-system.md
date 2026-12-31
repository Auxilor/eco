---
title: The Entity Lookup System
sidebar_position: 4
---

## What is the Entity Lookup System?
Much like how the item lookup system allows for specifying many options for ItemStacks in a simple, user-friendly string, the entity lookup system is designed to do the same for entities.

## Keys Explained
In each string is the key for an entity. A key looks one of two ways:
- A vanilla minecraft entity: (eg `husk`)
- An entity from another plugin: (eg `ecomobs:tarantula`)

### From the EcoPlugins suite

<!-- scanned-keys: entity eco -->

### From third-party plugins

<!-- scanned-keys: entity external -->

#### Extra syntax
- `?` between two entities means 'try to spawn the first entity, but if it doesn't exist, spawn the second entity'. You can chain these together.
- `||` groups two entities, allowing either one of them to be spawned, at random. You can chain these together to create further randomness on spawns.

### Entity Tags

Entity tags are groups of entities. A list of vanilla tags can be found [here](https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Tag.html), and you can use them with `#tag`, e.g. `#entity_types_aquatic`. These are especially useful in filters and conditions where you may use the same lists of entities in different places.

You can create your own tags in [tags.yml](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-the-item-lookup-system#item-tags) too, use `#eco:<tag_id>` to reference these.

## Modifiers
Entities can have modifiers applied to them in the key. For example, let's say you're configuring a mob in EcoMobs. You want it to be a massive slime, a baby zombie, or a charged creeper, but you're not sure how to do that, because it looks like you have to just specify an entity type. Actually, in all of my plugins, wherever it asks for an entity, it's actually doing a lookup. You can specify any of the following modifiers to it:

<!-- scanned-args: entity -->

Arguments in `<>` are needed, and arguments in `[]` are optional.

You simply chain the modifiers together, for example:
`phantom size:5 follow-range:25 speed:2 health:200 name:"&4Deadly Phantom" model-engine:dragon,flap`

### Fireworks

`firework_effect:<index>:<type>:<colors>:<fade colors>:<trail>:<flicker>` adds an explosion to a `firework_rocket`:

| Part            | Description                                                                            |
|-----------------|----------------------------------------------------------------------------------------|
| `<index>`       | Explosion number (0-2), which controls the order of explosions.                        |
| `<type>`        | Shape of the explosion (`BALL`, `BALL_LARGE`, `STAR`, `CREEPER`, `BURST`).             |
| `<colors>`      | Main colors in **hex** format (`#RRGGBB`). Separate multiple colors with commas.       |
| `<fade colors>` | Colors it fades to after the explosion. Use `false` for no fade.                       |
| `<trail>`       | `true` or `false`, whether it leaves a trail.                                          |
| `<flicker>`     | `true` or `false`, whether it flickers.                                                |

`firework_rocket firework_effect:0:CREEPER:#FF0000:#0000FF:true:true` is a firework with a red creeper that fades into blue, with a trail and flicker.

Fireworks can have up to 3 explosions in one lookup string: `firework_rocket firework_effect:0:... firework_effect:1:... firework_effect:2:...`
