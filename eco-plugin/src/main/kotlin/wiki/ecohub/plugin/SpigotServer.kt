package wiki.ecohub.plugin

import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.command.CommandMap
import org.bukkit.entity.Player
import org.bukkit.inventory.Recipe
import wiki.ecohub.core.Eco
import wiki.ecohub.core.EcoServerApi
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.nms.packet.Packet
import wiki.ecohub.core.nms.packet.PacketHandlerProxy
import wiki.ecohub.core.nms.server.BukkitCommandsProxy
import wiki.ecohub.core.nms.server.CommonsInitializerProxy
import wiki.ecohub.core.nms.server.TPSProxy
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.platform.runGlobal
import wiki.ecohub.core.plugin.startup.FoliaSupport
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Changes the recipes and commands of the server through the NMS proxies.
 */
internal object SpigotServer : EcoServerApi {
    private val ecoPlugin
        get() = Eco.get().getEcoPlugin()

    private val batchDepth = AtomicInteger()

    private val syncDuringBatch = AtomicBoolean()

    override fun getTPS() =
        ecoPlugin.getProxy(TPSProxy::class.java).getTPS()

    override fun addBukkitRecipeNoResend(recipe: Recipe) {
        onGlobalRegion {
            ecoPlugin.getProxy(CommonsInitializerProxy::class.java).addBukkitRecipeNoResend(recipe)
        }
    }

    override fun reloadBukkitRecipes() {
        onGlobalRegion {
            ecoPlugin.getProxy(CommonsInitializerProxy::class.java).reloadBukkitRecipes()
        }
    }

    // Runs inline rather than through onGlobalRegion, which cannot carry the result back.
    override fun removeBukkitRecipeNoResend(key: NamespacedKey): Boolean {
        warnIfNotGlobalRegion("Removing a recipe without resending it")
        return ecoPlugin.getProxy(CommonsInitializerProxy::class.java).removeBukkitRecipeNoResend(key)
    }

    override fun getCommandMap(): CommandMap =
        if (Platform.current.isPaper) {
            PaperCommandMap.get()
        } else {
            ecoPlugin.getProxy(BukkitCommandsProxy::class.java).getCommandMap()
        }

    override fun syncCommands() {
        if (batchDepth.get() > 0) {
            syncDuringBatch.set(true)
            return
        }
        onGlobalRegion {
            ecoPlugin.getProxy(BukkitCommandsProxy::class.java).syncCommands()
        }
    }

    override fun beginCommandBatch() {
        batchDepth.incrementAndGet()
    }

    override fun endCommandBatch() {
        check(batchDepth.get() > 0) { "endCommandBatch() called without matching beginCommandBatch()" }
        if (batchDepth.decrementAndGet() == 0 && syncDuringBatch.getAndSet(false)) {
            syncCommands()
        }
    }

    /**
     * Runs now: [EcoCommand] already calls this on the global region, just before it registers
     * the replacement, so a deferred removal would remove the new command.
     */
    override fun unregisterCommand(command: EcoCommand) {
        ecoPlugin.getProxy(BukkitCommandsProxy::class.java).unregisterCommand(command)
    }

    override fun sendPacket(player: Player, packet: Packet) {
        ecoPlugin.getProxy(PacketHandlerProxy::class.java).sendPacket(player, packet)
    }

    /**
     * Warn once when a global-region-bound call is made from a thread that is not the
     * global region thread. Same idea as [warnIfNotOwned], for calls that belong on the
     * global region rather than on a location or entity's region. Does not stop the
     * call: see [warnIfNotOwned] for why.
     */
    private fun warnIfNotGlobalRegion(what: String) {
        if (!isOnGlobalRegion()) {
            FoliaSupport.isUnsupported("$what from outside the global region")
        }
    }

    /**
     * If this thread is the global region thread. Always true off Folia.
     */
    private fun isOnGlobalRegion() =
        !Platform.current.isFolia || Bukkit.isGlobalTickThread()

    /**
     * Run on the global region, now if this thread is already the global region thread.
     */
    private inline fun onGlobalRegion(crossinline block: () -> Unit) =
        Bukkit.getServer().runGlobal { block() }
}
