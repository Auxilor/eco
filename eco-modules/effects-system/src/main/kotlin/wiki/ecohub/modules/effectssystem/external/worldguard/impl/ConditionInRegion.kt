package wiki.ecohub.modules.effectssystem.external.worldguard.impl

import com.sk89q.worldedit.bukkit.BukkitAdapter
import com.sk89q.worldedit.math.BlockVector3
import com.sk89q.worldguard.WorldGuard
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder

/**
 * Condition `in_region`.
 *
 * Passes when the player is standing inside one of the specified WorldGuard regions.
 * Reads `region`.
 */
object ConditionInRegion : Condition<NoCompileData>("in_region") {
    override val description = "Passes when the player is standing inside one of the specified WorldGuard regions."
    override val categories = setOf("world")
    override val additionalInfo = listOf("Requires the WorldGuard plugin.")

    override val arguments = arguments {
        require(
            name = "region",
            message = "You must specify the allowed region names!",
            description = "The WorldGuard region name(s) to check against.",
            type = ArgType.STRING_LIST
        )
    }

    private val regionContainer by lazy { WorldGuard.getInstance().platform.regionContainer }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val location = dispatcher.location ?: return false
        val world = BukkitAdapter.adapt(location.world)
        val block = BlockVector3.at(location.x, location.y, location.z)
        val manager = regionContainer[world] ?: return false

        val inRegions = manager.getApplicableRegionsIDs(block).map { it.lowercase() }.toSet()
        val allowedRegions = config.getStrings("region").map { it.lowercase() }.toSet()

        return inRegions.intersect(allowedRegions).isNotEmpty()
    }
}
