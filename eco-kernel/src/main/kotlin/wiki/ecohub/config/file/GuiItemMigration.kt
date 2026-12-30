package wiki.ecohub.config.file

import wiki.ecohub.config.Config

/**
 * Moves GUI items in an owner's config to the shape the plugin's default config uses.
 *
 * A GUI item is a section with an `item` key, plus `name` and `lore` beside it. With states, each
 * of them holds one value per state: `item.active`, `name.active` and so on. Only items the
 * default config has are moved, so a config is never changed into a shape its plugin does not read:
 *
 * - An item lookup string set directly on the key (`close: barrier`) moves to `close.item`, and an
 *   older `material` or `icon` lookup string moves to `item`.
 * - A sibling `<key>-lore` list, or `<base>-lore` for a `<base>-item` key, moves to `<key>.lore`.
 * - A plain `item` becomes the first state when the default has states: `item.active` when the
 *   default has an `active` state. `item-<state>`, or a `<state>` string beside `item`, moves to
 *   `item.<state>`. A plain `name` becomes the same first state, and a plain `lore` is copied to
 *   every state, when the default has them per state.
 * - A name set inline in an item lookup string (`arrow name:"Next"`) moves to the `name` key
 *   beside it, or `name.<state>`, unless that key is already set.
 *
 * Lists of sections are only changed by the last rule, and only where the default list has an
 * element with a `name` key. Inline names are dropped from mask item lists, which never show them.
 */
internal object GuiItemMigration {
    private val INLINE_NAME = Regex("""(^|\s)name:("((?:[^"\\]|\\.)*)"|\S+)""", RegexOption.IGNORE_CASE)
    private val REPEATED_SPACE = Regex("\\s{2,}")

    /**
     * Migrate an owner's config to the GUI item shapes of the default config.
     *
     * @param owner The owner's config, changed in place.
     * @param defaults The default config from the jar.
     * @return If the owner's config changed.
     */
    fun migrate(owner: Config, defaults: Config): Boolean {
        var changed = false

        for (path in defaults.getKeys(true)) {
            val section = defaults[path]
            if (section is Config && section.has("item")) {
                changed = migrateItem(owner, section, path) || changed
            }

            if (path.endsWith("mask.items") || path.endsWith("mask.materials")) {
                changed = stripMaskNames(owner, path) || changed
            }

            val elements = defaults.getSubsectionsOrNull(path)
            if (!elements.isNullOrEmpty() && elements.any { it.has("name") }) {
                changed = migrateList(owner, path) || changed
            }
        }

        return changed
    }

    private fun migrateItem(owner: Config, defaults: Config, path: String): Boolean {
        var changed = false

        val bare = owner[path]
        if (bare is String) {
            owner[path] = null
            owner["$path.item"] = bare
            changed = true
        } else if (bare !is Config) {
            return false
        }

        changed = moveRenamedItem(owner, defaults, path) || changed
        changed = moveSiblingLore(owner, defaults, path) || changed

        return splitNames(owner, defaults, path) || changed
    }

    private fun splitNames(owner: Config, defaults: Config, path: String): Boolean {
        var changed = false

        val items = defaults.getSubsectionOrNull("item")
        val states = items?.getKeys(false).orEmpty().filter { items?.get(it) is String }

        if (states.isNotEmpty()) {
            changed = moveToStates(owner, defaults, path, states) || changed
            changed = spreadToStates(owner, defaults, path, states) || changed

            for (state in states) {
                val nameKey = if (defaults["name"] is Config) "$path.name.$state" else "$path.name"
                changed = splitName(owner, "$path.item.$state", nameKey) || changed
            }
        } else if (defaults.has("name")) {
            changed = splitName(owner, itemKey = "$path.item", nameKey = "$path.name") || changed
        }

        return changed
    }

    private fun moveRenamedItem(owner: Config, defaults: Config, path: String): Boolean {
        if (owner.has("$path.item")) {
            return false
        }

        val renamed = listOf("material", "icon")
            .filterNot { defaults.has(it) }
            .firstOrNull { owner["$path.$it"] is String }
            ?: return false

        owner["$path.item"] = owner["$path.$renamed"]
        owner["$path.$renamed"] = null
        return true
    }

    private fun moveToStates(owner: Config, defaults: Config, path: String, states: List<String>): Boolean {
        var changed = false

        val plain = owner["$path.item"]
        if (plain is String) {
            owner["$path.item"] = null
            owner["$path.item.${if ("active" in states) "active" else states.first()}"] = plain
            changed = true
        }

        for (state in states.filterNot { owner.has("$path.item.$it") }) {
            val source = listOf("$path.item-$state", "$path.$state")
                .filter { it != "$path.$state" || !defaults.has(state) }
                .firstOrNull { owner[it] is String }
                ?: continue

            owner["$path.item.$state"] = owner[source]
            owner[source] = null
            changed = true
        }

        return changed
    }

    private fun spreadToStates(owner: Config, defaults: Config, path: String, states: List<String>): Boolean {
        var changed = false

        val name = owner["$path.name"]
        if (name is String && defaults["name"] is Config) {
            owner["$path.name"] = null
            owner["$path.name.${if ("active" in states) "active" else states.first()}"] = name
            changed = true
        }

        if (defaults["lore"] is Config && owner["$path.lore"] !is Config && owner.has("$path.lore")) {
            val lore = owner.getStrings("$path.lore")
            owner["$path.lore"] = null
            for (state in defaults.getSubsection("lore").getKeys(false)) {
                owner["$path.lore.$state"] = lore
            }
            changed = true
        }

        return changed
    }

    private fun moveSiblingLore(owner: Config, defaults: Config, path: String): Boolean {
        if (!defaults.has("lore") || owner.has("$path.lore")) {
            return false
        }

        val parent = path.substringBeforeLast('.', "")
        val prefix = if (parent.isEmpty()) "" else "$parent."
        val key = path.substringAfterLast('.')
        val source = listOf("$prefix$key-lore", "$prefix${key.removeSuffix("-item")}-lore")
            .distinct()
            .firstOrNull { owner[it] is List<*> }
            ?: return false

        owner["$path.lore"] = owner.getStrings(source)
        owner[source] = null
        return true
    }

    private fun stripMaskNames(owner: Config, path: String): Boolean {
        val items = owner[path] as? List<*> ?: return false
        val stripped = items.map { item ->
            if (item is String) item.replace(INLINE_NAME, " ").replace(REPEATED_SPACE, " ").trim() else item
        }

        if (stripped == items) {
            return false
        }

        owner[path] = stripped
        return true
    }

    private fun migrateList(owner: Config, path: String): Boolean {
        val elements = owner.getSubsectionsOrNull(path) ?: return false
        var changed = false

        for (element in elements) {
            changed = splitName(element, itemKey = "item", nameKey = "name") || changed
        }

        if (changed) {
            owner[path] = elements
        }

        return changed
    }

    private fun splitName(owner: Config, itemKey: String, nameKey: String): Boolean {
        val lookup = owner[itemKey] as? String ?: return false
        val match = INLINE_NAME.find(lookup) ?: return false

        val name = match.groups[3]?.run { value.replace(oldValue = "\\\"", newValue = "\"") }
            ?: match.groupValues[2]

        owner[itemKey] = lookup.removeRange(match.range).replace(REPEATED_SPACE, " ").trim()
        if (!owner.has(nameKey)) {
            owner[nameKey] = name
        }

        return true
    }
}
