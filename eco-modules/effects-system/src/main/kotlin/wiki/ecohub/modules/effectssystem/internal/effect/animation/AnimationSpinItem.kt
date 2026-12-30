package wiki.ecohub.modules.effectssystem.internal.effect.animation

import dev.romainguy.kotlin.math.Float3
import org.bukkit.Location
import org.bukkit.entity.ArmorStand
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.util.EulerAngle
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.setEquippedItem
import wiki.ecohub.game.entity.teleportRegionAware
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.world.spawnEntityByKey
import wiki.ecohub.rules.trigger.TriggerData
import kotlin.math.cos
import kotlin.math.sin

private const val ITEM_HEIGHT = 0.5

/**
 * Spins a ring of armor stands holding an item around the source location.
 *
 * Reads `item`, `amount`, `duration`, `radius` and `speed`. Finishes once `duration` ticks have passed
 * and removes the armor stands.
 */
object AnimationSpinItem : Animation<NoCompileData, List<ArmorStand>>("spin_item") {
    override val arguments = arguments {
        require(name = "item", message = "You must specify the item!")
        require(name = "amount", message = "You must specify the amount of items!")
        require(name = "duration", message = "You must specify the duration!")
        require(name = "radius", message = "You must specify the radius!")
        require(name = "speed", message = "You must specify the speed!")
    }

    override fun setUp(
        sourceLocation: Location,
        direction: Float3,
        config: Config,
        data: TriggerData,
        compileData: NoCompileData
    ): List<ArmorStand> {
        val armorStands = mutableListOf<ArmorStand>()
        val item = Items.lookup(config.getString("item")).getItem()

        repeat(config.getIntFromExpression("amount", data)) {
            val armorStand = sourceLocation.world.spawnEntityByKey("minecraft:armor_stand", sourceLocation) { entity ->
                val stand = entity as ArmorStand
                stand.setGravity(false)
                stand.isVisible = false
                stand.isInvulnerable = true
                stand.setArms(true)
                stand.setBasePlate(false)
                stand.setCanPickupItems(false)
                stand.isCollidable = false
                stand.isMarker = true
                stand.isSilent = true
                stand.removeWhenFarAway = false
                stand.setEquippedItem(EquipmentSlot.HAND, item)
            } as ArmorStand

            armorStands.add(armorStand)
        }

        return armorStands
    }

    /**
     * Add PI to make the item point outwards.
     */
    override fun play(
        tick: Int,
        sourceLocation: Location,
        direction: Float3,
        config: Config,
        triggerData: TriggerData,
        compileData: NoCompileData,
        data: List<ArmorStand>
    ): Boolean {
        val speed = config.getDoubleFromExpression("speed", triggerData)
        val radius = config.getDoubleFromExpression("radius", triggerData)
        val amount = config.getIntFromExpression("amount", triggerData)

        val angle = tick * speed * 10

        data.forEachIndexed { index, armorStand ->
            val armorStandAngle = angle + index * 2 * Math.PI / amount
            val x = cos(armorStandAngle) * radius
            val z = sin(armorStandAngle) * radius

            val armorStandLocation = sourceLocation.clone().add(x, 0.0, z)
            armorStand.teleportRegionAware(armorStandLocation.add(0.0, ITEM_HEIGHT, 0.0))
            armorStand.rightArmPose = EulerAngle(0.0, armorStandAngle + Math.PI, 0.0)
        }

        return tick >= config.getDoubleFromExpression("duration", triggerData)
    }

    override fun finish(
        sourceLocation: Location,
        direction: Float3,
        config: Config,
        triggerData: TriggerData,
        compileData: NoCompileData,
        data: List<ArmorStand>
    ) {
        data.forEach { it.remove() }
    }
}
