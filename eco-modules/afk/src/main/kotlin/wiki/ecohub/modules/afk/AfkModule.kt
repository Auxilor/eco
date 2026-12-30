package wiki.ecohub.modules.afk

import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.modules.afk.provider.AFKProviderCMI
import wiki.ecohub.modules.afk.provider.AFKProviderEssentials
import wiki.ecohub.provider.ExternalProviderLoader

/**
 * AFK detection from other plugins, bundled as a module.
 *
 * @param context The context, given by the [ExtensionManager].
 */
class AfkModule(context: ExtensionContext) : Extension(context) {
    override fun handleEnable() {
        plugin.externalProviderManager.load(getIntegrationLoaders())
    }

    private fun getIntegrationLoaders(): List<ExternalProviderLoader> = listOf(
        ExternalProviderLoader("Essentials") { AFKProviderEssentials() },
        ExternalProviderLoader("CMI") { AFKProviderCMI() }
    )
}
