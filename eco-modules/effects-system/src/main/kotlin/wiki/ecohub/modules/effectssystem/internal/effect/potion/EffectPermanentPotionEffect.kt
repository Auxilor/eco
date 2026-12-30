package wiki.ecohub.modules.effectssystem.internal.effect.potion

import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.player.PlayerRespawnEvent
import org.bukkit.potion.PotionEffect
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.platform.getPluginMetadata
import wiki.ecohub.core.platform.setPluginMetadata
import wiki.ecohub.core.plugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.entity.potionEffectOrNull
import wiki.ecohub.game.entity.potionEffectTypeOrNull
import wiki.ecohub.game.entity.removePotionEffectByKey
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import java.util.UUID

/**
 * Permanently applies a potion effect to the player for as long as the holder is active, surviving
 * respawns. Effects of the same type from potions, beacons or other plugins are kept, and a stronger
 * one takes priority while it lasts.
 *
 * Reads `effect`, `level`, `particles` and `icon`.
 */
object EffectPermanentPotionEffect : Effect<NoCompileData>("permanent_potion_effect") {
    override val description = """
        Permanently applies a potion effect to the player for as long as the holder is active, surviving respawns. 
        Effects of the same type from potions, beacons or other plugins are kept, and a stronger one takes priority 
        while it lasts.
    """.trimIndent()
    override val categories = setOf("potion", "player")

    override val shouldReload = false

    override val arguments = arguments {
        require(
            name = "effect",
            message = "You must specify a valid potion effect! See here: " +
                    "https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/potion/PotionEffectType.html",
            getter = Config::getString
        ) {
            potionEffectTypeOrNull(it) != null
        }
        describe(
            "effect",
            description = "The potion effect type to apply (e.g. SPEED, STRENGTH).",
            type = ArgType.POTION_EFFECT
        )
        require(
            name = "level",
            message = "You must specify the effect level!",
            description = "The amplifier level of the potion effect (1 = level I). Supports expressions.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% / 10"
        )
        optional(
            "particles",
            description = "Whether the potion effect shows particles. Defaults to true.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
        optional(
            "icon",
            description = "Whether the potion effect shows an icon in the HUD. Defaults to true.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    private val metaKey = "libreforge_${this.id}"

    private const val DURATION = -1

    /**
     * A potion effect given by one holder.
     *
     * @property effectType The potion effect type.
     * @property level The amplifier.
     * @property particles Whether the effect shows particles.
     * @property icon Whether the effect shows an icon.
     */
    data class PotionEffectData(
        val effectType: String,
        val level: Int,
        val particles: Boolean,
        val icon: Boolean
    )

    @Suppress("UNCHECKED_CAST")
    private fun getHolderData(player: Player): MutableMap<UUID, PotionEffectData> {
        return player.getPluginMetadata(metaKey) as? MutableMap<UUID, PotionEffectData>
            ?: mutableMapOf()
    }

    private fun refreshEffectsOfType(player: Player, type: String) {
        val existing = getPotionEffectByKey(player, type)
        val active = getHolderData(player)
            .values
            .filter { it.effectType == type }
        if (active.isEmpty()) {
            if (existing?.isInfinite == true) {
                player.removePotionEffectByKey(type)
            }
            return
        }
        val best = active.maxBy { it.level }
        if (existing != null && !existing.isInfinite && existing.amplifier >= best.level) {
            return
        }
        if (existing?.isInfinite == true) {
            player.removePotionEffectByKey(type)
        }
        val effect = potionEffectOrNull(
            type,
            duration = DURATION,
            amplifier = best.level,
            ambient = false,
            particles = active.any { it.particles },
            icon = active.any { it.icon }
        ) ?: return
        player.addPotionEffect(effect)
    }

    /**
     * Gives potion effects back to the player after respawn.
     *
     * @param event The respawn event.
     */
    @EventHandler
    fun onRespawn(event: PlayerRespawnEvent) {
        val player = event.player

        plugin.scheduler.onEntity(player).run {
            val types = getHolderData(player)
                .values
                .map { it.effectType }
                .toSet()

            types.forEach { refreshEffectsOfType(player, it) }
        }
    }

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        val player = dispatcher.get<Player>() ?: return

        val effectType = potionEffectTypeOrNull(config.getString("effect"))
            ?: "minecraft:luck"

        val level = config.getIntFromExpression("level", player) - 1
        val icon = config.getBoolOrNull("icon") != false
        val particles = config.getBoolOrNull("particles") != false

        val holderData = getHolderData(player)
        holderData[identifiers.uuid] = PotionEffectData(effectType, level, particles, icon)
        player.setPluginMetadata(metaKey, holderData)

        refreshEffectsOfType(player, effectType)
    }

    override fun isApplied(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder): Boolean {
        val player = dispatcher.get<Player>() ?: return true
        val data = getHolderData(player)[identifiers.uuid] ?: return false
        return hasPotionEffectByKey(player, data.effectType)
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        val player = dispatcher.get<Player>() ?: return

        val holderData = getHolderData(player)
        val removed = holderData.remove(identifiers.uuid) ?: return
        player.setPluginMetadata(metaKey, holderData)

        refreshEffectsOfType(player, removed.effectType)
    }

    /**
     * The active effect of [type] on [entity], such as `minecraft:speed`, or null if it does not have it.
     */
    private fun getPotionEffectByKey(entity: LivingEntity, type: String): PotionEffect? {
        val effectType = NamespacedKey.fromString(type)?.let(Registry.EFFECT::get) ?: return null
        return entity.getPotionEffect(effectType)
    }

    private fun hasPotionEffectByKey(entity: LivingEntity, type: String): Boolean {
        val effectType = NamespacedKey.fromString(type)?.let(Registry.EFFECT::get) ?: return false
        return entity.hasPotionEffect(effectType)
    }
}
