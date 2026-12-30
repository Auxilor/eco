package wiki.ecohub.modules.effectssystem.external.auraskills

import org.bukkit.Bukkit
import org.bukkit.event.Listener
import wiki.ecohub.modules.effectssystem.external.auraskills.impl.ArgumentManaCost
import wiki.ecohub.modules.effectssystem.external.auraskills.impl.ConditionHasMana
import wiki.ecohub.modules.effectssystem.external.auraskills.impl.ConditionHasSkillLevel
import wiki.ecohub.modules.effectssystem.external.auraskills.impl.EffectAddStat
import wiki.ecohub.modules.effectssystem.external.auraskills.impl.EffectSkillXpMultiplier
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.argument.EffectArgument
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.effect.Effect

/**
 * Provides the AuraSkills integration's listeners, effects, effect arguments and conditions.
 */
class AuraSkillsProvider : EffectsSystemProvider {
    private val hasEcoSkills: Boolean
        get() = Bukkit.getPluginManager().getPlugin("EcoSkills") != null

    override fun getListeners(): Collection<Listener> =
        if (hasEcoSkills) emptyList() else listOf(AuraSkillsLootDropListener)

    override fun getEffects(): List<Effect<*>> =
        if (hasEcoSkills) emptyList() else listOf(EffectAddStat, EffectSkillXpMultiplier)

    override fun getEffectArguments(): List<EffectArgument<*>> =
        if (hasEcoSkills) emptyList() else listOf(ArgumentManaCost)

    override fun getConditions(): List<Condition<*>> =
        if (hasEcoSkills) emptyList() else listOf(ConditionHasMana, ConditionHasSkillLevel)
}
