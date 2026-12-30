package wiki.ecohub.modules.effectssystem.external.model.impl

import wiki.ecohub.rules.RequiresModule
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.provider.content.ExternalModelService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData

/**
 * Effect `stop_animation`.
 *
 * Stops a ModelEngine or BetterModel animation on the triggering entity, or the victim if it has none.
 * Reads `animation`, `fade` and `model`.
 */
@RequiresModule("custom-models")
object EffectStopAnimation : Effect<NoCompileData>("stop_animation") {
    override val description =
        "Stops a ModelEngine or BetterModel animation on the triggering entity, or the victim if it has none."
    override val categories = setOf("visual", "entity")

    override val isPermanent = false

    override val arguments = arguments {
        require(
            name = "animation",
            message = "You must specify the animation name!",
            description = "The name of the animation to stop.",
            type = ArgType.STRING
        )
        optional(
            "fade",
            description =
                "If the animation should blend out over its lerp out time, or stop straight away. ModelEngine only.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
        optional(
            "model",
            description =
                "Only stop the animation on the model with this ID. Leave out to stop it on every model.",
            type = ArgType.STRING
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val entity = data.modelTarget() ?: return false

        return ExternalModelService.stopAnimation(
            entity,
            modelId = config.getStringOrNull("model"),
            name = config.getFormattedString("animation", data),
            fade = config.getBoolOrNull("fade") != false
        )
    }
}
