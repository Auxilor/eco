package wiki.ecohub.provider

/**
 * Adds to what the wiki shows for an [ExternalProviderLoader] on the list of supported plugins.
 *
 * A loader is listed without it, under a category that comes from the type of its provider. The wiki reads it from source,
 * so every value must be a string literal, and nothing of it is compiled.
 *
 * @property name        The name to show, if the plugin is known by another name than the one it loads under.
 * @property description What the integration does, in Markdown.
 * @property category    One more category to list the plugin under, such as `skills`.
 */
@Retention(AnnotationRetention.SOURCE)
@Target(AnnotationTarget.EXPRESSION)
annotation class IntegrationInfo(
    val name: String = "",
    val description: String = "",
    val category: String = ""
)
