package com.willfp.eco.internal.items

import com.willfp.eco.internal.items.templates.ComponentArgParser

/**
 * `cooking_fuel:<burn ticks>[:<speed multiplier>]`, 26.3 and newer.
 */
object ArgParserCookingFuel : ComponentArgParser("cooking_fuel", "minecraft:cooking_fuel") {
    override fun parse(value: String?): Any? =
        value?.parseFuel("burn_time")
}

/**
 * `brewing_fuel:<uses>[:<speed multiplier>]`, 26.3 and newer.
 */
object ArgParserBrewingFuel : ComponentArgParser("brewing_fuel", "minecraft:brewing_fuel") {
    override fun parse(value: String?): Any? =
        value?.parseFuel("uses")
}

/**
 * `compostable:<layers>`, 26.3 and newer.
 */
object ArgParserCompostable : ComponentArgParser("compostable", "minecraft:compostable") {
    override fun parse(value: String?): Any? =
        value?.toFloatOrNull()?.takeIf { it >= 0 }?.let { mapOf("layers" to it) }
}

private fun String.parseFuel(amountKey: String): Map<String, Float>? {
    val parts = this.split(":")
    val amount = parts[0].toFloatOrNull()?.takeIf { it > 0 }
    val speed = parts.getOrNull(1)?.toFloatOrNull() ?: 1f

    return amount?.takeIf { speed > 0 }?.let { mapOf(amountKey to it, "speed_multiplier" to speed) }
}
