package wiki.ecohub.ui.display.lore

import net.kyori.adventure.text.Component
import wiki.ecohub.ui.text.StringUtils
import kotlin.math.max
import kotlin.math.min

/**
 * Maps the lore a legacy display module wrote back onto lore nodes.
 *
 * Legacy modules read and write lore as legacy strings, which rebuilds every line. Lines that
 * read the same before and after are matched up by the longest common subsequence of their
 * legacy text, and keep their original component, so formatting that legacy text can't hold
 * survives the module. Lines a module left alone at the start and end are matched first, so
 * modules that only append or prepend never build the full table.
 */
internal object LegacyLoreMatcher {
    /**
     * Match module output to the nodes it was made from.
     *
     * @param input         The nodes before the module ran.
     * @param renderedInput The lore that was set on the item for the module, one line per node.
     * @param output        The lore the module left on the item.
     * @return The nodes after the module ran.
     */
    @JvmStatic
    fun match(
        input: List<LoreNode>,
        renderedInput: List<Component>,
        output: List<Component>
    ): List<LoreNode> {
        if (renderedInput == output) {
            return input
        }

        val matcher = Matcher(input = LegacyLines(renderedInput), output = LegacyLines(output))
        val aligned = matcher.align(input)

        return output.mapIndexed { index, line ->
            aligned[index] ?: if (matcher.output[index].startsWith(DisplayLines.LEGACY_PREFIX)) {
                LoreNode.display(DisplayLines.withoutPrefix(line))
            } else {
                LoreNode.foreign(line)
            }
        }
    }

    /** Lines as legacy text, each converted when first read. */
    private class LegacyLines(private val lines: List<Component>) {
        private val cache = arrayOfNulls<String>(lines.size)

        val size: Int
            get() = lines.size

        operator fun get(index: Int): String =
            cache[index] ?: StringUtils.toLegacy(lines[index]).also { cache[index] = it }
    }

    private class Matcher(private val input: LegacyLines, val output: LegacyLines) {
        private val start = countCommon(limit = min(a = input.size, b = output.size)) { it to it }

        private val end = countCommon(limit = min(a = input.size, b = output.size) - start) {
            input.size - 1 - it to output.size - 1 - it
        }

        private val inputSize = input.size - start - end
        private val outputSize = output.size - start - end

        fun align(nodes: List<LoreNode>): Array<LoreNode?> {
            val aligned = arrayOfNulls<LoreNode>(output.size)

            for (index in 0 until start) {
                aligned[index] = nodes[index]
            }

            for (offset in 1..end) {
                aligned[output.size - offset] = nodes[input.size - offset]
            }

            alignMiddle(nodes, aligned)
            return aligned
        }

        private fun alignMiddle(nodes: List<LoreNode>, aligned: Array<LoreNode?>) {
            val lengths = commonLengths()
            var inputIndex = 0
            var outputIndex = 0

            while (inputIndex < inputSize && outputIndex < outputSize) {
                if (isSame(inputIndex, outputIndex)) {
                    aligned[start + outputIndex] = nodes[start + inputIndex]
                    inputIndex++
                    outputIndex++
                } else if (lengths[inputIndex + 1][outputIndex] >= lengths[inputIndex][outputIndex + 1]) {
                    inputIndex++
                } else {
                    outputIndex++
                }
            }
        }

        private fun commonLengths(): Array<IntArray> {
            val lengths = Array(inputSize + 1) { IntArray(outputSize + 1) }

            for (inputIndex in inputSize - 1 downTo 0) {
                for (outputIndex in outputSize - 1 downTo 0) {
                    lengths[inputIndex][outputIndex] = if (isSame(inputIndex, outputIndex)) {
                        lengths[inputIndex + 1][outputIndex + 1] + 1
                    } else {
                        max(a = lengths[inputIndex + 1][outputIndex], b = lengths[inputIndex][outputIndex + 1])
                    }
                }
            }

            return lengths
        }

        private fun isSame(inputIndex: Int, outputIndex: Int): Boolean =
            input[start + inputIndex] == output[start + outputIndex]

        private inline fun countCommon(limit: Int, indices: (Int) -> Pair<Int, Int>): Int {
            var count = 0

            while (count < limit) {
                val (inputIndex, outputIndex) = indices(count)
                if (input[inputIndex] != output[outputIndex]) break
                count++
            }

            return count
        }
    }
}
