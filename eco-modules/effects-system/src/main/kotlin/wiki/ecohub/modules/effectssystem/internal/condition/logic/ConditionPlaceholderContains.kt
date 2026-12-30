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
 * Passes when the resolved placeholder value contains the specified string.
 *
 * Registered as the `placeholder_contains` condition. Reads `placeholder`, `value` and `ignore_case`.
 */
object ConditionPlaceholderContains : Condition<NoCompileData>("placeholder_contains") {
    override val description = "Passes when the resolved placeholder value contains the specified string."
    override val categories = setOf("meta")

    override val arguments = arguments {
        require(
            name = "placeholder",
            message = "You must specify the placeholder!",
            description = "The placeholder string to resolve and check.",
            type = ArgType.STRING,
            example = "%player_name%"
        )
        optional(
            "value",
            description = "The substring to search for within the resolved placeholder.",
            type = ArgType.STRING,
            default = ""
        )
        optional(
            "ignore_case",
            description = "Whether the substring match should be case-insensitive.",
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
            .contains(
                config.getFormattedString("value", placeholderContext(player = player)),
                ignoreCase = config.getBool("ignore_case")
            )
    }
}
