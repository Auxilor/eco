package wiki.ecohub.modules.effectssystem.external.mcmmo.impl

import com.gmail.nossr50.datatypes.skills.SuperAbilityType
import com.gmail.nossr50.util.player.UserManager
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.enumValueOfOrNull
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * Condition `mcmmo_ability_on_cooldown`.
 *
 * Passes when any of the specified mcMMO super abilities are currently on cooldown for the player.
 * Reads `abilities`.
 */
object ConditionMcMMOAbilityOnCooldown : Condition<NoCompileData>("mcmmo_ability_on_cooldown") {
    override val description = "Passes when any of the specified mcMMO super abilities are currently on cooldown for the player."
    override val categories = setOf("player")
    override val additionalInfo = listOf("Requires the mcMMO plugin.")

    override val arguments = arguments {
        require(
            name = "abilities",
            message = "You must specify the ability!",
            description = "A list of mcMMO super ability names to check (e.g. SUPER_BREAKER, GIGA_DRILL_BREAKER).",
            type = ArgType.STRING_LIST
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        val mcmmoPlayer = UserManager.getPlayer(player) ?: return false

        val abilityNames = config.getStrings("abilities").map { it.uppercase() }

        return abilityNames.any { abilityName ->
            enumValueOfOrNull<SuperAbilityType>(abilityName)?.let { mcmmoPlayer.isAbilityOnCooldown(it) } == true
        }
    }
}

