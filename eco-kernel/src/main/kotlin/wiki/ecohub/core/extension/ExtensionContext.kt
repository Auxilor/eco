package wiki.ecohub.core.extension

import wiki.ecohub.core.plugin.EcoPlugin
import java.io.File

/**
 * Everything an [Extension] is created with.
 *
 * @property plugin     The plugin that owns the extension.
 * @property manifest   The extension's manifest.
 * @property jar        The extension's jar.
 * @property dataFolder The extension's own data folder.
 */
class ExtensionContext internal constructor(
    val plugin: EcoPlugin,
    val manifest: ExtensionManifest,
    val jar: File,
    val dataFolder: File
)
