package wiki.ecohub.modules.effectssystem.external.edprisoncore.impl

import com.edwardbelt.edprison.modules.pouches.PouchUtils
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Effect `give_edprison_pouch`.
 *
 * Gives the player an EdPrison pouch item, optionally pre-unlocked.
 * Reads `type` and `unlocked`.
 */
object EffectGiveEdPrisonPouch : Effect<NoCompileData>("give_edprison_pouch") {
    override val description = "Gives the player an EdPrison pouch item, optionally pre-unlocked."
    override val categories = setOf("economy")

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the type of pouch!",
            description = "The EdPrison pouch ID to give.",
            type = ArgType.STRING
        )
        require(
            name = "unlocked",
            message = "You must specify whether the pouch is unlocked!",
            description = "Whether the pouch starts fully unlocked.",
            type = ArgType.BOOLEAN
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val pouchName = config.getString("type")

        if (!PouchUtils.existPouch(pouchName)) {
            return false
        }

        val unlocked = config.getBool("unlocked")
        val blocks = if (unlocked) PouchUtils.getBlocksReqPouch(pouchName) else 0.0

        val pouchItem = PouchUtils.getPouch(player, pouchName, blocks)
        player.inventory.addItem(pouchItem)
        return true
    }
}
