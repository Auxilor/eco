---
title: "minecraft:non_tame_random"
---

Target a random non-tame entity.

## Example config

```yaml
- key: minecraft:non_tame_random
  priority: 0
  args:
    target: cow # The entity lookup string for the entities to attack.
    checkVisibility: true # If visibility should be checked.
    targetFilter: "cow baby" # Optional. An entity lookup string that targets must also match.
```

:::warning
`target` is one entity lookup string, not a list. The goal currently loads only when the config also has a `targetClass` key, so add `targetClass: cow` (any value) beside `target` until this is fixed.
:::
