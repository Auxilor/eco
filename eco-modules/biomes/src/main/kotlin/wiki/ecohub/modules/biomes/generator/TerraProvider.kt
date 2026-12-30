package wiki.ecohub.modules.biomes.generator

import com.dfsek.terra.api.util.vector.Vector3
import com.dfsek.terra.bukkit.world.BukkitAdapter
import org.bukkit.Location
import wiki.ecohub.provider.gameplay.BiomeProvider

/**
 * Biome provider for Terra.
 *
 * Returns the ID of the Terra biome at a location, or null if the world is not a Terra world.
 */
class TerraProvider : BiomeProvider {

    override fun getBiomeName(location: Location?): String? {
        if (location == null) return null
        val world = location.world
        val terraWorld = BukkitAdapter.adapt(world) ?: return null
        val biome = terraWorld.biomeProvider.getBiome(toTerraVector3(location), terraWorld.seed) ?: return null
        return biome.id
    }

    private fun toTerraVector3(location: Location): Vector3 = Vector3.of(location.x, location.y, location.z)

}
