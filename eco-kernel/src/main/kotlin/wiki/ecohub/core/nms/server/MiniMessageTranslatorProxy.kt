package wiki.ecohub.core.nms.server

/**
 * Proxy for translating MiniMessage text.
 */
interface MiniMessageTranslatorProxy {
    /**
     * Translate the MiniMessage tags in a message to legacy formatting.
     *
     * @param message The message.
     * @return The translated message.
     */
    fun format(message: String): String
}
