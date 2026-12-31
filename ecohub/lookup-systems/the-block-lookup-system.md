---
title: The Block Lookup System
sidebar_position: 2
---

## What is the Block Lookup System?

The block lookup system is how blocks are loaded from configs. It's designed to be extremely flexible and intuitive, allowing you to use custom blocks, block states, modifiers, etc. wherever you want, without having to worry about what plugin they're from.

Anywhere you need to use blocks, you can use this system. To look up a block, you need a key, and optional modifiers.

## Keys Explained

In each string is the key for a block. A key looks one of a few ways

- A vanilla minecraft material ID: (e.g. `stone`)
- A block from an external plugin: (e.g. `nexo:ruby_ore`), See [External Integrations](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-external-item-integrations) for more info
- A block tag: (e.g. `#logs` or `#wool`)

#### Extra syntax

- `?` between two blocks means 'try to use the first block, but if it doesn't exist, use the second block'. You can chain these together.
- `||` groups two blocks, allowing either one of them to be used. You can chain these together.

### Vanilla Materials

By default, a vanilla material (e.g. `oak_log`) will not accept custom blocks with the same material. For example, if you have a Nexo block with `oak_log` as its base material,
then that block will not be recognised as an `oak_log`.

If you want custom blocks to be accepted, place a `*` at the start, so `"oak_log"` becomes `"*oak_log"`.

### Block Tags

Block tags are groups of blocks. A list of vanilla tags can be found [here](https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/Tag.html), and you can use them with `#tag`, e.g. `#logs`. These are especially useful in filters and conditions where you may use the same lists of blocks in different places.

You can create your own tags in [tags.yml](https://hub.auxilor.io/wiki/eco/the-item-lookup-system-the-item-lookup-system#item-tags) too, use `#eco:<tag_id>` to reference these.

### From the EcoPlugins suite

<!-- scanned-keys: block eco -->

### From third-party plugins

<!-- scanned-keys: block external -->

## Modifiers

Blocks can have modifiers applied to them to match or set specific block states. Add modifiers after the block key, separated by spaces.

The same modifier name can sometimes mean different things depending on the block, such as `face`, `shape`, and `mode`.

<!-- scanned-args: block -->

## Examples

Here are some practical examples combining keys and modifiers:

- `oak_stairs direction:north shape:straight waterlogged`: north-facing straight oak stairs, waterlogged.
- `oak_door direction:east hinge:left open bisected:bottom`: open oak door, east-facing, left hinge, bottom half.
- `wheat age:7`: fully grown wheat.
- `oak_log axis:x`: sideways oak log.
- `oak_slab slab:double waterlogged`: double oak slab, waterlogged.
- `nexo:ruby_ore`: a custom Nexo block.
- `candle lit quantity:4`: four lit candles.
- `vine face:north face:west`: vine attached to north and west faces.
