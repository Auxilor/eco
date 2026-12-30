package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.CMI
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Teleports the player to a CMI warp.
 *
 * Registered as the `cmi_teleport_to_warp` effect. Reads `warp`.
 */
object EffectCmiTeleportToWarp : Effect<NoCompileData>("cmi_teleport_to_warp") {
    override val description = "Teleports the player to a CMI warp."
    override val categories = setOf("movement")
    override val additionalInfo = listOf(
        "Requires the CMI plugin.",
        "Does nothing if no warp with the given name exists."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "warp",
            message = "You must specify the warp name!",
            description = "The name of the CMI warp to teleport to.",
            type = ArgType.STRING
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val location = CMI.getInstance()?.warpManager
            ?.getWarp(config.getString("warp"))
            ?.loc
            ?.bukkitLoc
            ?: return false

        player.teleportRegionAware(location)

        return true
    }
}
