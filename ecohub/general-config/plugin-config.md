---
title: "Plugin Config"
sidebar_position: 1
---

eco's settings live in `/plugins/eco/config.yml`. They apply to every eco plugin on the server. Edit the file, then run `/ecocore reload` to apply your changes. Restart the server instead after changing `language`, `data-handler` or any database option, `disabled-integrations`, `modules` or `extensions`.

Two parts of the file have their own pages: `language` is covered in [How to Configure Plugin Language](plugin-language), and `data-handler` and the database options in [Data Storage](data-storage).

## Messages

`cooldown`, `cannot-afford`, `cannot-afford-type` and `cannot-afford-price` control the message and sound a player gets when an effect is on cooldown, or when they cannot afford its `cost`, `point_cost` or `price`. The messages themselves are in eco's language file.

```yaml
cooldown:
  message-enabled: true # Whether to send the message.
  in-actionbar: true # Send it in the action bar instead of chat.
  sound: # The sound to play. See the Sounds page.
    enabled: true
    sound: "BLOCK_NOTE_BLOCK_PLING"
    pitch: 0.5
```

`point-names` maps point IDs to the names shown to players, for example `souls: "Souls"`.

## General

| Key | Default | What it does |
| --- | --- | --- |
| `dates.timezone` | `""` | The timezone used to work out the date for [holidays and seasons](holidays-and-seasons), e.g. `Europe/London`. Blank uses the server's system timezone. |
| `raytrace-distance` | `80` | How far `alt_click` checks for a location. |
| `conditions.default-state-off-main-thread` | `true` | Assume conditions are met when item lore is built off the main thread. Set to `false` if `not-met-lines` do not show when they should. |

## Items and display

| Key | Default | What it does |
| --- | --- | --- |
| `use-vanilla-item-name-format` | `false` | Keep vanilla italics on custom names and lore. When `false`, every name and lore line is forced to be non-italic. |
| `use-legacy-lore-revert` | `false` | Remove every lore line that starts with eco's prefix, as eco used to. This also deletes lines from other plugins that share the prefix. |
| `display-legacy-prefix-marker` | `true` | Start eco's lore lines with its invisible prefix, so other plugins can recognise them. |
| `display-refresh-on-reload` | `true` | Send inventories to players again after an eco plugin reloads, so items update straight away. |
| `display-refresh-interval` | `0` | How often, in ticks, inventories are sent again so placeholders in lore stay up to date. `0` disables it. Use 20 or more. |
| `use-display-frame` | `true` | Cache displayed items for a short time. Disable it if items display wrongly. |
| `display-frame-ttl` | `17` | How often, in ticks, that cache is cleared. |
| `display.enabled` | `false` | Apply `display.item-flags` to items. |
| `display.item-flags` | `[hide_attributes]` | The item flags added to every item when `display.enabled` is `true`. |

## Crafting

| Key | Default | What it does |
| --- | --- | --- |
| `displayed-recipes` | `true` | Send players an extra copy of each recipe with displayed items as ingredients. Disable it if you get `PacketTooLargeException`. |
| `enforce-preparing-recipes` | `false` | Enforce eco's recipes against other plugins. Enable it if you use items from other plugins in recipes and see invisible items. |
| `custom-brewing-uses-fuel` | `false` | Make custom brewing recipes need and use brewing stand fuel. |

## Math and progress bars

| Key | Default | What it does |
| --- | --- | --- |
| `math-cache-ttl` | `200` | How long, in milliseconds, the results of [math expressions](math) are cached. |
| `literal-cache-ttl` | `10` | How long, in minutes, literal patterns are cached. Do not change it unless you are told to. |
| `progress-bar.character` | `"\|"` | The character that draws each section of a `{#{expression}}` progress bar. |
| `progress-bar.bars` | `10` | The number of sections in the bar. |
| `progress-bar.complete-format` | `"&a"` | The colour of completed sections. |
| `progress-bar.in-progress-format` | `"&a"` | The colour of the section in progress. |
| `progress-bar.incomplete-format` | `"&7"` | The colour of incomplete sections. |

## Leaderboards

Leaderboards are built in the background and read from a snapshot, so these options change how fresh they are, not how fast they are to read.

| Key | Default | What it does |
| --- | --- | --- |
| `leaderboards.enabled` | `true` | Turn every leaderboard on or off. |
| `leaderboards.sort-interval` | `5` | How often, in seconds, leaderboards with changed values are sorted again. |
| `leaderboards.refresh-interval` | `3600` | How often, in seconds, every value is read from the database again. Only needed when something else writes to the same database. `0` disables it. |
| `leaderboards.max-reconcile-overlay` | `10000` | The most players that can change during one database read before its results are thrown away. |
| `leaderboards.initial-delay` | `1` | How long, in seconds, to wait after startup before the first build. |
| `leaderboards.max-entries` | `-1` | How many entries to keep per leaderboard. `-1` keeps all of them. |
| `leaderboards.use-display-names` | `true` | Show players' saved display names instead of their account names. |
| `leaderboards.exact-rank-cutoff` | `0` | Show ranks beyond this as a percentage, e.g. `top 12.5%`. `0` always shows the exact rank. |
| `leaderboards.percent-decimal-places` | `1` | The decimal places in percentage ranks. |
| `leaderboards.shared-tie-ranks` | `false` | Give players with the same value the same rank. |

## Server

| Key | Default | What it does |
| --- | --- | --- |
| `save-interval` | `1` | How often, in ticks, player and server data is saved to the database. |
| `conflicts.whitelist` | `[eco]` | Plugins that are never marked as conflicts. |
| `use-fast-collated-drops` | `true` | Drop everything a player causes in one tick together. Disable it if it changes drops too much. |
| `shutdown-on-outdated-plugin` | `true` | Shut the server down cleanly when a plugin needs a newer version of eco, so its items and data are not lost. |
| `no-update-checker` | `false` | Stop eco plugins checking for updates. |
| `enable-health-fix` | `true` | Restore players' health when they log in, instead of it being reset to 20. |
| `health-fix-duration` | `3` | How long, in seconds, the health fix is applied for. |
| `health-fix-interval` | `1` | How often, in seconds, the health fix is applied during that time. |
| `kill-attribution.credit-indirect-kills` | `false` | Credit players for kills finished by fire, lightning, poison and similar. |
| `kill-attribution.window-ticks` | `100` | How long, in ticks, after a player's hit a death is still credited to them. |

:::danger Options that can break a server
- `datapacks.remove-orphaned` deletes datapacks from plugins that are no longer installed. This can permanently break worlds that were generated with them. Take a backup first.
- `modules.require-verified-shas` and `modules.verify-shas` check the modules bundled in eco plugins against the hashes eco trusts. eco always trusts the modules it was built with. For any other module, it fetches the hashes from EcoHub on startup and saves them to `verified-modules.json` in its folder, which it uses if EcoHub is offline. Leave both options on.
- `modules.allow-custom-modules` and `extensions.enabled` load code that eco has not checked, with full access to the server. Only enable them for files you trust.
:::

## Effects

| Key | Default | What it does |
| --- | --- | --- |
| `effects.telekinesis.on-players` | `true` | Whether telekinesis works on players. |
| `effects.telekinesis.always-process-blocks` | `true` | Process every block drop whether or not telekinesis is active. Faster under load, but stops telekinesis-like systems in other plugins. Disable it if other plugins do not work properly. |
| `effects.use-setblock-break` | `false` | Make `mine_radius`, `drill` and similar effects set blocks to air instead of breaking them. Much faster, but `mine_block` and `block_item_drop` do not fire and other plugins cannot see the break. Only enable it if you know what you are doing. |
| `effects.multiply_drops.prevent-duplication` | `true` | Stop blocks that can be duplicated, such as torches and lanterns, from being multiplied. |
| `effects.multiply_drops.whitelist` | `[]` | Items that are multiplied even if `prevent-duplication` would block them. |

## Refresh

How often eco checks which effects a player or entity should have. Higher values save performance but make effects feel less responsive.

| Key | Default | What it does |
| --- | --- | --- |
| `refresh.cooldown` | `0` | The least time, in milliseconds, between refreshes of one player or entity. A refresh asked for within it is delayed, not dropped. `0` disables it. |
| `refresh.repair-interval` | `20` | How often, in ticks, permanent effects are checked and applied again if something outside eco removed them. |
| `refresh.reload-interval` | `600` | How often, in ticks, permanent effects that cannot tell they are missing are reloaded anyway. |
| `refresh.max-new-states-per-tick` | `50` | How many newly loaded entities are checked per tick. Players are never delayed. |
| `refresh.pickup.enabled` | `true` | Refresh when a player picks up an item. |
| `refresh.pickup.require-meta` | `true` | Only refresh on pickup if the item has meta. |
| `refresh.held.require-meta` | `true` | Only refresh on a hotbar swap if the item has meta. |
| `refresh.entities.enabled` | `true` | Poll entities for updates. Disable it if no effects run from entities. |
| `refresh.entities.interval` | `60` | How often, in ticks, entities are polled. |
| `refresh.players.skip-afk-players` | `true` | Skip AFK players for effect updates. |
| `refresh.inventory-click.timeout` | `500` | The least time, in milliseconds, between refreshes caused by inventory clicks. |

## Triggers

| Key | Default | What it does |
| --- | --- | --- |
| `triggers.gain-currency.vault-poll-interval` | `100` | How often, in ticks, Vault balances are polled so `gain_currency` reacts to money from other plugins. `-1` disables it. |
| `triggers.hotkeys.<trigger>.enabled` | `false` | Turn on a `hotkey_<key>` or `shift_hotkey_<key>` trigger. Every hotkey trigger is off by default, and a config using a disabled one shows an error. |

:::warning Hotkeys replace the key's normal action
While a hotkey trigger is enabled, the key's normal action is cancelled for every player in that state. For example, enabling `hotkey_1` stops players who are not sneaking from selecting hotbar slot 1, and enabling `hotkey_drop` stops them dropping items with Q.
:::

## Integrations

| Key | Default | What it does |
| --- | --- | --- |
| `disabled-integrations` | `[]` | Plugins that eco and the eco plugins should not hook into, by name. See [What Plugins Are Supported](what-plugins-are-supported). |
| `integrations.rosestacker.trigger-per-killed-entity` | `true` | Fire `kill` and `entity_death` once for every entity in a RoseStacker stack killed at once. Set to `false` to fire once for the whole stack, and scale effects with `%victim_stack_size%`. |

:::tip Troubleshooting
- **A hotkey trigger never fires?** Enable it under `triggers.hotkeys`.
- **Holidays start at the wrong time?** Set `dates.timezone`.
- **Telekinesis breaks another plugin's drops?** Set `effects.telekinesis.always-process-blocks: false`.
:::

<hr/>

## Where to go next

- **Commands:** [Commands and Permissions](commands-and-permissions).
- **Effects:** [Configuring an Effect](configuring-an-effect).
- **Defaults:** the shipped config lives [here](https://github.com/Auxilor/eco/blob/master/eco-plugin/src/main/resources/config.yml).
