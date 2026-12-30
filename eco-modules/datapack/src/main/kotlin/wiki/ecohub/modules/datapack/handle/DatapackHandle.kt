package wiki.ecohub.modules.datapack.handle

import java.util.function.Consumer

/**
 * A single plugin's datapack.
 *
 * Each plugin owns exactly one pack, written to
 * `<world container>/<level-name>/datapacks/eco_<plugin id>/`. One pack
 * per plugin means no file-level conflicts between plugins, and one plugin's
 * bad pack cannot corrupt another's.
 */
interface DatapackHandle {
    /**
     * Build and publish the pack.
     *
     * The whole pack is rebuilt from the draft: entries not added by the
     * builder are removed. The write is atomic. If any entry fails validation,
     * nothing is written and the live pack is left untouched.
     *
     * This never throws on bad content.
     *
     * @param builder Populates the draft.
     * @return The outcome.
     */
    fun apply(builder: Consumer<DatapackDraft>): InstallResult

    /**
     * Remove the whole pack.
     *
     * **This can corrupt worlds.** Removing bootstrap-only
     * content that a world has already generated with leaves chunks
     * referencing a biome or dimension ID that no longer resolves, and those
     * chunks will fail to load.
     *
     * Committed entries, i.e. those that have been part of an enabled pack on
     * a loaded world, are logged before they go, but removal is never refused.
     * The same content can be dropped by a config edit and a rebuild, so
     * refusing here would only move the problem somewhere quieter.
     *
     * @return The outcome.
     */
    fun remove(): InstallResult

    /**
     * If this plugin has written bootstrap-only content that is not yet live.
     *
     * @return If a restart is pending for this plugin.
     */
    fun restartPending(): Boolean
}
