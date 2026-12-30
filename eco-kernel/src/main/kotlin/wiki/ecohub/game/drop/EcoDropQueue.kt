package wiki.ecohub.game.drop

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.entity.ExperienceOrb
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.util.Vector
import wiki.ecohub.core.event.DropQueuePushEvent
import wiki.ecohub.game.entity.player.giveExpAndApplyMending
import wiki.ecohub.game.world.spawnEntityByKey
import wiki.ecohub.provider.protection.ExternalAntigriefService
import java.util.Collections

/**
 * The eco implementation of [DropQueue]: collects items and experience, then gives them to the player or drops them.
 *
 * @property player The player the drops are for.
 */
open class EcoDropQueue(val player: Player) : DropQueue() {
    // Created and used within a single operation on one thread.
    /** The queued items. */
    val items: MutableList<ItemStack> = Collections.synchronizedList(ArrayList())
    /** The queued experience. */
    var xp: Int = 0
    /** Where the drops land if they are not given to the player. */
    var location: Location
    /** Whether the drops go straight into the player's inventory. */
    var hasTelekinesis = false
    /** Whether the push event and the telekinesis and antigrief checks are skipped. */
    var isDirect = false

    override fun addItem(item: ItemStack): DropQueue {
        items.add(item)
        return this
    }

    override fun addItems(itemStacks: Collection<ItemStack>): DropQueue {
        items.addAll(itemStacks)
        return this
    }

    override fun addXP(amount: Int): DropQueue {
        xp += amount
        return this
    }

    override fun setLocation(location: Location): DropQueue {
        this.location = location
        return this
    }

    override fun forceTelekinesis(): DropQueue {
        hasTelekinesis = true
        return this
    }

    override fun giveDirectly(): DropQueue {
        isDirect = true
        return this
    }

    /**
     * Give the drops to the player, or drop them at the location.
     *
     * A player who has gone offline since the drops were queued gets them dropped at the location,
     * and drops in a world that has since been unloaded are discarded. The location is not changed,
     * so a queue pushed more than once drops in the same place every time.
     *
     * A direct queue skips the push event and the telekinesis and antigrief checks.
     */
    override fun push() {
        if (!location.isWorldLoaded) {
            return
        }

        if (isDirect) {
            hasTelekinesis = player.isOnline
            location.world?.let { world -> deliver(world) }
        } else {
            pushThroughEvent()
        }
    }

    private fun pushThroughEvent() {
        if (!player.isOnline) {
            hasTelekinesis = false
        } else if (!hasTelekinesis) {
            hasTelekinesis = TelekinesisUtils.testPlayer(player)
        }

        if (hasTelekinesis && !ExternalAntigriefService.canPickupItem(player, location)) {
            hasTelekinesis = false
        }

        val pushEvent = DropQueuePushEvent(player, items.toMutableList(), location, xp, hasTelekinesis)
        Bukkit.getServer().pluginManager.callEvent(pushEvent)

        if (pushEvent.isCancelled) {
            return
        }

        items.clear()
        items.addAll(pushEvent.items)
        xp = pushEvent.xp

        location.takeIf { it.isWorldLoaded }?.world?.let { world -> deliver(world) }
    }

    private fun deliver(world: World) {
        val dropLocation = location.clone().add(0.5, 0.5, 0.5)
        items.removeIf { itemStack: ItemStack -> itemStack.type.isAir }
        if (hasTelekinesis) {
            val leftover = items.flatMap { player.inventory.addItem(it).values }
            for (drop in leftover) {
                world.dropItem(dropLocation, drop).velocity = Vector()
            }
            if (xp > 0) {
                player.giveExpAndApplyMending(xp, true)
            }
        } else {
            for (drop in items) {
                world.dropItem(dropLocation, drop).velocity = Vector()
            }
            if (xp > 0) {
                val orb = world.spawnEntityByKey("minecraft:experience_orb", dropLocation) as ExperienceOrb
                orb.experience = xp
            }
        }
    }

    init {
        location = player.location
    }
}
