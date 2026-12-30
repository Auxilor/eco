package wiki.ecohub.modules.particles

import wiki.ecohub.core.extension.Extension
import wiki.ecohub.core.extension.ExtensionContext

/**
 * Particle animations played around a fixed point, such as a placed crate or a spawner, bundled
 * as a module.
 *
 * @param context The context, given by the [wiki.ecohub.core.extension.ExtensionManager].
 */
class ParticlesModule(context: ExtensionContext) : Extension(context)
