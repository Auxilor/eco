package wiki.ecohub.internal.spigot.proxy.v1_21_8

import net.kyori.adventure.text.minimessage.MiniMessage
import wiki.ecohub.core.nms.server.MiniMessageTranslatorProxy
import wiki.ecohub.ui.display.Display
import wiki.ecohub.ui.text.toLegacy

/**
 * This version's [MiniMessageTranslatorProxy], converting MiniMessage to legacy text.
 *
 * Keeps the display prefix, and falls back to the input if it fails to parse.
 */
class MiniMessageTranslator : MiniMessageTranslatorProxy {
    @Suppress("DEPRECATION")
    override fun format(message: String): String {
        var mut = message

        val startsWithPrefix = mut.startsWith(Display.PREFIX)
        if (startsWithPrefix) {
            mut = mut.substring(2)
        }

        mut = mut.replace(oldChar = '§', newChar = '&')

        val miniMessage = runCatching {
            MiniMessage.miniMessage().deserialize(
                mut
            ).toLegacy()
        }.getOrNull() ?: mut

        mut = if (startsWithPrefix) {
            Display.PREFIX + miniMessage
        } else {
            miniMessage
        }

        return mut
    }
}
