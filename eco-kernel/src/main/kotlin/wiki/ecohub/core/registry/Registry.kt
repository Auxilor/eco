@file:JvmName("RegistryExtensions")

package wiki.ecohub.core.registry

import java.util.Collections
import com.google.common.base.Preconditions
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.regex.Pattern

/**
 * A registry for [Registrable]s.
 *
 * Registries are thread-safe: reads never block, and may run on any thread while another thread
 * registers or removes elements. Mutations are serialised against each other.
 *
 * @param T The type of [Registrable].
 */
open class Registry<T : Registrable> : Iterable<T> {
    /**
     * The registry.
     */
    private val elements: MutableMap<String, T> = ConcurrentHashMap()

    /**
     * If the registry is locked.
     */
    @Volatile
    private var locked = false

    /**
     * Cached values set, invalidated on mutation.
     */
    @Volatile
    private var cachedValues: Set<T>? = null

    /**
     * The locker, used to 'secure' registries and prevent random unlocking.
     */
    @Volatile
    private var locker: Any? = null

    /**
     * Guards mutation of the registry, the lock state, and the cached values.
     */
    private val mutex = Any()

    /**
     * Register a new element.
     *
     * Any element already registered under the same ID is replaced. [Registrable.onRegister]
     * and [onRegister] are called afterwards.
     *
     * @param element The element to register.
     * @return The element that was passed in.
     * @throws IllegalStateException    If the registry is locked.
     * @throws IllegalArgumentException If the element ID does not match `[a-z0-9_]{1,100}`.
     */
    open fun register(element: T): T {
        Preconditions.checkArgument(
            ID_PATTERN.matcher(element.getID()).matches(),
            "ID must match pattern: " + ID_PATTERN.pattern() + " (was " + element.getID() + ")"
        )

        synchronized(mutex) {
            check(!this.locked) { "Cannot add to locked registry! (ID: ${element.getID()})" }

            elements[element.getID()] = element
            this.cachedValues = null
        }

        element.onRegister()
        onRegister(element)

        return element
    }

    /**
     * Remove an element.
     *
     * [Registrable.onRemove] and [onRemove] are called before the
     * element is removed.
     *
     * @param element The element.
     * @return The element that was passed in.
     * @throws IllegalStateException If the registry is locked.
     */
    open fun remove(element: T): T {
        check(!this.locked) { "Cannot remove from locked registry! (ID: ${element.getID()})" }

        element.onRemove()
        onRemove(element)

        synchronized(mutex) {
            check(!this.locked) { "Cannot remove from locked registry! (ID: ${element.getID()})" }

            elements.remove(element.getID())
            this.cachedValues = null
        }

        return element
    }

    /**
     * Remove an element by ID.
     *
     * @param id The ID.
     * @return The removed element, or null if no element was registered under that ID.
     * @throws IllegalStateException If the registry is locked.
     */
    open fun remove(id: String): T? {
        check(!this.locked) { "Cannot remove from locked registry! (ID: $id)" }

        val element = elements[id]

        if (element != null) {
            return remove(element)
        }

        return null
    }

    /**
     * Get an element by ID.
     *
     * @param id The ID.
     * @return The element, or null if not found.
     */
    open operator fun get(id: String): T? = elements[id]

    /**
     * Clear the registry, removing every element.
     *
     * Each element is removed with [remove], so removal callbacks are run.
     *
     * @throws IllegalStateException If the registry is locked.
     */
    open fun clear() {
        for (value in elements.values.toSet()) {
            remove(value)
        }
    }

    /**
     * Get all elements.
     *
     * The returned set is an immutable copy, cached until the registry is next mutated.
     *
     * Implementation notes:
     * - `synchronized(mutex)`: Rebuilt under the mutex so a copy taken before a concurrent mutation can never be
     *   stored after that mutation has invalidated the cache.
     *
     * @return All elements.
     */
    open fun values(): Set<T> {
        val cached = this.cachedValues
        if (cached != null) {
            return cached
        }

        synchronized(mutex) {
            val current = this.cachedValues
            if (current != null) {
                return current
            }

            val rebuilt: Set<T> = Collections.unmodifiableSet(LinkedHashSet(elements.values))
            this.cachedValues = rebuilt
            return rebuilt
        }
    }

    /**
     * Get if the registry is locked.
     *
     * @return If the registry is locked.
     */
    open fun isLocked(): Boolean = locked

    /**
     * Lock the registry, preventing elements from being registered or removed.
     *
     * Only the same locker can subsequently unlock the registry.
     *
     * @param locker The locker.
     * @throws IllegalArgumentException If the registry is already locked with a different locker.
     */
    open fun lock(locker: Any?) {
        synchronized(mutex) {
            require(!this.locked || this.locker === locker) { "Registry is already locked with a different locker!" }

            this.locker = locker
            locked = true
        }
    }

    /**
     * Unlock the registry.
     *
     * @param locker The locker that was used to lock the registry.
     * @throws IllegalArgumentException If the locker is not the one used to lock the registry.
     */
    open fun unlock(locker: Any?) {
        synchronized(mutex) {
            require(this.locker === locker) { "Cannot unlock registry!" }

            this.locker = null
            locked = false
        }
    }

    /**
     * Run when an element is registered.
     *
     * @param element The element.
     */
    protected open fun onRegister(element: T) {
    }

    /**
     * Run when an element is removed.
     *
     * @param element The element.
     */
    protected open fun onRemove(element: T) {
    }

    /**
     * Get if the registry is empty.
     *
     * @return If the registry is empty.
     */
    open fun isEmpty(): Boolean = elements.isEmpty()

    /**
     * Get if the registry is not empty.
     *
     * @return If the registry is not empty.
     */
    open fun isNotEmpty(): Boolean = !isEmpty()

    override fun iterator(): Iterator<T> = values().iterator()

    /**
     * Static members of [Registry].
     */
    companion object {
        /**
         * The ID pattern.
         */
        private val ID_PATTERN = Pattern.compile("[a-z0-9_]{1,100}")

        /**
         * Get if [id] matches the ID pattern, so it can be registered.
         *
         * @param id The ID.
         * @return If valid.
         */
        @JvmStatic
        fun isValidID(id: String): Boolean = ID_PATTERN.matcher(id).matches()

        /**
         * Try to fit a string to the ID pattern.
         *
         * @param string The string.
         * @return The string in lowercase, but with all spaces, dots, and dashes replaced with underscores.
         */
        @JvmStatic
        fun tryFitPattern(string: String): String {
            return string.replace(oldValue = " ", newValue = "_")
                .replace(oldValue = ".", newValue = "_")
                .replace(oldValue = "-", newValue = "_")
                .lowercase(Locale.ENGLISH)
        }
    }
}
