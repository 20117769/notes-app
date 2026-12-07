package model

/**
 * A note with a title, a body, a priority and a category.
 *
 * @property id the unique id of the note, set by the service when it is added.
 * @property title the title of the note.
 * @property body the text of the note.
 * @property priority the priority of the note, from 1 to 5.
 * @property category the category of the note, for example Work or Home.
 * @property isArchived `true` if the note has been archived.
 */
data class Note(
    var id: Int = 0,
    var title: String = "",
    var body: String = "",
    var priority: Int = 0,
    var category: String = "",
    var isArchived: Boolean = false,
) {
    override fun toString(): String =
        """Note:
        |ID = $id
        |Title = $title
        |Body = $body
        |Priority = $priority
        |Category = $category
        |IsArchived = $isArchived
        """.trimMargin()
}
