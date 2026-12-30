@file:Suppress("UNCHECKED_CAST")

package wiki.ecohub.config

import java.io.InputStream
import java.io.Reader

/** @see Configs.fromStream */
fun InputStream?.readConfig() = Configs.fromStream(this)

/**
 * Read the whole reader into a string, one line at a time, and close it.
 *
 * Every line, including the last, ends with a newline.
 *
 * @return The contents.
 */
fun Reader.readToString(): String {
    val builder = StringBuilder()

    forEachLine { line -> builder.append(line).append('\n') }

    return builder.toString()
}
