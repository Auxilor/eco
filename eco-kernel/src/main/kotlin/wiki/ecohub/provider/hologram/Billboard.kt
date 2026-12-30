package wiki.ecohub.provider.hologram

/**
 * How a hologram rotates relative to the viewer.
 */
enum class Billboard {
    /** Never rotates. */
    FIXED,

    /** Rotates around the vertical axis. */
    VERTICAL,

    /** Rotates around the horizontal axis. */
    HORIZONTAL,

    /** Always faces the viewer. */
    CENTER
}
