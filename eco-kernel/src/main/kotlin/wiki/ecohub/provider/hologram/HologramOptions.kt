package wiki.ecohub.provider.hologram

import wiki.ecohub.provider.hologram.HologramOptions.Companion.defaults
import java.util.Collections

/**
 * Immutable rendering options for a hologram.
 *
 * Instances are created through [builder] or [defaults], and map onto the
 * properties of the text display entity that backs the hologram.
 *
 * @see HologramManager.createHologram
 */
class HologramOptions private constructor(builder: Builder) {
    /**
     * The text lines shown by the hologram, top to bottom, as an unmodifiable copy.
     */
    val contents: List<String> = Collections.unmodifiableList(ArrayList(builder.contents))

    /**
     * How the hologram rotates relative to the viewer.
     */
    val billboard: Billboard = builder.billboard

    /**
     * The uniform scale of the hologram, where 1.0 is the default size.
     */
    val scale: Float = builder.scale

    /**
     * The ARGB background colour, or null to use the client default background.
     */
    val backgroundColor: Int? = builder.backgroundColor

    /**
     * If the text is rendered with a drop shadow.
     */
    private val textShadow: Boolean = builder.textShadow

    /**
     * If the text is visible through blocks.
     */
    private val seeThrough: Boolean = builder.seeThrough

    /**
     * The text opacity 0-255 as a signed byte, or null to leave the client default (fully opaque).
     */
    val textOpacity: Byte? = builder.textOpacity

    /**
     * The view range multiplier applied to the client's entity render distance, where 1.0 is the default.
     */
    val viewRange: Float = builder.viewRange

    /**
     * The horizontal alignment of the text lines.
     */
    val alignment: TextAlignment = builder.alignment

    /**
     * The maximum line width in pixels before text wraps, or null to leave the client default.
     */
    val lineWidth: Int? = builder.lineWidth

    /**
     * If the hologram is shown to all players by default.
     *
     * If true, [Hologram.hide] opts individual players out.
     * If false, the hologram is shown to nobody until
     * [Hologram.show] opts them in.
     */
    val isVisibleByDefault: Boolean = builder.visibleByDefault

    /**
     * Get if the text is rendered with a drop shadow.
     *
     * @return If the text has a shadow.
     */
    fun hasTextShadow(): Boolean = textShadow

    /**
     * Get if the text is visible through blocks.
     *
     * @return If the text is see-through.
     */
    fun isSeeThrough(): Boolean = seeThrough

    /**
     * Create a builder initialized with the values of these options.
     *
     * @return A new builder pre-populated with this options' values.
     */
    fun toBuilder(): Builder {
        return Builder()
            .contents(this.contents)
            .billboard(this.billboard)
            .scale(this.scale)
            .backgroundColor(this.backgroundColor)
            .textShadow(this.textShadow)
            .seeThrough(this.seeThrough)
            .textOpacity(this.textOpacity)
            .viewRange(this.viewRange)
            .alignment(this.alignment)
            .lineWidth(this.lineWidth)
            .visibleByDefault(this.isVisibleByDefault)
    }

    /**
     * Builder for [HologramOptions].
     */
    class Builder {
        /**
         * The text lines of the hologram, empty by default.
         */
        internal var contents: List<String> = Collections.synchronizedList(ArrayList())

        /**
         * The billboard mode, [Billboard.CENTER] by default.
         */
        internal var billboard: Billboard = Billboard.CENTER

        /**
         * The uniform scale, 1.0 by default.
         */
        internal var scale: Float = 1.0f

        /**
         * The ARGB background colour, null (client default) by default.
         */
        internal var backgroundColor: Int? = null

        /**
         * If the text has a drop shadow, false by default.
         */
        internal var textShadow: Boolean = false

        /**
         * If the text is visible through blocks, false by default.
         */
        internal var seeThrough: Boolean = false

        /**
         * The text opacity, null (client default) by default.
         */
        internal var textOpacity: Byte? = null

        /**
         * The view range multiplier, 1.0 by default.
         */
        internal var viewRange: Float = 1.0f

        /**
         * The text alignment, [TextAlignment.CENTER] by default.
         */
        internal var alignment: TextAlignment = TextAlignment.CENTER

        /**
         * The maximum line width in pixels, null (client default) by default.
         */
        internal var lineWidth: Int? = null

        /**
         * If the hologram is shown to all players by default, true by default.
         */
        internal var visibleByDefault: Boolean = true

        /**
         * Set the text lines of the hologram.
         *
         * The list is copied, so later modifications to it do not affect the builder.
         *
         * @param contents The text lines, top to bottom.
         * @return This builder.
         */
        fun contents(contents: List<String>): Builder {
            this.contents = ArrayList(contents)
            return this
        }

        /**
         * Set how the hologram rotates relative to the viewer.
         *
         * @param billboard The billboard mode.
         * @return This builder.
         */
        fun billboard(billboard: Billboard): Builder {
            this.billboard = billboard
            return this
        }

        /**
         * Set the uniform scale of the hologram.
         *
         * @param scale The scale, where 1.0 is the default size.
         * @return This builder.
         */
        fun scale(scale: Float): Builder {
            this.scale = scale
            return this
        }

        /**
         * Set the background colour of the hologram.
         *
         * @param backgroundColor The ARGB colour, or null to use the client default background.
         * @return This builder.
         */
        fun backgroundColor(backgroundColor: Int?): Builder {
            this.backgroundColor = backgroundColor
            return this
        }

        /**
         * Set if the text is rendered with a drop shadow.
         *
         * @param textShadow If the text should have a shadow.
         * @return This builder.
         */
        fun textShadow(textShadow: Boolean): Builder {
            this.textShadow = textShadow
            return this
        }

        /**
         * Set if the text is visible through blocks.
         *
         * @param seeThrough If the text should be see-through.
         * @return This builder.
         */
        fun seeThrough(seeThrough: Boolean): Builder {
            this.seeThrough = seeThrough
            return this
        }

        /**
         * Set the text opacity.
         *
         * @param textOpacity The opacity, or null to leave the client default.
         * @return This builder.
         */
        fun textOpacity(textOpacity: Byte?): Builder {
            this.textOpacity = textOpacity
            return this
        }

        /**
         * Set the view range multiplier applied to the client's entity render distance.
         *
         * @param viewRange The view range, where 1.0 is the default.
         * @return This builder.
         */
        fun viewRange(viewRange: Float): Builder {
            this.viewRange = viewRange
            return this
        }

        /**
         * Set the horizontal alignment of the text lines.
         *
         * @param alignment The alignment.
         * @return This builder.
         */
        fun alignment(alignment: TextAlignment): Builder {
            this.alignment = alignment
            return this
        }

        /**
         * Set the maximum line width in pixels before text wraps.
         *
         * @param lineWidth The line width, or null to leave the client default.
         * @return This builder.
         */
        fun lineWidth(lineWidth: Int?): Builder {
            this.lineWidth = lineWidth
            return this
        }

        /**
         * Set if the hologram is shown to all players by default.
         *
         * @param visibleByDefault If visible by default.
         * @return This builder.
         * @see HologramOptions.isVisibleByDefault
         */
        fun visibleByDefault(visibleByDefault: Boolean): Builder {
            this.visibleByDefault = visibleByDefault
            return this
        }

        /**
         * Build the hologram options.
         *
         * @return The created options.
         */
        fun build(): HologramOptions = HologramOptions(this)
    }

    /**
     * Static members of [HologramOptions].
     */
    companion object {
        /**
         * Create a new builder with all values set to their defaults.
         *
         * @return The builder.
         */
        @JvmStatic
        fun builder(): Builder = Builder()

        /**
         * Get hologram options with every value left at its default, and no contents.
         *
         * @return The default options.
         */
        @JvmStatic
        fun defaults(): HologramOptions = builder().build()
    }
}
