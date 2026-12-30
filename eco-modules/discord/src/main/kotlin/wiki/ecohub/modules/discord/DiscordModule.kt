package wiki.ecohub.modules.discord

import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.modules.discord.webhook.DiscordProviderImpl

/**
 * Discord webhook support, bundled as a module.
 *
 * @param context The context, given by the [ExtensionManager].
 */
class DiscordModule(context: ExtensionContext) : Extension(context) {
    override fun handleEnable() {
        plugin.externalProviderManager.load(DiscordProviderImpl(plugin))
    }
}
