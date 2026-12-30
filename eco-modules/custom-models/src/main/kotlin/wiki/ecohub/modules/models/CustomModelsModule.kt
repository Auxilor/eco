package wiki.ecohub.modules.models

import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.modules.models.parser.EntityArgParserModel
import wiki.ecohub.modules.models.provider.ModelProviderBetterModel
import wiki.ecohub.modules.models.provider.ModelProviderModelEngine
import wiki.ecohub.provider.ExternalProviderLoader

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
        ExternalProviderLoader("ModelEngine") { ModelProviderModelEngine() },
        ExternalProviderLoader("BetterModel") { ModelProviderBetterModel() }
    )
}
