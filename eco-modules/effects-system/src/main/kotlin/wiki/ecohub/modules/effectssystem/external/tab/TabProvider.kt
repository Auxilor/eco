package wiki.ecohub.modules.effectssystem.external.tab

import wiki.ecohub.modules.effectssystem.external.tab.impl.ConditionHasBossBarVisible
import wiki.ecohub.modules.effectssystem.external.tab.impl.ConditionHasScoreboardVisible
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition

/**
 * Provides the TAB integration's conditions.
 */
class TabProvider : EffectsSystemProvider {
    override fun getConditions(): List<Condition<*>> = listOf(
        ConditionHasBossBarVisible,
        ConditionHasScoreboardVisible
    )
}
