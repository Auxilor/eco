package wiki.ecohub.game.lookup

/**
 * Describes keys that a lookup string can start with for the wiki, which lists the keys of every plugin in one table per
 * lookup system.
 *
 * Put it on a `CustomItem(...)`, `CustomBlock(...)` or `CustomEntity(...)` that is registered, or on a provider, item tag or
 * price class. The wiki reads it from source, so every value must be a string literal, and nothing of it is
 * compiled.
 *
 * @property keys        The ways to write the key, such as `ecopets:<id>_spawn_egg`. A tag starts with `#`.
 * @property name        The other plugin that the key comes from, or what the price is. Empty if the key belongs to this plugin.
 * @property description What to know about the key, in Markdown.
 */
@Repeatable
@Retention(AnnotationRetention.SOURCE)
@Target(AnnotationTarget.CLASS, AnnotationTarget.EXPRESSION)
annotation class LookupKey(
    vararg val keys: String,
    val name: String = "",
    val description: String = ""
)
