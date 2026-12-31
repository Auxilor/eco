package wiki.ecohub.modules.lookupsystems

import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.modules.lookupsystems.block.CustomBlocksCraftEngine
import wiki.ecohub.modules.lookupsystems.block.CustomBlocksItemsAdder
import wiki.ecohub.modules.lookupsystems.block.CustomBlocksNexo
import wiki.ecohub.modules.lookupsystems.block.CustomBlocksOraxen
import wiki.ecohub.modules.lookupsystems.entity.CustomEntitiesMythicMobs
import wiki.ecohub.modules.lookupsystems.item.CustomItemsCraftEngine
import wiki.ecohub.modules.lookupsystems.item.CustomItemsCustomCrafting
import wiki.ecohub.modules.lookupsystems.item.CustomItemsCustomFishing
import wiki.ecohub.modules.lookupsystems.item.CustomItemsDenizen
import wiki.ecohub.modules.lookupsystems.item.CustomItemsExecutableItems
import wiki.ecohub.modules.lookupsystems.item.CustomItemsHeadDatabase
import wiki.ecohub.modules.lookupsystems.item.CustomItemsItemBridge
import wiki.ecohub.modules.lookupsystems.item.CustomItemsItemsAdder
import wiki.ecohub.modules.lookupsystems.item.CustomItemsMythicMobs
import wiki.ecohub.modules.lookupsystems.item.CustomItemsNexo
import wiki.ecohub.modules.lookupsystems.item.CustomItemsOraxen
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.IntegrationInfo
import wiki.ecohub.provider.content.ExternalCustomBlocksService
import wiki.ecohub.provider.content.ExternalCustomItemsService

/**
 * Custom item, block and entity lookup integrations, bundled as a module.
 *
 * @param context The context, given by the [ExtensionManager].
 */
class LookupSystemsModule(context: ExtensionContext) : Extension(context) {
    /**
     * Implementation notes:
     * - `ExternalCustomItemsService.registerProviders()`: The plugin registers custom item and block
     *   providers during its own enable, before this module's providers are loaded, so it runs again here.
     */
    override fun handleEnable() {
        plugin.externalProviderManager.load(getIntegrationLoaders())

        ExternalCustomItemsService.registerProviders()
        ExternalCustomBlocksService.registerProviders()
    }

    private fun getIntegrationLoaders(): List<ExternalProviderLoader> = listOf(
        @IntegrationInfo(description = "Custom entities in the Entity Lookup System")
        ExternalProviderLoader("MythicMobs") { CustomEntitiesMythicMobs() },

        ExternalProviderLoader("Oraxen") { CustomItemsOraxen(plugin) },
        ExternalProviderLoader("Oraxen") { CustomBlocksOraxen(plugin) },
        ExternalProviderLoader("Nexo") { CustomItemsNexo(plugin) },
        ExternalProviderLoader("Nexo") { CustomBlocksNexo(plugin) },
        ExternalProviderLoader("ItemsAdder") { CustomItemsItemsAdder(plugin) },
        ExternalProviderLoader("ItemsAdder") { CustomBlocksItemsAdder() },
        ExternalProviderLoader("CraftEngine") { CustomItemsCraftEngine(plugin) },
        ExternalProviderLoader("CraftEngine") { CustomBlocksCraftEngine(plugin) },
        ExternalProviderLoader("HeadDatabase") { CustomItemsHeadDatabase(plugin) },
        ExternalProviderLoader("ExecutableItems") { CustomItemsExecutableItems() },
        ExternalProviderLoader("CustomCrafting") { CustomItemsCustomCrafting() },
        ExternalProviderLoader("MythicMobs") { CustomItemsMythicMobs(plugin) },
        ExternalProviderLoader("CustomFishing") { CustomItemsCustomFishing(plugin) },
        ExternalProviderLoader("Denizen") { CustomItemsDenizen() },
        ExternalProviderLoader("ItemBridge") { CustomItemsItemBridge() }
    )
}
