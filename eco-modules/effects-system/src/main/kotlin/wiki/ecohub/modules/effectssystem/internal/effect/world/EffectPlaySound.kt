package wiki.ecohub.modules.effectssystem.internal.effect.world

import org.bukkit.SoundCategory
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.toPlaceholderContext
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

/**
 * Plays a sound to the triggering player at their location.
 *
 * Reads `sound`, `pitch`, `volume` and `category`.
 */
object EffectPlaySound : Effect<NoCompileData>("play_sound") {
    override val description = "Plays a sound to the triggering player at their location."
    override val categories = setOf("sound")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "sound",
            message = "You must specify the sound to play!",
            description = "The sound to play. Supports Minecraft sound names and resource pack sounds.",
            type = ArgType.SOUND
        )
        require(
            name = "pitch",
            message = "You must specify the sound pitch (0.5-2)!",
            description = "The pitch of the sound, between 0.5 and 2.0. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        require(
            name = "volume",
            message = "You must specify the sound volume!",
            description = "The volume of the sound. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        optional(
            "category",
            description = "The sound category to play the sound in.",
            type = ArgType.STRING,
            default = "MASTER",
            enumClass = SoundCategory::class
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false

        val sound = PlayableSound.create(config, config.toPlaceholderContext(data)) ?: return false
        sound.playTo(player)

        return true
    }
}
