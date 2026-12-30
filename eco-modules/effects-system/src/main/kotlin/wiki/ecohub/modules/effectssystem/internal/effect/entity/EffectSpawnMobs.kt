package wiki.ecohub.modules.effectssystem.internal.effect.entity

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Mob
import org.bukkit.entity.Tameable
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityDeathEvent
import org.bukkit.event.entity.EntityTargetEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getFormattedString
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.platform.setPluginMetadata
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.attributeOf
import wiki.ecohub.game.entity.setAttributeBaseValue
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.util.UUID

/**
 * Spawns multiple mobs near the trigger location that target the victim.
 *
 * Reads `amount`, `ticks_to_live`, `range`, `entity`, `health` and `owner`.
 */
object EffectSpawnMobs : Effect<NoCompileData>("spawn_mobs") {
    override val description = "Spawns multiple mobs near the trigger location that target the victim."
    override val categories = setOf("entity")

    override val parameters: Set<TriggerParameter> = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of mobs to spawn!",
            description = "The number of mobs to spawn. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% / 5"
        )
        require(
            name = "ticks_to_live",
            message = "You must specify the mob lifespan!",
            description = "How many ticks the mobs will live before being removed. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
        require(
            name = "range",
            message = "You must specify the range to spawn in!",
            description = "The radius around the trigger location in which mobs can spawn. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "5 + %level% * 0.5"
        )
        require(
            name = "entity",
            message = "You must specify the mob to spawn!",
            description = "The entity type to spawn.",
            type = ArgType.ENTITY
        )
        optional(
            "health",
            description = "The max health (and starting health) to set on each spawned mob. Defaults to the mob's normal max health. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "20 + %level% * 5"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val location = data.location ?: return false
        location.world ?: return false
        val victim = data.victim

        if (victim != null && victim.hasMetadata("spawn-mobs-target")) {
            return false
        }

        val amount = config.getIntFromExpression("amount", data)
        val ticksToLive = config.getIntFromExpression("ticks_to_live", data)
        val health = getDoubleFromExpressionOrNull(config, "health", data)
        val range = config.getDoubleFromExpression("range", data)

        val entityType = Entities.lookup(config.getFormattedString("entity", data))

        repeat(amount) {
            val locationToSpawn = location.clone().add(
                NumberUtils.randFloat(min = -range, max = range),
                NumberUtils.randFloat(min = 0.0, max = range),
                NumberUtils.randFloat(min = -range, max = range)
            )

            if (locationToSpawn.isReachable()) {
                val mob = entityType.spawn(locationToSpawn) as Mob

                setUpMob(mob, config, data, health)

                plugin.scheduler.onEntity(mob).runLater(ticksToLive.toLong()) { mob.remove() }
            }
        }

        return true
    }

    private fun setUpMob(mob: Mob, config: Config, data: TriggerData, health: Double?) {
        val victim = data.victim
        val player = data.player

        if (health != null && getAttributeBaseValue(mob, "minecraft:max_health") != null) {
            mob.setAttributeBaseValue("minecraft:max_health", health)
            mob.health = health
        }

        if (victim != null) {
            mob.target = victim
            mob.setPluginMetadata("spawn-mobs-target", victim)
        }

        if (player != null) {
            mob.setPluginMetadata("spawn-mobs-avoid", player.uniqueId)
        }

        if (config.getBool("owner") && mob is Tameable) {
            mob.owner = player
        }
    }

    /**
     * Keeps spawned mobs locked on their target and stops them targeting the entity they should avoid.
     *
     * @param event The target event.
     */
    @EventHandler
    fun onSwitchTarget(event: EntityTargetEvent) {
        if (event.entity.getMetadata("spawn-mobs-target").isNotEmpty()) {
            val target = event.entity.getMetadata("spawn-mobs-target")[0].value() as? LivingEntity ?: return
            event.target = target
        }

        if (event.entity.getMetadata("spawn-mobs-avoid").isNotEmpty()) {
            val uuid = event.entity.getMetadata("spawn-mobs-avoid")[0].value() as? UUID ?: return
            if (event.target?.uniqueId == uuid) {
                event.isCancelled = true
            }
        }
    }

    /**
     * Clears item and XP drops from mobs spawned by this effect.
     *
     * @param event The death event.
     */
    @EventHandler(priority = EventPriority.LOW)
    fun onDropItem(event: EntityDeathEvent) {
        if (event.entity.getMetadata("spawn-mobs-target").isEmpty()) {
            return
        }

        event.drops.clear()

        event.droppedExp = 0
    }

    private fun getDoubleFromExpressionOrNull(config: Config, path: String, data: TriggerData?) =
        if (config.has(path)) config.getDoubleFromExpression(path, data) else null

    private fun getAttributeBaseValue(entity: LivingEntity, attribute: String): Double? {
        val type = attributeOf(attribute) ?: return null
        return entity.getAttribute(type)?.baseValue
    }
}
