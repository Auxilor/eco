package wiki.ecohub.rules.effect

import org.bukkit.NamespacedKey
import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier
import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin
import wiki.ecohub.core.plugin.startup.Prerequisite
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.core.registry.keyOf
import wiki.ecohub.game.entity.addAttributeModifier
import wiki.ecohub.game.entity.attributeModifierOrNull
import wiki.ecohub.game.entity.attributeOf
import wiki.ecohub.game.entity.getAttributeModifiers
import wiki.ecohub.game.entity.getAttributeValue
import wiki.ecohub.game.entity.removeAttributeModifier
import wiki.ecohub.game.item.component.keyPath
import wiki.ecohub.game.item.component.keyString
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.HolderLifecycle
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

/**
 * A permanent effect that adds an attribute modifier to the living entity while active.
 *
 * The modifier is keyed by the effect's identifiers, so each active instance adds its own.
 *
 * @param id The effect ID.
 * @param attributeProvider Gives the attribute key, or null if the server does not have it.
 * @param operation The modifier operation.
 */
abstract class AttributeEffect private constructor(
    id: String,
    attributeProvider: () -> String?,
    private val operation: AttributeModifier.Operation
) : Effect<NoCompileData>(id) {
    /**
     * For an attribute the server always has.
     *
     * @param id The effect ID.
     * @param attribute The attribute.
     * @param operation The modifier operation.
     */
    constructor(
        id: String,
        attribute: Attribute,
        operation: AttributeModifier.Operation
    ) : this(id, { keyOf(attribute).toString() }, operation)

    /**
     * For an attribute given by its key, such as `minecraft:armor`. The effect silently does
     * nothing on servers that do not have the attribute.
     */
    constructor(
        id: String,
        attribute: String,
        operation: AttributeModifier.Operation
    ) : this(id, { attribute }, operation)

    /**
     * For attributes that don't exist on all supported server versions. The effect silently
     * does nothing unless [since] is met, and [attribute] is only read once it is.
     */
    constructor(
        id: String,
        since: Prerequisite,
        attribute: () -> Attribute,
        operation: AttributeModifier.Operation
    ) : this(id, { if (since.isMet) keyOf(attribute()).toString() else null }, operation)

    private val attribute by lazy(attributeProvider)

    /**
     * Get the modifier amount.
     *
     * @param config The effect args.
     * @param entity The entity the modifier is added to.
     * @return The amount.
     */
    protected abstract fun getValue(config: Config, entity: LivingEntity): Double

    /**
     * Check if the modifier can be added to an entity. Entities it returns false for are skipped.
     *
     * @param entity The entity.
     * @return If it can be applied.
     */
    protected open fun canApplyTo(entity: LivingEntity): Boolean = true

    private fun LivingEntity.cleanAttribute(attribute: String, name: String, identifiers: Identifiers) {
        for (modifier in this.getAttributeModifiers(attribute)) {
            if (modifier.keyPath == id || modifier.keyPath == name || modifier.keyPath == identifiers.key.key) {
                this.removeAttributeModifier(attribute, modifier.keyString)
            }
        }
    }

    /**
     * Implementation notes:
     * - `open fun constrainAttribute(entity: LivingEntity, value: Double)`: Override this to constrain the attribute value, e.g. to set health below max health.
     */
    open fun constrainAttribute(entity: LivingEntity, value: Double) {
    }

    /**
     * Implementation notes:
     * - `entity.removeAttributeModifier(attribute, modifier.keyString)`: Extra check to prevent adding the same modifier twice.
     */
    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        val entity = dispatcher.get<LivingEntity>() ?: return

        if (!canApplyTo(entity)) {
            return
        }

        val attribute = this.attribute ?: return
        entity.getAttributeValue(attribute) ?: return
        val modifierName = "libreforge:${this.id} - ${identifiers.key.key} (${holder.holder.id})"

        entity.cleanAttribute(attribute, modifierName, identifiers)

        val modifier = attributeModifier(
            identifiers,
            getValue(config, entity),
            operation
        ) ?: return

        entity.removeAttributeModifier(attribute, modifier.keyString)
        entity.addAttributeModifier(attribute, modifier)
    }

    /**
     * Implementation notes:
     * - `if (!HolderLifecycle.isStopping())`: Run on next tick to prevent constraining to the lower value during reloads.
     *   Skipped while the server is stopping: the scheduler may refuse it, and the tick never comes.
     */
    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        val entity = dispatcher.get<LivingEntity>() ?: return

        if (!canApplyTo(entity)) {
            return
        }

        val attribute = this.attribute ?: return
        entity.getAttributeValue(attribute) ?: return
        val modifierName = "libreforge:${this.id} - ${identifiers.key.key} (${holder.holder.id})"

        entity.cleanAttribute(attribute, modifierName, identifiers)

        entity.removeAttributeModifier(attribute, identifiers.key.toString())

        if (!HolderLifecycle.isStopping()) {
            plugin.scheduler.onEntity(entity).run {
                entity.getAttributeValue(attribute)?.let { constrainAttribute(entity, it) }
            }
        }
    }

    override fun isApplied(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder): Boolean {
        val entity = dispatcher.get<LivingEntity>() ?: return true

        if (!canApplyTo(entity)) {
            return true
        }

        val attribute = this.attribute ?: return true
        entity.getAttributeValue(attribute) ?: return true

        return getAttributeModifier(entity, attribute, identifiers.key.toString()) != null
    }

    private fun attributeModifier(
        identifiers: Identifiers,
        value: Double,
        operation: AttributeModifier.Operation
    ) = attributeModifierOrNull(
        identifiers.key.toString(),
        value,
        operation
    )

    private fun getAttributeModifier(entity: LivingEntity, attribute: String, key: String): AttributeModifier? {
        val namespacedKey = NamespacedKey.fromString(key) ?: return null
        val type = attributeOf(attribute) ?: return null
        return entity.getAttribute(type)?.run { modifiers.firstOrNull { it.key == namespacedKey } }
    }
}
