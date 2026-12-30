package wiki.ecohub.modules.menus.component

import kotlin.properties.Delegates

/** A [GUIComponent] that stores the maximum rows and columns it is given on init. */
open class AutofillComponent : GUIComponent {
    /**
     * The most rows this component can use, set on init.
     */
    protected var maxRows by Delegates.notNull<Int>()
        private set
    /**
     * The most columns this component can use, set on init.
     */
    protected var maxColumns by Delegates.notNull<Int>()
        private set

    override fun getRows() = maxRows
    override fun getColumns() = maxColumns

    override fun init(maxRows: Int, maxColumns: Int) {
        this.maxRows = maxRows
        this.maxColumns = maxColumns
    }
}
