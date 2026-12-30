package wiki.ecohub.modules.effectssystem.internal.condition.location

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.provider.gameplay.ExternalBiomeService
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.ui.text.containsIgnoreCase

/**
 * Passes when the player is located in one of the specified biomes.
 *
 * Registered as the `in_biome` condition. Reads `biomes`.
 */
object ConditionInBiome : Condition<NoCompileData>("in_biome") {
    override val description = "Passes when the player is located in one of the specified biomes."
    override val categories = setOf("world")

    override val arguments = arguments {
        require(
            name = "biomes",
            message = "You must specify the biomes!",
            description = "The list of biome names to check against.",
            type = ArgType.STRING_LIST
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val loc = dispatcher.location ?: return false
        val biomes = config.getStrings("biomes")

        return ExternalBiomeService.getBiomeNamesAtLocation(loc).any(biomes::containsIgnoreCase)
    }
}
