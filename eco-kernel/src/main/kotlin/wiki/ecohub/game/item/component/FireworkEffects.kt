package wiki.ecohub.game.item.component

import org.bukkit.Color
import org.bukkit.FireworkEffect

/**
 * The colours of this effect as RGB ints, such as `0xFF0000`.
 */
val FireworkEffect.colorsRgb: List<Int>
    get() = colors.map { it.asRGB() }

/**
 * The colours this effect fades to, as RGB ints.
 */
val FireworkEffect.fadeColorsRgb: List<Int>
    get() = fadeColors.map { it.asRGB() }

/**
 * A firework effect. Colours are RGB ints, such as `0xFF0000`.
 */
fun fireworkEffect(
    type: FireworkEffect.Type,
    colors: List<Int>,
    fadeColors: List<Int> = emptyList(),
    flicker: Boolean = false,
    trail: Boolean = false
): FireworkEffect = FireworkEffect.builder()
    .with(type)
    .withColor(colors.map(Color::fromRGB))
    .withFade(fadeColors.map(Color::fromRGB))
    .flicker(flicker)
    .trail(trail)
    .build()
