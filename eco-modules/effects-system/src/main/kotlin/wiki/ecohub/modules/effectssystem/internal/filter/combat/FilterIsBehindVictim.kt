package wiki.ecohub.modules.effectssystem.internal.filter.combat

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.world.toFloat3
import wiki.ecohub.math.dot
import wiki.ecohub.math.xz
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the player is (or is not) behind the victim.
 *
 * Registered as the `is_behind_victim` filter; its value is read from the `is_behind_victim` key.
 */
object FilterIsBehindVictim : Filter<NoCompileData, Boolean>("is_behind_victim") {
    override val description = "Matches when the player is (or is not) behind the victim."
    override val categories = setOf("combat", "entity")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf("Passes automatically when no player or victim is present in the trigger data.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val player = data.player ?: return true
        val victim = data.victim ?: return true

        val playerVector = player.location.direction.toFloat3().xz
        val victimVector = victim.location.direction.toFloat3().xz

        val isBehind = playerVector.dot(victimVector) > 0
        return isBehind == value
    }
}
