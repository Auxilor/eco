package wiki.ecohub.provider.metrics

/**
 * The platform a plugin build was published on.
 *
 * @param markerLabel The label the platform writes into the jars it serves.
 * @property displayName The name shown for the platform.
 */
enum class PublishPlatform(private val markerLabel: String, val displayName: String) {
    /**
     * SpigotMC.
     */
    SPIGOT("SPIGOT", "SpigotMC"),
    /**
     * VoxelShop, formerly Polymart.
     */
    POLYMART("VoxelShop", "VoxelShop"),
    /**
     * BuiltByBit.
     */
    BUILTBYBIT("BUILTBYBIT", "BuiltByBit"),
    /**
     * Modrinth.
     */
    MODRINTH("MODRINTH", "Modrinth"),
    /**
     * MCModels.
     */
    MCMODELS("MCMODELS", "MCModels"),
    /**
     * EcoHub.
     */
    ECOHUB("EcoHub", "EcoHub"),
    /**
     * Any other platform.
     */
    OTHER("OTHER", "Other");

    /**
     * Static members of [PublishPlatform].
     */
    companion object {
        /**
         * Get the platform for the marker label baked into a build.
         *
         * @param label The marker label.
         * @return The platform, or [OTHER] if no platform matches.
         */
        fun fromMarkerLabel(label: String): PublishPlatform =
            entries.firstOrNull { it.markerLabel == label } ?: OTHER
    }
}
