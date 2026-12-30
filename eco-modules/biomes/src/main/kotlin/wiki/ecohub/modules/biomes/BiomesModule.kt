package wiki.ecohub.modules.biomes

import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.modules.biomes.generator.TerraProvider
import wiki.ecohub.modules.biomes.generator.TerraformGeneratorProvider
import wiki.ecohub.provider.ExternalProviderLoader

/**
 * Custom biome integrations, bundled as a module.
 *
 * @param context The context, given by the [ExtensionManager].
 */
class BiomesModule(context: ExtensionContext) : Extension(context) {
    override fun handleEnable() {
        plugin.externalProviderManager.load(getIntegrationLoaders())
    }

    private fun getIntegrationLoaders(): List<ExternalProviderLoader> = listOf(
        ExternalProviderLoader("Terra") { TerraProvider() },
        ExternalProviderLoader("TerraformGenerator") { TerraformGeneratorProvider() }
    )
}
