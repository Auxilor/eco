package wiki.ecohub.ui.display.experiencebar

import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

private const val PERMANENT = "permanent"

private const val TEMPORARY = "temporary"

/**
 * Shows a level and its progress on the vanilla experience bar, set up by the `exp-bar` section
 * of a plugin's config.yml.
 *
 * The section has `enabled`, `mode` (`permanent` or `temporary`), `duration` in milliseconds for
 * temporary mode, `priority`, and the source's [LevelExperienceSource.fixedKey] if it has one.
 */
class LevelExperienceBar internal constructor(
    private val plugin: EcoPlugin,
    private val source: LevelExperienceSource,
    private val clock: () -> Long,
    private val lastGained: LastGainedStore
) {
    private val gains = ConcurrentHashMap<UUID, Gain>()

    @Volatile
    private var bar: ExperienceBar? = null

    @Volatile
    private var duration = 0L

    @Volatile
    private var fixedId: String? = null

    /**
     * Create a new level experience bar. Nothing shows until [reload] is called.
     *
     * @param plugin The plugin that owns the bar.
     * @param source The source of the levels.
     */
    constructor(plugin: EcoPlugin, source: LevelExperienceSource) : this(
        plugin,
        source,
        System::currentTimeMillis,
        if (source.isLastRemembered) ProfileLastGainedStore(plugin) else NoLastGainedStore
    )

    /**
     * Apply the config. Call this whenever the plugin reloads, once everything the source
     * provides is loaded.
     */
    fun reload() {
        bar?.unregister()
        bar = null

        val config = plugin.configYml.getSubsection("exp-bar")

        if (!config.getBool("enabled")) {
            return
        }

        duration = config.getInt("duration").toLong()
        fixedId = source.fixedKey?.let { config.getString(it).ifEmpty { null } }

        val mode = config.getString("mode")
        val provider = providerFor(mode)
        val unknownId = fixedId?.takeUnless { source.exists(it) }

        when {
            provider == null ->
                plugin.logger.warning("Unknown exp-bar.mode '$mode', use $PERMANENT or $TEMPORARY")

            unknownId != null ->
                plugin.logger.warning("Unknown exp-bar.${source.fixedKey.orEmpty()} '$unknownId'")

            else ->
                bar = ExperienceBars.register(plugin, "level", config.getInt("priority"), provider)
        }
    }

    /**
     * Show an ID after a player gained experience in it. Call this from the player's own thread.
     *
     * @param player The player.
     * @param id     The ID.
     */
    fun onGain(player: Player, id: String) {
        if (lastGained.read(player) != id) {
            lastGained.write(player, id)
        }

        if (bar == null) {
            return
        }

        val now = clock()

        gains.values.removeIf { it.endsAt <= now }

        if (isAllowed(id)) {
            gains[player.uniqueId] = Gain(id, now + duration)
        }

        ExperienceBars.refresh(player)
    }

    private fun providerFor(mode: String): ExperienceBarProvider? =
        when (mode.lowercase()) {
            PERMANENT -> ExperienceBarProvider { displayOf(it, permanentId(it)) }
            TEMPORARY -> ExperienceBarProvider { displayOf(it, temporaryId(it)) }
            else -> null
        }

    private fun permanentId(player: Player): String? =
        fixedId ?: source.permanentId(player, lastGained.read(player))

    private fun temporaryId(player: Player): String? =
        gains[player.uniqueId]?.takeIf { clock() < it.endsAt && isAllowed(it.id) }?.id

    private fun isAllowed(id: String): Boolean = fixedId.let { it == null || it == id }

    private fun displayOf(player: Player, id: String?): ExperienceBarDisplay? =
        id?.takeIf { source.exists(it) }?.let { source.display(player, it) }

    private class Gain(
        val id: String,
        val endsAt: Long
    )
}
