package wiki.ecohub.core.stdlib

/**
 * Utilities / API methods for classes.
 */
object ClassUtils {
    /**
     * Get if a class exists.
     *
     * @param className The class to check.
     * @return If the class exists.
     * @see Class.forName
     */
    @JvmStatic
    fun exists(className: String): Boolean {
        return try {
            Class.forName(className)
            true
        } catch (_: ClassNotFoundException) {
            false
        }
    }
}
