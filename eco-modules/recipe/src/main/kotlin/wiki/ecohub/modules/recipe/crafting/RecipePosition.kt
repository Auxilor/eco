package wiki.ecohub.modules.recipe.crafting

/**
 * Positions in a 3x3 crafting recipe.
 *
 * @constructor Recipe position with crafting table index.
 * @property index The index.
 */
enum class RecipePosition(
    /**
     * The index within a crafting table matrix.
     */
    val index: Int
) {
    /**
     * Top left of matrix.
     */
    TOP_LEFT(index = 0),

    /**
     * Top middle of matrix.
     */
    TOP_MIDDLE(index = 1),

    /**
     * Top right of matrix.
     */
    TOP_RIGHT(index = 2),

    /**
     * Middle left of matrix.
     */
    MIDDLE_LEFT(index = 3),

    /**
     * Middle of matrix.
     */
    MIDDLE(index = 4),

    /**
     * Middle right of matrix.
     */
    MIDDLE_RIGHT(index = 5),

    /**
     * Bottom left of matrix.
     */
    BOTTOM_LEFT(index = 6),

    /**
     * Bottom middle of matrix.
     */
    BOTTOM_MIDDLE(index = 7),

    /**
     * Bottom right of matrix.
     */
    BOTTOM_RIGHT(index = 8)
}
