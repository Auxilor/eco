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
import wiki.ecohub.game.lookup.LookupArg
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
        @LookupArg(
            usage = "name:<name>",
            description = "Sets the display name. Put names with spaces in quotes.",
            example = "zombie name:\"&4Deadly Zombie\""
        )
        nameParser(),
        @LookupArg(
            usage = "no-ai",
            description = "Removes the AI, so the entity does nothing.",
            example = "zombie no-ai",
            appliesTo = "Mobs"
        )
        flagParser(
            key = "no-ai",
            test = { it is LivingEntity && !it.hasAI() },
            modifier = { (it as? LivingEntity)?.setAI(false) }
        ),
        @LookupArg(
            usage = "attack-damage:<damage>",
            description = "Sets the attack damage.",
            example = "zombie attack-damage:10",
            appliesTo = "Mobs"
        )
        attributeParser(key = "attack-damage", attribute = "minecraft:attack_damage"),
        @LookupArg(
            usage = "attack-speed:<speed>",
            description = "Sets the attack speed.",
            example = "zombie attack-speed:2",
            appliesTo = "Mobs"
        )
        attributeParser(key = "attack-speed", attribute = "minecraft:attack_speed"),
        @LookupArg(
            usage = "fly-speed:<speed>",
            description = "Sets the flying speed.",
            example = "parrot fly-speed:0.8",
            appliesTo = "Flying mobs"
        )
        attributeParser(key = "fly-speed", attribute = "minecraft:flying_speed"),
        @LookupArg(
            usage = "follow-range:<blocks>",
            description = "Sets how far away the entity follows its target.",
            example = "zombie follow-range:25",
            appliesTo = "Mobs"
        )
        attributeParser(key = "follow-range", attribute = "minecraft:follow_range"),
        @LookupArg(
            usage = "health:<health>",
            description = "Sets the health and max health.",
            example = "zombie health:200"
        )
        healthParser(),
        @LookupArg(
            usage = "knockback:<knockback>",
            description = "Sets the knockback of attacks.",
            example = "zombie knockback:2",
            appliesTo = "Mobs"
        )
        attributeParser(key = "knockback", attribute = "minecraft:attack_knockback"),
        @LookupArg(
            usage = "knockback-resistance:<resistance>",
            description = "Sets the knockback resistance, from `0` to `1`.",
            example = "zombie knockback-resistance:0.5"
        )
        attributeParser(key = "knockback-resistance", attribute = "minecraft:knockback_resistance"),
        @LookupArg(
            usage = "size:<size>",
            description = "Sets the size.",
            example = "phantom size:5",
            appliesTo = "Slimes, magma cubes and phantoms"
        )
        intParser(
            key = "size",
            get = {
                (it as? Mob)?.mobSize
            },
            set = { entity, size ->
                (entity as? Mob)?.mobSize = size
            }
        ),
        @LookupArg(
            usage = "spawn-reinforcements:<chance>",
            description = "Sets the chance to spawn reinforcements when hurt, from `0` to `1`.",
            example = "zombie spawn-reinforcements:0.5",
            appliesTo = "Zombies"
        )
        attributeParser(key = "spawn-reinforcements", attribute = "minecraft:spawn_reinforcements"),
        @LookupArg(
            usage = "speed:<speed>",
            description = "Sets the movement speed.",
            example = "zombie speed:0.4"
        )
        attributeParser(key = "speed", attribute = "minecraft:movement_speed"),
        @LookupArg(
            usage = "movement-speed:<speed>",
            description = "The same as `speed`.",
            example = "zombie movement-speed:0.4"
        )
        attributeParser(key = "movement-speed", attribute = "minecraft:movement_speed"),
        @LookupArg(
            usage = "baby",
            description = "Makes the entity a baby.",
            example = "zombie baby",
            appliesTo = "Mobs with a baby form"
        )
        flagParser(key = "baby", test = { it is Ageable && !it.isAdult }, modifier = { (it as? Ageable)?.setBaby() }),
        @LookupArg(
            usage = "adult",
            description = "Makes the entity an adult.",
            example = "zombie adult",
            appliesTo = "Mobs with a baby form"
        )
        flagParser(key = "adult", test = { it is Ageable && it.isAdult }, modifier = { (it as? Ageable)?.setAdult() }),
        @LookupArg(
            usage = "tamed",
            description = "Makes the entity tamed.",
            example = "wolf tamed",
            appliesTo = "Tameable mobs, such as wolves and cats"
        )
        flagParser(
            key = "tamed",
            test = { it is Tameable && it.isTamed },
            modifier = { (it as? Tameable)?.isTamed = true }
        ),
        @LookupArg(
            usage = "charged",
            description = "Makes the creeper charged.",
            example = "creeper charged",
            appliesTo = "Creepers"
        )
        flagParser(
            key = "charged",
            test = { it is Creeper && it.isPowered },
            modifier = { (it as? Creeper)?.isPowered = true }
        ),
        @LookupArg(
            usage = "explosion-radius:<radius>",
            description = "Sets the explosion radius.",
            example = "creeper explosion-radius:6",
            appliesTo = "Creepers"
        )
        intParser(
            key = "explosion-radius",
            get = { (it as? Creeper)?.explosionRadius },
            set = { entity, radius -> (entity as? Creeper)?.explosionRadius = radius }
        ),
        @LookupArg(
            usage = "silent",
            description = "Stops the entity from making sounds.",
            example = "zombie silent"
        )
        flagParser(key = "silent", test = { it.isSilent }, modifier = { it.isSilent = true }),
        EntityArgParserEquipment,
        @LookupArg(
            usage = "jump-strength:<strength>",
            description = "Sets the jump strength.",
            example = "horse jump-strength:1"
        )
        attributeParser(key = "jump-strength", attribute = "minecraft:jump_strength"),
        @LookupArg(
            usage = "scale:<scale>",
            description = "Sets the size with the scale attribute.",
            example = "zombie scale:2"
        )
        attributeParser(key = "scale", attribute = "minecraft:scale"),
        EntityArgParserFirework,
        @LookupArg(
            usage = "no-climb",
            description = "Stops the spider from climbing walls.",
            example = "spider no-climb",
            appliesTo = "Spiders"
        )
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
