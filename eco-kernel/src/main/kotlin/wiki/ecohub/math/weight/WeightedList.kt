package wiki.ecohub.math.weight

/**
 * A list of weighted elements that can pick one at random by weight.
 *
 * @param T The type of the elements.
 * @param list The elements.
 */
open class WeightedList<T : Weighted>(
    list: List<T>
) : List<T> by list {
    /**
     * Pick an element at random by weight.
     *
     * @return The element.
     * @throws NoSuchElementException If the list is empty.
     */
    fun random() = this.randomOrNull() ?: throw NoSuchElementException("List is empty")

    /**
     * Pick an element at random by weight.
     *
     * @return The element, or null if the list is empty.
     */
    fun randomOrNull(): T? = this.randomOrNull { it.weight }

    /**
     * Pick an element at random using a custom weight.
     *
     * @param weightSelector The weight of an element.
     * @return The element, or null if the list is empty.
     */
    fun randomOrNull(weightSelector: (T) -> Double): T? = this.weightedRandom(weight = weightSelector)
}
