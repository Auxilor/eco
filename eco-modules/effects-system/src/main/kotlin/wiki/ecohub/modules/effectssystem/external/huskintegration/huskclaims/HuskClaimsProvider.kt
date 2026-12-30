package wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims

import wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl.ConditionInAdminClaim
import wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl.ConditionInClaim
import wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl.ConditionInOwnClaim
import wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl.ConditionInTrustedClaim
import wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl.TriggerClaim
import wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl.TriggerDeleteClaim
import wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl.TriggerEnterClaim
import wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl.TriggerLeaveClaim
import wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl.TriggerTransferClaim
import wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl.TriggerTrustPlayer
import wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl.TriggerUnclaim
import wiki.ecohub.modules.effectssystem.external.huskintegration.huskclaims.impl.TriggerUntrustPlayer
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.trigger.Trigger

/**
 * Registers the HuskClaims triggers and conditions.
 */
class HuskClaimsProvider : EffectsSystemProvider {
    override fun getTriggers(): List<Trigger> = listOf(
        TriggerClaim,
        TriggerEnterClaim,
        TriggerLeaveClaim,
        TriggerUnclaim,
        TriggerTrustPlayer,
        TriggerUntrustPlayer,
        TriggerTransferClaim,
        TriggerDeleteClaim
    )

    override fun getConditions(): List<Condition<*>> = listOf(
        ConditionInOwnClaim,
        ConditionInTrustedClaim,
        ConditionInClaim,
        ConditionInAdminClaim
    )
}
