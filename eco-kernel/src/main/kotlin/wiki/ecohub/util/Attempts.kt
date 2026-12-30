package wiki.ecohub.util

/**
 * Run [block], keeping any exception it throws in the result.
 *
 * Unlike [runCatching], a fatal [Error] such as running out of memory still propagates.
 *
 * @param T The type of the result.
 * @param block The code to run.
 * @return The result of [block], or the exception it threw.
 */
inline fun <T> attempt(block: () -> T): Result<T> = runCatching(block).onFailure { failure ->
    if (failure !is Exception) {
        throw failure
    }
}

/**
 * Run code that calls another plugin, keeping any exception it throws in the result.
 *
 * A [LinkageError] is kept too, as another version of that plugin may have a different API. Any
 * other [Error] still propagates.
 *
 * @param T The type of the result.
 * @param block The code to run.
 * @return The result of [block], or what it threw.
 */
inline fun <T> attemptExternal(block: () -> T): Result<T> = runCatching(block).onFailure { failure ->
    if (failure !is Exception && failure !is LinkageError) {
        throw failure
    }
}
