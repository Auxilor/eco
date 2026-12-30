package wiki.ecohub.modules.effectssystem.external.tab

import me.neznamy.tab.api.TabAPI

/**
 * The API of TAB, or null while TAB is not running.
 *
 * TAB stays enabled without an API when it does not support the server version.
 */
internal fun tabApiOrNull(): TabAPI? =
    try {
        TabAPI.getInstance()
    } catch (_: IllegalStateException) {
        null
    }
