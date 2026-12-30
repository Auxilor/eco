package wiki.ecohub.ui.placeholder.custom

import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.holder.BlankHolder
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.RegistrablePlaceholder
import wiki.ecohub.ui.placeholder.type.SimplePlaceholder

/**
 * A custom placeholder whose value depends on conditions.
 *
 * Reads `default` and the `values` list, each with `conditions` and `value`. The first value whose conditions are met is used.
 *
 * @param id The placeholder ID.
 * @param config The placeholder config.
 * @param plugin The plugin.
 */
class ConditionalCustomPlaceholder(
    id: String,
    config: Config,
    plugin: EcoPlugin
) : CustomPlaceholder(id) {
    private val defaultExpr = config.getStringOrNull("default")

    private val values = config.getSubsections("values").map { subsection ->
        ConditionalPlaceholderValue(
            Conditions.compile(
                subsection.getSubsections("conditions"),
                ViolationContext(plugin, "conditional placeholder $id")
            ),
            subsection.getString("value")
        )
    }

    override val placeholder: RegistrablePlaceholder = object : SimplePlaceholder(plugin, id) {
        override fun getValue(args: String, ctx: PlaceholderContext): String? {
            val player = ctx.player ?: return defaultValue(ctx)

            val holder = BlankItemHolder(ctx.itemStack)

            val value = values.firstOrNull { it.conditions.areMet(player.toDispatcher(), holder) }

            return if (value == null) defaultValue(ctx) else parseValue(value.expr, ctx)
        }
    }

    private fun defaultValue(ctx: PlaceholderContext): String? = defaultExpr?.let { parseValue(it, ctx) }

    private data class ConditionalPlaceholderValue(
        val conditions: ConditionList,
        val expr: String
    )

    private class BlankItemHolder(
        override val provider: ItemStack?
    ) : ProvidedHolder {
        override val holder = BlankHolder
    }
}
