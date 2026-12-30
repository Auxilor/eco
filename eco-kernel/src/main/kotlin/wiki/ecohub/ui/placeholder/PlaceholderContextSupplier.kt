package wiki.ecohub.ui.placeholder

/**
 * A supplier that takes a [PlaceholderContext] and returns a value.
 *
 * @param T The type of value to return.
 */
fun interface PlaceholderContextSupplier<T> {
    /**
     * Get the value.
     *
     * @param context The context.
     * @return The value.
     */
    fun get(context: PlaceholderContext): T
}
