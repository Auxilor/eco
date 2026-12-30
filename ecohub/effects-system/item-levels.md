---
title: "Item Levels"
sidebar_position: 6
---

Item levels let an item gain **XP** and **level up** as it is used, instead of having a value set directly. Each item level is a config file that defines how much XP each level needs and what happens on level-up, and you grant XP with the `give_item_level_xp` **effect**, or set the level directly with `set_item_level`. This page covers making one from scratch.

:::info Plugins that add item levels
Item levels and item points come from a module bundled with EcoBattlepass, EcoCollections, EcoJobs, EcoMinions, EcoPets and EcoSkills. At least one of these plugins must be installed for item levels to load. Once one is, item levels work on items from every eco plugin, such as EcoItems.
:::

## Quick start

1. Open the `/plugins/eco/levels/` folder.
2. Copy `_example.yml` and rename it, e.g. `pickaxe.yml`. The file name (without `.yml`) is the level's ID.
3. Set your XP requirements with either `xp-formula` or a `requirements` list.
4. Add the effects you want under `level-up-effects`.
5. On an item, add the `give_item_level_xp` effect with your level's ID so it gains XP (see [Granting XP](#granting-xp)).
6. Run `/ecocore reload`, then use the item and watch it gain XP and level up.

:::tip
`_example.yml` is included as a reference and is **never loaded**, so copy or rename it to make a real item level. You can also organise item levels into subfolders inside `levels/`, and they'll still load.
:::

## Naming and IDs

The file name without `.yml` is the item level's ID. A file named `pickaxe.yml` has the ID `pickaxe`, which you reference as `id: pickaxe` in the `give_item_level_xp` effect and in placeholders like `%eco_item_level_pickaxe%`.

:::warning ID rules
IDs may only contain lowercase letters, numbers, and underscores (a-z, 0-9, _). No spaces, capitals, or hyphens, or the item level will not load.
:::

## The structure of an item level

| Part | What it controls |
| --- | --- |
| **XP requirements** | How much XP each level needs |
| **Level-up effects** | What runs when the item levels up |
| **Granting XP** | How an item earns XP towards the level |

```yaml
# === XP requirements: how much XP each level needs ===
# Option 1: a formula for infinite levels
xp-formula: (2 ^ %level%) * 25 # XP needed for the next level; %level% is the current level.
max-level: 10 # Optional. The maximum level.

# Option 2: a fixed list instead of xp-formula, one entry per level
# requirements:
#   - 50
#   - 100
#   - 200
#   - 400

# === Level-up effects: what runs when the item levels up ===
level-up-effects: # %level% is the level the item reached.
  - id: send_message
    args:
      message: "&fYou leveled up to &a%level%&f!"
  - id: play_sound
    args:
      sound: entity_player_levelup
      volume: 1.0
      pitch: 1.5
```

### XP requirements

There are two ways to set how much XP each level needs: a formula for infinite levels, or a fixed list. Use one or the other.

```yaml
xp-formula: (2 ^ %level%) * 25 # XP needed for the next level; %level% is the current level.
max-level: 10 # Optional. The maximum level.
```

```yaml
requirements: # XP for each level, in order. The list length sets the max level.
  - 50
  - 100
  - 200
  - 400
```

### Level-up effects

These effects run each time the item levels up, once per level. A grant large enough to cross several levels at once runs the chain once for each level crossed, not once for the whole grant.

These placeholders are available inside the chain:

| Placeholder | Resolves to |
| --- | --- |
| `%level%` | The level just reached. |
| `%level_numeral%` | The level just reached, as a Roman numeral. |
| `%previous_level%` | The level before this one, i.e. `%level%` minus 1. |
| `%previous_level_numeral%` | The previous level, as a Roman numeral. |

```yaml
level-up-effects:
  - id: send_message
    args:
      message: "&fYou leveled up to &a%level%&f! (was &7%previous_level%&f)"
```

:::danger Effects are their own system
Effects are configured the same way everywhere in eco, so they are documented separately.

- [Configuring an Effect](configuring-an-effect)
- [Configuring an Effect Chain](configuring-a-chain)
:::

### Granting XP

The level config only defines requirements and rewards; an item earns XP with the `give_item_level_xp` effect. Add it to the item that should level up, passing your level's ID and the XP to grant. Here is an example EcoItems item using the `example` level:

```yaml
item:
  item: diamond_pickaxe hide_attributes unbreakable efficiency:5 blast_mining:3
  display-name: "&eLevellable Pickaxe &8- &6%eco_item_level_example_numeral%"
  lore:
    - "&fCurrently on level &a%eco_item_level_example%"
    - "&fXP: &a%eco_item_xp_example%&8/&a%eco_item_xp_required_example% &f(&a%eco_item_progress_example%%&f)"
  craftable: false
  recipe: [ ]

slot: mainhand

effects:
  - id: give_item_level_xp # Grants XP to the item level.
    args:
      id: example # The item level ID (the level file name without .yml).
      xp: "%v%" # XP granted per trigger; %v% is the trigger value.
    triggers:
      - mine_block

conditions: [ ]
```

To set an item straight to a level instead of granting XP towards it, use `set_item_level`. XP progress on the item resets to 0, and level-up effects fire if the new level is higher than the current one (nothing fires if it's the same or lower):

```yaml
effects:
  - id: set_item_level
    args:
      id: example # The item level ID (the level file name without .yml).
      level: 5 # The level to set the item to. Supports expressions.
    triggers:
      - some_trigger
```

## Internal placeholders

Swap `<id>` for your item level's ID. Add `_numeral` to the end of any placeholder to get the value as a roman numeral.

| Placeholder | Value |
| --- | --- |
| `%eco_item_xp_<id>%` | The current XP |
| `%eco_item_level_<id>%` | The current level |
| `%eco_item_xp_required_<id>%` | The XP required to level up |
| `%eco_item_progress_<id>%` | Progress towards the next level, as a percentage |
| `%eco_item_data_<key>%` | The data value |

:::tip Troubleshooting
- **Item level not loading?** Check the file name is lowercase letters, numbers, and underscores only, and that it isn't named `_example.yml`.
- **Item never levels up?** Make sure the item has a `give_item_level_xp` effect whose `id` matches the level file name, and that the effect has a trigger.
- **Placeholders showing raw text?** Confirm the `<id>` in the placeholder matches the level file name exactly.
:::

<hr/>

## Where to go next

- **Effects:** [Configuring an Effect](configuring-an-effect) to build the `give_item_level_xp` effect and your level-up effects.
- **Points:** [The Points System](points) for the related per-item data system.
- **Placeholders:** [Custom Placeholders](custom-placeholders) to reuse level expressions across configs.
- **Defaults:** the shipped configs live [here](https://github.com/Auxilor/eco/tree/master/eco-plugin/src/main/resources/levels).
