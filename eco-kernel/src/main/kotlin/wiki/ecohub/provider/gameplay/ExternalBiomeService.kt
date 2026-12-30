package wiki.ecohub.provider.gameplay

import org.bukkit.Location
import wiki.ecohub.core.registry.keyOf
import wiki.ecohub.provider.ExternalProviderService

/**
 * Looks up biome names, through [BiomeProvider]s for custom biomes.
 */
object ExternalBiomeService: ExternalProviderService<BiomeProvider>() {

    /**
     * Get the name of the biome at a location.
     *
     * The vanilla key is used, unless the biome is `custom`, in which case the first provider that returns a name wins.
     *
     * @param location The location.
     * @return The biome name, or null if no provider knows the custom biome.
     */
    fun getBiomeAtLocation(location: Location): String? {
        val biome = location.world.getBiome(location)
        val biomeName = keyOf(biome).key
        if (!biomeName.equals("custom", ignoreCase = true)) {
            return biomeName
        }
        return providers.firstSafely({ it.getBiomeName(location) }, null)
    }

    /**
     * Get every name of the biome at a location: the one of [getBiomeAtLocation], and the names world generators
     * have for it.
     *
     * A generator such as TerraformGenerator places vanilla biomes, but has its own names for them.
     *
     * @param location The location.
     * @return The names, empty if no provider knows the custom biome.
     */
    fun getBiomeNamesAtLocation(location: Location): Set<String> {
        val names = mutableSetOf<String>()

        getBiomeAtLocation(location)?.let(names::add)
        providers.forEachSafely { provider -> provider.getBiomeName(location)?.let(names::add) }

        return names
    }

}
