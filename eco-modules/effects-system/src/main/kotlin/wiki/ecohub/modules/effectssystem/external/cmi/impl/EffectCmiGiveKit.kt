package wiki.ecohub.modules.effectssystem.external.cmi.impl

import com.Zrips.CMI.CMI
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getOrElse
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Gives the player a CMI kit.
 *
 * Registered as the `cmi_give_kit` effect. Reads `kit` and `give_items`.
 */
object EffectCmiGiveKit : Effect<NoCompileData>("cmi_give_kit") {
    override val description = "Gives the player a CMI kit."
    override val categories = setOf("player")
    override val additionalInfo = listOf(
        "Requires the CMI plugin.",
        "Does nothing if no kit with the given name exists."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "kit",
            message = "You must specify the kit name!",
            description = "The name of the CMI kit to give.",
            type = ArgType.STRING
        )
        optional(
            "give_items",
            description = "Whether to give the kit's items as well as running its commands. Defaults to true.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        val kitsManager = CMI.getInstance()?.kitsManager ?: return false
        val kit = kitsManager.getKit(config.getString("kit")) ?: return false

        kitsManager.giveKit(player, kit, config.getOrElse("give_items", true) { getBool(it) })

        return true
    }
}
