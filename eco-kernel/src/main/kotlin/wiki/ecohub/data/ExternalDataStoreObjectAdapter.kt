package wiki.ecohub.data


/**
 * An adapter for objects stored in [ExternalDataStore].
 *
 * @param A The accessed class.
 * @param S The stored class.
 * @param accessedClass The class that is accessed (read / written).
 * @param storedClass   The class that is stored internally.
 */
abstract class ExternalDataStoreObjectAdapter<A, S>
/**
 * Create a new adapter.
 */
protected constructor(
    private val accessedClass: Class<out A>,
    private val storedClass: Class<out S>
) {
    /**
     * Convert an object to the stored object.
     *
     * @param obj The object.
     * @return The stored object.
     */
    abstract fun toStoredObject(obj: A): S

    /**
     * Convert an object to the accessed object.
     *
     * @param obj The object.
     * @return The accessed object.
     */
    abstract fun toAccessedObject(obj: S): A

    /**
     * Get the class that is accessed (read / written).
     *
     * @return The class.
     */
    open fun getAccessedClass(): Class<out A> = accessedClass

    /**
     * Get the class that is stored internally.
     *
     * @return The class.
     */
    open fun getStoredClass(): Class<out S> = storedClass
}
