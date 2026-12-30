package wiki.ecohub.core.stdlib

import wiki.ecohub.math.weight.Weighted
import wiki.ecohub.math.weight.WeightedList

/**
 * Removes all elements from the given [other] list that are contained in this list.
 *
 * Elements are only removed as many times as they are present.
 */
inline infix fun <reified T> Collection<T>.without(other: Collection<T>): List<T> {
    val counts = HashMap<T, Int>(other.size)
    for (element in other) {
        counts[element] = (counts[element] ?: 0) + 1
    }
    return filter { element ->
        val count = counts[element]
        if (count != null && count > 0) {
            counts[element] = count - 1
            false
        } else {
            true
        }
    }
}

/**
 * Create a [WeightedList] from this list.
 *
 * @return The weighted list.
 */
inline fun <reified T : Weighted> List<T>.toWeightedList(): WeightedList<T> =
    WeightedList(this)
