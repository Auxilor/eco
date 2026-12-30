package wiki.ecohub.provider.gameplay

import org.bukkit.Location
import wiki.ecohub.provider.ServicedProvider

/**
 * A provider of biome names from a custom world generator plugin.
 */
interface BiomeProvider : ServicedProvider<BiomeProvider> {

    /**
     * Get a biome's name at given location. (Supports vanilla biomes as well)
     *
     * @param location The location to get the biome at.
     * @return         The found biome, null otherwise
     */
    fun getBiomeName(location: Location?): String?

    override val service get() = ExternalBiomeService
}
