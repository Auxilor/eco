package wiki.ecohub.modules.effectssystem.external.paper

import wiki.ecohub.core.stdlib.ClassUtils
import wiki.ecohub.modules.effectssystem.external.paper.impl.ConditionInBubble
import wiki.ecohub.modules.effectssystem.external.paper.impl.ConditionInLava
import wiki.ecohub.modules.effectssystem.external.paper.impl.ConditionInRain
import wiki.ecohub.modules.effectssystem.external.paper.impl.EffectDropPickupItem
import wiki.ecohub.modules.effectssystem.external.paper.impl.EffectElytraBoostSaveChance
import wiki.ecohub.modules.effectssystem.external.paper.impl.EffectExtraCompostLayerChance
import wiki.ecohub.modules.effectssystem.external.paper.impl.EffectSendMinimessage
import wiki.ecohub.modules.effectssystem.external.paper.impl.TriggerBeaconEffect
import wiki.ecohub.modules.effectssystem.external.paper.impl.TriggerCompostItem
import wiki.ecohub.modules.effectssystem.external.paper.impl.TriggerElytraBoost
import wiki.ecohub.modules.effectssystem.external.paper.impl.TriggerRenameEntity
import wiki.ecohub.modules.effectssystem.external.paper.impl.TriggerSwing
import wiki.ecohub.modules.effectssystem.external.paper.impl.TriggerUseFlowerPot
import wiki.ecohub.modules.effectssystem.external.paper.impl.TriggerVillagerTrade
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.modules.effectssystem.external.paper.impl.TriggerTridentHit
import wiki.ecohub.modules.effectssystem.internal.trigger.combat.TriggerTridentAttack
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the Paper integration's effects, triggers and conditions.
 */
class PaperProvider : EffectsSystemProvider {
    override fun getEffects(): List<Effect<*>> = listOf(
        EffectSendMinimessage,
        EffectDropPickupItem,
        EffectElytraBoostSaveChance,
        EffectExtraCompostLayerChance
    )

    override fun getTriggers(): List<Trigger> = buildList {
        if (ClassUtils.exists("io.papermc.paper.event.player.PlayerArmSwingEvent")) {
            add(TriggerSwing)
        }

        add(TriggerBeaconEffect)
        add(TriggerCompostItem)
        add(TriggerElytraBoost)
        add(TriggerRenameEntity)
        add(TriggerTridentAttack)
        add(TriggerTridentHit)
        add(TriggerUseFlowerPot)
        add(TriggerVillagerTrade)
    }

    override fun getConditions(): List<Condition<*>> = listOf(
        ConditionInBubble,
        ConditionInLava,
        ConditionInRain
    )

    // I know it's not a plugin but shhhh
}
