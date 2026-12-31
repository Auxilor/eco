package wiki.ecohub.game.entity.lookup

import org.bukkit.FireworkEffect
import org.bukkit.entity.Firework
import wiki.ecohub.game.item.component.fireworkEffect
import wiki.ecohub.game.lookup.LookupArg

private const val HEX_RADIX = 16
private const val PART_COUNT = 7

/**
 * Parses `firework_effect:<index>:<type>:<colors>:<fade colors>:<trail>:<flicker>` arguments into effects on a firework entity.
 *
 * Colours are comma separated `#rrggbb` values; fade colours may be `false` for none.
 */
@LookupArg(
    usage = "firework_effect:<index>:<type>:<colors>:<fade colors>:<trail>:<flicker>",
    description = "Adds an explosion. See [Fireworks](#fireworks).",
    example = "firework_rocket firework_effect:0:creeper:#FF0000:#0000FF:true:true",
    appliesTo = "Firework rockets"
)
object EntityArgParserFirework : EntityArgParser {

    private fun parseColor(input: String): Int? {
        if (!input.startsWith("#")) return null
        return input.removePrefix("#").toIntOrNull(HEX_RADIX)
    }

    private fun parseColors(input: String): List<Int>? {
        if (input.isBlank()) return emptyList()
        return input.split(",").mapNotNull { parseColor(it) }.takeIf { it.isNotEmpty() }
    }

    private fun parseEffect(arg: String): Pair<Int, FireworkEffect>? {
        val split = arg.split(":", limit = 7)
        if (!split[0].equals("firework_effect", ignoreCase = true)) return null
        if (split.size != PART_COUNT) return null

        val index = split[1].toIntOrNull() ?: return null
        val type = try {
            FireworkEffect.Type.valueOf(split[2].uppercase())
        } catch (_: IllegalArgumentException) {
            return null
        }

        val colors = parseColors(split[3]) ?: return null
        val fadeColors = if (split[4].equals("false", ignoreCase = true)) {
            emptyList()
        } else {
            parseColors(split[4]) ?: return null
        }

        val trail = split[5].equals("true", ignoreCase = true)
        val flicker = split[6].equals("true", ignoreCase = true)

        val effect = fireworkEffect(type, colors, fadeColors, flicker, trail)

        return index to effect
    }

    override fun parseArguments(args: Array<out String>): EntityArgParseResult? {
        val effects = mutableListOf<Pair<Int, FireworkEffect>>()

        for (arg in args) {
            val effect = parseEffect(arg) ?: continue
            effects += effect
        }

        if (effects.isEmpty()) return null

        val sortedEffects = effects.sortedBy { it.first }

        return EntityArgParseResult(
            { it is Firework },
            { element ->
                (element as? Firework)?.let { firework ->
                    val meta = firework.fireworkMeta
                    meta.clearEffects()
                    meta.addEffects(sortedEffects.map { it.second })
                    firework.fireworkMeta = meta
                }
            }
        )
    }
}
