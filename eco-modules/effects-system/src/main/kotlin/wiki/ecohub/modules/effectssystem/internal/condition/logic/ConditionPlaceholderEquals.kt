package wiki.ecohub.modules.effectssystem.internal.condition.logic

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.ui.placeholder.placeholderContext

/**
 * Passes when the resolved placeholder value equals the specified string.
 *
 * Registered as the `placeholder_equals` condition. Reads `placeholder`, `value` and `ignore_case`.
 */
object ConditionPlaceholderEquals : Condition<NoCompileData>("placeholder_equals") {
    override val description = "Passes when the resolved placeholder value equals the specified string."
    override val categories = setOf("meta")

    override val arguments = arguments {
        require(
            name = "placeholder",
            message = "You must specify the placeholder!",
            description = "The placeholder string to resolve and compare.",
            type = ArgType.STRING,
            example = "%player_gamemode%"
        )
        require(
            name = "value",
            message = "You must specify the value!",
            description = "The exact string the resolved placeholder must equal.",
            type = ArgType.STRING
        )
        optional(
            "ignore_case",
            description = "Whether the equality check should be case-insensitive.",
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
        val player = dispatcher.get<Player>()

        return config.getFormattedString("placeholder", placeholderContext(player = player))
            .equals(config.getFormattedString("value", placeholderContext(player = player)),
                ignoreCase = config.getBool("ignore_case"))
    }
}
