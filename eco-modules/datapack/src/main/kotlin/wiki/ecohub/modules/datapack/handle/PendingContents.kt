package wiki.ecohub.modules.datapack.handle

import wiki.ecohub.core.nms.PendingContent

/**
 * Splits a draft into the elements and tags it writes.
 *
 * One implementation, so that the publish path and the tests agree on what a draft
 * contributes rather than each deciding for itself.
 *
 * @param entries The entries the publish writes.
 * @return The pending content.
 */
fun pendingContentOf(entries: Collection<DatapackEntry>): PendingContent {
    val elements = mutableMapOf<String, MutableSet<String>>()
    val tags = mutableMapOf<String, MutableSet<String>>()

    for (entry in entries) {
        val registry = entry.registry.trim('/').lowercase()

        if (registry.startsWith("tags/")) {
            tags.getOrPut(registry.removePrefix("tags/")) { mutableSetOf() }.add(entry.referenceId)
        } else {
            elements.getOrPut(registry) { mutableSetOf() }.add(entry.referenceId)
        }
    }

    return PendingContent(elements, tags)
}
