package wiki.ecohub.ui.text

import net.kyori.adventure.text.Component

/**
 * Serialize this component to a legacy (bukkit) string.
 *
 * Uses the section sign (`§`) as the colour character, writing hex colours in the
 * `§x§R§R§G§G§B§B` repeated-character form. Results are cached.
 *
 * @return The legacy string.
 * @see StringUtils.toLegacy
 */
fun Component.toLegacy(): String =
    StringUtils.toLegacy(this)
