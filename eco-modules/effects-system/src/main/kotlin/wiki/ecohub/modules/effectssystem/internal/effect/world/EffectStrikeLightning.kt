package wiki.ecohub.modules.effectssystem.internal.effect.world

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.config.section.getOrElse
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Strikes lightning at the trigger location.
 *
 * Reads `amount`.
 */
object EffectStrikeLightning : Effect<NoCompileData>("strike_lightning") {
    override val description = "Strikes lightning at the trigger location."
    override val categories = setOf("combat", "world")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        optional(
            "amount",
            description = "The number of lightning strikes. Supports expressions.",
            type = ArgType.EXPRESSION,
            default = "1",
            example = "1 + %level% / 10"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = data.location ?: return false
        val world = location.world ?: return false

        val amount = config.getOrElse("amount", 1) { getIntFromExpression(it, data) }

        repeat(amount) {
            plugin.scheduler.atLocation(location).runLater(1) {
                world.strikeLightning(location)
            }
        }

        return true
    }
}
