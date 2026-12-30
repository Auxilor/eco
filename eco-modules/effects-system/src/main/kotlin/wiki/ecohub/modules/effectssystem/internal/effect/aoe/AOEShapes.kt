package wiki.ecohub.modules.effectssystem.internal.effect.aoe

import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.registry.Registry

/**
 * Registry of all [AOEShape] types, keyed by ID.
 */
@Suppress("UNUSED")
object AOEShapes : Registry<AOEShape<*>>() {
    /**
     * Compile a [config] into a AOEBlock in a given [context].
     */
    fun compile(config: Config, context: ViolationContext): AOEBlock<*>? {
        val shapeID = config.getString("shape")
        val shape = get(shapeID)

        if (shape == null) {
            context.log(ConfigViolation(param = "shape", message = "Invalid shape ID specified: ${shapeID}!"))
            return null
        }

        return makeBlock(shape, config, context.with("shape args"))
    }

    private fun <T> makeBlock(
        shape: AOEShape<T>,
        config: Config,
        context: ViolationContext
    ): AOEBlock<T>? {
        if (!shape.checkConfig(config, context)) {
            return null
        }

        val compileData = shape.makeCompileData(config, context)

        return AOEBlock(
            shape,
            config,
            compileData,
        )
    }

    init {
        register(AOEShapeCircle)
        register(AOEShapeCone)
        register(AOEShapeOffsetCircle)
        register(AOEShapeScanInFront)
        register(AOEShapeBeam)
    }
}
