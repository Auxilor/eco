package wiki.ecohub.modules.particles.shape

/*

Schemas for the particle_args subsection of EffectParticleAnimation.

The keys of particle_args depend on the animation chosen, so there is one schema per
ParticleShape rather than a single schema on the effect. Each animation points at its
own schema through ParticleShape.schema, and the effect reaches them through
inherit("particle_args").

All of these are documentation-only: parsed from source by the wiki scanner, never
instantiated at runtime. Non-null properties are required keys; nullable properties are
optional keys. Every value is read as an expression, so placeholders and maths are
supported throughout.

Hyphenated config keys are written with backticks so the property name is the config key
verbatim.

 */

/**
 * Schema for the particle_args of the circle animation.
 */
data class CircleParticleShapeSpec(
    /**
     * The radius of the circle in blocks.
     */
    val radius: String,
    /**
     * How long in ticks the animation runs for, and the period of one full circle.
     */
    val duration: String,
    /**
     * The height above the anchor location to draw the circle at.
     */
    val height: String,
    /**
     * The pitch to rotate the circle by, in degrees. 0 draws a flat, horizontal circle.
     */
    val pitch: String,
    /**
     * The roll to rotate the circle by, in degrees. 0 draws a flat, horizontal circle.
     */
    val roll: String,
    /**
     * How many animation steps to advance per tick. Raise it to draw the
     * shape faster or more densely; omit it to advance one step per tick.
     */
    val `tick-multiplier`: String?,
)

/**
 * Schema for the particle_args of the double_helix animation.
 */
data class DoubleHelixParticleShapeSpec(
    /**
     * The total height the helix climbs over one duration.
     */
    val height: String,
    /**
     * How long in ticks the animation runs for.
     */
    val duration: String,
    /**
     * How quickly the helix rotates as it climbs.
     */
    val speed: String,
    /**
     * The radius of each strand of the helix in blocks.
     */
    val radius: String,
    /**
     * How many animation steps to advance per tick. Raise it to draw the
     * shape faster or more densely; omit it to advance one step per tick.
     */
    val `tick-multiplier`: String?,
)

/**
 * Schema for the particle_args of the ground_spiral animation.
 */
data class GroundSpiralParticleShapeSpec(
    /**
     * How quickly the spiral rotates around the entity.
     */
    val scalar: String,
    /**
     * How quickly the spiral expands outwards from the entity.
     */
    val `distance-scalar`: String,
    /**
     * How long in ticks the animation runs for.
     */
    val duration: String,
    /**
     * How many animation steps to advance per tick. Raise it to draw the
     * shape faster or more densely; omit it to advance one step per tick.
     */
    val `tick-multiplier`: String?,
)

/**
 * Schema for the particle_args of the helix animation.
 */
data class HelixParticleShapeSpec(
    /**
     * The total height the helix climbs over one duration.
     */
    val height: String,
    /**
     * How long in ticks the animation runs for.
     */
    val duration: String,
    /**
     * How quickly the helix rotates as it climbs.
     */
    val speed: String,
    /**
     * The radius of the helix in blocks.
     */
    val radius: String,
    /**
     * How many animation steps to advance per tick. Raise it to draw the
     * shape faster or more densely; omit it to advance one step per tick.
     */
    val `tick-multiplier`: String?,
)

/**
 * Schema for the particle_args of the projectile_trail animation.
 */
data class ProjectileTrailParticleShapeSpec(
    /**
     * How many ticks to wait between each particle of the trail.
     */
    val gap: String,
    /**
     * How many animation steps to advance per tick. Raise it to draw the
     * shape faster or more densely; omit it to advance one step per tick.
     */
    val `tick-multiplier`: String?,
)

/**
 * Schema for the particle_args of the trace animation.
 */
data class TraceParticleShapeSpec(
    /**
     * The distance between each particle along the traced line.
     */
    val spacing: String,
    /**
     * How many animation steps to advance per tick. Raise it to draw the
     * shape faster or more densely; omit it to advance one step per tick.
     */
    val `tick-multiplier`: String?,
)

/**
 * Schema for the particle_args of the twirl animation.
 */
data class TwirlParticleShapeSpec(
    /**
     * The radius the twirl starts at, in blocks.
     */
    val `small-radius`: String,
    /**
     * The radius the twirl ends at, in blocks.
     */
    val `large-radius`: String,
    /**
     * How long in ticks the animation runs for.
     */
    val duration: String,
    /**
     * The height above the anchor location the twirl starts at.
     */
    val `start-height`: String,
    /**
     * The height above the anchor location the twirl ends at.
     */
    val `end-height`: String,
    /**
     * How quickly the twirl rotates as it grows.
     */
    val speed: String,
    /**
     * How many animation steps to advance per tick. Raise it to draw the
     * shape faster or more densely; omit it to advance one step per tick.
     */
    val `tick-multiplier`: String?,
)

/**
 * Schema for the particle_args of the wing_tips animation.
 *
 * The wing tips are placed relative to the entity's facing direction, so the animation takes
 * no shape arguments of its own.
 */
data class WingTipsParticleShapeSpec(
    /**
     * How many animation steps to advance per tick. Raise it to draw the
     * shape faster or more densely; omit it to advance one step per tick.
     */
    val `tick-multiplier`: String?,
)
