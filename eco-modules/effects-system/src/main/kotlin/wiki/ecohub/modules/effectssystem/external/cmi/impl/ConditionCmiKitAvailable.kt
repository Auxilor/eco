package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.CMI
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Passes when the player is able to claim a specified kit.
 *
 * Registered as the `cmi_kit_available` condition. Reads `kit`.
 */
object ConditionCmiKitAvailable : Condition<NoCompileData>("cmi_kit_available") {
    override val description = "Passes when the player is able to claim a specified kit."
    override val categories = setOf("player")
    override val additionalInfo = listOf(
        "Requires the CMI plugin.",
        "Does not pass if no kit with the given name exists."
    )

    override val arguments = arguments {
        require(
            name = "kit",
            message = "You must specify the kit name!",
            description = "The name of the CMI kit to check.",
            type = ArgType.STRING
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val user = CMI.getInstance()?.playerManager?.getUser(player) ?: return false
        val kit = CMI.getInstance()?.kitsManager?.getKit(config.getString("kit")) ?: return false

        return user.canUseKit(kit)
    }
}
