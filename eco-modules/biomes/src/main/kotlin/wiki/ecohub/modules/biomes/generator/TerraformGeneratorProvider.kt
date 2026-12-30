package wiki.ecohub.modules.biomes.generator

import org.bukkit.Location
import org.terraform.coregen.bukkit.TerraformGenerator
import org.terraform.data.TerraformWorld
import wiki.ecohub.provider.gameplay.BiomeProvider

/**
 * Biome provider for TerraformGenerator.
 *
 * Returns the name of the TerraformGenerator biome bank at a location, or null if the world is
 * not a TerraformGenerator world.
 */
class TerraformGeneratorProvider : BiomeProvider {

    override fun getBiomeName(location: Location?): String? {
        if (location == null) return null
        val world = location.world
        if (world.generator !is TerraformGenerator) return null
        val terraformWorld = TerraformWorld.get(world)
        val biome = terraformWorld.getBiomeBank(location.blockX, location.blockY, location.blockZ) ?: return null
        return biome.name
    }

}
