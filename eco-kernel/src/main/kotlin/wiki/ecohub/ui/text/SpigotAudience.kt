package wiki.ecohub.ui.text

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.audience.ForwardingAudience
import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.chat.ChatType
import net.kyori.adventure.chat.SignedMessage
import net.kyori.adventure.inventory.Book
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer
import net.kyori.adventure.title.Title
import net.kyori.adventure.title.TitlePart
import net.md_5.bungee.api.ChatMessageType
import net.md_5.bungee.api.chat.BaseComponent
import net.md_5.bungee.chat.ComponentSerializer
import org.bukkit.Material
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.BookMeta
import wiki.ecohub.ui.display.bossbar.SpigotBossBars
import java.time.Duration

private const val MILLIS_PER_TICK = 50

/** The longest title that Spigot accepts for a book. */
private const val MAX_BOOK_TITLE = 32

/**
 * An audience for Spigot, where chat messages, action bars, titles, boss bars and books go
 * through Spigot's own API.
 *
 * adventure-platform-bukkit cannot send any of them on current Spigot versions: chat messages never
 * arrive, the action bar is sent empty, which disconnects the player, and titles and boss bars need
 * an Adventure 4 method that Adventure 5 removed, and books never open. Everything else is forwarded to the
 * adventure-platform audience.
 *
 * @param sender   The command sender.
 * @param fallback The audience everything not sent through Spigot goes to.
 */
class SpigotAudience(
    private val sender: CommandSender,
    private val fallback: Audience
) : ForwardingAudience.Single {
    override fun audience(): Audience = fallback

    override fun sendMessage(message: Component) {
        sender.spigot().sendMessage(toBungee(message))
    }

    override fun sendMessage(message: Component, boundChatType: ChatType.Bound) {
        sendMessage(message)
    }

    /**
     * Send a signed message as its content alone, since Spigot's chat API has no sender or
     * signature.
     *
     * @param signedMessage The signed message.
     * @param boundChatType The chat type.
     */
    override fun sendMessage(signedMessage: SignedMessage, boundChatType: ChatType.Bound) {
        sendMessage(signedMessage.unsignedContent() ?: Component.text(signedMessage.message()))
    }

    override fun sendActionBar(message: Component) {
        if (sender is Player) {
            sender.spigot().sendMessage(ChatMessageType.ACTION_BAR, toBungee(message))
        }
    }

    override fun showTitle(title: Title) {
        sendTitle(title = title.title().toLegacy(), subtitle = title.subtitle().toLegacy(), times = title.times())
    }

    override fun <T : Any> sendTitlePart(part: TitlePart<T>, value: T) {
        when (part) {
            TitlePart.TITLE -> sendTitle(title = (value as Component).toLegacy())
            TitlePart.SUBTITLE -> sendTitle(subtitle = (value as Component).toLegacy())
            TitlePart.TIMES -> sendTitle(times = value as Title.Times)
            else -> super.sendTitlePart(part, value)
        }
    }

    override fun showBossBar(bar: BossBar) {
        if (sender is Player) {
            SpigotBossBars.show(sender, bar)
        }
    }

    override fun hideBossBar(bar: BossBar) {
        if (sender is Player) {
            SpigotBossBars.hide(sender, bar)
        }
    }

    override fun openBook(book: Book) {
        if (sender is Player) {
            sender.openBook(book.toItem())
        }
    }

    /**
     * Send the given parts of a title, leaving the others as the client has them.
     */
    @Suppress("DEPRECATION")
    private fun sendTitle(title: String? = null, subtitle: String? = null, times: Title.Times? = null) {
        if (sender is Player) {
            sender.sendTitle(
                title,
                subtitle,
                times?.fadeIn().toTicks(),
                times?.stay().toTicks(),
                times?.fadeOut().toTicks()
            )
        }
    }

    private companion object {
        /**
         * The client keeps the time it has when it is sent a negative one.
         */
        const val UNCHANGED_TICKS = -1

        /**
         * Convert a title time to ticks.
         *
         * @return The ticks, or [UNCHANGED_TICKS] if there is no time.
         */
        fun Duration?.toTicks(): Int = this?.let { (it.toMillis() / MILLIS_PER_TICK).toInt() } ?: UNCHANGED_TICKS
    }
}

private fun toBungee(component: Component): BaseComponent =
    ComponentSerializer.deserialize(GsonComponentSerializer.gson().serialize(component))

private fun Book.toItem(): ItemStack {
    val item = ItemStack(Material.WRITTEN_BOOK)
    val meta = item.itemMeta as BookMeta

    meta.title = title().toLegacy().take(MAX_BOOK_TITLE)
    meta.author = author().toLegacy()
    meta.spigot().setPages(pages().map { page -> arrayOf(toBungee(page)) })
    item.itemMeta = meta

    return item
}
