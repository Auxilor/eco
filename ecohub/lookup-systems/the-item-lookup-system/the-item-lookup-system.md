---
title: The Item Lookup System
sidebar_position: 1
---

## What is the Item Lookup System?

The item lookup system is how items are loaded from configs. It's designed to be extremely flexible and intuitive, allowing you to use custom items, stacks, enchantments, etc. wherever you want, without having to worry about what plugin they're from.

Anywhere you need to use items, you can use this system. To look up an item, you need a key, and optional modifiers.

## Keys Explained

In each string is the key for an item. A key looks one of a few ways

- A vanilla minecraft material ID: (e.g. `golden_apple`)
- An item from another eco plugin: (e.g. `ecoitems:packmaster_tear`) 
- An item from an external plugin: (e.g. `oraxen:alumite_pickaxe`), See [External Integrations](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-external-item-integrations) for more info
- An item tag: (e.g. `#talismans:talisman` or `#items_axes`)
- An exact item NBT tag: (e.g. `{id:"stone",Count:3,tag:{Name:"your name"}}`), see [here](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-external-item-integrations#using-external-items-within-item-lookup) for more info on NBT.

#### Extra syntax

- `?` between two items means 'try to use the first item, but if it doesn't exist, use the second item'. You can chain these together.
- `||` groups two items, allowing either one of them to be used. You can chain these together.
- You can specify stack size, e.g. `string 64` would mean a full stack of string.

When using exact item NBT, you can't use `?`. `||`, or other modifiers.

### Vanilla Materials

By default, a vanilla material (e.g. `diamond_pickaxe`) will not accept custom items with the same material. For example, if you have an EcoItems item with `diamond_pickaxe` as its base material,
then that item will not be recognised as a `diamond_pickaxe`.

If you want custom items to be accepted, place a `*` at the start, so `"diamond_pickaxe"` becomes `"*diamond_pickaxe"`. Outside of crafting recipes, most plugins use `*` items in their
default configs for performance reasons.

### Item Tags

Item tags are groups of items. A list of vanilla tags can be found [here](https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Tag.html), and you can use them with `#tag`, e.g. `#items_pickaxes`. These are especially useful in filters and recipes where you may use the same lists of items in different places.

You can create your own tags in [tags.yml](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-the-item-lookup-system#item-tags) too, use `#eco:<tag_id>` to reference these.
```yaml
tags:
  - id: example_tag # The ID, used in the item-lookup-system.
    items: # The item's contained in the tag.
      - "netherite_sword"
      - "diamond_sword"
```

### From the EcoPlugins suite

<!-- scanned-keys: item eco -->

### From third-party plugins

Visit the [External Item Integrations](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-external-item-integrations) page for more information on how to use items from third-party plugins.

## Modifiers

Items can  have modifiers applied to them. For example, lets say you're configuring the GUI for EcoSkills. You want it to be a player head with a texture, but you're not sure how to do that, because it looks like you have to just specify a material. Actually, in all eco plugins, wherever it asks for a material, it's actually doing a lookup. You can specify any of the following modifiers to it:

<!-- scanned-args: item -->

Arguments in `<>` are needed, and arguments in `[]` are optional. A modifier that needs a newer Minecraft version is ignored on older ones.

### Fireworks

`firework_effect:<index>:<type>:<colors>:<fade colors>:<trail>:<flicker>` adds an explosion to a firework:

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

### Attributes

`attribute:<attribute>:<operation>:<amount>:[slot]` adds an attribute modifier to an item:

| Part          | Description |
|---------------|-------------|
| `<attribute>` | The attribute to modify, by its current registry name (e.g. `attack_damage`, `max_health`, `movement_speed`). Old names such as `generic_attack_damage` are not accepted. |
| `<operation>` | The operation type: `add_number`, `add_scalar`, or `multiply_scalar_1`. |
| `<amount>`    | The numeric value for the modifier. |
| `[slot]`      | *(Optional)* The slot group the modifier applies to: `any`, `mainhand`, `offhand`, `hand`, `head`, `chest`, `legs`, `feet`, `armor`, `body`, or `saddle`. An unknown name applies the modifier to any slot. |

[Visit the Minecraft Wiki to learn about Attributes](https://minecraft.wiki/w/Attribute)

Examples:
- `diamond_sword attribute:attack_damage:add_number:5:mainhand` adds +5 attack damage when held in the main hand.
- `diamond_chestplate attribute:max_health:add_number:10` adds +10 max health (slot defaults to `any`).
- `leather_boots attribute:movement_speed:add_scalar:0.1:feet` adds +10% movement speed when worn on feet.

### Putting it together

So, let's say you have an EcoMobs mob, and you want it to drop a rare custom weapon with extra modifiers already applied. Without the Item Lookup system, this wouldn't be possible, but thanks to it, you can just do this: `ecoitems:enlightened_blade razor:4 unbreaking:3 criticals:2 fire_aspect:2 reforge:mighty unbreakable hide_attributes custom_model_data:2`

## Using eco plugin items in other plugins

Visit the [External Item Integrations](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-external-item-integrations) page for more information on how to use items within third-party plugins.

