---
title: "Commands and Permissions"
sidebar_position: 2
---

eco has one base command, `/ecocore`, with subcommands for reloading, debugging, firing triggers, reading item data, and managing points and item levels. `/ecoplugin` and `/ecoc` are aliases. Every permission defaults to operators.

| Command | Description | Permission |
| --- | --- | --- |
| `/ecocore` | Base command, needed to run any subcommand. | `eco.command.ecocore` |
| `/ecocore reload` | Reload eco and its configs. | `eco.command.reload` |
| `/ecocore debug` | Log the version and every loaded effect, condition, trigger, filter and mutator to the console. | `eco.command.debug` |
| `/ecocore trigger <dispatcher> <trigger> [value]` | Fire a trigger. The dispatcher is a player name, an entity UUID, `global` (or `server`), or `all` (or `everyone`). `[value]` sets the trigger value. | `eco.command.trigger` |
| `/ecocore getitemdata <player> <slot>` | Print the item data of the items in a player's slot, e.g. `mainhand`, ready to copy into a config. | `eco.command.getitemdata` |
| `/ecocore points <set/give/take/get/reset> ...` | Manage points. See [The Points System](points). | `eco.command.points` and `eco.command.points.<subcommand>` |
| `/ecocore item_level give_xp <player> <level_id> <amount>` | Give XP towards an [item level](item-levels) to the item in the player's main hand. | `eco.command.item_level` and `eco.command.item_level.give_xp` |
| `/ecocore item_level give_level <player> <level_id> <amount>` | Give levels of an item level to the item in the player's main hand. | `eco.command.item_level` and `eco.command.item_level.give_level` |

The `item_level` subcommand only exists when a plugin that adds [item levels](item-levels) is installed.

`eco.command.*` grants every command permission, `eco.command.points.*` every points permission, and `eco.command.item_level.*` every item level permission. `eco.*` grants every eco permission.

:::info Coming from libreforge
libreforge is now part of eco. `/libreforge` and the `libreforge.command.*` permissions still work, but they are deprecated and stop working on 3 April 2027. Use `/ecocore` and `eco.command.*` instead. `libreforge.command.libreforge` is now `eco.command.ecocore`, and every other permission keeps the rest of its name.
:::

:::tip Reload after every edit
Changes to eco's configs, such as item levels and custom commands, only take effect once you run `/ecocore reload`. Some options in `config.yml` need a restart instead, see [Plugin Config](plugin-config).
:::

<hr/>

## Where to go next

- **Points:** [The Points System](points) for the points subcommands.
- **Item levels:** [Item Levels](item-levels) to make the levels `item_level` grants.
- **Plugin settings:** [Plugin Config](plugin-config).
