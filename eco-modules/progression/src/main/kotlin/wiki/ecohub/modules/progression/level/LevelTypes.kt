package wiki.ecohub.modules.progression.level

import wiki.ecohub.core.registry.Registry

/**
 * All registered [LevelType]s.
 */
object LevelTypes {
    private val registry = Registry<LevelType>()

    /**
     * Register a level type.
     *
     * @param type The level type.
     */
    @JvmStatic
    fun register(type: LevelType) {
        registry.register(type)
    }

    /**
     * Remove every level type.
     */
    @JvmStatic
    fun clear() {
        registry.clear()
    }

    /**
     * Get a level type by ID.
     *
     * @param id The ID.
     * @return The level type, or null if not found.
     */
    @JvmStatic
    operator fun get(id: String): LevelType? = registry[id]

    /**
     * Get every level type.
     *
     * @return The level types.
     */
    @JvmStatic
    fun values(): Set<LevelType> = registry.values()
}
