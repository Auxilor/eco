package wiki.ecohub.modules.datapack.registry

import org.bukkit.Bukkit
import wiki.ecohub.modules.datapack.publish.CommitLedger
import wiki.ecohub.modules.datapack.publish.LedgerStorage
import wiki.ecohub.modules.datapack.publish.PackPublisher
import wiki.ecohub.modules.datapack.publish.PublishOutcome
import wiki.ecohub.modules.datapack.publish.RestartCoordinator
import wiki.ecohub.core.nms.server.DatapackCodecProxy
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.LifecyclePosition
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.function.Consumer
import java.util.logging.Logger
import wiki.ecohub.modules.datapack.handle.DatapackContributor
import wiki.ecohub.modules.datapack.handle.DatapackHandle
import wiki.ecohub.modules.datapack.handle.EcoDatapackHandle
import wiki.ecohub.modules.datapack.handle.InstallResult
import wiki.ecohub.modules.datapack.validation.DatapackValidator
import wiki.ecohub.modules.datapack.validation.PackMcmeta

/**
 * Owns every datapack handle, every registered contributor, and all the timing decisions.
 *
 * Consumers never call the layer on a schedule: they register once, and eco decides when the pack
 * needs rebuilding. Bootstrap-only content is generated from config an admin can edit at runtime,
 * so contributors are re-run on the owning plugin's reload as well as at registration. Without
 * that, every consumer would need its own reload hook and its own call into the layer, which is
 * exactly the duplicated logic this layer exists to remove.
 */
class DatapackRegistry(
    private val logger: Logger,
    ledgerStorage: LedgerStorage,
    private val proxyProvider: () -> DatapackCodecProxy?,
    private val datapacksDir: () -> File = DatapackLocations::datapacksDir
) {
    private val ledger = CommitLedger(ledgerStorage)

    private val restartCoordinator = RestartCoordinator(logger)

    private val validator by lazy { DatapackValidator(runCatching(proxyProvider).getOrNull(), logger) }

    private val packFormat by lazy { PackMcmeta.currentFormat(logger) }

    private val handles = ConcurrentHashMap<String, EcoDatapackHandle>()

    private val contributors = ConcurrentHashMap<String, CopyOnWriteArrayList<DatapackContributor>>()

    @Volatile
    private var worldsLoaded = false

    /** Whether any plugin is waiting on a restart for its content to register. */
    val restartPending: Boolean
        get() = restartCoordinator.restartPending

    /**
     * The handle belonging to a plugin, created on first use.
     */
    fun handle(plugin: EcoPlugin): DatapackHandle = handles.computeIfAbsent(idOf(plugin)) { id ->
        EcoDatapackHandle(
            pluginId = id,
            displayName = plugin.name,
            packDir = File(datapacksDir(), DatapackLocations.packName(id)),
            validator = validator,
            ledger = ledger,
            restartCoordinator = restartCoordinator,
            logger = logger,
            packFormat = { packFormat },
            onPublished = { entries -> ledger.commit(id, entries) }
        )
    }

    /**
     * Register a contributor, and rebuild the plugin's pack now.
     *
     * A contributor replaces any already-registered contributor of the same class, keeping the
     * newest instance. Registration runs again every time a plugin enables, and two contributors of
     * one class emit the same entry paths, which fails the whole publish as a duplicate. A plugin
     * needing several contributors should use distinct classes, or one contributor that loops.
     *
     * Implementation notes:
     * - `plugin.onReload(LifecyclePosition.END) { rebuild(plugin) }`: Re-emit on reload: an admin editing config at runtime must be able to get a pack that
     *   is correct for the next restart, even though the change cannot apply now.
     */
    fun register(plugin: EcoPlugin, contributor: DatapackContributor): InstallResult {
        val id = idOf(plugin)
        val existing = contributors[id]

        if (existing == null) {
            contributors[id] = CopyOnWriteArrayList(listOf(contributor))

            plugin.onReload(LifecyclePosition.END) { rebuild(plugin) }
        } else {
            val index = existing.indexOfFirst { it.javaClass == contributor.javaClass }

            if (index == -1) {
                existing.add(contributor)
            } else {
                existing[index] = contributor
            }
        }

        return rebuild(plugin)
    }

    /**
     * Rebuild a plugin's pack from its registered contributors.
     *
     * Implementation notes:
     * - `val result = handle(plugin).apply(Consumer { draft ->`: Explicit Consumer, because an `apply { }` block here would resolve to kotlin.apply.
     * - `if (worldsLoaded)`: Rebuilds after startup (a plugin reload) get their own batched warning, since the one
     *   printed at boot has already been and gone.
     */
    fun rebuild(plugin: EcoPlugin): InstallResult {
        val registered = contributors[idOf(plugin)]
            ?: return InstallResult(InstallResult.Status.UNCHANGED)

        val result = handle(plugin).apply(Consumer { draft ->
            for (contributor in registered) {
                runCatching { contributor.contribute(draft) }.onFailure {
                    logger.warning("[${plugin.name}] datapack contributor threw: ${it.message.orEmpty()}")
                }
            }
        })

        if (worldsLoaded) {
            restartCoordinator.announce()
        }

        return result
    }

    /**
     * Called once the server's worlds are loaded, from eco's own enable.
     *
     * Eco enables before anything that depends on it, so this runs before any consumer registers.
     * It exists for the batched restart warning, and to mark that later rebuilds are reloads rather
     * than boot.
     */
    fun onWorldsLoaded() {
        worldsLoaded = true

        restartCoordinator.announce()
    }

    /**
     * Deal with packs belonging to plugins that are no longer installed.
     *
     * @param remove Whether to delete them. Off by default, because it can break existing worlds.
     */
    fun handleOrphanedPacks(remove: Boolean) {
        val orphans = findOrphans()

        if (orphans.isEmpty()) {
            return
        }

        for (orphan in orphans) {
            val id = orphan.name.removePrefix(PACK_PREFIX)

            if (!remove) {
                logger.warning(
                    "Datapack ${orphan.name} belongs to a plugin that is no longer installed. " +
                            "Set datapacks.remove-orphaned to true in eco's config.yml to delete it " +
                            "(this can break worlds generated with its content)."
                )
                continue
            }

            val outcome = PackPublisher(orphan).delete()
            if (outcome is PublishOutcome.Failed) {
                outcome.messages.forEach { logger.warning("Could not remove ${orphan.name}: $it") }
            } else {
                ledger.release(id)
                logger.warning("Removed orphaned datapack ${orphan.name}")
            }
        }
    }

    private fun findOrphans(): List<File> {
        val dir = runCatching(datapacksDir).getOrNull() ?: return emptyList()

        if (!dir.isDirectory) {
            return emptyList()
        }

        val installed = runCatching {
            Bukkit.getPluginManager().plugins.map { it.name.lowercase() }.toSet()
        }.getOrElse { return emptyList() }

        return dir.listFiles().orEmpty().filter { file ->
            file.isDirectory && file.name.startsWith(PACK_PREFIX) && file.name.removePrefix(PACK_PREFIX) !in installed
        }
    }

    private fun idOf(plugin: EcoPlugin) = plugin.name.lowercase()

    private companion object {
        const val PACK_PREFIX = "eco_"
    }
}
