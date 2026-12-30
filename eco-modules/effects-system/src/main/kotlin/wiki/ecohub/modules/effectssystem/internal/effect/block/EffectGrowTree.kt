package wiki.ecohub.modules.effectssystem.internal.effect.block

import org.bukkit.Location
import org.bukkit.TreeType
import org.bukkit.World
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Grows a tree at the trigger location.
 *
 * Reads `type`.
 */
object EffectGrowTree : Effect<NoCompileData>("grow_tree") {
    override val description = "Grows a tree at the trigger location."
    override val categories = setOf("world")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the tree type!",
            description = "The type of tree to grow.",
            type = ArgType.STRING,
            enumClass = TreeType::class,
            example = "BIG_TREE"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = data.location ?: return false
        val world = location.world ?: return false

        val type = config.getFormattedString("type", data).uppercase()

        return generateTreeByName(world, location, type)
    }

    /**
     * Grow a tree of [type], such as `TREE` or `BIRCH`, returning if it grew.
     */
    private fun generateTreeByName(world: World, location: Location, type: String): Boolean {
        val treeType = TreeType.entries.firstOrNull { it.name.equals(type, ignoreCase = true) } ?: return false
        return world.generateTree(location, treeType)
    }
}
