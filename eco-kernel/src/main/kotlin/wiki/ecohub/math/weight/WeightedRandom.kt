package wiki.ecohub.math.weight

import kotlin.random.Random

/**
 * Pick an element at random, each with a chance proportional to its [weight]. Negative weights
 * count as zero. If every weight is zero, any element may be picked, so a misconfigured weight
 * never silently picks nothing.
 *
 * @param T The element.
 * @param random The source of randomness.
 * @param weight The weight of an element.
 * @return The element, or null if there are none.
 */
fun <T> Collection<T>.weightedRandom(random: Random = Random.Default, weight: (T) -> Double): T? {
    val weighted = map { it to weight(it).coerceAtLeast(0.0) }
    val total = weighted.sumOf { it.second }

    return when {
        isEmpty() -> null
        total <= 0.0 -> elementAt(random.nextInt(size))
        else -> pick(weighted, random.nextDouble(total))
    }
}

private fun <T> pick(weighted: List<Pair<T, Double>>, roll: Double): T {
    var cumulative = 0.0

    val picked = weighted.firstOrNull { (_, elementWeight) ->
        cumulative += elementWeight
        roll < cumulative
    }

    return picked?.first ?: weighted.last { it.second > 0.0 }.first
}
