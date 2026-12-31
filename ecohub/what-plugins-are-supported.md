---
title: Supported Plugins
sidebar_position: 1
---

# 🔌 Supported Plugins

Compatibility is a huge part of eco plugins, so we natively integrate with a large range of third-party plugins. These integrations are built directly into eco and the eco plugins themselves, so no extra configuration is needed. Just install the supported plugin alongside eco and everything will work automatically.

:::tip Don't see your plugin?
If a plugin isn't listed here, it doesn't necessarily mean it's incompatible; it just means there isn't a direct integration yet. Feel free to **request support** on the [Discord](https://hub.auxilor.io/discord)!
:::

---

## 🛡️ Antigrief / Claims / Protection

eco respects claim and protection regions from these plugins, preventing exploits and ensuring effects only apply where allowed.

<!-- scanned-integrations: antigrief -->

---

## 🚫 Anticheat

eco exempts its own gameplay mechanics from anticheat false-positives.

<!-- scanned-integrations: anticheat -->

---

## 🐉 Custom Entities & Models

Use custom mobs, models, and disguises from these plugins inside eco plugins.

<!-- scanned-integrations: models entities -->

---

## 🎒 Custom Items & Blocks

### Integration into the Item Lookup System

Items from these plugins can be used anywhere eco accepts an [Item Lookup](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-the-item-lookup-system), such as in recipes, loot tables, GUIs, and more.

<!-- scanned-integrations: items -->

### Custom Blocks

Custom blocks from these plugins are supported by eco, and work with block-based effects such as telekinesis.

<!-- scanned-integrations: blocks -->

CraftEngine blocks work in the Block Lookup System, but they do not work with drop effects such as telekinesis yet.

### Integration from eco plugins

- **MythicMobs:** eco items can be used inside MythicMobs configurations (eco → MythicMobs).

---

## 🏪 Shops

eco integrates with shop plugins for sell prices, sellwands, and more.

<!-- scanned-integrations: shops -->

---

## 💰 Economy & Currencies

eco hooks into economy providers for all money-related features: prices, rewards, and requirements.

<!-- scanned-integrations: economy -->

---

## 🌍 Custom Terrain

eco respects custom biomes and terrain from these world generators.

<!-- scanned-integrations: biomes -->

---

## ⚔️ Skills & Jobs

Integrate with skills and jobs plugins for XP rewards, level requirements, and effects.

<!-- scanned-integrations: skills -->

AuraSkills needs to be version 2.

---

## 🧑 NPCs

Use NPCs from these plugins in eco quests, shops, and more.

<!-- scanned-integrations: npcs -->

---

## 🧩 Misc

General-purpose integrations.

<!-- scanned-integrations: placeholders afk other -->

---

## ⚡ Effects System

These plugins add **effects, conditions, filters, mutators, and triggers** to the [Effects System](https://hub.auxilor.io/wiki/eco/configuring-an-effect), allowing you to create powerful custom gameplay mechanics with them.

<!-- scanned-integrations: effects -->

AuraSkills also adds the `mana_cost` argument. Money gained through Vault can fire the `gain_currency` trigger. eco checks Vault balances at an interval, and the trigger fires if a balance is higher than at the last check. Money that is gained and spent between two checks does not fire it, and several gains between two checks count as one. Set the interval, or turn the checks off, with `triggers.gain-currency.vault-poll-interval` in eco's [`config.yml`](https://hub.auxilor.io/wiki/eco/plugin-config).

### Server Software

When running on these server platforms, eco unlocks extra effects, conditions, and triggers that aren't available on Spigot.

- **Paper** (and forks)
- **Purpur**

---

## ⛔ Disabling an integration

To stop eco and the eco plugins hooking into a plugin, add its name to `disabled-integrations` in `/plugins/eco/config.yml` and restart the server.

```yaml
disabled-integrations:
  - WorldGuard
  - MythicMobs
```

Nothing is loaded for a listed plugin: no antigrief checks, item or entity lookups, shop, economy or placeholder hooks, and no effects, triggers or conditions. The plugin itself keeps running as normal.

:::warning
Eco plugins can't be disabled this way. Listing one, such as EcoSkills, does nothing.
:::

---

:::info Total integrations
eco and the eco plugins natively support this many plugins across all categories, and the list keeps growing:

<!-- scanned-integrations: total -->
:::
