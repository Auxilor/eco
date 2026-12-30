package wiki.ecohub.modules.menus.slot

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.core.platform.dispatchCommand
import wiki.ecohub.core.platform.dispatchConsoleCommand
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.game.item.Items
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderManager
import wiki.ecohub.ui.text.StringUtils
import java.time.Duration
import java.util.Collections
import java.util.Locale

/**
 * A slot loaded in from config.
 *
 * @constructor Create a new config slot.
 * @param config The config.
 */
open class ConfigSlot(
    /**
     * The config of the slot.
     */
    private val config: Config
) : CustomSlot() {
    /**
     * Cached handlers, for performance.
     */
    // Only touched while the slot is built in init, then read through captured lists.
    private val handlers: MutableMap<String, List<CommandToDispatch>> = Collections.synchronizedMap(mutableMapOf())

    /**
     * Items for lookups with placeholders, by resolved lookup, as a player head lookup is expensive.
     */
    private val resolvedItems = EcoCache.builder<String, ItemStack>()
        .expireAfterAccess(Duration.ofMinutes(10))
        .build { lookup -> Items.lookup(lookup).getItem() }

    init {
        val itemLookup = config.getString("item")
        val staticItem = if (PlaceholderManager.findPlaceholdersIn(itemLookup).isEmpty()) {
            Items.lookup(itemLookup).getItem()
        } else {
            null
        }

        val builder = Slot.builder { player, _ ->
            val item = staticItem
                ?: checkNotNull(resolvedItems[PlaceholderManager.translatePlaceholders(itemLookup, PlaceholderContext(player))])

            if (!config.has("name") && !config.has("lore")) {
                item
            } else {
                val fast = FastItemStack.wrap(item.clone())
                config.getStringOrNull("name")?.let {
                    fast.setDisplayName(StringUtils.format(it, player, StringUtils.FormatOption.WITH_PLACEHOLDERS))
                }
                if (config.has("lore")) {
                    val newLore = fast.getLore().toMutableList()
                    newLore.addAll(
                        StringUtils.formatList(
                            config.getStrings("lore"),
                            player,
                            StringUtils.FormatOption.WITH_PLACEHOLDERS
                        )
                    )
                    fast.setLore(newLore)
                }
                fast.unwrap()
            }
        }

        for (clickType in ClickType.entries) {
            builder.onClick(
                clickType,
                dispatchCommandHandler(
                    clickType.name.lowercase(Locale.ROOT)
                        .replace(oldValue = "_", newValue = "-")
                        + "-click"
                )
            )
        }

        init(builder.build())
    }

    /**
     * Create a slot handler for dispatching commands.
     *
     * @param configKey The config key.
     * @return The handler.
     */
    private fun dispatchCommandHandler(configKey: String): SlotHandler {
        if (!handlers.containsKey(configKey)) {
            val commands = mutableListOf<CommandToDispatch>()

            for (command in config.getStrings(configKey)) {
                if (command.startsWith("console:")) {
                    commands.add(
                        CommandToDispatch(
                            StringUtils.removePrefix(string = command, prefix = "console:"),
                            true
                        )
                    )
                } else {
                    commands.add(
                        CommandToDispatch(
                            command,
                            false
                        )
                    )
                }
            }

            handlers[configKey] = commands
        }

        val toDispatch = handlers.getValue(configKey)

        return SlotHandler { event, _, _ ->
            val player = event.whoClicked as Player

            for (dispatch in toDispatch) {
                dispatch.dispatch(player)
            }
        }
    }

    /**
     * Signifies a command to dispatch.
     *
     * @property command The command.
     * @property console If the command should be run as console.
     */
    private data class CommandToDispatch(
        val command: String,
        val console: Boolean
    ) {
        /**
         * Dispatch command.
         *
         * A GUI click handler runs on the clicking player's region on Folia. Console
         * dispatch belongs on the global region, so it can only run inline off Folia,
         * where there is no such thing as a region and every check below is a no-op;
         * on Folia it is always scheduled, because a click handler is never already
         * running on the global region thread. Player dispatch belongs on the player's
         * own region, which is where the click handler is already running, so the
         * ownership check lets it stay inline there too, with scheduling kept only as
         * a defensive fallback.
         *
         * @param player The player.
         */
        fun dispatch(player: Player) {
            val commandToRun = command.replace(oldValue = "%player%", newValue = player.name)

            if (console) {
                if (!Platform.current.isFolia) {
                    Bukkit.getServer().dispatchConsoleCommand(commandToRun)
                } else {
                    Eco.get().getEcoPlugin().scheduler.global().run {
                        Bukkit.getServer().dispatchConsoleCommand(commandToRun)
                    }
                }
            } else {
                if (Eco.get().isOwnedByCurrentRegion(player)) {
                    player.dispatchCommand(commandToRun)
                } else {
                    Eco.get().getEcoPlugin().scheduler.onEntity(player).run {
                        player.dispatchCommand(commandToRun)
                    }
                }
            }
        }
    }
}
