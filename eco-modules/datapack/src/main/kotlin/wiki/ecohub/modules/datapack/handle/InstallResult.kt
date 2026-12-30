package wiki.ecohub.modules.datapack.handle

/**
 * The outcome of a datapack install or removal.
 *
 * Nothing in the datapack layer throws on bad content: callers are handed an
 * [InstallResult] instead. Exceptions are reserved for programmer error.
 *
 * @property status   The status.
 * @property messages Human-readable detail, e.g. validation errors.
 */
data class InstallResult(
    val status: Status,
    val messages: List<String>
) {
    /**
     * Create an install result with no messages.
     *
     * @param status The status.
     */
    constructor(status: Status) : this(status, emptyList())

    /**
     * If nothing failed.
     *
     * @return If the operation did not fail.
     */
    fun succeeded(): Boolean = this.status != Status.FAILED

    /**
     * If the pack on disk was modified.
     *
     * @return If the pack changed.
     */
    fun changed(): Boolean = this.status == Status.READY || this.status == Status.RESTART_REQUIRED

    /**
     * If a server restart is needed for the content to take effect.
     *
     * @return If a restart is required.
     */
    fun restartRequired(): Boolean = this.status == Status.RESTART_REQUIRED

    /**
     * The status of an install.
     */
    enum class Status {
        /**
         * Nothing was written. The live pack is untouched.
         */
        FAILED,

        /**
         * The content was byte-identical to what was already on disk.
         */
        UNCHANGED,

        /**
         * The pack was written and the content is live (or will be on the next
         * datapack reload).
         */
        READY,

        /**
         * The pack was written, but the content is bootstrap-only and will not
         * take effect until the server restarts.
         */
        RESTART_REQUIRED
    }
}
