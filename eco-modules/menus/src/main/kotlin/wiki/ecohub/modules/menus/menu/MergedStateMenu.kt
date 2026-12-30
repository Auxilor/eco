package wiki.ecohub.modules.menus.menu

import org.bukkit.entity.Player

// To check in the future, I'm not sure if this is necessary functionality at all.
/**
 * A menu that reads state from two menus.
 *
 * State reads combine both, with [base] taking priority; writes go to [base] only; removals and clears apply to both.
 *
 * @param base The menu delegated to.
 * @param additional The menu whose state is merged in.
 */
class MergedStateMenu(
    private val base: Menu,
    private val additional: Menu
) : Menu by base {
    override fun getState(player: Player): Map<String, Any?> = base.getState(player) + additional.getState(player)

    override fun setState(player: Player, key: String, value: Any?) {
        base.setState(player, key, value)
    }

    override fun clearState(player: Player) {
        base.clearState(player)
        additional.clearState(player)
    }

    override fun removeState(player: Player, key: String) {
        base.removeState(player, key)
        additional.removeState(player, key)
    }
}
