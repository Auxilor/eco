package wiki.ecohub.modules.datapack

import wiki.ecohub.core.Eco
import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext
import wiki.ecohub.core.extension.ExtensionManager
import wiki.ecohub.core.nms.server.DatapackCodecProxy
import wiki.ecohub.modules.datapack.publish.BookkeepingLedgerStorage
import wiki.ecohub.modules.datapack.registry.DatapackRegistry
import wiki.ecohub.modules.datapack.registry.Datapacks

/**
 * Datapack writing, validation and installation, bundled as a module.
 *
 * @param context The context, given by the [ExtensionManager].
 */
class DatapackModule(context: ExtensionContext) : Extension(context) {
    /**
     * Implementation notes:
     * - `Datapacks.registry = DatapackRegistry(`: Set on load, as plugins can register
     *   contributors from their own load, before anything enables.
     */
    override fun handleLoad() {
        Datapacks.registry = DatapackRegistry(
            logger = plugin.logger,
            ledgerStorage = BookkeepingLedgerStorage(Eco.get().getBookkeeping()),
            proxyProvider = { plugin.getProxy(DatapackCodecProxy::class.java) }
        )
    }

    /**
     * Implementation notes:
     * - `Datapacks.registry.onWorldsLoaded()`: Worlds are loaded by now, so anything already
     *   published is committed to.
     */
    override fun handleEnable() {
        Datapacks.registry.onWorldsLoaded()
        Datapacks.registry.handleOrphanedPacks(plugin.configYml.getBool("datapacks.remove-orphaned"))
    }
}
