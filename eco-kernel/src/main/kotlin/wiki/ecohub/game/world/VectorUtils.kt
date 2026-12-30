@file:JvmName("VectorUtilsExtensions")

package wiki.ecohub.game.world

import org.bukkit.util.NumberConversions
import org.bukkit.util.Vector
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.math.sqrt

private const val MAX_SAFE_VELOCITY = 4

/**
 * Utilities / API methods for vectors.
 */
object VectorUtils {
    /**
     * Cached circles to prevent many sqrt calls, keyed by radius.
     */
    private val CIRCLE_CACHE = ConcurrentHashMap<Int, Array<Vector>>()

    /**
     * If vector has all components as finite.
     *
     * @param vector The vector to check.
     * @return If the vector is finite.
     */
    @JvmStatic
    fun isFinite(vector: Vector): Boolean {
        try {
            NumberConversions.checkFinite(vector.x, "x not finite")
            NumberConversions.checkFinite(vector.y, "y not finite")
            NumberConversions.checkFinite(vector.z, "z not finite")
        } catch (_: IllegalArgumentException) {
            return false
        }
        return true
    }

    /**
     * Only keep largest part of normalised vector.
     * For example: -0.8, 0.01, -0.2 would become -1, 0, 0.
     *
     * The result is always a unit vector along a single axis, with the sign of the component that
     * was kept. If the x or z component has a magnitude greater than one, the y axis is used as
     * the dominant axis instead.
     *
     * @param vec The vector to simplify.
     * @return The vector, simplified.
     */
    @JvmStatic
    fun simplifyVector(vec: Vector): Vector {
        val x = abs(vec.x)
        val y = abs(vec.y)
        val z = abs(vec.z)
        val max = if (x > 1 || z > 1) y else maxOf(a = x, b = y, c = z)

        return when (max) {
            x -> if (vec.x < 0) Vector(-1.0, 0.0, 0.0) else Vector(1.0, 0.0, 0.0)
            y -> if (vec.y < 0) Vector(0.0, -1.0, 0.0) else Vector(0.0, 1.0, 0.0)
            else -> if (vec.z < 0) Vector(0.0, 0.0, -1.0) else Vector(0.0, 0.0, 1.0)
        }
    }

    /**
     * Get circle as relative vectors.
     *
     * The vectors are offsets from the centre and all lie in the horizontal plane, with a y
     * component of zero. A block is included if the rounded distance from the centre is at most
     * the radius. Results are cached per radius, and the returned array is the shared cached
     * instance, so it must not be modified.
     *
     * @param radius The radius, in blocks.
     * @return An array of [Vector]s.
     */
    @JvmStatic
    fun getCircle(radius: Int): Array<Vector> {
        CIRCLE_CACHE[radius]?.let { return it }

        val vectors = ArrayList<Vector>()

        for (zOffset in -radius..radius) {
            for (xOffset in -radius..radius) {
                val x = xOffset.toDouble()
                val z = zOffset.toDouble()
                if (sqrt(x * x + z * z).roundToLong() <= radius) {
                    vectors.add(Vector(x, 0.0, z))
                }
            }
        }

        return vectors.toTypedArray().also { CIRCLE_CACHE[radius] = it }
    }

    /**
     * Get square as relative vectors.
     *
     * The vectors are offsets from the centre and all lie in the horizontal plane, with a y
     * component of zero. The square spans from -radius to radius inclusive on both axes, so it
     * contains (2 * radius + 1)² vectors.
     *
     * @param radius The radius of the square, in blocks.
     * @return An array of [Vector]s.
     */
    @JvmStatic
    fun getSquare(radius: Int): Array<Vector> {
        val vectors = ArrayList<Vector>()

        for (zOffset in -radius..radius) {
            for (xOffset in -radius..radius) {
                vectors.add(Vector(xOffset, 0, zOffset))
            }
        }

        return vectors.toTypedArray()
    }

    /**
     * Get cube as relative vectors.
     *
     * The vectors are offsets from the centre, spanning from -radius to radius inclusive on all
     * three axes, so the cube contains (2 * radius + 1)³ vectors.
     *
     * @param radius The radius of the cube, in blocks.
     * @return An array of [Vector]s.
     */
    @JvmStatic
    fun getCube(radius: Int): Array<Vector> {
        val vectors = ArrayList<Vector>()

        for (y in -radius..radius) {
            for (z in -radius..radius) {
                for (x in -radius..radius) {
                    vectors.add(Vector(x, y, z))
                }
            }
        }

        return vectors.toTypedArray()
    }

    /**
     * Get if a vector is a safe velocity.
     *
     * A velocity is considered safe if the x, y and z components all have a magnitude of less
     * than 4.
     *
     * @param vec The vector to check.
     * @return If safe.
     */
    @JvmStatic
    fun isSafeVelocity(vec: Vector): Boolean = listOf(vec.x, vec.y, vec.z).all { abs(it) < MAX_SAFE_VELOCITY }
}
