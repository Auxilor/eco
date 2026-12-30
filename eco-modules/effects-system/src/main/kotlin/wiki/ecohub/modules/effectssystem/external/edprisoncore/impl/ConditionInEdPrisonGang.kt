package wiki.ecohub.modules.effectssystem.external.edprisoncore.impl

import com.edwardbelt.edprison.modules.gangs.GangUtils
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Condition `in_edprison_gang`.
 *
 * Passes when the player is a member of an EDPrisonCore gang.
 */
object ConditionInEdPrisonGang : Condition<NoCompileData>("in_edprison_gang") {
    override val description = "Passes when the player is a member of an EDPrisonCore gang."
    override val categories = setOf("player", "economy")
    override val additionalInfo = listOf("Requires the EDPrisonCore plugin.")

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>()?.uniqueId ?: return false

        return GangUtils.hasGang(player)
    }
}
