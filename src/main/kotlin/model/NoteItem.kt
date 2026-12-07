package model

/**
 * The link between one [Note] and one [Item]. A note can have many items and an item can be on many notes.
 *
 * @property noteId the id of the note.
 * @property itemId the id of the item on that note.
 */
data class NoteItem(
    var noteId: Int = 0,
    var itemId: Int = 0,
)
