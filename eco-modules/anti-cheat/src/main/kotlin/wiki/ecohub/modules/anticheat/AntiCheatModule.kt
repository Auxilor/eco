package wiki.ecohub.modules.anticheat

import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.modules.anticheat.provider.AnticheatSpartan
import wiki.ecohub.modules.anticheat.provider.AnticheatVulcan
import wiki.ecohub.provider.ExternalProviderLoader

/**
 * Anticheat integrations, bundled as a module.
 *
 * @param context The context, given by the [ExtensionManager].
 */
class AntiCheatModule(context: ExtensionContext) : Extension(context) {
    override fun handleEnable() {
        plugin.externalProviderManager.load(getIntegrationLoaders())
    }

    private fun getIntegrationLoaders(): List<ExternalProviderLoader> = listOf(
        ExternalProviderLoader("Spartan") { AnticheatSpartan() },
        ExternalProviderLoader("Vulcan") { AnticheatVulcan() }
    )
}
