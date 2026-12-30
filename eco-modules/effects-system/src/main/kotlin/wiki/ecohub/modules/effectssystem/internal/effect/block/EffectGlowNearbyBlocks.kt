@file:Suppress("DEPRECATION")

package wiki.ecohub.modules.effectssystem.internal.effect.block

import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.block.Block
import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.world.ChunkLoadEvent
import org.bukkit.event.world.ChunkUnloadEvent
import org.bukkit.scoreboard.Team
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.enumValueOfOrNull
import wiki.ecohub.core.platform.getPluginMetadata
import wiki.ecohub.core.platform.removePluginMetadata
import wiki.ecohub.core.platform.setPluginMetadata
import wiki.ecohub.core.plugin
import wiki.ecohub.core.plugin.startup.FoliaSupport
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.player.TeamUtils
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.game.item.materialOrNull
import wiki.ecohub.game.world.spawnEntityByKey
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.util.UUID

/**
 * Makes nearby blocks glow with configurable colors for a set duration.
 *
 * Reads `radius`, `duration` and `colors`.
 */
object EffectGlowNearbyBlocks : Effect<NoCompileData>("glow_nearby_blocks") {
    override val description = "Makes nearby blocks glow with configurable colors for a set duration."
    override val categories = setOf("visual", "world")

    override val parameters = setOf(
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "radius",
            message = "You must specify the radius!",
            description = "The radius around the trigger location to search for matching blocks. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "5 + %level% * 0.5"
        )
        require(
            name = "duration",
            message = "You must specify the duration to glow for!",
            description = "How long in ticks the blocks should glow. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
        require(
            name = "colors",
            message = "You must specify the block colors!",
            description = "A subsection mapping block material names to ChatColor names (e.g. DIAMOND_ORE: AQUA).",
            type = ArgType.MAP,
            mapKeyType = ArgType.BLOCK,
            mapValueType = ArgType.STRING,
            mapValueEnumClass = ChatColor::class
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        if (FoliaSupport.isUnsupported("glow_nearby_blocks")) {
            return false
        }

        val location = data.location ?: return false

        val radius = config.getIntFromExpression("radius", data)

        val duration = config.getIntFromExpression("duration", data)

        val colors = config.getSubsection("colors").getKeys(false).associate { key ->
            val material =
                materialOrNull(key.uppercase()) ?: materialOf("minecraft:apple")

            val color = enumValueOfOrNull(config.getString("colors.$key").uppercase())
                ?: ChatColor.WHITE

            Pair(material, color)
        }

        val toReveal = mutableMapOf<Block, Team>()

        for (x in -radius..radius) {
            for (y in -radius..radius) {
                for (z in -radius..radius) {
                    val block = location.world.getBlockAt(
                        location.clone().add(
                            x.toDouble(),
                            y.toDouble(),
                            z.toDouble()
                        )
                    )

                    val color = colors[block.type] ?: continue

                    toReveal[block] = TeamUtils.fromChatColor(color)
                }
            }
        }

        for ((block, team) in toReveal) {
            val shulker = block.world.spawnEntityByKey("minecraft:shulker", block.location) as LivingEntity
            shulker.isInvulnerable = true
            shulker.isSilent = true
            shulker.setAI(false)
            shulker.setGravity(false)
            shulker.isGlowing = true
            shulker.isInvisible = true
            shulker.setPluginMetadata("gnb-shulker", true)
            team.addEntry(shulker.uniqueId.toString())
            block.setPluginMetadata("gnb-uuid", shulker.uniqueId)

            plugin.scheduler.atLocation(block.location).runLater(duration.toLong()) {
                team.removeEntry(shulker.uniqueId.toString())
                shulker.remove()
                block.removePluginMetadata("gnb-uuid")
            }
        }

        return true
    }

    /**
     * Removes glow shulkers in an unloading chunk.
     *
     * @param event The chunk unload event.
     */
    @EventHandler
    fun handleChunkUnload(event: ChunkUnloadEvent) {
        event.chunk.entities.filterIsInstance<LivingEntity>()
            .filter { it.hasMetadata("gnb-shulker") }
            .forEach { removeOwned(it) }
    }

    /**
     * Removes leftover glow shulkers in a loading chunk.
     *
     * @param event The chunk load event.
     */
    @EventHandler
    fun handleChunkLoad(event: ChunkLoadEvent) {
        event.chunk.entities.filterIsInstance<LivingEntity>()
            .filter { it.hasMetadata("gnb-shulker") }
            .forEach { removeOwned(it) }
    }

    /**
     * Removes the glow shulker of a glowing block when the block is broken.
     *
     * @param event The break event.
     */
    @EventHandler
    fun onBreak(event: BlockBreakEvent) {
        val block = event.block

        if (!block.hasMetadata("gnb-uuid")) {
            return
        }

        val uuid = block.getPluginMetadata("gnb-uuid") as? UUID ?: return

        Bukkit.getServer().getEntity(uuid)?.remove()

        block.location.world.getNearbyEntities(block.location, 2.0, 2.0, 2.0) { it.hasMetadata("gnb-shulker") }
            .forEach { removeOwned(it) }
    }

    private fun removeOwned(entity: Entity) {
        entity.runOwned { entity.remove() }
    }
}
