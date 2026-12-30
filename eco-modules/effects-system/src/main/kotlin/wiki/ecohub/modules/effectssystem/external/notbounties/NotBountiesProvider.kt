package wiki.ecohub.modules.effectssystem.external.notbounties

import wiki.ecohub.modules.effectssystem.external.notbounties.impl.ConditionNbBountyAbove
import wiki.ecohub.modules.effectssystem.external.notbounties.impl.ConditionNbBountyBelow
import wiki.ecohub.modules.effectssystem.external.notbounties.impl.ConditionNbHasBounty
import wiki.ecohub.modules.effectssystem.external.notbounties.impl.EffectNbAddBounty
import wiki.ecohub.modules.effectssystem.external.notbounties.impl.TriggerNbBountyClaimed
import wiki.ecohub.modules.effectssystem.external.notbounties.impl.TriggerNbBuyBounty
import wiki.ecohub.modules.effectssystem.external.notbounties.impl.TriggerNbClaimBounty
import wiki.ecohub.modules.effectssystem.external.notbounties.impl.TriggerNbReceiveBounty
import wiki.ecohub.modules.effectssystem.external.notbounties.impl.TriggerNbSetBounty
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the NotBounties integration's effects, triggers and conditions.
 */
class NotBountiesProvider : EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> = listOf(EffectNbAddBounty)

    override fun getTriggers(): List<Trigger> = listOf(
        TriggerNbSetBounty,
        TriggerNbReceiveBounty,
        TriggerNbClaimBounty,
        TriggerNbBountyClaimed,
        TriggerNbBuyBounty
    )

    override fun getConditions(): List<Condition<*>> = listOf(
        ConditionNbHasBounty,
        ConditionNbBountyAbove,
        ConditionNbBountyBelow
    )
}
