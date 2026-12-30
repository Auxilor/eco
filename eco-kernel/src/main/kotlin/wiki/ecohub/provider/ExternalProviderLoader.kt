package wiki.ecohub.provider

import wiki.ecohub.core.plugin.BaseEcoPlugin

/**
 * Creates an [ExternalProvider] for a third-party plugin, but only if that plugin is installed.
 *
 * The plugin name lives here rather than on the provider, so the provider is never constructed
 * (and its third-party classes never loaded) when the plugin is missing.
 *
 * @property pluginName The name of the plugin the provider hooks into.
 * @property create     Create the provider, or return null to skip it.
 */
class ExternalProviderLoader(
    val pluginName: String,
    val create: (BaseEcoPlugin) -> ExternalProvider?
)
