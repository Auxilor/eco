package wiki.ecohub.modules.effectssystem.internal.condition.time

import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder

private const val NIGHT_START = 12_301L
private const val NIGHT_END = 23_849L

/**
 * Passes when it is nighttime in the dispatcher's world.
 *
 * Registered as the `is_night` condition.
 */
object ConditionIsNight : Condition<NoCompileData>("is_night") {
    override val description = "Passes when it is nighttime in the dispatcher's world."

    override val categories = setOf("world")

    override val additionalInfo = listOf(
        "Night is defined as world time between 12301 and 23849 ticks (inclusive)."
    )

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val location = dispatcher.location ?: return false
        return location.world.time in NIGHT_START..NIGHT_END
    }
}
