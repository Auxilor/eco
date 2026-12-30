package wiki.ecohub.math.expression

import java.util.function.ToDoubleFunction

/**
 * A set of variables and functions against which expressions can be compiled.
 *
 * Create one with `Eco.get().createExpressionEnvironment()`.
 *
 * Environments are immutable once built and safe to share across threads.
 *
 * ```
 * ExpressionEnvironment env = Eco.get().createExpressionEnvironment()
 *         .variables("x", "y", "z")
 *         .function("noise3", 3, args -> noise.get(args[0], args[1], args[2]))
 *         .build();
 *
 * CompiledExpression expr = env.compileOrThrow("noise3(x, y, z) * 0.5 + clamp(y / 64, 0, 1)");
 *
 * double result = expr.evaluate(x, y, z);
 * ```
 */
interface ExpressionEnvironment {
    /**
     * Compile an expression, returning null if it is invalid.
     *
     * @param expression The expression.
     * @return The compiled expression, or null if it failed to compile.
     */
    fun compile(expression: String): CompiledExpression?

    /**
     * Compile an expression, throwing if it is invalid.
     *
     * Prefer this when failure should be loud, for example when validating configuration at load
     * time.
     *
     * @param expression The expression.
     * @return The compiled expression.
     * @throws ExpressionCompilationException If the expression failed to compile.
     */
    @Throws(ExpressionCompilationException::class)
    fun compileOrThrow(expression: String): CompiledExpression

    /**
     * Builds [ExpressionEnvironment]s.
     *
     * Builders are mutable and are not safe for concurrent use.
     */
    interface Builder {
        /**
         * Declare the variable names available to compiled expressions.
         *
         * The order given is the positional order used by
         * [CompiledExpression.evaluate]. Calling this a second time replaces the
         * previous set rather than adding to it.
         *
         * @param names The variable names.
         * @return This builder.
         */
        fun variables(vararg names: String): Builder

        /**
         * Register a custom function of fixed arity.
         *
         * The function is treated as deterministic.
         *
         * **The argument array passed to the function is pooled and reused.** Implementations
         * must not retain a reference to it beyond the call, and must read every value they need
         * before triggering any other expression evaluation.
         *
         * @param name     The function name.
         * @param arity    The exact number of arguments.
         * @param function The function.
         * @return This builder.
         */
        fun function(
            name: String,
            arity: Int,
            function: ToDoubleFunction<DoubleArray>
        ): Builder

        /**
         * Register a variadic custom function.
         *
         * The function is treated as deterministic and accepts any number of arguments, including
         * zero.
         *
         * **The argument array passed to the function is pooled and reused.** Implementations
         * must not retain a reference to it beyond the call, and must read every value they need
         * before triggering any other expression evaluation.
         *
         * @param name     The function name.
         * @param function The function.
         * @return This builder.
         */
        fun function(
            name: String,
            function: ToDoubleFunction<DoubleArray>
        ): Builder

        /**
         * Register a custom function of fixed arity, declaring whether it is deterministic.
         *
         * Pass false if the function's result can differ for identical arguments, for example
         * because it draws on randomness or mutable external state. Any expression calling a
         * non-deterministic function reports [CompiledExpression.isDeterministic] as false.
         *
         * **The argument array passed to the function is pooled and reused.** Implementations
         * must not retain a reference to it beyond the call, and must read every value they need
         * before triggering any other expression evaluation.
         *
         * @param name          The function name.
         * @param arity         The exact number of arguments.
         * @param function      The function.
         * @param deterministic Whether the function is deterministic.
         * @return This builder.
         */
        fun function(
            name: String,
            arity: Int,
            function: ToDoubleFunction<DoubleArray>,
            deterministic: Boolean
        ): Builder

        /**
         * Build the environment.
         *
         * @return The environment.
         * @throws IllegalArgumentException If a custom function name collides with a built-in
         *                                  function, a unary operator, a constant, a declared
         *                                  variable, or another custom function.
         */
        fun build(): ExpressionEnvironment
    }
}
