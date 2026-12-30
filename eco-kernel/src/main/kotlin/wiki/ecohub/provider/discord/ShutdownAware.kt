package wiki.ecohub.provider.discord


/**
 * Implemented by [DiscordProvider] instances that manage background worker threads
 * and need to be shut down cleanly when the platform plugin is disabled.
 */
interface ShutdownAware {
    /**
     * Signal the implementation to stop accepting new requests and drain any remaining
     * queued work before terminating its worker thread.
     */
    fun shutdown()
}
