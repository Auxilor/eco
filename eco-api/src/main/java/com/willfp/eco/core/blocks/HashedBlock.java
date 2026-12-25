package com.willfp.eco.core.blocks;

import java.util.Objects;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A block, its data when it was hashed, and its hash.
 */
public final class HashedBlock {
    /**
     * The block.
     */
    private final Block block;

    /**
     * The data of the block when it was hashed.
     */
    private final BlockData data;

    /**
     * The hash.
     */
    private final int hash;

    /**
     * Create new hashed block.
     *
     * @param block The block.
     * @param data  The block data.
     * @param hash  The hash.
     */
    private HashedBlock(@NotNull final Block block,
                        @NotNull final BlockData data,
                        final int hash) {
        this.block = block;
        this.data = data;
        this.hash = hash;
    }

    /**
     * Get the block.
     *
     * @return The Block.
     */
    public Block getBlock() {
        return this.block;
    }

    /**
     * Get the hash.
     *
     * @return The hash.
     */
    public int getHash() {
        return this.hash;
    }

    @Override
    public int hashCode() {
        return this.hash;
    }

    @Override
    public boolean equals(@Nullable final Object other) {
        if (!(other instanceof HashedBlock o)) {
            return false;
        }

        return o.hash == this.hash
                && o.block.getWorld().getName().equals(this.block.getWorld().getName())
                && o.block.getX() == this.block.getX()
                && o.block.getY() == this.block.getY()
                && o.block.getZ() == this.block.getZ()
                && o.data.equals(this.data);
    }

    /**
     * Hashed block from a block.
     *
     * @param block The block.
     * @return The hashed block.
     */
    public static HashedBlock of(@NotNull final Block block) {
        BlockData data = block.getBlockData();

        return new HashedBlock(
                block,
                data,
                Objects.hash(block.getWorld().getName(), block.getX(), block.getY(), block.getZ(), data)
        );
    }
}
