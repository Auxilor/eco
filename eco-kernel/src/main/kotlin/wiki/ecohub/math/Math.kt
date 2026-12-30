package wiki.ecohub.math

import dev.romainguy.kotlin.math.Float2
import dev.romainguy.kotlin.math.Float3
import dev.romainguy.kotlin.math.normalize
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.util.Vector
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Convert this vector to a location in a world.
 *
 * @param world The world.
 * @return The location.
 */
fun Float3.toLocation(world: World) =
    Location(world, x.toDouble(), y.toDouble(), z.toDouble())

/**
 * Convert this vector to a Bukkit vector.
 *
 * @return The vector.
 */
fun Float3.toVector() =
    Vector(x.toDouble(), y.toDouble(), z.toDouble())

/**
 * The x and z components of this vector, dropping y.
 */
val Float3.xz: Float2
    get() = Float2(x, z)

/**
 * Add another vector to this one in place.
 *
 * @param other The vector to add.
 */
operator fun Float3.plusAssign(other: Float3) {
    this.x += other.x
    this.y += other.y
    this.z += other.z
}

/**
 * Add another vector to this one in place.
 *
 * @param other The vector to add.
 */
operator fun Float2.plusAssign(other: Float2) {
    this.x += other.x
    this.y += other.y
}

/**
 * Subtract another vector from this one in place.
 *
 * @param other The vector to subtract.
 */
operator fun Float3.minusAssign(other: Float3) {
    this.x -= other.x
    this.y -= other.y
    this.z -= other.z
}

/**
 * Subtract another vector from this one in place.
 *
 * @param other The vector to subtract.
 */
operator fun Float2.minusAssign(other: Float2) {
    this.x -= other.x
    this.y -= other.y
}

/**
 * Get this vector scaled to unit length.
 *
 * @return The normalized vector.
 */
fun Float3.normalize() = normalize(this)

/**
 * Get this vector scaled to unit length.
 *
 * @return The normalized vector.
 */
fun Float2.normalize() = normalize(this)

/**
 * Get the signed angle from this vector to another.
 *
 * @param other The other vector.
 * @return The angle in degrees, between -180 and 180.
 */
fun Float2.angle(other: Float2): Float {
    val dot = this.dot(other)
    val det = this.det(other)
    return Math.toDegrees(atan2(y = det.toDouble(), x = dot.toDouble())).toFloat()
}

/**
 * Get the dot product with another vector.
 *
 * @param other The other vector.
 * @return The dot product.
 */
fun Float2.dot(other: Float2): Float = x * other.x + y * other.y

/**
 * Get the 2D cross product (determinant) with another vector.
 *
 * @param other The other vector.
 * @return The determinant.
 */
fun Float2.det(other: Float2): Float = x * other.y - y * other.x

/**
 * Get the euclidean distance to another vector.
 *
 * @param other The other vector.
 * @return The distance.
 */
fun Float3.distance(other: Float3) =
    sqrt((x - other.x).pow(2) + (y - other.y).pow(2) + (z - other.z).pow(2))

/**
 * Get the euclidean distance to another vector.
 *
 * @param other The other vector.
 * @return The distance.
 */
fun Float2.distance(other: Float2) =
    sqrt((x - other.x).pow(2) + (y - other.y).pow(2))

/**
 * Linearly interpolate between two values.
 *
 * @param a The start value.
 * @param b The end value.
 * @param t The progress, where 0 gives [a] and 1 gives [b].
 * @return The interpolated value.
 */
fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

/**
 * Linearly interpolate between two values.
 *
 * @param a The start value.
 * @param b The end value.
 * @param t The progress, where 0 gives [a] and 1 gives [b].
 * @return The interpolated value.
 */
fun lerp(a: Double, b: Double, t: Double) = a + (b - a) * t

/**
 * Linearly interpolate between two vectors, component by component.
 *
 * @param a The start vector.
 * @param b The end vector.
 * @param t The progress, where 0 gives [a] and 1 gives [b].
 * @return The interpolated vector.
 */
fun lerp(a: Float3, b: Float3, t: Float): Float3 {
    val x = a.x * (1 - t) + b.x * t
    val y = a.y * (1 - t) + b.y * t
    val z = a.z * (1 - t) + b.z * t
    return Float3(x, y, z)
}

/**
 * Rotate this vector around the y axis.
 *
 * @param angle The angle in radians.
 * @return The rotated vector.
 */
fun Float3.rotateAroundY(angle: Float): Float3 {
    val angleCos: Double = cos(angle.toDouble())
    val angleSin: Double = sin(angle.toDouble())

    val x: Double = angleCos * this.x + angleSin * this.z
    val z: Double = -angleSin * this.x + angleCos * this.z
    return Float3(x = x.toFloat(), y = this.y, z = z.toFloat())
}
