package wiki.ecohub.core

/**
 * A minimal class to represent a version with semantic comparison.
 *
 * Versions are compared segment by segment, treating missing segments as zero, so that
 * `1.0` and `1.0.0` are equal. A version with no qualifier is considered greater
 * than the same version with one, and two qualified versions are compared by the qualifier
 * lexicographically, except for the build number of a `dev.N` qualifier, so that `1.0-dev.10`
 * is greater than `1.0-dev.9`.
 *
 * @param version The version string (e.g. "1.2.3" or "1.2.3-SNAPSHOT").
 */
open class Version(version: String) : Comparable<Version> {
    /**
     * The version string exactly as it was passed in.
     */
    private val raw: String = version

    /**
     * The numeric segments of the version, with unparseable segments treated as zero.
     */
    private val parts: IntArray

    /**
     * The qualifier after the first dash, or an empty string if there is none.
     */
    private val qualifier: String

    /**
     * The N of a `dev.N` qualifier, or null for any other qualifier.
     */
    private val devBuild: Int?

    init {
        val dashIndex = version.indexOf('-')
        val numeric = if (dashIndex >= 0) version.substring(startIndex = 0, endIndex = dashIndex) else version
        this.qualifier = if (dashIndex >= 0) version.substring(dashIndex + 1) else ""
        this.devBuild = DEV_QUALIFIER.matchEntire(this.qualifier)?.let { it.groupValues[1].toInt() }
        val segments = numeric.split(".")
        this.parts = IntArray(segments.size) { segments[it].toIntOrNull() ?: 0 }
    }

    /**
     * Implementation notes:
     * - `val thisHasQualifier = this.qualifier.isNotEmpty()`: No qualifier beats a qualifier (1.0 > 1.0-SNAPSHOT)
     * - `val thisText = ...`: Every dev build has the same text, so they sort together among other qualifiers
     */
    override fun compareTo(other: Version): Int {
        val maxLength = maxOf(a = this.parts.size, b = other.parts.size)
        for (i in 0 until maxLength) {
            val a = if (i < this.parts.size) this.parts[i] else 0
            val b = if (i < other.parts.size) other.parts[i] else 0
            if (a != b) {
                return a.compareTo(b)
            }
        }
        val thisHasQualifier = this.qualifier.isNotEmpty()
        val otherHasQualifier = other.qualifier.isNotEmpty()
        if (thisHasQualifier != otherHasQualifier) {
            return if (thisHasQualifier) -1 else 1
        }
        val thisText = if (this.devBuild != null) DEV_PREFIX else this.qualifier
        val otherText = if (other.devBuild != null) DEV_PREFIX else other.qualifier
        if (thisText != otherText) {
            return thisText.compareTo(otherText)
        }
        return compareValues(this.devBuild, other.devBuild)
    }

    /**
     * Whether this version satisfies a minimum required version, ignoring qualifiers.
     *
     * Qualifiers are build tags rather than versions behind, so `2026.34-local` and
     * `2026.34-SNAPSHOT` both satisfy a requirement of `2026.34`.
     *
     * @param required The minimum required version.
     * @return True if this version is at least the required version.
     */
    fun isAtLeast(required: Version): Boolean {
        val maxLength = maxOf(a = this.parts.size, b = required.parts.size)
        for (i in 0 until maxLength) {
            val a = if (i < this.parts.size) this.parts[i] else 0
            val b = if (i < required.parts.size) required.parts[i] else 0
            if (a != b) {
                return a > b
            }
        }
        return true
    }

    override fun toString(): String = raw

    override fun equals(other: Any?): Boolean {
        if (other === this) {
            return true
        }
        if (other !is Version) {
            return false
        }
        return compareTo(other) == 0
    }

    /**
     * Implementation notes:
     * - `var length = parts.size`: Normalize trailing zero parts so "1.0" and "1.0.0" hash identically
     */
    override fun hashCode(): Int {
        var length = parts.size
        while (length > 1 && parts[length - 1] == 0) {
            length--
        }
        val result = parts.copyOf(length).contentHashCode()
        return if (qualifier.isEmpty()) result else 31 * result + qualifier.hashCode()
    }

    private companion object {
        private const val DEV_PREFIX = "dev."

        /**
         * At most nine digits, so the number always fits an Int. No leading zeros, so versions that are
         * equal have the same qualifier.
         */
        private val DEV_QUALIFIER = Regex("dev\\.(0|[1-9][0-9]{0,8})")
    }
}
