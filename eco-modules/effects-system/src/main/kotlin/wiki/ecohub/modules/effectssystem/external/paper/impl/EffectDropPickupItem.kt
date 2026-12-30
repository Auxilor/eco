@file:Suppress("DEPRECATION")

package wiki.ecohub.modules.effectssystem.external.paper.impl

import org.bukkit.ChatColor
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerAttemptPickupItemEvent
import org.bukkit.scoreboard.Team
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.arguments
import wiki.ecohub.core.platform.setPluginMetadata
import wiki.ecohub.core.plugin.startup.FoliaSupport
import wiki.ecohub.game.entity.player.TeamUtils
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.item.Items
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.chain.ChainExecutors
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Effect `drop_pickup_item`.
 *
 * Drops a custom item at the trigger location that executes a set of effects when a player picks it up.
 * Reads `item`, `effects`, `glow-color` and `run-type`.
 */
object EffectDropPickupItem : Effect<Chain?>("drop_pickup_item") {
    override val description = "Drops a custom item at the trigger location that executes a set of effects when a player picks it up."
    override val categories = setOf("inventory")

    private const val META_KEY = "libreforge:pickup_item"

    override val parameters = setOf(
        TriggerParameter.LOCATION,
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "item",
            message = "You must specify the item to drop!",
            description = "The item to drop at the trigger location.",
            type = ArgType.ITEM
        )
        require(
            name = "effects",
            message = "You must specify the effects to run on pickup!",
            description = "The effects to run when a player picks up the dropped item.",
            type = ArgType.EFFECT_LIST
        )
        optional(
            "glow-color",
            description = "The ChatColor name to make the dropped item glow with (e.g. RED, GOLD).",
            type = ArgType.STRING
        )
        optional(
            "run-type",
            description = "The chain executor type to use for the pickup effects.",
            type = ArgType.STRING
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: Chain?): Boolean {
        val location = data.location ?: return false
        val world = location.world ?: return false
        val player = data.player ?: return false
        val chain = compileData ?: return false

        val glowColor = config.getStringOrNull("glow-color")
            ?.let { runCatching { ChatColor.valueOf(it.uppercase()) }.getOrNull() }
            ?.takeUnless { FoliaSupport.isUnsupported("drop_pickup_item glow-color") }

        val itemStack = Items.lookup(config.getString("item")).getItem()

        val item = world.dropItemNaturally(location, itemStack)

        val meta = Meta(
            chain,
            data.dispatch(player.toDispatcher()),
            glowColor?.let { TeamUtils.fromChatColor(it) }
        )

        item.setPluginMetadata(META_KEY, meta)

        if (glowColor != null) {
            val team = TeamUtils.fromChatColor(glowColor)
            team.addEntry(item.uniqueId.toString())
            item.isGlowing = true
        }

        return true
    }

    /**
     * Runs the stored effects when a player picks up a dropped item, then removes the item.
     *
     * @param event The event.
     */
    @EventHandler
    fun onPickup(event: PlayerAttemptPickupItemEvent) {
        val item = event.item

        if (!item.hasMetadata(META_KEY)) {
            return
        }

        val meta = item.getMetadata(META_KEY).firstOrNull()?.value() as? Meta ?: return

        event.isCancelled = true
        item.remove()

        meta.chain.trigger(meta.trigger)
        meta.team?.removeEntry(item.uniqueId.toString())
    }

    override fun makeCompileData(config: Config, context: ViolationContext): Chain? {
        return Effects.compileChain(
            config.getSubsections("effects"),
            ChainExecutors.getByID(config.getStringOrNull("run-type")),
            context.with("drop_pickup_entity effects")
        )
    }

    private data class Meta(
        val chain: Chain,
        val trigger: DispatchedTrigger,
        val team: Team?
    )
}
