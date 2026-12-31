package wiki.ecohub.external.placeholder

import me.clip.placeholderapi.PlaceholderAPI
import org.bukkit.entity.Player
import wiki.ecohub.provider.PlaceholderProvider
import java.util.regex.Pattern

/**
 * [PlaceholderProvider] that translates PlaceholderAPI placeholders.
 */
class PlaceholderProviderPAPI : PlaceholderProvider {
    private val pattern = Pattern.compile("%([^% ]+)%")

    // PlaceholderAPI allows spaces after the first underscore.
    private val tokenRegex = Regex("%[^%_ ]*(?:_[^%]*)?%")

    override fun registerIntegration() = Unit

    override fun translate(
        text: String,
        player: Player?
    ): String = PlaceholderAPI.setPlaceholders(player, text)

    override fun translateKeepingEmpty(text: String): String = tokenRegex.replace(text) { match ->
        PlaceholderAPI.setPlaceholders(null as Player?, match.value).ifEmpty { match.value }
    }

    override fun findPlaceholdersIn(text: String): MutableList<String> {
        val placeholders = mutableListOf<String>()
        val matcher = pattern.matcher(text)
        while (matcher.find()) {
            placeholders.add(matcher.group())
        }

        return placeholders
    }
}
