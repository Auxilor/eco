package wiki.ecohub.config

import org.yaml.snakeyaml.DumperOptions
import org.yaml.snakeyaml.LoaderOptions
import org.yaml.snakeyaml.Yaml
import org.yaml.snakeyaml.nodes.MappingNode
import org.yaml.snakeyaml.nodes.Node
import org.yaml.snakeyaml.nodes.NodeTuple
import org.yaml.snakeyaml.nodes.ScalarNode
import org.yaml.snakeyaml.nodes.SequenceNode
import java.io.StringReader
import java.util.Collections

/**
 * Merges YAML by editing the text, so that a file keeps its comments, key order and
 * formatting, and only the lines of added or removed keys change.
 */
internal object YamlMerge {
    /**
     * The largest YAML read, in code points. SnakeYAML stops at 3 MiB by default.
     */
    private const val CODE_POINT_LIMIT = 268_435_456

    /**
     * The lines to change, and which keys may change. One is made for each merge.
     */
    private class Edits(
        val target: Document,
        val source: Document,
        val add: (String) -> Boolean,
        val remove: (String) -> Boolean
    ) {
        val removals: MutableMap<Int, Int> = Collections.synchronizedMap(mutableMapOf())
        val insertions: MutableMap<Int, MutableList<String>> = Collections.synchronizedMap(mutableMapOf())
    }

    private class Document(text: String) {
        val lines = text.split("\n")

        val root: MappingNode? = when (val node = compose(text)) {
            null -> null
            is MappingNode -> node
            else -> throw IllegalArgumentException("The root is not a mapping")
        }
    }

    private val NodeTuple.key: String?
        get() = (keyNode as? ScalarNode)?.value

    /**
     * Add the keys missing from [existing] that [defaults] has, each with the comment lines
     * above it, after the key that comes before it in [defaults].
     *
     * Lines are split on \n, so a CRLF line keeps its \r. Added lines take the existing file's line endings
     * rather than those of the defaults, which depend on where the jar was built.
     *
     * @param existing The YAML to add to.
     * @param defaults The YAML holding the keys to add, such as the copy in a jar.
     * @param add      If a missing key, as a dotted path, is added.
     * @param remove   If a key that [defaults] does not have, as a dotted path, is removed.
     * @return The merged YAML.
     * @throws IllegalArgumentException If either YAML cannot be merged as text.
     */
    fun merge(
        existing: String,
        defaults: String,
        add: (String) -> Boolean = { true },
        remove: (String) -> Boolean = { false }
    ): String {
        val target = Document(existing)
        val source = Document(defaults)

        val targetRoot = target.root ?: return defaults
        val sourceRoot = source.root ?: return existing

        val edits = Edits(target, source, add, remove)
        edits.collect(targetMapping = targetRoot, sourceMapping = sourceRoot, path = "")

        if (edits.removals.isEmpty() && edits.insertions.isEmpty()) {
            return existing
        }

        val lines = target.lines.toMutableList()

        val carriageReturn = if ("\r\n" in existing) "\r" else ""

        for (line in (edits.removals.keys + edits.insertions.keys).sortedDescending()) {
            repeat(edits.removals[line] ?: 0) { lines.removeAt(line) }
            lines.addAll(line, edits.insertions[line].orEmpty().map { it.removeSuffix("\r") + carriageReturn })
        }

        return lines.joinToString("\n")
    }

    private fun Edits.collect(targetMapping: MappingNode, sourceMapping: MappingNode, path: String) {
        val kept = removeUnused(targetMapping, sourceMapping, path)
        var previous: NodeTuple? = null

        for (tuple in sourceMapping.value) {
            val key = tuple.key ?: continue
            val match = kept.firstOrNull { it.key == key }

            if (match != null) {
                mergeValue(targetTuple = match, sourceTuple = tuple, path = "$path$key.")
                previous = match
            } else if (add("$path$key")) {
                insert(targetMapping, tuple, previous, "$path$key")
            }
        }
    }

    private fun Edits.mergeValue(targetTuple: NodeTuple, sourceTuple: NodeTuple, path: String) {
        val targetValue = targetTuple.valueNode
        val sourceValue = sourceTuple.valueNode

        if (targetValue is MappingNode && sourceValue is MappingNode) {
            collect(targetMapping = targetValue, sourceMapping = sourceValue, path = path)
        }
    }

    /**
     * Remove the keys the source does not have, where allowed.
     *
     * @return The keys left.
     */
    private fun Edits.removeUnused(
        targetMapping: MappingNode,
        sourceMapping: MappingNode,
        path: String
    ): List<NodeTuple> {
        val sourceKeys = sourceMapping.value.mapNotNull { it.key }.toSet()
        val (unused, kept) = targetMapping.value.partition { tuple ->
            tuple.key?.let { it !in sourceKeys && remove(path + it) } == true
        }

        for (tuple in unused) {
            val start = target.commentBlockStart(tuple.keyNode.startMark.line)
            removals[start] = target.lastLine(tuple) - start + 1
        }

        return kept
    }

    private fun Edits.insert(targetMapping: MappingNode, tuple: NodeTuple, previous: NodeTuple?, key: String) {
        val first = targetMapping.value.firstOrNull()
        require(first != null && targetMapping.flowStyle != DumperOptions.FlowStyle.FLOW) {
            "Cannot add $key to an empty or flow style mapping"
        }

        val line = previous?.let { target.lastLine(it) + 1 }
            ?: target.commentBlockStart(first.keyNode.startMark.line)

        val block = source.block(tuple, first.keyNode.startMark.column - tuple.keyNode.startMark.column)

        insertions.getOrPut(line) { mutableListOf() }.addAll(
            if (previous == null && block.first().isEmpty()) block.drop(1) + "" else block
        )
    }

    /**
     * If two YAML texts hold the same values, ignoring comments, order and formatting.
     *
     * @param first  The first YAML.
     * @param second The second YAML.
     * @return If the values are the same.
     */
    fun sameValues(first: String, second: String): Boolean =
        plain(ConfigType.YAML.toMap(first)) == plain(ConfigType.YAML.toMap(second))

    private fun plain(value: Any?): Any? = when (value) {
        is Config -> plain(value.toMap())
        is Map<*, *> -> value.mapValues { plain(it.value) }
        is List<*> -> value.map { plain(it) }
        else -> value
    }

    /**
     * The first line of the comment lines directly above a line.
     */
    private fun Document.commentBlockStart(line: Int): Int {
        var start = line
        while (start > 0 && lines[start - 1].isComment()) {
            start--
        }
        return start
    }

    /**
     * The lines of a key, its value and the comments above it, shifted right by [indent]
     * columns, with a blank line first if the key is set apart by one.
     */
    private fun Document.block(tuple: NodeTuple, indent: Int): List<String> {
        val start = commentBlockStart(tuple.keyNode.startMark.line)
        val block = lines.subList(fromIndex = start, toIndex = lastLine(tuple) + 1).map { it.shift(indent) }

        return if (start > 0 && lines[start - 1].isBlank()) listOf("") + block else block
    }

    /**
     * The last line of a key: its value, then any comments after it indented further than
     * the key, or the key's own line if it has no value.
     */
    private fun Document.lastLine(tuple: NodeTuple): Int {
        val keyLine = tuple.keyNode.startMark.line
        val value = tuple.valueNode

        var last = if (value is ScalarNode && value.value.isEmpty() && value.isPlain) {
            keyLine
        } else {
            lastLine(value).coerceAtLeast(keyLine)
        }

        var next = last + 1
        while (next < lines.size) {
            val line = lines[next]
            if (line.isComment() && line.length - line.trimStart().length > tuple.keyNode.startMark.column) {
                last = next
            } else if (!line.isBlank()) {
                break
            }
            next++
        }

        return last
    }

    private fun Document.lastLine(node: Node): Int {
        val last = when (node) {
            is MappingNode -> node.value.lastOrNull()?.let { lastLine(it) }
            is SequenceNode -> node.value.lastOrNull()?.let { lastLine(it) }
            else -> null
        }

        var line = if (node.endMark.column == 0 && node.endMark.line > node.startMark.line) {
            node.endMark.line - 1
        } else {
            node.endMark.line
        }

        if (last != null && line > last) {
            return last
        }

        while (line > node.startMark.line && lines[line].isBlank()) {
            line--
        }

        return line
    }

    private fun String.isComment() = trimStart().startsWith("#")

    private fun String.shift(indent: Int): String = when {
        isBlank() || indent == 0 -> this
        indent > 0 -> " ".repeat(indent) + this
        else -> drop((length - trimStart().length).coerceAtMost(-indent))
    }

    private fun compose(text: String): Node? = Yaml(
        LoaderOptions().apply {
            maxAliasesForCollections = Int.MAX_VALUE
            codePointLimit = CODE_POINT_LIMIT
        }
    ).run { StringReader(text).use(::compose) }
}
