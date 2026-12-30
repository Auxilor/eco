package wiki.ecohub.provider.content

import org.bukkit.entity.Entity
import wiki.ecohub.provider.ServicedProvider

/**
 * Wrapper class for model plugin providers, such as ModelEngine or BetterModel.
 *
 * Every method that takes a model ID acts on every model on the entity when the ID is null.
 */
interface ModelProvider : ServicedProvider<ModelProvider> {
    /**
     * Get the ID used for this integration in configs, such as `model-engine`.
     *
     * @return The ID.
     */
    fun getId(): String

    /**
     * Get if a model exists.
     *
     * @param modelId The model ID.
     * @return If the model exists.
     */
    fun modelExists(modelId: String): Boolean

    /**
     * Add a model to an entity.
     *
     * @param entity  The entity.
     * @param modelId The model ID.
     * @return If the entity now has the model.
     */
    fun attachModel(
        entity: Entity,
        modelId: String
    ): Boolean

    /**
     * Get if an entity has a model.
     *
     * @param entity  The entity.
     * @param modelId The model ID, or null for any model.
     * @return If the entity has the model.
     */
    fun hasModel(
        entity: Entity,
        modelId: String?
    ): Boolean

    /**
     * Show or hide the entity under its models.
     *
     * @param entity  The entity.
     * @param visible If the entity should be visible.
     */
    fun setBaseEntityVisible(
        entity: Entity,
        visible: Boolean
    ) {
    }

    /**
     * Play an animation.
     *
     * @param entity    The entity.
     * @param modelId   The model ID, or null for every model.
     * @param name      The animation name.
     * @param animation How to play the animation.
     * @return If the animation is playing on any model.
     */
    fun playAnimation(
        entity: Entity,
        modelId: String?,
        name: String,
        animation: ModelAnimation
    ): Boolean

    /**
     * Stop an animation.
     *
     * @param entity  The entity.
     * @param modelId The model ID, or null for every model.
     * @param name    The animation name.
     * @param fade    If the animation should blend out rather than stop straight away.
     * @return If the animation was stopped on any model.
     */
    fun stopAnimation(
        entity: Entity,
        modelId: String?,
        name: String,
        fade: Boolean
    ): Boolean

    /**
     * Get if an animation is playing.
     *
     * @param entity  The entity.
     * @param modelId The model ID, or null for every model.
     * @param name    The animation name.
     * @return If the animation is playing on any model.
     */
    fun isPlayingAnimation(
        entity: Entity,
        modelId: String?,
        name: String
    ): Boolean

    /**
     * Set the animation a model plays by itself in a state, in place of the one the model
     * gives that state.
     *
     * @param entity  The entity.
     * @param modelId The model ID, or null for every model.
     * @param state   The state.
     * @param name    The animation name.
     */
    fun setStateAnimation(
        entity: Entity,
        modelId: String?,
        state: ModelState,
        name: String
    ) {
    }

    override val service get() = ExternalModelService
}
