package wiki.ecohub.external

import me.clip.placeholderapi.expansion.PlaceholderExpansion
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.plugin.LibreforgeDeprecations
import wiki.ecohub.ui.placeholder.PlaceholderManager
import wiki.ecohub.ui.placeholder.placeholderContext

/**
 * PlaceholderAPI expansion that resolves a plugin's eco placeholders.
 *
 * Registers itself on creation. Using an identifier other than the plugin's name logs a deprecation warning on each request.
 *
 * @param plugin The plugin.
 * @param identifier The expansion identifier, the lowercase plugin name by default.
 */
@Suppress("DEPRECATION")
class PAPIExpansion(
    private val plugin: EcoPlugin,
    private val identifier: String = plugin.description.name.lowercase()
) : PlaceholderExpansion() {
    init {
        register()
    }

    override fun persist(): Boolean = true

    override fun canRegister(): Boolean = true

    override fun getAuthor(): String {
        @Suppress("DEPRECATION")
        return plugin.description.authors.joinToString(", ")
    }

    override fun getIdentifier(): String = identifier

    override fun getVersion(): String {
        @Suppress("DEPRECATION")
        return plugin.description.version
    }

    override fun onPlaceholderRequest(
        player: Player?,
        identifier: String
    ): String? {
        if (this.identifier != plugin.description.name.lowercase()) {
            LibreforgeDeprecations.warnPlaceholder(plugin.logger, identifier)
        }

        val ecoPlayer = player
        return PlaceholderManager.getResult(
            plugin,
            identifier,
            placeholderContext(
                player = ecoPlayer,
                item = ecoPlayer?.run { inventory.getItem(EquipmentSlot.HAND) }
            )
        )
    }

    override fun getPlaceholders(): List<String> {
        return PlaceholderManager.getRegisteredPlaceholders(plugin)
            .map { "%${identifier}_${it.getDisplayPattern()}%" }
    }
}
