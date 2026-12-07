package model

/**
 * An item that can be put on one or more notes, for example a task to do.
 *
 * @property id the unique id of the item, set by the service when it is added.
 * @property description what the item is about.
 * @property isCompleted `true` if the item has been completed.
 */
data class Item(
    var id: Int = 0,
    var description: String = "",
    var isCompleted: Boolean = false,
) {
    override fun toString(): String = "Item $id: $description (completed: $isCompleted)"
}
