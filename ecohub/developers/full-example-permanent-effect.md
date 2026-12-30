---
title: "Full Example: Permanent Effect"
sidebar_position: 8
---

This page shows all the steps to add a permanent effect and to give it to players. For the terms on this page, see the [Glossary](glossary).

In this example, players with the permission `myplugin.vip` get a holder named `vip`. Server owners write the effects of the holder in `config.yml`. The new effect `no_fall_damage` stops fall damage.

## Overview

1. Make the effect.
2. Register the effect.
3. Make the holder from the config.
4. Register a holder provider. This gives the holder to players.
5. Write the config.

Eco then turns the effect on and off for you.

## Step 1: Make the effect

```kotlin
package com.example.myplugin

import org.bukkit.event.EventHandler
import org.bukkit.event.entity.EntityDamageEvent
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.effect.ProviderBinding
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object EffectNoFallDamage : Effect<NoCompileData>("no_fall_damage") {
    override val description = "Stops fall damage to the player."

    override val shouldReload = false

    override val providerBinding = ProviderBinding.NONE

    // For each dispatcher, the identifiers of each active copy of this effect.
    private val active = ConcurrentHashMap<UUID, MutableSet<UUID>>()

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        active.getOrPut(dispatcher.uuid) { ConcurrentHashMap.newKeySet() } += identifiers.uuid
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        active[dispatcher.uuid]?.remove(identifiers.uuid)
    }

    @EventHandler(ignoreCancelled = true)
    fun handle(event: EntityDamageEvent) {
        if (event.cause != EntityDamageEvent.DamageCause.FALL) {
            return
        }

        if (!active[event.entity.uniqueId].isNullOrEmpty()) {
            event.isCancelled = true
        }
    }
}
```

For more about each part, see [Creating an Effect](creating-an-effect).

## Steps 2 to 4: Register the effect, make the holder, and give it to players

```kotlin
package com.example.myplugin

import org.bukkit.entity.Player
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.holder.Holder
import wiki.ecohub.rules.holder.SimpleHolder
import wiki.ecohub.rules.holder.SimpleProvidedHolder
import wiki.ecohub.rules.holder.registerSpecificHolderProvider

class MyPlugin : EcoPlugin() {
    // Made again on each reload, so changes to config.yml apply.
    // It is null until the first reload, and the provider must accept this.
    private var vipHolder: Holder? = null

    override fun handleEnable() {
        // Step 2: Register the effect.
        Effects.register(EffectNoFallDamage)

        // Step 4: Give the holder to each player who has the permission.
        registerSpecificHolderProvider<Player>(id = "myplugin:vip") { player ->
            val holder = vipHolder

            if (holder != null && player.hasPermission("myplugin.vip")) {
                listOf(SimpleProvidedHolder(holder))
            } else {
                emptyList()
            }
        }
    }

    override fun handleReload() {
        // Step 3: Make the holder from config.yml.
        val context = ViolationContext(this, "config.yml")

        vipHolder = SimpleHolder(
            this.namespacedKeyFactory.create("vip"),
            Effects.compile(configYml.getSubsections("vip.effects"), context),
            Conditions.compile(configYml.getSubsections("vip.conditions"), context)
        )
    }
}
```

## Step 5: Write the config

```yaml
# config.yml
vip:
  effects:
    - id: no_fall_damage
  conditions: []
```

The effect has no `triggers`, so it is permanent.

## What occurs at runtime

1. A player with `myplugin.vip` joins. Eco asks the holder provider for the holders of the player.
2. The provider gives the `vip` holder. The conditions of the holder are true.
3. Eco calls `onEnable` of `no_fall_damage`. The player gets no fall damage.
4. The player loses the permission. Eco asks the provider again and gets no holders.
5. Eco calls `onDisable`. The player gets fall damage again.

When your plugin reloads, eco turns off all effects. Then it turns them on again with the new holders. You do not have to do this yourself.

## When eco asks the provider again

Eco asks the holder provider again in these cases:

- The items of the player change, the player respawns, or the player goes to a different world.
- A fixed time passes. For players, this is 80 ticks (4 seconds) by default.
- Your code tells eco to do it.

A permission change does not cause an event. To apply the change immediately, write the provider as an object, so that you can refer to it:

```kotlin
// Also import wiki.ecohub.rules.holder.HolderProvider, Dispatcher, ProvidedHolder and get.
object VipHolderProvider : HolderProvider {
    var vipHolder: Holder? = null

    override val id = "myplugin:vip"

    override fun provide(dispatcher: Dispatcher<*>): Collection<ProvidedHolder> {
        val player = dispatcher.get<Player>() ?: return emptyList()
        val holder = vipHolder ?: return emptyList()

        return if (player.hasPermission("myplugin.vip")) listOf(SimpleProvidedHolder(holder)) else emptyList()
    }
}
```

Register it with `registerHolderProvider(VipHolderProvider)` in `handleEnable`, in place of `registerSpecificHolderProvider`, and set `VipHolderProvider.vipHolder` in `handleReload`. Then tell eco after you change the permission:

```kotlin
// Also import wiki.ecohub.game.entity.toDispatcher and wiki.ecohub.rules.holder.invalidate.
player.toDispatcher().invalidate(VipHolderProvider)
```

You can also set the time and the events for each provider:

```kotlin
// Also import wiki.ecohub.rules.holder.HolderChange.
registerSpecificHolderProvider<Player>(
    id = "myplugin:vip",
    maxAge = { 200 }, // Ask again after 200 ticks. Return null to never ask on a timer.
    invalidatedBy = setOf(HolderChange.Respawn) // Ask again only after these changes.
) { player ->
    // ...
}
```

Caution: The provider must return the holders in the same order each time. If the order changes, eco can turn effects off and on again when nothing changed.
