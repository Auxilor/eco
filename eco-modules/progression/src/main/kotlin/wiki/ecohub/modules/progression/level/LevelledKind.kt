package wiki.ecohub.modules.progression.level

import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.core.registry.Registrable
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.provider.protection.ExternalAFKService
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.counter.Accumulator
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.effect.MultiMultiplierEffect
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.updateEffects
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import wiki.ecohub.rules.trigger.Triggers

/**
 * A plugin's level-up event for one of its levelled things, such as a job or a pet.
 *
 * @param T The levelled thing.
 */
interface LevelUpEvent<T : Any> {
    /** What levelled up. */
    val levelled: T

    /** The level reached. */
    val newLevel: Int
}

/**
 * A plugin's XP gain event for one of its levelled things, such as a job or a pet.
 *
 * @param T The levelled thing.
 */
interface XpGainEvent<T : Any> {
    /** What the XP is for. */
    val levelled: T

    /** The XP gained, which listeners may change. */
    var xp: Double
}

/**
 * A kind of thing players level up in, such as EcoJobs' jobs or EcoPets' pets, and the effects
 * system types every such kind has, named after [name] and [levelWord]:
 *
 * - `has_<name>_<levelWord>`: the player's level in one is at least a given level.
 * - `<levelWord>_up_<name>`: the player levelled up in one.
 * - `gain_<name>_<xpWord>`: the player gained XP in one, its ID as the trigger's text.
 * - `give_<name>_<xpWord>`: give the player XP in one.
 * - `<name>_<xpWord>_multiplier`: multiply XP gained in some or all of them.
 *
 * The plugin's level-up and XP gain events implement [LevelUpEvent] and [XpGainEvent].
 *
 * @param T The levelled thing.
 * @property name The singular name, such as `job`.
 * @param plural The plural name, such as `jobs`, used by the XP multiplier.
 * @param levelUpEvent The plugin's level-up event.
 * @param xpGainEvent The plugin's XP gain event.
 * @param levelWord What a level is called, such as `level` or `tier`: in the type IDs, in the
 * level argument of `has_<name>_<levelWord>`, and as the placeholder level-up effects get.
 * @param exactXp If `give_<name>_<xpWord>` takes an `exact` option, giving XP through [giveExactXp].
 * @param xpWord What XP is called, such as `xp` or `count`, in the type IDs.
 * @param oldIds Earlier IDs of these types, which still resolve to them, by current ID.
 */
abstract class LevelledKind<T : Registrable>(
    val name: String,
    private val plural: String,
    private val levelUpEvent: Class<out PlayerEvent>,
    private val xpGainEvent: Class<out PlayerEvent>,
    private val levelWord: String = "level",
    private val exactXp: Boolean = false,
    private val xpWord: String = "xp",
    private val oldIds: Map<String, Set<String>> = emptyMap()
) {
    /** The levelled thing with [id], or null if there is none. */
    abstract fun get(id: String): T?

    /** Every levelled thing. */
    abstract fun all(): Collection<T>

    /** The player's level in [levelled]. */
    abstract fun levelOf(player: Player, levelled: T): Int

    /** Give the player XP in [levelled], as `give_<name>_xp` does. */
    abstract fun giveXp(player: Player, levelled: T, amount: Double)

    /** Give the player exactly this much XP, bypassing multipliers, as `give_<name>_xp` with `exact` does. */
    open fun giveExactXp(player: Player, levelled: T, amount: Double) {
        giveXp(player, levelled, amount)
    }

    /** `has_<name>_<levelWord>`. */
    val hasLevelCondition: Condition<NoCompileData> = HasLevel()

    /** `<levelWord>_up_<name>`. */
    val levelUpTrigger: Trigger = LevelledTrigger(
        id = "${levelWord}_up_$name",
        value = "The $levelWord reached.",
        aliases = oldIds["${levelWord}_up_$name"].orEmpty()
    )

    /** `gain_<name>_xp`. */
    val gainXpTrigger: Trigger = LevelledTrigger(
        id = "gain_${name}_$xpWord",
        value = "The $xpWord gained.",
        text = "The ID of the $name the $xpWord is for.",
        aliases = oldIds["gain_${name}_$xpWord"].orEmpty()
    )

    private val giveXpEffect: Effect<NoCompileData> = GiveXp()

    private val xpMultiplierEffect = XpMultiplier()

    /**
     * Register the effects system types, and listen to [plugin]'s events for them. Call from the
     * plugin's handleEnable.
     *
     * @param plugin The plugin.
     */
    fun register(plugin: EcoPlugin) {
        Conditions.register(hasLevelCondition)
        Triggers.register(levelUpTrigger)
        Triggers.register(gainXpTrigger)
        Effects.register(giveXpEffect)
        Effects.register(xpMultiplierEffect)

        val listener = object : Listener {}

        listen(plugin, listener, xpGainEvent, EventPriority.NORMAL) { event, _ ->
            xpMultiplierEffect.apply(event)
        }

        listen(plugin, listener, xpGainEvent, EventPriority.HIGH) { event, player ->
            @Suppress("UNCHECKED_CAST")
            val gain = event as XpGainEvent<T>
            gainXpTrigger.dispatchFor(player, event, gain.xp, gain.levelled.getID())
        }

        listen(plugin, listener, levelUpEvent, EventPriority.NORMAL) { event, player ->
            @Suppress("UNCHECKED_CAST")
            levelUpTrigger.dispatchFor(player, event, (event as LevelUpEvent<T>).newLevel.toDouble())
        }

        listen(plugin, listener, levelUpEvent, EventPriority.MONITOR) { _, player ->
            player.toDispatcher().updateEffects()
        }
    }

    /**
     * On every level-up, run what levelled up's [effects] with `%level%` and its siblings set
     * to the level reached, then play the `level-up.sound` in [plugin]'s config.yml and, if
     * `level-up.message.enabled`, send the player the `level-up.message.message` lines made by
     * [messages]. For a plugin without a level-up display of its own. Call from handleEnable,
     * after [register]. The trigger is not dispatched again, as [register] already does that.
     *
     * @param plugin The plugin.
     * @param effects The level-up effects of a levelled thing.
     * @param messages The lines to send, from the configured ones, for the player, what levelled
     * up and the level reached.
     */
    fun announceLevelUps(
        plugin: EcoPlugin,
        effects: (T) -> Chain?,
        messages: (lines: List<String>, player: Player, levelled: T, level: Int) -> List<String>
    ) {
        listen(plugin, object : Listener {}, levelUpEvent, EventPriority.MONITOR) { event, player ->
            @Suppress("UNCHECKED_CAST")
            val levelUp = event as LevelUpEvent<T>
            val level = levelUp.newLevel

            LevelUpDispatcher.dispatch(
                player.toDispatcher(),
                levelUpTrigger,
                effects(levelUp.levelled),
                level,
                TriggerData(player = player, location = player.location, event = event, value = level.toDouble()),
                type = levelWord
            )

            PlayableSound.create(plugin.configYml.getSubsection("level-up.sound"))?.playTo(player)

            if (plugin.configYml.getBool("level-up.message.enabled")) {
                val lines = plugin.configYml.getFormattedStrings("level-up.message.message")
                messages(lines, player, levelUp.levelled, level).forEach(player::sendMessage)
            }
        }
    }

    /**
     * An accumulator giving XP from a levelled thing's XP gain counters, skipping players in
     * worlds [plugin] is disabled in and players who [cannot gain][canGain] it.
     *
     * @param plugin The plugin.
     * @param afkConfigKey A config.yml key that, when true, stops AFK players gaining XP.
     * @param ignoreCreative If players in creative or spectator mode gain no XP.
     * @param canGain If the player can gain XP in [levelled].
     * @param gain Gives the player the XP, through the plugin's XP gain event.
     * @return The accumulator.
     */
    fun xpAccumulator(
        plugin: EcoPlugin,
        afkConfigKey: String? = null,
        ignoreCreative: Boolean = false,
        canGain: (Player) -> Boolean = { true },
        gain: (Player, Double) -> Unit
    ): Accumulator = object : Accumulator {
        override fun accept(player: Player, count: Double) {
            val afk = afkConfigKey != null && plugin.configYml.getBool(afkConfigKey) && ExternalAFKService.isAfk(player)
            val creative = ignoreCreative && player.gameMode in NO_XP_MODES
            val blocked = plugin.isDisabledIn(player.world) || afk || creative

            if (!blocked && canGain(player)) {
                gain(player, count)
            }
        }
    }

    private fun listen(
        plugin: EcoPlugin,
        listener: Listener,
        event: Class<out Event>,
        priority: EventPriority,
        handle: (Event, Player) -> Unit
    ) {
        Bukkit.getPluginManager().registerEvent(event, listener, priority, { _, fired ->
            if (event.isInstance(fired)) {
                handle(fired, (fired as PlayerEvent).player)
            }
        }, plugin, true)
    }

    private fun Trigger.dispatchFor(player: Player, event: Event, value: Double, text: String? = null) {
        dispatch(
            player.toDispatcher(),
            TriggerData(player = player, location = player.location, event = event, value = value, text = text)
        )
    }

    private inner class HasLevel : Condition<NoCompileData>("has_${name}_$levelWord") {
        override val description = "Passes when the player's $levelWord in the specified $name is at or above a $levelWord."

        override val aliases = oldIds[id].orEmpty()

        override val categories = setOf("player")

        override val arguments = arguments {
            require(name = name, message = "You must specify the $name!", type = ArgType.STRING)
            require(
                name = levelWord,
                message = "You must specify the $levelWord!",
                type = ArgType.EXPRESSION,
                example = "5 + %level%"
            )
        }

        override fun isMet(
            dispatcher: Dispatcher<*>,
            config: Config,
            holder: ProvidedHolder,
            compileData: NoCompileData
        ): Boolean {
            val player = dispatcher.get<Player>()
            val levelled = get(config.getString(name).lowercase())

            return player != null && levelled != null &&
                levelOf(player, levelled) >= config.getIntFromExpression(levelWord, player)
        }
    }

    private class LevelledTrigger(
        id: String,
        value: String,
        text: String? = null,
        override val aliases: Set<String> = emptySet()
    ) : Trigger(id) {
        override val categories = setOf("player")

        override val parameters = setOfNotNull(
            TriggerParameter.PLAYER,
            TriggerParameter.LOCATION,
            TriggerParameter.EVENT,
            TriggerParameter.VALUE,
            TriggerParameter.TEXT.takeIf { text != null }
        )

        override val parameterDescriptions = listOfNotNull(
            TriggerParameter.VALUE to value,
            text?.let { TriggerParameter.TEXT to it }
        ).toMap()
    }

    private inner class GiveXp : Effect<NoCompileData>("give_${name}_$xpWord") {
        override val description = "Gives the player $xpWord in the specified $name."

        override val aliases = oldIds[id].orEmpty()

        override val categories = setOf("economy", "player")

        override val parameters = setOf(TriggerParameter.PLAYER)

        override val arguments = arguments {
            require(
                name = "amount",
                message = "You must specify the amount of $xpWord to give!",
                type = ArgType.EXPRESSION,
                example = "%level% * 10"
            )
            require(name = name, message = "You must specify the $name to give $xpWord for!", type = ArgType.STRING)

            if (exactXp) {
                optional(
                    "exact",
                    description = "If the exact amount is given, without XP multipliers.",
                    type = ArgType.BOOLEAN,
                    default = "false"
                )
            }
        }

        override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
            val player = data.player
            val levelled = get(config.getString(name).lowercase())

            if (player == null || levelled == null) {
                return false
            }

            val amount = config.getDoubleFromExpression("amount", data)

            if (exactXp && config.getBool("exact")) {
                giveExactXp(player, levelled, amount)
            } else {
                giveXp(player, levelled, amount)
            }

            return true
        }
    }

    private inner class XpMultiplier : MultiMultiplierEffect<T>("${name}_${xpWord}_multiplier") {
        override val description = "Multiplies $xpWord gained in some or all ${plural}."

        override val aliases = oldIds[id].orEmpty()

        override val categories = setOf("player")

        override val arguments = arguments {
            require(name = "multiplier", message = "You must specify the multiplier!", type = ArgType.EXPRESSION)
            optional(plural, type = ArgType.STRING_LIST)
        }

        override val key = plural

        override fun getElement(key: String): T? = get(key.lowercase())

        override fun getAllElements(): Collection<T> = all()

        fun apply(event: Event) {
            @Suppress("UNCHECKED_CAST")
            val gain = event as XpGainEvent<T>
            gain.xp *= getMultiplier((event as PlayerEvent).player.toDispatcher(), gain.levelled)
        }
    }

    private companion object {
        val NO_XP_MODES = setOf(GameMode.CREATIVE, GameMode.SPECTATOR)
    }
}
