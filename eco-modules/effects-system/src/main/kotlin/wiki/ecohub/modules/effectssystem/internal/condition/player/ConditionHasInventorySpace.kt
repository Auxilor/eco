package wiki.ecohub.modules.effectssystem.internal.condition.player

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player has at least one free slot across the checked slot types.
 *
 * Registered as the `has_inventory_space` condition. Reads `include_armor_slots` and `include_offhand`.
 */
object ConditionHasInventorySpace : Condition<NoCompileData>("has_inventory_space") {
    override val description = "Passes when the player has at least one free slot across the checked slot types."

    override val categories = setOf("player")

    override val arguments = arguments {
        optional(
            "include_armor_slots",
            description = "Whether to count empty armor slots as free space. Defaults to true.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
        optional(
            "include_offhand",
            description = "Whether to count an empty offhand slot as free space. Defaults to true.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val inventory = player.inventory

        if (inventory.firstEmpty() != -1) return true

        val includeArmor = if (config.has("include_armor_slots")) config.getBool("include_armor_slots") else true
        if (includeArmor && inventory.armorContents.any { it == null || it.type.isAir }) return true

        val includeOffhand = if (config.has("include_offhand")) config.getBool("include_offhand") else true
        if (includeOffhand && inventory.itemInOffHand.type.isAir) return true

        return false
    }
}
