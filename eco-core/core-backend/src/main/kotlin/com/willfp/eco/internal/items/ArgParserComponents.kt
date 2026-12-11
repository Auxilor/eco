package com.willfp.eco.internal.items

import com.willfp.eco.internal.items.templates.ComponentArgParser

private const val MAX_MOB_VISIBILITY = 10f

/**
 * `villager_food:<nutrition>`, 26.3 and newer.
 */
object ArgParserVillagerFood : ComponentArgParser("villager_food", "minecraft:villager_food") {
    override fun parse(value: String?): Any? =
        value?.toIntOrNull()?.takeIf { it > 0 }?.let { mapOf("nutrition" to it) }
}

/**
 * `mob_visibility:<entity or #tag>:<visibility>`, 26.3 and newer.
 */
object ArgParserMobVisibility : ComponentArgParser("mob_visibility", "minecraft:mob_visibility") {
    override fun parse(value: String?): Any? {
        val visibility = value?.run { substringAfterLast(":").toFloatOrNull() }?.takeIf { it in 0f..MAX_MOB_VISIBILITY }
        val target = value?.run { substringBeforeLast(":", missingDelimiterValue = "").lowercase() }

        return if (visibility == null || target.isNullOrEmpty()) {
            null
        } else {
            mapOf("targeting_entity_types" to target, "visibility" to visibility)
        }
    }
}

/**
 * `attack_animation:<whack|stab|none>[:<ticks>]`, 26.3 and newer.
 */
object ArgParserAttackAnimation : ComponentArgParser("attack_animation", "minecraft:attack_animation") {
    override fun parse(value: String?): Any? =
        value?.parseAnimation()
}

/**
 * `interact_animation:<whack|stab|none>[:<ticks>]`, 26.3 and newer.
 */
object ArgParserInteractAnimation : ComponentArgParser("interact_animation", "minecraft:interact_animation") {
    override fun parse(value: String?): Any? =
        value?.parseAnimation()
}

/**
 * `waxed`, 26.3 and newer.
 */
object ArgParserWaxed : ComponentArgParser("waxed", "minecraft:waxed") {
    override fun parse(value: String?): Any? =
        emptyMap<String, Any>().takeIf { value == null }
}

/**
 * `pottery_pattern:<pattern id>`, 26.3 and newer.
 */
object ArgParserPotteryPattern : ComponentArgParser("pottery_pattern", "minecraft:provides_pottery_pattern") {
    override fun parse(value: String?): Any? =
        value?.run { lowercase().takeIf { it.isNotBlank() } }
}

private fun String.parseAnimation(): Map<String, Any>? {
    val parts = this.lowercase().split(":")
    val duration = parts.getOrNull(1)?.let { it.toIntOrNull()?.takeIf { ticks -> ticks >= 0 } ?: return null }

    return mapOf("type" to parts[0]) + duration?.let { mapOf("duration" to it) }.orEmpty()
}
