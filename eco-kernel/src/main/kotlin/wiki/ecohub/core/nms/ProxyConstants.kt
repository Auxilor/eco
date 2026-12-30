package wiki.ecohub.core.nms

import org.bukkit.Bukkit

/**
 * Proxy / NMS constants.
 */
object ProxyConstants {
    /**
     * The NMS version that the server is running on.
     *
     * Derived from the server's bukkit version, e.g. `1.21.8` becomes
     * `v1_21_8`, then normalised so that versions sharing a proxy implementation
     * resolve to the same string.
     */
    @JvmField
    val NMS_VERSION: String = convertVersion(
        "v" + Bukkit.getServer().bukkitVersion.split("-")[0].replace(oldValue = ".", newValue = "_")
    )

    /**
     * All supported NMS versions.
     */
    @JvmField
    val SUPPORTED_VERSIONS: List<String> = listOf(
        "v1_14_4",
        "v1_21_1",
        "v1_21_3",
        "v1_21_4",
        "v1_21_5",
        "v1_21_6",
        "v1_21_7",
        "v1_21_8",
        "v1_21_10",
        "v1_21_11",
        "v26_1_2",
        "v26_2",
        "v26_3",
        "v26_4"
    )

    /**
     * Normalise a raw NMS version string.
     *
     * Strips any paper build suffix (e.g. `v26_1_1_build_16`) and maps versions
     * that share a proxy implementation onto the version that actually provides it.
     *
     * Implementation notes:
     * - `val buildSuffixIndex = normalized.indexOf("_build_")`: Paper API versions can include build suffixes (e.g. v26_1_1_build_16).
     *
     * @param version The raw version.
     * @return The normalised version.
     */
    private fun convertVersion(version: String): String {
        var normalized = version

        val buildSuffixIndex = normalized.indexOf("_build_")
        if (buildSuffixIndex != -1) {
            normalized = normalized.substring(startIndex = 0, endIndex = buildSuffixIndex)
        }

        return when (normalized) {
            "v1_21" -> "v1_21_1"
            "v1_21_2" -> "v1_21_3"
            "v1_21_9" -> "v1_21_10"
            "v26_1_1" -> "v26_1_2"
            "v26_4_1" -> "v26_4"
            else -> normalized
        }
    }
}
