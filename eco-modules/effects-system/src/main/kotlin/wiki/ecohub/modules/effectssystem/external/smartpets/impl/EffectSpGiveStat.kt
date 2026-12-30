package wiki.ecohub.modules.effectssystem.external.smartpets.impl

import com.smartpets.model.PetStatType
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.smartpets.activePet
import wiki.ecohub.modules.effectssystem.external.smartpets.smartPets
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Adds to a stat of the player's active SmartPets pet, or takes away from it when the amount is negative.
 *
 * Registered as the `sp_give_stat` effect. Reads `stat` and `amount`.
 */
object EffectSpGiveStat : Effect<NoCompileData>("sp_give_stat") {
    override val description = "Adds to a stat of the player's active SmartPets pet, or takes away from it when the amount is negative."
    override val categories = setOf("pets")
    override val additionalInfo = listOf(
        "Requires SmartPets Pro to be installed.",
        "Stats are TRUST, LOYALTY, HUNGER, ENERGY, AFFECTION, HAPPINESS, FEAR and ANGER, kept between 0 and 100."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "stat",
            message = "You must specify the stat!",
            description = "The stat to change.",
            type = ArgType.STRING,
            example = "loyalty"
        )
        require(
            name = "amount",
            message = "You must specify the amount!",
            description = "The amount to add. Negative values take away.",
            type = ArgType.EXPRESSION,
            example = "5"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val pet = player.activePet ?: return false
        val stat = PetStatType.fromString(config.getString("stat")) ?: return false

        val plugin = smartPets ?: return false

        return plugin.modifyPetStat(player.uniqueId, pet, stat, config.getDoubleFromExpression("amount", data).toInt())
    }
}
