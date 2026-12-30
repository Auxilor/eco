package wiki.ecohub.modules.effectssystem.external.skinsrestorer.impl

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.hasCape
import wiki.ecohub.modules.effectssystem.external.skinsrestorer.lookupSkin
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player's skin includes a cape.
 *
 * Registered as the `sr_has_cape` condition.
 */
object ConditionSrHasCape : Condition<NoCompileData>("sr_has_cape") {
    override val description = "Passes when the player's skin includes a cape."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Requires SkinsRestorer to be installed.",
        "Only reads the cape stored on the SkinsRestorer skin, so it does not see capes applied by other plugins."
    )

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return player.lookupSkin().property?.hasCape() == true
    }
}
