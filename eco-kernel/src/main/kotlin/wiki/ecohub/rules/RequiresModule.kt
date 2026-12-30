package wiki.ecohub.rules

/**
 * Marks an effect, trigger, condition, filter, mutator, effect argument or trigger placeholder that
 * only works when an eco module is running, such as an effect that sends through the discord module.
 *
 * When the module is not running, an [wiki.ecohub.provider.gameplay.EffectsSystemProvider] does not
 * register the component, and configs using its ID are told the module did not load.
 *
 * @property id The ID of the module, as in its extension.yml.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class RequiresModule(val id: String)
