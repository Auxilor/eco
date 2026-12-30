---
title: "Configuring an Effect"
sidebar_position: 1
---

Effects are the actions eco runs for you: dealing damage, spawning particles, giving money, sending messages, and more. This page explains how an effect is put together, the difference between **triggered** and **permanent** effects, and the **optional arguments** and **placeholders** you can layer on top.

There are two types of effect: **triggered** and **permanent**. They are configured the same way with a few differences. Triggered effects need a trigger to activate; permanent effects are always active as long as their conditions, if any, are met.

## Example effect config

```yaml
effects:
  - id: spawn_particle
    args:
      amount: 10
      particle: soul
      chance: 25
    triggers:
      - mine_block
    filters:
      blocks:
        - diamond_ore
        - deepslate_diamond_ore
    mutators:
      - id: translate_location
        args:
          add_x: 0.5
          add_y: 0.5
          add_z: 0.5
    conditions:
      - id: below_y
        args:
          y: 10
```

This effect has a 25% chance to spawn 10 soul particles in the centre of a diamond ore when it is mined and the player is below Y level 10.

## Effects

An effect is the action that gets executed; it is the core functionality. Each effect has an ID that determines what it does and a set of args that configure how it behaves. You can find all available effects under "All Effects" on the sidebar.

```yaml
effects:
  - id: spawn_particle # The ID of the effect. Find all effects under "All Effects" on the sidebar.
    args: # The args for the effect, from the effect page. Optional args can also go here, see below.
      amount: 10
      particle: soul
```

## Triggers

A trigger is the event or action that causes the effect to run, e.g. mining a block, attacking an entity, taking damage, or jumping. Triggered effects need at least one trigger to activate. Permanent effects do not use triggers, as they are always active when their conditions are met.

```yaml
    triggers: # The triggers that activate this effect. Permanent effects do not use them.
      - mine_block
```

You can find all available triggers under "All Triggers" on the sidebar.

## Filters

Filters narrow down when an effect activates by restricting the trigger to specific targets. For example, you can filter a `mine_block` trigger to only apply when mining diamond ore, or a `melee_attack` trigger to only apply when attacking zombies. The available filters depend on the trigger being used.

```yaml
    filters: # The filters applied to the trigger.
      blocks: # For example "blocks" on mine_block, or "entities" on melee_attack.
        - diamond_ore
        - deepslate_diamond_ore
```

## Conditions

Conditions are requirements that must be met for the effect to activate. They check things like the player's Y level, the world they are in, whether they have a permission, and more. As well as each effect holder (e.g. Talisman, Reforge, Enchant) having its own conditions, you can specify a list of effect-specific conditions that work in exactly the same way.

```yaml
    conditions: # Optional. Effect-specific conditions, working the same way as holder-level conditions.
      - id: below_y
        args:
          y: 10
```

See [Configuring a Condition](configuring-a-condition) to understand how to configure conditions.

## Mutators

Mutators modify the data passed to an effect before it runs. They let you change parameters such as the location, the victim, or the player. For example, a `translate_location` mutator shifts where a particle spawns. Like effects and conditions, a mutator is an ID plus arguments.

```yaml
    mutators: # Optional. Mutate the data sent to the effect, such as the victim or location.
      - id: translate_location # A mutator, like an effect or condition, is an ID plus arguments.
        args:
          add_x: 0.5
          add_y: 0.5
          add_z: 0.5
```

## Optional arguments

All of these go inside the `args` section of an effect.

```yaml
args:
  chance: 50 # Optional. The chance of this effect activating, as a percentage. Defaults to 100.
  cost: 200 # Optional. The money cost to activate this effect, which requires Vault. Defaults to 0.
  every: 3 # Optional. The effect activates every x times. Defaults to always.
  require: '%ecobits_crystals% > 4' # Optional. An expression that must be true for the effect to run.
  delay: 20 # Optional. The ticks to wait before running the effect. Defaults to 0.
  mana_cost: 10 # Optional. The mana cost to activate this effect, which requires AuraSkills. Defaults to 0.
  run-order: early # Optional. The order the effect runs in: start, early, normal, late, or end.
```

For EcoSkills, you can use `<magic>_cost` (e.g. `mana_cost`) to specify a magic cost (defaults to 0).

Effects have default run orders (so they work together properly), but `run-order` overrides them, for example to make `add_damage` (defaults to `late`) run before `damage_multiplier` (defaults to `normal`).

### Cooldown

```yaml
args:
  cooldown: 10 # The cooldown between activations, in seconds. Defaults to 0.
  cooldown_group: magic_abilities # Optional. The cooldown group. Without one, the cooldown is for this effect only.
  send_cooldown_message: true # Optional. Whether the cooldown message is sent.
  cooldown_message: "Custom cooldown message with %seconds% left" # Optional. A custom cooldown message.
  cooldown_effects: # Optional. Effects to run while on cooldown.
    - id: send_message
      args:
        message: "You are on cooldown! Try again in &a%seconds%&r seconds."
```

### Repeat

```yaml
args:
  repeat: # Optional. The effect activates repeatedly, waiting between each repeat if delay is set.
    times: 5 # How many times the effect repeats.
    start: -10 # The initial value of the %repeat_count% placeholder.
    increment: 10 # How much the count increases (or decreases) by on each repeat.
    recheck_filters: true # Optional. Check the filters again before each repeat and skip the repeats that fail. Defaults to false.
```

If the effect has any mutators, they run again for each repeat. With `recheck_filters`, a delayed repeat can be skipped when its filters stop passing, for example `victim_conditions` with `is_alive` once the victim dies. This provides new placeholders: `%repeat_times%`, `%repeat_start%`, `%repeat_increment%`, and `%repeat_count%`.

### Price

```yaml
args:
  price: # Optional. The price to activate this effect, which supports money, items, points, other currencies and more.
    value: 100 * %player_y% # The value of the price, which supports math expressions.
    type: crystals # The price type.
    display: "&b%value% Crystals ❖" # The display name of the price.
```

Read more about the price system here: [Prices](https://hub.auxilor.io/wiki/eco/the-price-lookup-system).

### Point cost

```yaml
args:
  point_cost: # Optional. Charge points to activate this effect.
    cost: 10 # The number of points to take, which supports math expressions.
    type: souls # The point ID.
```

If the player cannot afford it, the effect does not run and they get the `cannot-afford-type` message, set in the [Plugin Config](plugin-config). See [The Points System](points).

### Use limit

```yaml
args:
  use_limit: 3 # Optional. How many times the effect can activate within the period. Supports expressions.
  use_limit_period: 3600 # The length of the period in seconds. Supports expressions.
  use_limit_group: hourly_dash # The ID the count is saved under. Keep it the same to keep counts after editing the effect.
  use_limit_message: "&cUsed up! Resets in %seconds% seconds." # Optional. Sent when the limit is reached.
  use_limit_effects: [] # Optional. Effects to run when the limit is reached.
```

The period starts at the first use, and the count resets once it ends. Player counts are saved, so they survive restarts; counts for other entities are kept until restart. Effects that share a `use_limit_group` share one count.

### Chain args

`chain_args` passes custom values into a chain, available as placeholders inside the chain's effects (`strength:` becomes `%strength%`). It works on any effect that runs a chain, reusable or inline; see [Configuring an Effect Chain](configuring-a-chain).

### Advanced options

```yaml
args:
  filters_before_mutation: true # Optional. Run filters on the un-mutated data instead of after mutation. Defaults to false.
  disable_antigrief_check: true # Optional. Disable antigrief plugin checks for this effect. Defaults to false.
  custom_<id>: # Optional. Use a custom effect argument, see Custom Arguments.
    <arg 1>: <value>
    <arg 2>: <value>
```

See [Custom Arguments](custom-arguments) to define your own reusable arguments.

## Placeholders

:::info Values are expressions
Any numeric value (integer or decimal) can be a mathematical expression involving placeholders. Permanent effects evaluate the expression on activation; triggered effects evaluate it on each trigger. Only use placeholders with numeric values, or you will get unexpected behaviour.
:::

For example, you can make the chance depend on Y level with `chance: 100 - %player_y%`. If the victim is a player, you can also supply any placeholder prefixed with `victim_` (e.g. `%victim_player_y%`).

There are extra placeholders passed in that you can use:

| Placeholder | Value | Aliases |
| --- | --- | --- |
| `%trigger_value%` | The value passed by the trigger, e.g. the amount of damage dealt. Each trigger's page on the wiki says what its value is. | `%triggervalue%`, `%trigger%`, `%value%`, `%tv%`, `%v%`, `%t%` |
| `%alt_trigger_value%` | The alt-value passed by the trigger. Each trigger's page on the wiki says what its alt-value is. | `%alttriggervalue%`, `%alttrigger%`, `%altvalue%`, `%atv%`, `%av%`, `%at%` |
| `%player%` | The player's name | |
| `%player_uuid%` | The player's UUID | |
| `%victim_health%` | The victim's health | |
| `%victim_max_health%` | The victim's max health | |
| `%distance%` | The distance between the player and the victim | |
| `%victim_level%` | The victim's level (requires LevelledMobs) | |
| `%victim_stack_size%` | The number of entities in the victim's stack (requires RoseStacker) | |
| `%hits%` | The number of times the player has hit the victim | |
| `%text%` | The message text from the trigger, e.g. a chat message | `%string%`, `%message%` |
| `%location_x%` | The X coordinate of the location | `%loc_x%`, `%x%` |
| `%location_y%` | The Y coordinate of the location | `%loc_y%`, `%y%` |
| `%location_z%` | The Z coordinate of the location | `%loc_z%`, `%z%` |
| `%location_block_x%` | The X coordinate of the block location | `%loc_b_x%`, `%block_x%`, `%bx%` |
| `%location_block_y%` | The Y coordinate of the block location | `%loc_b_y%`, `%block_y%`, `%by%` |
| `%location_block_z%` | The Z coordinate of the block location | `%loc_b_z%`, `%block_z%`, `%bz%` |
| `%location_world%` | The world name of the location | `%loc_w%`, `%world%` |

Boss bars made with `create_boss_bar` also have a PlaceholderAPI placeholder, `%eco_boss_bar_<id>_progress%`, which gives the bar's progress from 0 to 100.

:::caution %victim_stack_size% and stacked deaths
By default, killing a stack fires `kill` and `entity_death` once for every entity in it, so multiplying a value by `%victim_stack_size%` will apply the whole stack size once per entity killed. Set `integrations.rosestacker.trigger-per-killed-entity` to false in config.yml if you want the triggers to fire a single time for the whole stack instead.
:::

## Load weight

All configs load alphabetically by default. If a config depends on another, for example an EcoItems item crafted with another EcoItems item, add `load-weight: <weight>`. All configs default to a load weight of 100 and load in ascending order, so a config with a load weight of 10 loads before one with 20.

:::tip Troubleshooting
- **Effect never runs?** Check its trigger is one the effect supports, then its filters and conditions. `/ecocore debug` lists every loaded effect and trigger.
- **Hotkey trigger never fires?** Hotkey triggers are disabled by default; enable them in the [Plugin Config](plugin-config).
- **Cooldown or cost message missing?** Check `cooldown` and `cannot-afford` in the [Plugin Config](plugin-config).
:::

<hr/>

## Where to go next

- **Conditions:** [Configuring a Condition](configuring-a-condition) to gate effects behind requirements.
- **Chains:** [Configuring an Effect Chain](configuring-a-chain) to group effects together.
- **Effects:** browse "All Effects" on the sidebar for the full list of actions.
- **Defaults:** the shipped configs live [here](https://github.com/Auxilor/eco/tree/master/eco-plugin/src/main/resources).
