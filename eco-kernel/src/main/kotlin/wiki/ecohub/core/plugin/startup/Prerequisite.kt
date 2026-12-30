package wiki.ecohub.core.plugin.startup

import org.bukkit.Bukkit
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.plugin.startup.Prerequisite.Companion.update
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.function.Supplier

/**
 * A prerequisite is a requirement for something.
 *
 * For example, you can require the server to have paper or be a specific version,
 * or have some other dependency.
 *
 * @param requirement A [Supplier] that returns if the prerequisite is met.
 * @property description   The description of the prerequisite, shown to the user if it isn't met.
 */
open class Prerequisite(
    /**
     * The supplier used to retrieve if the necessary prerequisite condition is met.
     */
    private val requirement: Supplier<Boolean>,

    /**
     * The description of the requirements of the prerequisite.
     */
    val description: String
) {
    /**
     * If the necessary prerequisite condition has been met.
     */
    var isMet: Boolean = requirement.get()
        private set

    /**
     * Create a prerequisite.
     *
     * The supplier is polled immediately, and again every time [update] is called.
     * The prerequisite is registered on creation, so it will be picked up by
     * [update] for the lifetime of the server.
     */
    init {
        VALUES.add(this)
    }

    /**
     * Refresh the condition set in the supplier, updating the value returned by
     * [isMet].
     */
    private fun refresh() {
        this.isMet = this.requirement.get()
    }

    /**
     * Static members of [Prerequisite].
     */
    companion object {
        /**
         * All existing prerequisites are registered on creation.
         */
        private val VALUES: MutableList<Prerequisite> = CopyOnWriteArrayList()

        /**
         * Requires the server to be running an implementation of paper.
         */
        @JvmField
        val HAS_PAPER = Prerequisite(
            { Platform.current.isPaper },
            "Requires server to be running paper (or a fork)"
        )

        /**
         * Requires the server to be running an implementation of Folia.
         */
        @JvmField
        val HAS_FOLIA = Prerequisite(
            { Platform.current.isFolia },
            "Requires server to be running Folia (or a fork)"
        )

        /**
         * Version prerequisites created by [hasVersion], one per version.
         */
        private val VERSIONS: MutableMap<Triple<Int, Int, Int>, Prerequisite> = ConcurrentHashMap()

        /**
         * Requires the server to be running at least a given Minecraft version.
         *
         * The same prerequisite is returned for the same version every time.
         *
         * @param major The major version, e.g. `26` in `26.1.2`.
         * @param minor The minor version, e.g. `1` in `26.1.2`.
         * @param patch The patch version, e.g. `2` in `26.1.2`.
         * @return The prerequisite.
         */
        @JvmStatic
        fun hasVersion(major: Int, minor: Int, patch: Int): Prerequisite =
            VERSIONS.computeIfAbsent(Triple(first = major, second = minor, third = patch)) {
                Prerequisite(
                    { isAtLeast(major, minor, patch) },
                    "Requires server to be running $major.$minor.$patch+"
                )
            }

        /**
         * Requires the server to be running an implementation of BungeeCord.
         */
        @Deprecated("This will never return true.")
        @JvmField
        val HAS_BUNGEECORD = Prerequisite(
            { false },
            "Requires server to be running BungeeCord (or a fork)"
        )

        /**
         * Requires the server to be running an implementation of Velocity.
         */
        @Deprecated("This will never return true.")
        @JvmField
        val HAS_VELOCITY = Prerequisite(
            { false },
            "Requires server to be running Velocity (or a fork)"
        )

        init {
            update()
        }

        /**
         * Re-evaluate every registered prerequisite, updating the value returned by
         * [isMet] for each of them.
         */
        @JvmStatic
        fun update() {
            VALUES.forEach { it.refresh() }
        }

        /**
         * Check if all prerequisites in an array are met.
         *
         * Calls [update] first, so the result is always up to date.
         *
         * @param prerequisites The prerequisites to check.
         * @return If all the prerequisites are met.
         */
        @JvmStatic
        fun areMet(prerequisites: Array<Prerequisite>): Boolean {
            update()
            return prerequisites.all { it.isMet }
        }

        /**
         * Get if the server is running at least a given Minecraft version.
         *
         * Parses the numeric release parts of the server's bukkit version
         * (e.g. `1.21.8-R0.1-SNAPSHOT` -> `[1, 21, 8]`, `26.1.1.build.16-...` -> `[26, 1, 1]`)
         * and compares them part by part, treating missing parts as `0`.
         *
         * @param target The version parts to compare against, e.g. `1, 21, 3`.
         * @return If the server version is the same or newer, or false with no server running.
         */
        private fun isAtLeast(vararg target: Int): Boolean {
            if (Bukkit.getServer() == null) {
                return false
            }
            val current = Bukkit.getServer().bukkitVersion
                .substringBefore("-")
                .split(".")
                .asSequence()
                .map { it.toIntOrNull() }
                .takeWhile { it != null }
                .filterNotNull()
                .toList()
            for (i in 0 until current.size.coerceAtLeast(target.size)) {
                val a = current.getOrElse(i) { 0 }
                val b = target.getOrElse(i) { 0 }
                if (a != b) {
                    return a > b
                }
            }
            return true
        }
    }
}
