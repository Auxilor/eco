@file:Suppress("UnstableApiUsage")

package wiki.ecohub.game.item.component

import org.bukkit.inventory.meta.components.UseCooldownComponent

/**
 * The namespaced key of the group sharing this cooldown, or null if only items of the same type share it.
 */
val UseCooldownComponent.groupKey: String?
    get() = cooldownGroup?.toString()
