package wiki.ecohub.math.weight

/**
 * A weighted group of items.
 *
 * @param TYPE The type of the items.
 * @property items The items in the group.
 * @property weight The weight of the group.
 */
data class WeightedItems<TYPE: Any>(
    val items: List<TYPE>,
    override val weight: Double
): Weighted
