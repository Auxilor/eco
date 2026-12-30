package wiki.ecohub.ui.display.lore

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextComponent
import wiki.ecohub.ui.display.lore.DisplayLines.MARKER
import wiki.ecohub.ui.text.StringUtils

/**
 * Identifies the lore lines added by display modules.
 */
internal object DisplayLines {
    /**
     * The insertion eco puts on the component that owns a display line.
     */
    const val MARKER = "eco:display"

    /**
     * The legacy prefix eco has always started display lines with. Stored items still carry
     * it, so it is recognised for good, whatever happens to the legacy prefix.
     */
    const val LEGACY_PREFIX = "§z"

    /**
     * If a lore line was added by a display module.
     *
     * Display lines are written by eco through Adventure, so the legacy prefix always ends
     * up at the start of a component that owns the rest of the line: either the whole line as
     * plain text, or a parent whose children hold the coloured text after the prefix. Lore
     * lines are also wrapped in an empty parent to force italics off, so that wrapping is
     * unwrapped before checking.
     *
     * Lore written through Bukkit's `ItemMeta#setLore(List)` is built by
     * `CraftChatMessage` instead, which splits a legacy string into flat siblings, so a
     * prefix written that way is a leaf sitting beside the rest of the line rather than owning
     * it. Those lines belong to whichever plugin wrote them - AdvancedEnchantments writes its
     * enchantment descriptions as `§z`-prefixed legacy strings - and are left alone.
     *
     * Lines eco renders also carry [MARKER] as their insertion, which survives any
     * component-level copy and is recognised at any level of wrapping.
     *
     * @param line The lore line.
     * @return If the line is a display line.
     */
    @JvmStatic
    fun isDisplayLine(line: Component): Boolean {
        val component = unwrap(line)

        if (MARKER == component.insertion()) {
            return true
        }

        return component is TextComponent
                && component.content().startsWith(LEGACY_PREFIX)
    }

    /**
     * Mark content as a display line.
     *
     * The marker goes on a new owner component rather than on the italic wrapper eco adds when
     * the lore is set, as that wrapper is recognised by its style.
     *
     * @param content      The line content.
     * @param legacyPrefix If the legacy prefix should start the line.
     * @return The display line.
     */
    @JvmStatic
    fun mark(
        content: Component,
        legacyPrefix: Boolean
    ): Component {
        return Component.text(if (legacyPrefix) LEGACY_PREFIX else "")
            .insertion(MARKER)
            .append(content)
    }

    /**
     * The content of a line without its marker or the legacy prefix.
     *
     * @param line The line.
     * @return The content.
     */
    @JvmStatic
    fun withoutPrefix(line: Component): Component {
        val component = unwrap(line)

        if (component is TextComponent
            && (MARKER == component.insertion() || component.content().startsWith(LEGACY_PREFIX))
        ) {
            return component.content(StringUtils.removePrefix(string = component.content(), prefix = LEGACY_PREFIX)).insertion(null)
        }

        return StringUtils.toComponent(StringUtils.removePrefix(string = StringUtils.toLegacy(line), prefix = LEGACY_PREFIX))
    }

    /**
     * If a line may start with the legacy prefix when serialised to legacy text, checked on its
     * first text without serialising it. Lines this returns false for never start with it.
     *
     * @param line The line.
     * @return If the line may start with the legacy prefix.
     */
    @JvmStatic
    fun mayStartWithLegacyPrefix(line: Component): Boolean {
        val text = firstText(line)
        return text != null && text.startsWith(LEGACY_PREFIX)
    }

    private fun firstText(component: Component): String? {
        if (component !is TextComponent) {
            return ""
        }

        if (component.content().isNotEmpty()) {
            return component.content()
        }

        for (child in component.children()) {
            val text = firstText(child)

            if (text != null) {
                return text
            }
        }

        return null
    }

    /**
     * The component that owns a line, inside the empty parents lore lines are wrapped in to force
     * italics off.
     *
     * @param line The line.
     * @return The owner.
     */
    private fun unwrap(line: Component): Component {
        var component = line

        while (MARKER != component.insertion() && isWrapper(component)) {
            component = component.children()[0]
        }

        return component
    }

    private fun isWrapper(component: Component): Boolean =
        component is TextComponent && component.content().isEmpty() && component.children().size == 1
}
