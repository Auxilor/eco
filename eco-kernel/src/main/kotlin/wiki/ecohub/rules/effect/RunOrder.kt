package wiki.ecohub.rules.effect


/*
Implementation note:

Run order works with EffectList and EffectBlockList to make sure that
effects run in the order that they are meant to. Because in eco
effects are done via effect groups and blocks rather than ConfiguredEffect,
this is done twice.

First, EffectList orders all the effect groups by their average weight,
and then each effect group is itself ordered by the weight of each effect.

The weight values here are completely arbitrary. I don't even know if you need
to have them more spaced out at the ends, but it makes sense in my head, and
if it works, then I'm not going to waste time thinking about it.
 */

/**
 * When an effect runs relative to other effects in the same block.
 *
 * @property weight The sort weight; lower runs first.
 */
enum class RunOrder(
    val weight: Int
) {
    /** Run absolutely first. Only use in exceptional circumstances. */
    START(weight = -5),

    /** Run early. */
    EARLY(weight = -2),

    /** Run in the middle (default) */
    NORMAL(weight = 0),

    /** Run late. */
    LATE(weight = 2),

    /** Run right at the end. Only use in exceptional circumstances. */
    END(weight = 5)
}
