---
title: How to Configure Plugin Language
sidebar_position: 11
---
## Setting the language

Every eco plugin takes its language from one setting in `/plugins/eco/config.yml`:

```yaml
language: english
```

This one key sets the language for eco and for every eco plugin on the server. There is no per-plugin setting. Restart the server after you change it: `/ecocore reload` does not switch language.

## Shipped languages

| `language` | Language |
| --- | --- |
| `english` | English (the default) |
| `german` | German |
| `spanish` | Spanish |
| `french` | French |
| `italian` | Italian |
| `polish` | Polish |
| `brazilian_portuguese` | Portuguese (Brazil) |
| `russian` | Russian |
| `turkish` | Turkish |
| `simplified_chinese` | Chinese (Simplified) |

Each plugin keeps its language files in its own `lang` folder, for example `/plugins/EcoPets/lang/german.yml`. The value of `language` is the file name without `.yml`.

## Adding your own language

To add a language that is not shipped, copy `english.yml` in a plugin's `lang` folder to a new name, such as `dutch.yml`, translate the values, and set `language: dutch`. Do this for each plugin you want in that language.

Only translate the values. Keep the keys (`no-permission:`), placeholders (`%player%`) and colour codes (`&c`) as they are.

If you had a `lang.yml` from before languages were added, eco moved it to `lang/existing.yml`. Set `language: existing` to keep using it.

## Missing keys and missing languages

- **A key missing from a language file:** when the plugin loads, eco adds the missing message keys to the file. It copies them from that language's shipped file, or from English if there is none (for example, in a language you added). A plugin update that adds new messages adds them to your files the same way. eco never removes keys from a language file.
- **A plugin without the selected language:** that plugin uses `english` and logs a warning. The other plugins still use the selected language.
- **A config path missing from the `configs` section:** the text in the config file is used. See below.

## Translating config text

Chat messages live in the language files. A lot of what players see is in each plugin's config files instead: GUI titles, button names and lore in `config.yml`. A language file can replace that text with a `configs` section.

Under `configs`, write the config file name without `.yml`, then the same path as in that file. For example, EcoPets' `config.yml` has:

```yaml
gui:
  close:
    item: barrier
    name: "&cClose"
```

To show that button in German, add this to `/plugins/EcoPets/lang/german.yml`:

```yaml
configs:
  config:
    gui:
      close:
        name: "&cSchließen"
```

How overrides work:

- **The language file always wins.** Where the language file sets a path, that text is used, even if you change the same path in the config file. To change overridden text, edit it in the language file.
- **Paths you leave out use the config file.** You only need to list the text you want to replace. `item: barrier` above still comes from `config.yml`.
- **Lists are replaced whole.** A `lore` in the language file replaces the whole lore, not single lines.
- **Only the plugin's own config files can be overridden:** files directly in the plugin's folder, such as `config.yml`. Files in subfolders, such as one file per pet, enchantment or skill, are not translated: edit their text in the files themselves.
- **Reloading picks up changes.** After you edit a language file, run the plugin's reload command.

Shipped language files may already override some config text. You can change or remove any of those overrides in the file.
