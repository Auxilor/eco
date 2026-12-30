package wiki.ecohub.core.platform

/**
 * The server software eco is running on.
 */
enum class Platform {
    /**
     * Spigot or CraftBukkit, without the Paper API.
     */
    SPIGOT,
    /**
     * Paper.
     */
    PAPER,
    /**
     * Purpur, built on Paper.
     */
    PURPUR,
    /**
     * Folia, built on Paper with regionised threading.
     */
    FOLIA;

    /** Whether this platform has the Paper API, which Purpur and Folia both build on. */
    val isPaper: Boolean
        get() = this != SPIGOT

    /** Whether this platform is Folia, whose regionised threading rules out the Bukkit scheduler. */
    val isFolia: Boolean
        get() = this == FOLIA

    /**
     * Static members of [Platform].
     */
    companion object {
        // Probed by class name so eco never names a Folia type. RegionizedServer is server-side,
        // so unlike the io.papermc.paper.threadedregions API it is absent on Paper.
        /**
         * The platform the server is running on, found by probing for classes.
         */
        val current: Platform = when {
            classExists("io.papermc.paper.threadedregions.RegionizedServer") -> FOLIA
            classExists("org.purpurmc.purpur.PurpurConfig") -> PURPUR
            classExists("com.destroystokyo.paper.event.block.BeaconEffectEvent") -> PAPER
            else -> SPIGOT
        }

        private fun classExists(name: String): Boolean =
            runCatching { Class.forName(name, false, Platform::class.java.classLoader) }.isSuccess
    }
}
