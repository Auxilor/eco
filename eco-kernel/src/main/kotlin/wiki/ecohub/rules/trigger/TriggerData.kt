package wiki.ecohub.rules.trigger

import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.event.Event
import org.bukkit.event.entity.EntityDamageEvent
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import org.bukkit.util.Vector
import wiki.ecohub.core.stdlib.NamedValue
import wiki.ecohub.game.entity.getEquippedItem
import wiki.ecohub.game.item.HashedItem
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.EmptyProvidedHolder
import wiki.ecohub.rules.holder.GlobalDispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.getProvider
import java.util.Objects
import kotlin.jvm.internal.DefaultConstructorMarker

/**
 * A piece of data a trigger can provide.
 *
 * @property inheritsFrom The parameters that, if present, also provide this one.
 */
enum class TriggerParameter(
    vararg val inheritsFrom: TriggerParameter
) {
    /**
     * The player.
     */
    PLAYER,
    /**
     * The victim entity.
     */
    VICTIM,
    /**
     * The block.
     */
    BLOCK,
    /**
     * The Bukkit event.
     */
    EVENT,
    /**
     * The location, also provided by the victim or player.
     */
    LOCATION(VICTIM, PLAYER),
    /**
     * The projectile.
     */
    PROJECTILE,
    /**
     * The velocity, also provided by the player or victim.
     */
    VELOCITY(PLAYER, VICTIM),
    /**
     * The item, also provided by the player or victim.
     */
    ITEM(PLAYER, VICTIM),
    /**
     * The text.
     */
    TEXT,
    /**
     * The trigger value.
     */
    VALUE,
    /**
     * The alt trigger value.
     */
    ALT_VALUE
}

/**
 * These parameters, plus the ones they provide, such as the location of a player.
 */
internal fun Set<TriggerParameter>.withInherited(): Set<TriggerParameter> =
    this + TriggerParameter.entries.filter { parameter -> parameter.inheritsFrom.any { it in this } }

/**
 * The data a trigger is dispatched with.
 *
 * @property dispatcher The dispatcher.
 * @property player The player.
 * @property victim The victim.
 * @property block The block.
 * @property event The Bukkit event.
 * @property location The location, defaulting to the victim's or player's.
 * @property projectile The projectile.
 * @property velocity The velocity, defaulting to the player's or victim's.
 * @property item The item, defaulting to the player's or victim's main hand.
 * @property text The text.
 * @property value The trigger value.
 * @property altValue The alt trigger value.
 */
class TriggerData(
    val dispatcher: Dispatcher<*> = GlobalDispatcher,
    val player: Player? = null,
    val victim: LivingEntity? = null,
    val block: Block? = null,
    val event: Event? = null,
    val location: Location? = victim?.location ?: player?.location,
    val projectile: Projectile? = null,
    val velocity: Vector? = player?.velocity ?: victim?.velocity,
    val item: ItemStack? = player?.run { inventory.itemInMainHand } ?: victim?.getEquippedItem(EquipmentSlot.HAND),
    val text: String? = null,
    val value: Double = 1.0,
    val altValue: Double = 1.0
) {
    // The holders and dispatchers are automatically added when triggers are dispatched,
    // so they are not included in the constructor.
    /**
     * The holder whose effects are running, set when the trigger is dispatched.
     */
    var holder: ProvidedHolder = EmptyProvidedHolder
        internal set

    /*
    This is a bodge inherited from v3, but it's the only real way to do this.
    Essentially, the player can get messed up by mutators, and that causes
    placeholders to parse incorrectly when doing Config#get<x>FromExpression.

    It's really not very nice, but it's good enough. Just don't think about it.
     */
    /**
     * The player before any mutators ran, used to parse placeholders in expressions.
     */
    var originalPlayer: Player? = player
        internal set

    /*
    This is a patch that allows for more fluent TriggerData -> DispatchedTrigger
    conversions. Essentially, it passes a reference to the original trigger's
    placeholders so that when a DispatchedTrigger is created from a TriggerData,
    it can inherit the placeholders from the original trigger.
     */
    /** The placeholders of the trigger this data came from, or null when there is none. */
    internal var inheritedTriggerPlaceholders: Collection<NamedValue>? = null

    /**
     * The damage behind a trigger that doesn't provide its event, so that its damage type
     * can be filtered without other filters or effects being able to use the event.
     */
    var damageEvent: EntityDamageEvent? = null

    /**
     * Shorthand to get the item (if any) that is attached to the trigger / holder.
     */
    val foundItem: ItemStack?
        get() = holder.getProvider() ?: item

    // Computed on first use, as the holder is set after construction. A racing thread computes the same value.
    private var hashCode = 0

    // Written after hashCode, so a thread that sees it set also sees the hash.
    @Volatile
    private var isHashed = false

    private fun computeHashCode(): Int =
        Objects.hash(
            holder,
            player,
            victim,
            block,
            event,
            location,
            projectile,
            velocity,
            item?.let { HashedItem.from(it) },
            text,
            value,
            altValue
        )

    /**
     * Turn into a dispatched trigger for a new [dispatcher].
     */
    fun dispatch(dispatcher: Dispatcher<*>) = DispatchedTrigger(
        dispatcher,
        TriggerBlank,
        this
    ).apply {
        addPlaceholders(inheritedTriggerPlaceholders.orEmpty())
    }

    /**
     * Copy this [TriggerData], optionally overriding some values.
     */
    fun copy(
        dispatcher: Dispatcher<*> = this.dispatcher,
        player: Player? = this.player,
        victim: LivingEntity? = this.victim,
        block: Block? = this.block,
        event: Event? = this.event,
        location: Location? = this.location,
        projectile: Projectile? = this.projectile,
        velocity: Vector? = this.velocity,
        item: ItemStack? = this.item,
        text: String? = this.text,
        value: Double = this.value,
        altValue: Double = this.altValue
    ): TriggerData {
        val copy = TriggerData(
            dispatcher,
            player,
            victim,
            block,
            event,
            location,
            projectile,
            velocity,
            item,
            text,
            value,
            altValue
        )

        copy.holder = this.holder
        copy.originalPlayer = this.originalPlayer
        copy.inheritedTriggerPlaceholders = this.inheritedTriggerPlaceholders
        copy.damageEvent = this.damageEvent

        return copy
    }

    override fun hashCode(): Int {
        if (!isHashed) {
            hashCode = computeHashCode()
            isHashed = true
        }

        return hashCode
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TriggerData) return false
        if (other.hashCode() != this.hashCode()) return false

        return holder == other.holder
                && player == other.player
                && victim == other.victim
                && block == other.block
                && event == other.event
                && location == other.location
                && projectile == other.projectile
                && velocity == other.velocity
                && text == other.text
                && value == other.value
                && altValue == other.altValue
    }

    /*
    Everything below this line is *horrible*, but it's the only way to make trigger data
    work nicely with previous versions, when TriggerData was a data class.

    All of this stuff is mangling with how kotlin compiles data classes for the JVM,
    and it's really not pretty.

    DO NOT UNDER ANY CIRCUMSTANCES change or remove this code in any way!
     */

    /**
     * Binary compatibility constructor from when this was a data class. Do not use.
     */
    @Suppress("UNUSED_PARAMETER")
    @Deprecated(
        "This is internal! Do not use!",
        ReplaceWith("TriggerData()"),
        DeprecationLevel.ERROR
    )
    constructor(
        holder: ProvidedHolder?,
        player: Player?,
        victim: LivingEntity?,
        block: Block?,
        event: Event?,
        location: Location?,
        projectile: Projectile?,
        velocity: Vector?,
        item: ItemStack?,
        text: String?,
        value: Double,
        altValue: Double,
        originalPlayer: Player?,
        internal1: Int,
        internal2: DefaultConstructorMarker?
    ) : this(
        GlobalDispatcher,
        player,
        victim,
        block,
        event,
        location,
        projectile,
        velocity,
        item,
        text,
        value,
        altValue
    ) {
        this.holder = holder ?: EmptyProvidedHolder
        this.originalPlayer = originalPlayer
    }

    /**
     * Binary compatibility constructor from when this was a data class. Do not use.
     */
    @Suppress("UNUSED_PARAMETER")
    @Deprecated(
        "This is internal! Do not use!",
        ReplaceWith("TriggerData()"),
        DeprecationLevel.ERROR
    )
    constructor(
        holder: ProvidedHolder?,
        dispatcher: Dispatcher<*>?,
        player: Player?,
        victim: LivingEntity?,
        block: Block?,
        event: Event?,
        location: Location?,
        projectile: Projectile?,
        velocity: Vector?,
        item: ItemStack?,
        text: String?,
        value: Double,
        altValue: Double,
        originalPlayer: Player?,
        internal1: Int,
        internal2: DefaultConstructorMarker?
    ) : this(
        dispatcher ?: GlobalDispatcher,
        player,
        victim,
        block,
        event,
        location,
        projectile,
        velocity,
        item,
        text,
        value,
        altValue
    ) {
        this.holder = holder ?: EmptyProvidedHolder
        this.originalPlayer = originalPlayer
    }
}
