package wiki.ecohub.modules.effectssystem.internal.effect.block.mine

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.MineBlockEffect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Breaks the triggering block as if the player mined it.
 *
 * Reads `prevent_trigger`.
 */
object EffectBreakBlock : MineBlockEffect<NoCompileData>("break_block") {
    override val description = "Breaks the triggering block as if the player mined it."
    override val categories = setOf("world")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        optional(
            "prevent_trigger",
            description = "Whether the broken block should fire further triggers. " +
                    "true breaks it silently, firing no events at all; keep_events breaks it normally, " +
                    "so drops and block events still happen, but stops the mine_block trigger from running again.",
            type = ArgType.STRING,
            default = "false",
            choices = listOf("false", "true", "keep_events")
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val block = data.block ?: data.location?.block ?: return false

        if (data.player == null) {
            return false
        }

        val preventTriggers = preventTriggerMode(config)

        data.breakBlocksSafely(listOf(block), preventTriggers)

        return true
    }
}
