package wiki.ecohub.ui.text

import wiki.ecohub.core.Eco
import wiki.ecohub.data.cache.EcoCache
import java.time.Duration
import java.util.regex.Pattern

/**
 * Utilities / API methods for patterns.
 */
object PatternUtils {
    /**
     * Cache of compiled literal patterns, expiring after the number of minutes configured under
     * `literal-cache-ttl` in eco's config since the pattern was last used.
     */
    private val LITERAL_PATTERN_CACHE = EcoCache.builder<String, Pattern>()
        .expireAfterAccess(Duration.ofMinutes(Eco.get().getEcoPlugin().configYml.getInt("literal-cache-ttl").toLong()))
        .build()

    /**
     * Compile a literal pattern.
     *
     * The string is compiled with [Pattern.LITERAL], so regex metacharacters in it carry no
     * special meaning. Compiled patterns are cached and reused, so this is cheaper than calling
     * [Pattern.compile] repeatedly with the same string.
     *
     * @param pattern The literal string to match.
     * @return The compiled pattern.
     */
    @JvmStatic
    fun compileLiteral(pattern: String): Pattern = LITERAL_PATTERN_CACHE.get(pattern) { Pattern.compile(it, Pattern.LITERAL) }
}
