---
title: "Plugin Config"
sidebar_position: 11
---

eco's own settings live in `/plugins/eco/config.yml`. They apply to every eco plugin on the server. Most changes apply after a restart; the comments in the shipped file say which ones need it.

:::info Storage settings
`data-handler`, `perform-data-migration`, `migration-throttle-ms` and the `mysql`, `postgresql`, `mongodb`, `redis` and `sqlite` sections choose where player data is saved. They are covered on [Data Storage](data-storage).
:::

## General

| Key | Default | What it does |
| --- | --- | --- |
| `language` | `english` | The language used by eco and every eco plugin, matching a file name in `plugins/<plugin>/lang/` without `.yml`. `existing` uses your `lang.yml` from before languages were added. A plugin without the selected language uses English and logs a warning. Needs a restart. |
| `save-interval` | `1` | How many ticks to wait between saving data to the data handler. `20` saves once a second. |
| `disabled-integrations` | `[]` | Plugins that eco and eco plugins do not hook into, by name. Nothing is hooked for a listed plugin. Eco plugins cannot be listed. Needs a restart. |
| `conflicts.whitelist` | `[eco]` | Plugins that the conflict finder never marks as conflicts. |
| `log-full-extension-errors` | `false` | Log the full stack trace of extensions that fail to load. For developers. |
| `shutdown-on-outdated-plugin` | `true` | Shut the server down cleanly when a plugin needs a newer eco than the one installed, so its items and data are not left unregistered. Set to `false` to start anyway. |
| `no-update-checker` | `false` | Stop eco plugins from checking for updates. You are then not told about urgent hotfixes. |

## Items and display

| Key | Default | What it does |
| --- | --- | --- |
| `use-fast-collated-drops` | `true` | Drop every item from the same player on the same tick together. Disable it if it changes drop mechanics too much for you. |
| `use-vanilla-item-name-format` | `false` | With `false`, every custom item name and lore line is forced non-italic. With `true`, italics match vanilla exactly: only coloured or formatted lines are forced non-italic. |
| `use-legacy-lore-revert` | `false` | With `true`, every lore line starting with eco's prefix is removed when an item is reverted, which is how eco used to work. It also removes other plugins' lines that share the prefix. Only enable it if you relied on the old behaviour. |
| `display-legacy-prefix-marker` | `true` | Start eco's lore lines with its invisible legacy prefix, so other plugins can recognise them. Disable it if another plugin shows or trips over the prefix. |
| `display-refresh-on-reload` | `true` | Send inventories and open GUIs to players again after any eco plugin reloads, so items update straight away. |
| `display-refresh-interval` | `0` | How often, in ticks, inventories are sent again so time-based placeholders in lore stay current. `0` disables it. Keep it at 20 or more on busy servers. |
| `use-display-frame` | `true` | Optimise inventory packets with display frames. Disable it if you see display bugs. |
| `display-frame-ttl` | `17` | How often, in ticks, display frames are cleared. |
| `display-without-meta` | `false` | Run the packet display system on items with no meta. Off for performance. |
| `displayed-recipes` | `true` | Also send players a recipe with the displayed items as ingredients, so the recipe book shows custom items. Disable it if you get `PacketTooLargeException`s or use a custom crafting table. |
| `enforce-preparing-recipes` | `false` | Enforce eco recipes against other plugins. Enable it only if custom items from non-eco plugins show as invisible in recipes. |
| `custom-brewing-uses-fuel` | `false` | Make custom brewing recipes need and use brewing stand fuel, 1 per brew unless the recipe sets `fuel-cost`. Recipes that set `fuel-cost` or `required-fuel` use fuel either way. |

## Math and progress bars

| Key | Default | What it does |
| --- | --- | --- |
| `math-cache-ttl` | `200` | How long, in milliseconds, [math](math) results are cached. Higher values use less CPU and give less reactive values. |
| `literal-cache-ttl` | `10` | How long, in minutes, literal patterns are cached. Do not change it unless told to. |
| `progress-bar.character` | `"\|"` | The character drawn for each section of a `{#{expression}}` progress bar. |
| `progress-bar.bars` | `10` | The number of sections in the bar. |
| `progress-bar.complete-format` | `"&a"` | The colour or format of completed sections. |
| `progress-bar.in-progress-format` | `"&a"` | The colour or format of the section in progress. |
| `progress-bar.incomplete-format` | `"&7"` | The colour or format of incomplete sections. |

## Players

| Key | Default | What it does |
| --- | --- | --- |
| `enable-health-fix` | `true` | Save players' health on logout and restore it on login, as a workaround for health being reset to 20. |
| `health-fix-duration` | `3` | How long, in seconds, the health fix is applied after login. |
| `health-fix-interval` | `1` | How often, in seconds, the health fix is applied during that time. |
| `kill-attribution.credit-indirect-kills` | `false` | Credit a player for a kill they did not land the final blow on, such as one finished by fire or poison. |
| `kill-attribution.window-ticks` | `100` | How many ticks after a player damages an entity its death is still credited to them. Only used when `credit-indirect-kills` is `true`. |

## Datapacks

| Key | Default | What it does |
| --- | --- | --- |
| `datapacks.remove-orphaned` | `false` | Delete datapacks of plugins that are no longer installed on startup, even when a loaded world has already used them. |

:::danger
Enabling `datapacks.remove-orphaned` can permanently break existing worlds. Only turn it on if the removed content was never generated with, and take a backup first.
:::

## Leaderboards

Leaderboards are built in the background and read from a snapshot, so reading one never blocks the server.

| Key | Default | What it does |
| --- | --- | --- |
| `leaderboards.enabled` | `true` | Set to `false` to disable every leaderboard on the server. |
| `leaderboards.sort-interval` | `5` | How often, in seconds, leaderboards with changed values are sorted again. |
| `leaderboards.reconcile-interval` | `3600` | How often, in seconds, every value is read again from the database. Only needed when another server or manual SQL writes to the same database. `0` disables it. |
| `leaderboards.max-reconcile-overlay` | `10000` | The most player writes one reconcile may overlap before its results are discarded. |
| `leaderboards.refresh-interval` | `60` | Deprecated: renamed to `reconcile-interval`, which is used instead when present. |
| `leaderboards.initial-delay` | `1` | How many seconds after startup the first rebuild waits. |
| `leaderboards.max-entries` | `-1` | How many ranked entries to keep per leaderboard. `-1` keeps all of them. |
| `leaderboards.use-display-names` | `true` | Show players' saved display names (nicknames) in `%..._top_<N>_name%` instead of account names. |
| `leaderboards.exact-rank-cutoff` | `0` | Ranks up to this are shown exactly; beyond it a percentile band such as "top 12.5%" is shown. `0` always shows exact ranks. |
| `leaderboards.percent-decimal-places` | `1` | Decimal places for percentile ranks. |
| `leaderboards.shared-tie-ranks` | `false` | With `true`, tied players share a rank (1, 2, 2, 4). With `false`, they get their own ranks, ordered by UUID. |

:::tip Troubleshooting
- **A plugin will not load and the server shuts down?** It needs a newer eco. Update eco, or set `shutdown-on-outdated-plugin: false` to start anyway.
- **`PacketTooLargeException` on join?** Set `displayed-recipes: false`.
- **Lore placeholders do not update over time?** Set `display-refresh-interval` to 20 or more.
:::

<hr/>

## Where to go next

- **Storage:** choose where data is saved on [Data Storage](data-storage).
- **Math:** use expressions and progress bars with [Math](math).
- **Defaults:** the shipped config lives [here](https://github.com/Auxilor/eco/blob/master/eco-core/core-plugin/src/main/resources/config.yml).
