package wiki.ecohub.core.registry

/**
 * An object that can be registered.
 *
 * @see Registry
 */
interface Registrable {
    /**
     * Get the ID of the element.
     *
     * @return The ID.
     */
    fun getID(): String

    /**
     * Called when the element is registered.
     *
     * This is called after registration.
     */
    fun onRegister() {
    }

    /**
     * Called when the element is removed.
     *
     * This is called before removal.
     */
    fun onRemove() {
    }
}
