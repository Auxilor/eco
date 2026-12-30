package wiki.ecohub.rules.trigger

import org.bukkit.FluidCollisionMode
import org.bukkit.Material
import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventHandler
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.blockTagMaterials
import wiki.ecohub.game.item.materialOf
import wiki.ecohub.game.world.reachableDistance
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * The `alt_click` trigger.
 *
 * Fires on right click with an item, or left click with a bow, crossbow, fishing rod or trident.
 * Clicks on interactive blocks are ignored. Still fires if the event was cancelled.
 */
object TriggerAltClick : Trigger("alt_click") {
    override val description = "Fires when the player right-clicks with an item in hand, or left-clicks with a bow, rod, or trident."

    override val categories = setOf("interaction")

    override val additionalInfo = listOf(
        "Does not fire when clicking interactive blocks such as crafting tables, doors, chests, and similar."
    )

    override val parameterDescriptions = mapOf(
        TriggerParameter.VICTIM to "The entity the player is looking at, if any.",
        TriggerParameter.LOCATION to "The location the player aimed at.",
        TriggerParameter.ITEM to "The item in the player's main hand.",
        TriggerParameter.BLOCK to "The block the player clicked or aimed at, if any."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.VICTIM,
        TriggerParameter.BLOCK,
        TriggerParameter.EVENT,
        TriggerParameter.LOCATION,
        TriggerParameter.ITEM
    )

    private val LEFT_CLICK_ITEMS = listOf(
        materialOf("minecraft:fishing_rod"),
        materialOf("minecraft:bow"),
        materialOf("minecraft:crossbow"),
        materialOf("minecraft:trident")
    )

    private val BLOCK_BLACKLIST = listOf(
        materialOf("minecraft:crafting_table"),
        materialOf("minecraft:grindstone"),
        materialOf("minecraft:enchanting_table"),
        materialOf("minecraft:furnace"),
        materialOf("minecraft:smithing_table"),
        materialOf("minecraft:lever"),
        materialOf("minecraft:repeater"),
        materialOf("minecraft:comparator"),
        materialOf("minecraft:respawn_anchor"),
        materialOf("minecraft:note_block"),
        materialOf("minecraft:item_frame"),
        materialOf("minecraft:chest"),
        materialOf("minecraft:barrel"),
        materialOf("minecraft:beacon"),
        materialOf("minecraft:lectern"),
        materialOf("minecraft:fletching_table"),
        materialOf("minecraft:stonecutter"),
        materialOf("minecraft:smoker"),
        materialOf("minecraft:blast_furnace"),
        materialOf("minecraft:brewing_stand"),
        materialOf("minecraft:dispenser"),
        materialOf("minecraft:dropper")
    ) + listOf(
        "minecraft:buttons",
        "minecraft:beds",
        "minecraft:doors",
        "minecraft:fence_gates",
        "minecraft:trapdoors",
        "minecraft:anvil",
        "minecraft:shulker_boxes"
    ).flatMap(::blockTagMaterials)

    private val preventDoubleTriggers = ConcurrentHashMap.newKeySet<UUID>()

    private fun isAltClick(action: Action, heldType: Material): Boolean = when (action) {
        Action.LEFT_CLICK_AIR, Action.LEFT_CLICK_BLOCK -> heldType in LEFT_CLICK_ITEMS
        Action.RIGHT_CLICK_AIR, Action.RIGHT_CLICK_BLOCK -> heldType !in LEFT_CLICK_ITEMS
        Action.PHYSICAL -> false
    }

    /**
     * Dispatch on a player interaction, at most once per player per tick.
     *
     * Reads `raytrace-distance` from config.yml for the aimed location.
     *
     * @param event The event.
     */
    @EventHandler
    fun handle(event: PlayerInteractEvent) {
        val player = event.player

        val itemStack = player.inventory.itemInMainHand

        if (player.uniqueId in preventDoubleTriggers || !isAltClick(event.action, itemStack.type)) {
            return
        }

        if (event.clickedBlock?.type in BLOCK_BLACKLIST) {
            return
        }

        val world = player.location.world
        val result = player.rayTraceBlocks(
            player.eyeLocation.reachableDistance(plugin.configYml.getDouble("raytrace-distance")),
            FluidCollisionMode.NEVER
        )

        val entityResult = world.rayTraceEntities(
            player.eyeLocation,
            player.eyeLocation.direction, player.eyeLocation.reachableDistance(50.0), 3.0
        ) { entity: Entity -> entity is LivingEntity && entity != player }

        val hitPosition = result?.hitPosition ?: entityResult?.hitPosition
        val location = if (hitPosition == null) {
            val dir = player.location.direction.normalize()
                .multiply(plugin.configYml.getDoubleFromExpression("raytrace-distance"))
            player.location.add(dir)
        } else {
            hitPosition.toLocation(world)
        }

        val victim = entityResult?.hitEntity as? LivingEntity

        preventDoubleTriggers += player.uniqueId

        plugin.scheduler.global().run {
            preventDoubleTriggers -= player.uniqueId
        }

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                victim = victim,
                location = location,
                event = event,
                item = player.inventory.itemInMainHand,
                block = event.clickedBlock ?: result?.hitBlock ?: victim?.run { location.block }
            )
        )
    }
}
