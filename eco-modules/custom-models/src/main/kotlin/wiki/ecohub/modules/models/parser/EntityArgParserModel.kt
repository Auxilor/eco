package wiki.ecohub.modules.models.parser

import org.bukkit.entity.Entity
import wiki.ecohub.game.entity.lookup.EntityArgParseResult
import wiki.ecohub.game.entity.lookup.EntityArgParser
import wiki.ecohub.provider.content.ExternalModelService
import wiki.ecohub.provider.content.ModelAnimation
import wiki.ecohub.provider.content.ModelProvider

/**
 * Parses `<model plugin>:<id>[,<animation>]` (such as `model-engine:dragon,flap`) and
 * `model-hide-base`, for every registered model plugin.
 */
object EntityArgParserModel : EntityArgParser {
    private val loop = ModelAnimation.builder().loopMode(ModelAnimation.LoopMode.LOOP).build()

    override fun parseArguments(args: Array<out String>): EntityArgParseResult? {
        val hideBase = args.any { it.equals("model-hide-base", ignoreCase = true) }
        val model = args.mapNotNull { parseModel(it) }.lastOrNull() ?: return null

        return EntityArgParseResult(
            { model.integration.hasModel(it, model.id) },
            { apply(it, model, hideBase) }
        )
    }

    private fun parseModel(arg: String): ModelArg? {
        val argSplit = arg.split(":", limit = 2)
        if (argSplit.size < 2) {
            return null
        }

        val value = argSplit[1].split(",")

        return ExternalModelService.getProvider(argSplit[0])?.let { integration ->
            ModelArg(
                integration = integration,
                id = value[0],
                animation = value.getOrNull(1)?.takeIf { animation -> animation.isNotBlank() }
            )
        }
    }

    private fun apply(entity: Entity, model: ModelArg, hideBase: Boolean) {
        if (!model.integration.attachModel(entity, model.id)) {
            return
        }

        if (hideBase) {
            model.integration.setBaseEntityVisible(entity, false)
        }

        model.animation?.let { model.integration.playAnimation(entity, modelId = model.id, name = it, animation = loop) }
    }

    private data class ModelArg(
        val integration: ModelProvider,
        val id: String,
        val animation: String?
    )
}
