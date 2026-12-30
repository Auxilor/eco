package wiki.ecohub.config.lang

import wiki.ecohub.config.Config
import wiki.ecohub.config.file.EcoLoadableConfig
import wiki.ecohub.config.file.LoadableConfig
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Text in a plugin's own configs replaced by the selected language.
 *
 * A language file's `configs` section holds one section per config in the plugin's folder,
 * named after the file without its extension, with the same paths as that config:
 * `configs.config.gui.close.name` replaces `gui.close.name` in `config.yml`. Where the language
 * sets a path, it wins over the config file; a path it leaves out reads from the config as usual.
 *
 * Only configs directly in the plugin's folder take overrides. Configs in subfolders, such as
 * one file per pet or enchantment, never do.
 */
object LangOverrides {
    /**
     * The language file section holding config overrides.
     */
    const val KEY_CONFIGS = "configs"

    /**
     * Apply the plugin's selected language to every config in its folder.
     *
     * @param plugin The plugin.
     */
    fun apply(plugin: EcoPlugin) {
        apply(plugin.langYml, plugin.getConfigHandler().getConfigs())
    }

    /**
     * Apply a language to configs, clearing the overrides of any config it has none for.
     *
     * @param lang    The language file.
     * @param configs The configs; only those directly in the plugin's folder take overrides.
     */
    fun apply(lang: Config, configs: List<LoadableConfig>) {
        val sections = lang.getSubsectionOrNull(KEY_CONFIGS)

        for (config in configs) {
            if (config !is EcoLoadableConfig || config.getResourcePath().count { it == '/' } != 1) {
                continue
            }

            config.setOverrides(sections?.getSubsectionOrNull(config.getName().substringBeforeLast('.')))
        }
    }
}
