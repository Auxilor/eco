package wiki.ecohub.modules.effectssystem.internal.condition.player

import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.components.UseCooldownComponent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.player.getItemCooldown
import wiki.ecohub.game.entity.player.heldCooldownItem
import wiki.ecohub.game.entity.player.useCooldownItem
import wiki.ecohub.game.item.component.groupKey
import wiki.ecohub.game.item.hasUseCooldown
import wiki.ecohub.game.item.keyString
import wiki.ecohub.game.item.useCooldown
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player has a use cooldown running, from the use_cooldown item component.
 *
 * Registered as the `on_use_cooldown` condition. Reads `group`, `above`, `below` and `percent`.
 */
object ConditionOnUseCooldown : Condition<NoCompileData>("on_use_cooldown") {
    override val description = "Passes when the player has a use cooldown running, from the use_cooldown item component."
    override val categories = setOf("player")
    override val additionalInfo = listOf(
        "With no group, the held item is the main hand item, or the offhand item when that item provides the effect and has a use_cooldown component.",
        "With percent set to true, the full cooldown length is read from the use_cooldown component of the held item, or of an item in the inventory with the same group. If no such item is found, the condition does not pass."
    )

    override val arguments = arguments {
        optional(
            "group",
            description = "The cooldown group to check, as namespace:id. Defaults to the cooldown of the held item.",
            type = ArgType.STRING,
            example = "myserver:dash"
        )
        optional(
            "above",
            description = "Only passes when the time left is at or above this value. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "2"
        )
        optional(
            "below",
            description = "Only passes when the time left is at or below this value. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "5"
        )
        optional(
            "percent",
            description = "If above and below are a percentage of the full cooldown instead of seconds.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val group = config.getStringOrNull("group")

        val secondsLeft = player.useCooldownItem(group, holder)?.let { player.getItemCooldown(it) / 20.0 } ?: 0.0

        val value = if (config.getBool("percent")) {
            useCooldownSeconds(player, group, holder)?.takeIf { it > 0 }?.let { secondsLeft / it * 100 }
        } else {
            secondsLeft
        }

        return secondsLeft > 0 && value != null
                && (!config.has("above") || value >= config.getDoubleFromExpression("above", player))
                && (!config.has("below") || value <= config.getDoubleFromExpression("below", player))
    }

    /**
     * The full length in seconds of the cooldown in [group], read from the use_cooldown component
     * of a matching item [player] holds or carries, or of the held item for [holder] with no [group].
     */
    private fun useCooldownSeconds(player: Player, group: String?, holder: ProvidedHolder): Float? {
        val item = if (group == null) {
            player.heldCooldownItem(holder)
        } else {
            val key = NamespacedKey.fromString(group.lowercase())?.toString()
            player.inventory.contents.filterNotNull().firstOrNull { key != null && useCooldownGroup(it) == key }
        }

        return item?.let(::useCooldownComponent)?.cooldownSeconds
    }

    private fun useCooldownGroup(item: ItemStack): String? =
        useCooldownComponent(item)?.let { it.groupKey ?: item.type.keyString }

    private fun useCooldownComponent(item: ItemStack): UseCooldownComponent? =
        if (item.hasUseCooldown()) item.useCooldown else null
}
