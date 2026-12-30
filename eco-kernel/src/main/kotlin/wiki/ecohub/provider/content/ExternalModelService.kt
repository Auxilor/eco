package wiki.ecohub.provider.content

import org.bukkit.entity.Entity
import wiki.ecohub.provider.ExternalProviderService

/**
 * Queries [ModelProvider]s.
 */
object ExternalModelService : ExternalProviderService<ModelProvider>() {
    /**
     * Get a provider by its ID, ignoring case, dashes and underscores.
     *
     * @param id The ID.
     * @return The provider, or null if none match.
     */
    fun getProvider(id: String): ModelProvider? {
        val key = normalise(id)

        return providers.values().firstOrNull {
            normalise(it.getId()) == key
        }
    }

    /**
     * Attach a model to an entity.
     *
     * @param entity     The entity.
     * @param providerId The ID of the provider to use.
     * @param modelId    The model.
     * @return If it was attached.
     */
    fun attachModel(entity: Entity, providerId: String, modelId: String): Boolean {
        val target = getProvider(providerId) ?: return false

        return providers.anySafely { it === target && it.attachModel(entity, modelId) }
    }

    /**
     * Get if an entity has a model.
     *
     * @param entity  The entity.
     * @param modelId The model, or null for any model.
     * @return If any provider reports the model.
     */
    fun hasModel(entity: Entity, modelId: String?): Boolean = providers.anySafely { it.hasModel(entity, modelId) }

    /**
     * Set if the entity under a model is visible.
     *
     * @param entity  The entity.
     * @param visible If it should be visible.
     */
    fun setBaseEntityVisible(entity: Entity, visible: Boolean) {
        forEachModelling(entity, null) { element ->
            element.setBaseEntityVisible(entity, visible)
            true
        }
    }

    /**
     * Play an animation on an entity's model.
     *
     * @param entity    The entity.
     * @param modelId   The model, or null for any model.
     * @param name      The animation.
     * @param animation How to play it.
     * @return If any provider played it.
     */
    fun playAnimation(entity: Entity, modelId: String?, name: String, animation: ModelAnimation): Boolean = forEachModelling(entity, modelId) { it.playAnimation(entity, modelId, name, animation) }

    /**
     * Stop an animation on an entity's model.
     *
     * @param entity  The entity.
     * @param modelId The model, or null for any model.
     * @param name    The animation.
     * @param fade    If it should fade out.
     * @return If any provider stopped it.
     */
    fun stopAnimation(entity: Entity, modelId: String?, name: String, fade: Boolean): Boolean = forEachModelling(entity, modelId) { it.stopAnimation(entity, modelId, name, fade) }

    /**
     * Get if an animation is playing on an entity's model.
     *
     * @param entity  The entity.
     * @param modelId The model, or null for any model.
     * @param name    The animation.
     * @return If any provider reports it playing.
     */
    fun isPlayingAnimation(entity: Entity, modelId: String?, name: String): Boolean = providers.anySafely { it.isPlayingAnimation(entity, modelId, name) }

    /**
     * Set the animation for a model state.
     *
     * @param entity  The entity.
     * @param modelId The model, or null for any model.
     * @param state   The state.
     * @param name    The animation.
     */
    fun setStateAnimation(entity: Entity, modelId: String?, state: ModelState, name: String) {
        forEachModelling(entity, modelId) { element ->
            element.setStateAnimation(entity, modelId, state, name)
            true
        }
    }

    private fun forEachModelling(
        entity: Entity,
        modelId: String?,
        action: (ModelProvider) -> Boolean
    ): Boolean {
        var any = false

        providers.forEachSafely { provider ->
            if (provider.hasModel(entity, modelId) && action(provider)) {
                any = true
            }
        }

        return any
    }

    private fun normalise(id: String): String = id.lowercase().replace(oldValue = "-", newValue = "").replace(oldValue = "_", newValue = "")
}
