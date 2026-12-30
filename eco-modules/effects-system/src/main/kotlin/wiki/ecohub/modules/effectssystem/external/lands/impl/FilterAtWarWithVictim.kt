package wiki.ecohub.modules.effectssystem.external.lands.impl

import me.angeschossen.lands.api.LandsIntegration
import me.angeschossen.lands.api.war.War
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Matches when the player and victim are (or are not) at war with each other in Lands.
 *
 * Registered as the `at_war_with_victim` filter. Reads the `at_war_with_victim` key as the filter value.
 */
object FilterAtWarWithVictim : Filter<NoCompileData, Boolean>("at_war_with_victim") {
    override val description = "Matches when the player and victim are (or are not) at war with each other in Lands."
    override val categories = setOf("combat", "player")
    override val valueType = ArgType.BOOLEAN
    override val additionalInfo = listOf("Passes automatically when either the player or victim is not a Lands player.")

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val attacker = data.player as? Player ?: return true
        val victim = data.victim as? Player ?: return true

        val landsIntegration = LandsIntegration.of(plugin)

        val attackerLandPlayer = landsIntegration.getLandPlayer(attacker.uniqueId) ?: return true
        val victimLandPlayer = landsIntegration.getLandPlayer(victim.uniqueId) ?: return true

        val attackerUuid = attackerLandPlayer.player.uniqueId.toString()
        val victimUuid = victimLandPlayer.player.uniqueId.toString()

        val warsRaw = attackerLandPlayer.wars

        return value == warsRaw.any { it is War && areOpposed(it, attackerUuid, victimUuid) }
    }

    private fun areOpposed(war: War, attackerUuid: String, victimUuid: String): Boolean {
        val attackerSideUuids = war.onlineAttackers.map { it.landPlayer.player.uniqueId.toString() }.toSet()
        val defenderSideUuids = war.onlineDefenders.map { it.landPlayer.player.uniqueId.toString() }.toSet()

        return attackerSideUuids.contains(attackerUuid) && defenderSideUuids.contains(victimUuid) ||
            attackerSideUuids.contains(victimUuid) && defenderSideUuids.contains(attackerUuid)
    }
}
