# How to contribute to eco

Open pull requests into `master`, from a new branch for each change. For anything large, ask in the
[Discord](https://discord.gg/ZcwpSsE) first.

## Setup

```bash
git clone https://github.com/Auxilor/eco
cd eco
./gradlew build
```

The build needs JDK 25. The plugin jar is copied to `bin/`. The [README](README.md#work-on-eco) lists what each folder
contains.

## Code

- Write everything in Kotlin.
- Add KDoc to everything that is not `private`. Use full, readable names.
- eco runs on Spigot, Paper and Folia, from Minecraft 1.21. Code that uses Paper-only API needs a Spigot path or a
  runtime check.
- eco compiles against the newest server API. Check the version with `Prerequisite.hasVersion` before you use anything
  that older versions do not have. Do not use reflection for this.
- Code for one Minecraft version belongs in `eco-nms`.
- Code for one feature or one group of integrations belongs in a module in `eco-modules`. Shared API belongs in
  `eco-kernel`.
- Add tests for new behaviour, and for bugs you fix.

## Module versions

Each module has its own `moduleVersion` in its `gradle.properties`. If your change alters the jar of a module that is
already released, raise its `moduleVersion` by one. The Build workflow lists the modules that need this.

## Pull requests

- Start the title with `feat:`, `fix:`, `chore:` or `docs:`.
- The Build and jvm-lint workflows must pass.
- If you change a config option, command, placeholder or permission, update the pages in `ecohub` too.
