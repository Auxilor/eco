package wiki.ecohub.game.entity.lookup

import org.bukkit.entity.Ageable
import org.bukkit.entity.Creeper
import org.bukkit.entity.Entity
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Mob
import org.bukkit.entity.Tameable
import wiki.ecohub.data.pdc.hasPersistentData
import wiki.ecohub.game.entity.SpiderClimbing
import wiki.ecohub.game.entity.getAttributeValue
import wiki.ecohub.game.entity.mobSize
import wiki.ecohub.game.entity.setAttributeBaseValue
import wiki.ecohub.game.entity.typeKey
import wiki.ecohub.ui.text.StringUtils
import java.util.function.Consumer
import java.util.function.Predicate

/**
 * The entity argument parsers built into eco, in registration order.
 */
object EntityArgParsers {
    /**
     * Every built-in entity argument parser, in registration order.
     */
    val all: List<EntityArgParser> = listOf(
        nameParser(),
        flagParser(
            key = "no-ai",
            test = { it is LivingEntity && !it.hasAI() },
            modifier = { (it as? LivingEntity)?.setAI(false) }
        ),
        attributeParser(key = "attack-damage", attribute = "minecraft:attack_damage"),
        attributeParser(key = "attack-speed", attribute = "minecraft:attack_speed"),
        attributeParser(key = "fly-speed", attribute = "minecraft:flying_speed"),
        attributeParser(key = "follow-range", attribute = "minecraft:follow_range"),
        healthParser(),
        attributeParser(key = "knockback", attribute = "minecraft:attack_knockback"),
        attributeParser(key = "knockback-resistance", attribute = "minecraft:knockback_resistance"),
        intParser(
            key = "size",
            get = {
                (it as? Mob)?.mobSize
            },
            set = { entity, size ->
                (entity as? Mob)?.mobSize = size
            }
        ),
        attributeParser(key = "spawn-reinforcements", attribute = "minecraft:spawn_reinforcements"),
        attributeParser(key = "speed", attribute = "minecraft:movement_speed"),
        attributeParser(key = "movement-speed", attribute = "minecraft:movement_speed"),
        flagParser(key = "baby", test = { it is Ageable && !it.isAdult }, modifier = { (it as? Ageable)?.setBaby() }),
        flagParser(key = "adult", test = { it is Ageable && it.isAdult }, modifier = { (it as? Ageable)?.setAdult() }),
        flagParser(
            key = "tamed",
            test = { it is Tameable && it.isTamed },
            modifier = { (it as? Tameable)?.isTamed = true }
        ),
        flagParser(
            key = "charged",
            test = { it is Creeper && it.isPowered },
            modifier = { (it as? Creeper)?.isPowered = true }
        ),
        intParser(
            key = "explosion-radius",
            get = { (it as? Creeper)?.explosionRadius },
            set = { entity, radius -> (entity as? Creeper)?.explosionRadius = radius }
        ),
        flagParser(key = "silent", test = { it.isSilent }, modifier = { it.isSilent = true }),
        EntityArgParserEquipment,
        attributeParser(key = "jump-strength", attribute = "minecraft:jump_strength"),
        attributeParser(key = "scale", attribute = "minecraft:scale"),
        EntityArgParserFirework,
        flagParser(
            key = "no-climb",
            test = { it.typeKey != "minecraft:spider" || it.hasPersistentData(SpiderClimbing.key.toString()) },
            modifier = { (it as? LivingEntity)?.takeIf { e -> e.typeKey == "minecraft:spider" }?.let { spider -> SpiderClimbing.disable(spider) } }
        )
    )
}

private fun Array<out String>.lastValue(key: String): String? =
    map { it.split(":") }
        .lastOrNull { split -> split[0].equals(key, ignoreCase = true) && split.size >= 2 }
        ?.get(1)

private fun flagParser(key: String, test: Predicate<Entity>, modifier: Consumer<Entity>) = EntityArgParser { args ->
    if (args.any { it.equals(key, true) }) EntityArgParseResult(test = test, modifier = modifier) else null
}

private fun attributeParser(key: String, attribute: String) = EntityArgParser { args ->
    val required = args.lastValue(key)?.toDoubleOrNull()

    required?.let { value ->
        EntityArgParseResult(
            test = { entity ->
                val actual = (entity as? LivingEntity)?.getAttributeValue(attribute)
                actual != null && actual >= value
            },
            modifier = { (it as? LivingEntity)?.setAttributeBaseValue(attribute, value) }
        )
    }
}

private fun intParser(key: String, get: (Entity) -> Int?, set: (Entity, Int) -> Unit) = EntityArgParser { args ->
    val required = args.lastValue(key)?.toIntOrNull()

    required?.let { value -> EntityArgParseResult(test = { get(it) == value }, modifier = { set(it, value) }) }
}

/**
 * Matches and sets an entity's health.
 *
 * Max health is capped (1024 in vanilla), and current health can't go above it, so the health set is limited
 * to the max health the entity ended up with.
 */
private fun healthParser() = EntityArgParser { args ->
    val required = args.lastValue("health")?.toDoubleOrNull()

    required?.let { health ->
        EntityArgParseResult(
            test = { it is LivingEntity && it.health >= health },
            modifier = { entity ->
                if (entity is LivingEntity) {
                    entity.setAttributeBaseValue("minecraft:max_health", health)
                    entity.health = health.coerceAtMost(entity.getAttributeValue("minecraft:max_health") ?: health)
                }
            }
        )
    }
}

private fun nameParser() = EntityArgParser { args ->
    args.lastOrNull { it.lowercase().startsWith("name:") }?.let { arg ->
        val formatted = StringUtils.format(arg.substring("name:".length))

        @Suppress("DEPRECATION")
        EntityArgParseResult(
            test = { it.customName == formatted },
            modifier = { element ->
                element.isCustomNameVisible = true
                element.customName = formatted
            }
        )
    }
}
