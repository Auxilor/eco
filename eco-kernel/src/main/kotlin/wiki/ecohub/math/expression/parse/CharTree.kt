package wiki.ecohub.math.expression.parse


/**
 * A character trie used to match the longest known symbol or name at the parser cursor.
 *
 * @param T The value type.
 */
class CharTree<T> {
    private val root = Node()

    /**
     * Store a value under a string.
     *
     * @param str The key.
     * @param value The value.
     */
    fun set(str: String, value: T) {
        var node = root
        for (c in str) {
            node = node.getOrCreateNode(c)
        }
        node.setValue(value)
    }

    /**
     * Get the value stored under an exact string.
     *
     * @param str The key.
     * @return The value, or null if there is none.
     */
    @Suppress("UNCHECKED_CAST")
    fun get(str: String): T? {
        var node = root
        for (c in str) {
            node = node.getNode(c) ?: return null
        }
        return node.getValue() as? T
    }

    /**
     * Match the longest stored key starting at the parser cursor.
     *
     * On a match, the parser cursor is moved past the matched key.
     *
     * @param parser The parser.
     * @return The matched value, or null if nothing matches.
     */
    @Suppress("UNCHECKED_CAST")
    fun getWith(parser: ExpressionParser): T? {
        var node = root
        var value: T? = null
        var lastParsed = parser.cursor
        val input = parser.input

        for (i in lastParsed until input.length) {
            node = node.getNode(input[i]) ?: break
            val nodeValue = node.getValue()
            if (nodeValue != null) {
                lastParsed = i
                value = nodeValue as T
            }
        }
        if (value != null) {
            parser.cursor = lastParsed + 1
        }
        return value
    }

    private class Node {
        private var value: Any? = null
        private val children = arrayOfNulls<Node>(256)

        fun getNode(c: Char): Node? = children[c.code]

        fun getOrCreateNode(c: Char): Node = children[c.code] ?: Node().also { children[c.code] = it }

        fun getValue(): Any? = value
        fun setValue(value: Any?) { this.value = value }
    }
}
