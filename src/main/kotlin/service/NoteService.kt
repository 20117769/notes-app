package service

import model.Note
import persistence.Serializer

/**
 * Manages a list of [Note] objects: add, find, update, delete, archive, list, search and count them.
 * It uses a [Serializer] to save the notes to a file and load them back.
 *
 * @property serializer the serializer used to read and write the notes.
 * @constructor creates a service with an empty list of notes that uses [serializerType] to store them.
 */
class NoteService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType
    private var notes = ArrayList<Note>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    /**
     * Adds a [Note] to the list and gives it the next id. The note is not archived when it is added.
     *
     * @param note the note to add.
     */
    fun addNote(note: Note) {
        note.id = getId()
        note.isArchived = false
        notes.add(note)
    }

    /**
     * @return all the notes.
     */
    fun getNotes(): List<Note> = notes

    /**
     * @return the notes that are not archived.
     */
    fun getActiveNotes(): List<Note> = notes.filter { !it.isArchived }

    /**
     * @return the notes that are archived.
     */
    fun getArchivedNotes(): List<Note> = notes.filter { it.isArchived }

    /**
     * Finds the notes in a category, ignoring upper and lower case.
     *
     * @param category the category to look for.
     * @return the notes in that category.
     */
    fun getNotesByCategory(category: String): List<Note> = notes.filter { it.category.equals(category, ignoreCase = true) }

    /**
     * @param priority the priority to look for.
     * @return the notes with that priority.
     */
    fun getNotesByPriority(priority: Int): List<Note> = notes.filter { it.priority == priority }

    /**
     * Searches the notes by title, ignoring upper and lower case.
     *
     * @param searchString the text to look for in the titles.
     * @return the notes whose title contains [searchString].
     */
    fun searchByTitle(searchString: String): List<Note> = notes.filter { it.title.contains(searchString, ignoreCase = true) }

    /**
     * @param id the id of the note to delete.
     * @return `true` if a note was deleted, `false` if there is no note with that id.
     */
    fun deleteNote(id: Int): Boolean = notes.removeIf { it.id == id }

    /**
     * Replaces the note with the given id. The new note keeps that id.
     *
     * @param id the id of the note to replace.
     * @param updated the new details for the note.
     * @return `true` if the note was updated, `false` if there is no note with that id.
     */
    fun updateNote(
        id: Int,
        updated: Note,
    ): Boolean {
        val index = notes.indexOfFirst { it.id == id }
        if (index != -1) {
            updated.id = id
            notes[index] = updated
            return true
        }
        return false
    }

    /**
     * @param id the id of the note.
     * @return the note, or `null` if there is no note with that id.
     */
    fun findNote(id: Int): Note? = notes.find { it.id == id }

    /**
     * Archives a note.
     *
     * @param id the id of the note to archive.
     * @return `true` if the note was archived, `false` if it was not found or was already archived.
     */
    fun archiveNote(id: Int): Boolean {
        val note = findNote(id)
        if (note != null && !note.isArchived) {
            note.isArchived = true
            return true
        }
        return false
    }

    /**
     * @return the number of notes.
     */
    fun numberOfNotes(): Int = notes.size

    /**
     * @return the number of archived notes.
     */
    fun numberOfArchivedNotes(): Int = notes.asSequence().count { it.isArchived }

    /**
     * @return the number of notes that are not archived.
     */
    fun numberOfActiveNotes(): Int = notes.asSequence().count { !it.isArchived }

    /**
     * @param category the category to count.
     * @return the number of notes in that category.
     */
    fun numberOfNotesByCategory(category: String): Int = notes.asSequence().count { it.category == category }

    /**
     * @param priority the priority to count.
     * @return the number of notes with that priority.
     */
    fun numberOfNotesByPriority(priority: Int): Int = notes.asSequence().count { it.priority == priority }

    /**
     * Loads the notes from the file and carries on numbering from the highest id that was loaded.
     */
    fun load() {
        val array = serializer.read(Array<Note>::class.java)
        notes = array.toCollection(ArrayList())
        lastId = (notes.maxOfOrNull { it.id } ?: -1) + 1
    }

    /**
     * Saves the notes to the file.
     */
    @Throws(Exception::class)
    fun store() {
        serializer.write(notes)
    }
}
