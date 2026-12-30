package wiki.ecohub.modules.datapack.handle

import wiki.ecohub.modules.datapack.registry.Datapacks

/**
 * Contributes bootstrap-only datapack content.
 *
 * Bootstrap-only content (biomes, dimensions, enchantments, damage types, and
 * everything else outside the small reloadable set) resolves once at server
 * start, so eco owns the timing. Register a contributor with
 * [Datapacks.register]
 * and eco will invoke it whenever the pack needs rebuilding.
 *
 * **Contributors must be idempotent, side-effect-free and cheap.**
 * They are invoked more than once per server lifetime: on registration, and
 * again on every reload of the owning plugin.
 */
fun interface DatapackContributor {
    /**
     * Add this contributor's entries to the draft.
     *
     * @param draft The draft.
     */
    fun contribute(draft: DatapackDraft)
}
