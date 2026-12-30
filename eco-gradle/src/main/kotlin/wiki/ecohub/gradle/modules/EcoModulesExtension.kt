package wiki.ecohub.gradle.modules

import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty

/**
 * The `ecoModules` block: which eco and which eco modules a plugin uses.
 *
 * ```kotlin
 * ecoModules {
 *     use("menus", "recipe", "effects-system")
 * }
 * ```
 */
abstract class EcoModulesExtension {
    /**
     * The eco version, which pins eco and every module through `wiki.ecohub:eco-bom`.
     * Defaults to the `eco-version` Gradle property.
     */
    abstract val ecoVersion: Property<String>

    /**
     * The IDs of the modules used, as in their extension.yml. Modules they depend on are added too.
     */
    abstract val modules: SetProperty<String>

    /**
     * If the modules are bundled under `modules/` in this project's `shadowJar`.
     * Defaults to true in the root project only.
     */
    abstract val bundle: Property<Boolean>

    /**
     * Use the modules with these [ids].
     */
    fun use(vararg ids: String) {
        modules.addAll(*ids)
    }
}
