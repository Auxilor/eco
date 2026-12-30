package wiki.ecohub.modules.effectssystem.external.model.impl

import org.bukkit.entity.LivingEntity
import wiki.ecohub.provider.content.ExternalModelService
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.trigger.TriggerData

/** The triggering entity if it has a model, otherwise the victim if it has one. */
internal fun TriggerData.modelTarget(): LivingEntity? =
    listOfNotNull(dispatcher.get<LivingEntity>(), victim)
        .firstOrNull { ExternalModelService.hasModel(it, null) }
