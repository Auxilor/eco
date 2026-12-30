package wiki.ecohub.modules.progression.level

import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import wiki.ecohub.ui.placeholder.PlaceholderInjectable
import wiki.ecohub.ui.placeholder.type.StaticPlaceholder

/**
 * Supplies `%level%`, or the placeholder named by [word] such as `%tier%`, to an expression,
 * such as a level's XP requirement or a reward amount.
 *
 * @param level The level.
 * @param word What a level is called.
 */
class LevelInjectable @JvmOverloads constructor(level: Int, word: String = "level") : PlaceholderInjectable {
    private val placeholders = listOf(StaticPlaceholder(word) { level.toString() })

    override fun getPlaceholderInjections(): List<InjectablePlaceholder> = placeholders

    override fun addInjectablePlaceholder(placeholders: Iterable<InjectablePlaceholder>) = Unit

    override fun clearInjectedPlaceholders() = Unit
}
