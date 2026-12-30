@file:JvmName("PlayerUtilsExtensions")

package wiki.ecohub.game.entity.player

import net.kyori.adventure.audience.Audience
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.command.CommandSender
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.entity.Tameable
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.util.Vector
import wiki.ecohub.core.Eco
import wiki.ecohub.core.platform.NamespacedKeyUtils
import wiki.ecohub.core.platform.Platform
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.data.profile.PlayerProfile
import wiki.ecohub.game.entity.player.PlayerUtils.saveHealth
import wiki.ecohub.provider.protection.ExternalAnticheatService
import wiki.ecohub.ui.text.SpigotAudience
import java.util.function.Consumer

/**
 * Utilities / API methods for players.
 */
object PlayerUtils {
    /**
     * The data key for saved player names.
     */
    private val PLAYER_NAME_KEY = PersistentDataKey(
        NamespacedKeyUtils.createEcoKey("player_name"),
        PersistentDataKeyType.STRING,
        "Unknown Player"
    )

    /**
     * The data key for saved player display names.
     */
    private val PLAYER_DISPLAY_NAME_KEY = PersistentDataKey(
        NamespacedKeyUtils.createEcoKey("player_display_name"),
        PersistentDataKeyType.STRING,
        "Unknown Player"
    )

    /**
     * The data key for saved player health.
     */
    private val PLAYER_HEALTH_KEY = PersistentDataKey(
        NamespacedKeyUtils.createEcoKey("player_health"),
        PersistentDataKeyType.DOUBLE,
        20.0
    )

    /**
     * Get the audience from a player.
     *
     * @param player The player.
     * @return The audience, or an empty audience if one could not be created.
     */
    @JvmStatic
    fun getAudience(player: Player): Audience {
        val adventure = Eco.get().getAdventure()
        val bukkitPlayer = player

        if (Platform.current.isPaper) {
            return bukkitPlayer as? Audience ?: Audience.empty()
        }

        return if (adventure == null) {
            SpigotAudience(sender = bukkitPlayer, fallback = Audience.empty())
        } else {
            SpigotAudience(sender = bukkitPlayer, fallback = adventure.player(bukkitPlayer))
        }
    }

    /**
     * Get the audience from a command sender.
     *
     * @param sender The command sender.
     * @return The audience, or an empty audience if one could not be created.
     */
    @JvmStatic
    fun getAudience(sender: CommandSender): Audience {
        val adventure = Eco.get().getAdventure()

        if (Platform.current.isPaper) {
            return sender as? Audience ?: Audience.empty()
        }

        return if (adventure == null) {
            SpigotAudience(sender, Audience.empty())
        } else {
            SpigotAudience(sender, adventure.sender(sender))
        }
    }

    /**
     * Register the data keys that eco itself stores on player profiles.
     *
     * Keys register when they are constructed, which for these keys means the first time this
     * class is used - too late for anything that reads the key registry at startup, such as
     * profile migration. Calling this on enable brings that forward to a known point.
     *
     * Registering a key twice is a no-op, so this is safe to call more than once.
     */
    @JvmStatic
    fun registerDataKeys() {
        Eco.get().apply {
            registerPersistentKey(PLAYER_NAME_KEY)
            registerPersistentKey(PLAYER_DISPLAY_NAME_KEY)
            registerPersistentKey(PLAYER_HEALTH_KEY)
        }
    }

    /**
     * Get saved display name for an offline player.
     *
     * If the player is online then the saved value is refreshed first.
     *
     * Implementation notes:
     * - `return player.name ?: PLAYER_DISPLAY_NAME_KEY.defaultValue`: Bukkit has no name for a player it has never seen, e.g. a profile migrated in from
     *   another server, so the key's default stands in rather than a null name.
     *
     * @param player The player.
     * @return The saved display name, falling back to the player's name if none has been saved.
     */
    @JvmStatic
    fun getSavedDisplayName(player: OfflinePlayer): String {
        if (player is Player) {
            updateSavedDisplayName(player)
        }

        val saved = PlayerProfile.load(player.uniqueId).read(PLAYER_DISPLAY_NAME_KEY)

        if (saved == PLAYER_DISPLAY_NAME_KEY.defaultValue) {
            return player.name ?: PLAYER_DISPLAY_NAME_KEY.defaultValue
        }

        return saved
    }

    /**
     * Update the saved display name for a player.
     *
     * @param player The player.
     */
    @JvmStatic
    fun updateSavedDisplayName(player: Player) {
        PlayerProfile.load(player.uniqueId).write(PLAYER_DISPLAY_NAME_KEY, player.displayName)
    }

    /**
     * Get the saved name for an offline player.
     *
     * If the player is online then the saved value is refreshed first.
     *
     * Implementation notes:
     * - `return player.name ?: PLAYER_NAME_KEY.defaultValue`: Bukkit has no name for a player it has never seen, e.g. a profile migrated in from
     *   another server, so the key's default stands in rather than a null name.
     *
     * @param player The player.
     * @return The saved name, falling back to the player's name if none has been saved.
     */
    @JvmStatic
    fun getSavedName(player: OfflinePlayer): String {
        if (player is Player) {
            updateSavedName(player)
        }

        val saved = PlayerProfile.load(player.uniqueId).read(PLAYER_NAME_KEY)

        if (saved == PLAYER_NAME_KEY.defaultValue) {
            return player.name ?: PLAYER_NAME_KEY.defaultValue
        }

        return saved
    }

    /**
     * Update the saved name for a player.
     *
     * @param player The player.
     */
    @JvmStatic
    fun updateSavedName(player: Player) {
        PlayerProfile.load(player.uniqueId).write(PLAYER_NAME_KEY, player.name)
    }

    /**
     * Get the saved health for an offline player.
     *
     * The saved value is only updated by [saveHealth], so it may be stale for an
     * online player.
     *
     * @param player The player.
     * @return The saved health in half-hearts, or 20.0 if none has been saved.
     */
    @JvmStatic
    fun getSavedHealth(player: OfflinePlayer): Double = PlayerProfile.load(player.uniqueId).read(PLAYER_HEALTH_KEY)

    /**
     * Update the saved health for a player.
     *
     * @param player The player.
     */
    @JvmStatic
    fun saveHealth(player: Player) {
        PlayerProfile.load(player.uniqueId).write(PLAYER_HEALTH_KEY, player.health)
    }

    /**
     * Run something with the player exempted from anticheats.
     *
     * The player is exempted through the [ExternalAnticheatService] for the duration of the action,
     * and is unexempted afterwards even if the action throws.
     *
     * @param player The player.
     * @param action The action, which is passed the player.
     */
    @JvmStatic
    fun runExempted(
        player: Player,
        action: Consumer<Player>
    ) {
        try {
            ExternalAnticheatService.exemptPlayer(player)
            action.accept(player)
        } finally {
            ExternalAnticheatService.unexemptPlayer(player)
        }
    }

    /**
     * Run something with the player exempted from anticheats.
     *
     * The player is exempted through the [ExternalAnticheatService] for the duration of the action,
     * and is unexempted afterwards even if the action throws.
     *
     * @param player The player.
     * @param action The action.
     */
    @JvmStatic
    fun runExempted(
        player: Player,
        action: Runnable
    ) {
        try {
            ExternalAnticheatService.exemptPlayer(player)
            action.run()
        } finally {
            ExternalAnticheatService.unexemptPlayer(player)
        }
    }

    /**
     * Try an entity as a player.
     *
     * Resolves the entity itself if it is a [Player], the shooter of a [Projectile],
     * or the owner of a [Tameable].
     *
     * @param entity The entity, may be null.
     * @return The player, or null if no player could be found.
     */
    @JvmStatic
    fun tryAsPlayer(entity: Entity?): Player? {
        return when (entity) {
            is Player -> entity
            is Projectile -> entity.shooter as? Player
            is Tameable -> entity.owner?.let { Bukkit.getServer().getPlayer(it.uniqueId) }
            else -> null
        }
    }

    /**
     * Gives the player the amount of experience specified.
     *
     * @param player       The player.
     * @param amount       The amount of experience points to give.
     * @param applyMending If items enchanted with Mending should be repaired first, with the same
     *                     behaviour as picking up experience orbs.
     */
    @JvmStatic
    fun giveExpAndApplyMending(player: Player, amount: Int, applyMending: Boolean) {
        Eco.get().giveExpAndApplyMending(player, amount, applyMending)
    }

    /**
     * Run the vanilla use of a held item against a block face, skipping the clicked block's own use.
     *
     * Placements fire the usual BlockPlaceEvent.
     *
     * @param player          The player.
     * @param hand            The hand holding the item.
     * @param block           The clicked block.
     * @param face            The clicked face.
     * @param clickedPosition The clicked position relative to the block, or null for the face centre.
     * @return If the item use did something.
     */
    @JvmStatic
    fun useItemOn(
        player: Player,
        hand: EquipmentSlot,
        block: Block,
        face: BlockFace,
        clickedPosition: Vector?
    ): Boolean = Eco.get().useItemOn(player, hand, block, face, clickedPosition)
}
