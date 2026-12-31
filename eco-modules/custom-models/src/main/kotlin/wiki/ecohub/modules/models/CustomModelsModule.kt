package wiki.ecohub.modules.models

import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.modules.models.parser.EntityArgParserModel
import wiki.ecohub.modules.models.provider.ModelProviderBetterModel
import wiki.ecohub.modules.models.provider.ModelProviderModelEngine
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.IntegrationInfo

/**
 * Custom model integrations, bundled as a module.
 *
 * @param context The context, given by the [ExtensionManager].
 */
class CustomModelsModule(context: ExtensionContext) : Extension(context) {
    override fun handleLoad() {
        Entities.registerArgParser(EntityArgParserModel)
    }

    override fun handleEnable() {
        plugin.externalProviderManager.load(getIntegrationLoaders())
    }

    private fun getIntegrationLoaders(): List<ExternalProviderLoader> = listOf(
        @IntegrationInfo(description = "Models in entity lookups and EcoMinions, and the animation effect")
        ExternalProviderLoader("ModelEngine") { ModelProviderModelEngine() },
        @IntegrationInfo(description = "Models in entity lookups and EcoMinions, and the animation effect")
        ExternalProviderLoader("BetterModel") { ModelProviderBetterModel() }
    )
}
