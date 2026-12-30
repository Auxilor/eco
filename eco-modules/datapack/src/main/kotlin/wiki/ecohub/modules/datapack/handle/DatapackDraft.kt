package wiki.ecohub.modules.datapack.handle

import org.bukkit.NamespacedKey

/**
 * Accumulates the entries that make up a datapack, before it is published.
 *
 * Content is opaque: the datapack layer never parses, models or understands
 * datapack schemas beyond checking that they can be decoded by the server. It
 * is the plugin's job to emit content that is correct for the running version.
 */
interface DatapackDraft {
    /**
     * Add a text entry, e.g. JSON or mcfunction source.
     *
     * JSON entries are canonicalised before writing, so whitespace and key
     * order do not affect whether the pack is considered changed.
     *
     * @param registry The directory under `data/<namespace>/`, for
     *                 example `worldgen/biome` or `recipe`.
     * @param id       The entry ID.
     * @param content  The file content.
     * @return This, for chaining.
     */
    fun put(
        registry: String,
        id: NamespacedKey,
        content: String
    ): DatapackDraft

    /**
     * Add a binary entry, e.g. an `.nbt` structure.
     *
     * Binary entries are written as given and compared as given: no
     * canonicalisation is possible.
     *
     * @param registry The directory under `data/<namespace>/`.
     * @param id       The entry ID.
     * @param content  The file content.
     * @return This, for chaining.
     */
    fun put(
        registry: String,
        id: NamespacedKey,
        content: ByteArray
    ): DatapackDraft
}
