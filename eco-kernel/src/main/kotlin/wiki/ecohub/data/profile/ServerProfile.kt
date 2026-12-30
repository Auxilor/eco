package wiki.ecohub.data.profile

import wiki.ecohub.core.Eco

/**
 * Persistent data storage interface for servers.
 *
 * Profiles save automatically, so there is no need to save after changes.
 */
interface ServerProfile : Profile {
    /**
     * Get the server ID.
     *
     * The ID is a random UUID string, generated and persisted on first access. It is
     * stored with the configured data handler, so servers sharing a database will
     * report the same ID.
     *
     * @return The server ID.
     */
    fun getServerID(): String

    /**
     * Get the local server ID.
     *
     * Like [getServerID], but always stored in local storage, so it is unique
     * to this server even when several servers share a database.
     *
     * @return The local server ID.
     */
    fun getLocalServerID(): String

    /**
     * Factory function for loading the server profile.
     */
    companion object {
        /**
         * Load the server profile.
         *
         * @return The profile.
         */
        @JvmStatic
        fun load(): ServerProfile = Eco.get().getServerProfile()
    }
}
