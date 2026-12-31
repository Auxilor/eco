package wiki.ecohub.game.lookup

/**
 * Describes a lookup string argument for the wiki, which lists every argument in one table per lookup system.
 *
 * Put it on an arg parser or particle factory class, or on one in a list of them. Use it once for each argument that it
 * reads. The wiki reads it from source, so every value must be a string literal, and nothing of it is compiled.
 *
 * @property usage       How the argument is written, such as `trim:<material>:<pattern>`. Optional parts go in `[]`.
 * @property description What the argument does and the values it takes, in Markdown.
 * @property example     A lookup string that uses the argument.
 * @property appliesTo   What the argument works on, or empty if it works on everything.
 * @property since       The oldest Minecraft version with the argument, or empty if every supported version has it.
 */
@Repeatable
@Retention(AnnotationRetention.SOURCE)
@Target(AnnotationTarget.CLASS, AnnotationTarget.EXPRESSION)
annotation class LookupArg(
    val usage: String,
    val description: String,
    val example: String = "",
    val appliesTo: String = "",
    val since: String = ""
)
