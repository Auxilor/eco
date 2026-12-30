package wiki.ecohub.modules.effectssystem.internal.effect.combat

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.platform.removePluginMetadata
import wiki.ecohub.core.platform.setPluginMetadata
import wiki.ecohub.core.plugin
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.dealDamage
import wiki.ecohub.game.entity.lookup.TestableEntity
import wiki.ecohub.game.entity.withDamageType
import wiki.ecohub.game.world.isReachable
import wiki.ecohub.provider.protection.ExternalAntigriefService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.util.Collections
import java.util.UUID

private const val IGNORE_DAMAGE_TICKS = 5L

/**
 * Deals damage to all nearby entities within a radius.
 *
 * Reads `radius`, `use_source`, `damage_as_player`, `true_damage`, `damage`, `entities` and
 * `damage_self`.
 */
object EffectDamageNearbyEntities : Effect<Collection<TestableEntity>>("damage_nearby_entities") {
    override val description = "Deals damage to all nearby entities within a radius."
    override val categories = setOf("combat")

    private val damagedEntitiesByThread = ThreadLocal.withInitial { Collections.synchronizedSet(mutableSetOf<UUID>()) }

    private val damagedEntities: MutableSet<UUID>
        get() = damagedEntitiesByThread.get()

    override val parameters = setOf(
        TriggerParameter.LOCATION, TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "radius",
            message = "You must specify the radius!",
            description = "The radius to damage entities within. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "5 + %level% * 0.5"
        )
        optional(
            "use_source",
            description = "If true, the player is attributed as the damage source.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "damage_as_player",
            description = "Deprecated alias for use_source.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        optional(
            "true_damage",
            description = "If true, damage bypasses armor and resistance effects.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
        require(
            name = "damage",
            message = "You must specify the damage to deal!",
            description = "The amount of damage to deal to each entity. Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "%level% * 2"
        )
        optional(
            "entities",
            description = "If specified, only these entity types will be damaged.",
            type = ArgType.ENTITY_LIST
        )
        optional(
            "damage_self",
            description = "Whether the player can damage themselves with this effect.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
        damageType()
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: Collection<TestableEntity>): Boolean {
        val location = data.location ?: return false
        val world = location.world ?: return false
        val player = data.player ?: return false

        val radius = config.getDoubleFromExpression("radius", data)
        val useSource = config.getBool("use_source") || config.getBool("damage_as_player")
        val trueDamage = config.getBool("true_damage")
        val damageType = config.getDamageType()
        val damage = config.getDoubleFromExpression("damage", data)
        val damageSelf = config.getBoolOrNull("damage_self") != false

        if (!location.isReachable(radius)) {
            return false
        }

        val targets = world.getNearbyEntities(location, radius, radius, radius)
            .asSequence()
            .filterIsInstance<LivingEntity>()
            .filter { canDamage(player, it, compileData) }

        for (target in targets) {
            target.setPluginMetadata("ignore-nearby-damage", true)
            plugin.scheduler.onEntity(target).runLater(IGNORE_DAMAGE_TICKS) { target.removePluginMetadata("ignore-nearby-damage") }

            if (damageSelf || target != player) {
                damagedEntities.add(target.uniqueId)

                target.withDamageType(damageType) {
                    dealDamage(
                        damage,
                        source = if (useSource) player else null,
                        trueDamage = trueDamage,
                        checkAntigrief = false,
                        allowSelf = damageSelf
                    )
                }
            }
        }

        damagedEntities.clear()

        return true
    }

    private fun canDamage(player: Player, entity: LivingEntity, targets: Collection<TestableEntity>): Boolean {
        if (entity.hasMetadata("ignore-nearby-damage") || damagedEntities.contains(entity.uniqueId)) {
            return false
        }

        return ExternalAntigriefService.canInjure(player, entity) && (targets.isEmpty() || targets.any { it.matches(entity) })
    }

    override fun makeCompileData(config: Config, context: ViolationContext): Collection<TestableEntity> = config.getStrings("entities").map { Entities.lookup(it) }
}
