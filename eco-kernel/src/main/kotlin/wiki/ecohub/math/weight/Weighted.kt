package wiki.ecohub.math.weight

/**
 * Something with a weight for weighted random selection.
 */
interface Weighted {
    /**
     * The weight. Higher weights are picked more often.
     */
    val weight: Double
}
