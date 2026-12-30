package wiki.ecohub.time

import org.yaml.snakeyaml.Yaml
import wiki.ecohub.core.time.DateCompiler
import wiki.ecohub.core.time.DateDefinition
import wiki.ecohub.core.time.DateEntry
import wiki.ecohub.core.time.DateRule
import java.util.concurrent.CopyOnWriteArrayList

/**
 * The entries from a bundled calendar file (e.g. holidays.yml), compiled as the plugin would.
 */
open class DefaultCalendar<T : DateEntry>(
    private val fileName: String,
    private val kind: String,
    private val create: (id: String, rule: DateRule) -> T
) {
    val warnings = CopyOnWriteArrayList<String>()

    val entries: Map<String, T> by lazy {
        val stream = requireNotNull(javaClass.classLoader.getResourceAsStream("$fileName.yml")) { "$fileName.yml missing" }
        val root: Map<String, Any?> = stream.use { Yaml().load(it) }

        @Suppress("UNCHECKED_CAST")
        val entries = checkNotNull(root[fileName]) as List<Map<String, Any?>>

        val definitions = entries.map { entry ->
            fun stringOrStrings(vararg keys: String): List<String>? =
                keys.firstNotNullOfOrNull { entry[it] }?.let { value ->
                    (value as? List<*> ?: listOf(value)).filterNotNull().map { it.toString() }
                }

            DateDefinition(
                id = checkNotNull(entry["id"]) as String,
                dates = stringOrStrings("date", "dates"),
                months = stringOrStrings("month", "months"),
                daysOfWeek = stringOrStrings("day_of_week", "days_of_week"),
                weeks = stringOrStrings("week", "weeks"),
                dateOffset = entry["date_offset"]?.toString()
            )
        }

        DateCompiler(kind, create) { warnings += it }
            .compile(definitions)
            .associateBy { it.id }
    }

    operator fun get(id: String): T = requireNotNull(entries[id]) { "No default $kind '$id'" }
}
