package wiki.ecohub.modules.effectssystem.external.shopkeepers

import wiki.ecohub.modules.effectssystem.external.shopkeepers.impl.TriggerShopkeepersTrade
import wiki.ecohub.provider.gameplay.EffectsSystemProvider
import wiki.ecohub.rules.trigger.Trigger

/**
 * Provides the Shopkeepers integration's triggers.
 */
class ShopkeepersProvider : EffectsSystemProvider {
    override fun getTriggers(): List<Trigger> = listOf(TriggerShopkeepersTrade)
}
