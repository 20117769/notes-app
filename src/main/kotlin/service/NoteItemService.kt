package service

import model.NoteItem
import persistence.Serializer

/**
 * Manages the links between notes and items. Each link is a [NoteItem].
 * It uses a [Serializer] to save the links to a file and load them back.
 *
 * @property serializer the serializer used to read and write the links.
 * @constructor creates a service with no links that uses [serializerType] to store them.
 */
class NoteItemService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType
    private var noteItems = ArrayList<NoteItem>()

    /**
     * @return all the links between notes and items.
     */
    fun getNoteItems(): List<NoteItem> = noteItems

    /**
     * Puts an item on a note. The same item cannot be put on the same note twice.
     *
     * @param noteId the id of the note.
     * @param itemId the id of the item.
     * @return `true` if the link was added, `false` if it already exists.
     */
    fun addItemToNote(
        noteId: Int,
        itemId: Int,
    ): Boolean {
        if (noteItems.any { it.noteId == noteId && it.itemId == itemId }) {
            return false
        }
        noteItems.add(NoteItem(noteId, itemId))
        return true
    }

    /**
     * @param noteId the id of the note.
     * @return the ids of the items that are on that note.
     */
    fun getItemIdsForNote(noteId: Int): List<Int> = noteItems.filter { it.noteId == noteId }.map { it.itemId }

    /**
     * @return the number of links.
     */
    fun numberOfNoteItems(): Int = noteItems.size

    /**
     * Loads the links from the file.
     */
    fun load() {
        val array = serializer.read(Array<NoteItem>::class.java)
        noteItems = array.toCollection(ArrayList())
    }

    /**
     * Saves the links to the file.
     */
    @Throws(Exception::class)
    fun store() {
        serializer.write(noteItems)
    }
}
