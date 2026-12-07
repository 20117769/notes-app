package service

import model.Note
import persistence.Serializer

class NoteService(serializerType: Serializer) {

    private var serializer: Serializer = serializerType
    private var notes = ArrayList<Note>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    fun addNote(note: Note) {
        note.id = getId()
        note.isArchived = false
        notes.add(note)
    }

    fun getNotes(): List<Note> {
        return notes
    }

    fun getActiveNotes(): List<Note> = notes.filter { !it.isArchived }

    fun getArchivedNotes(): List<Note> = notes.filter { it.isArchived }

    fun getNotesByCategory(category: String): List<Note> =
        notes.filter { it.category.equals(category, ignoreCase = true) }

    fun getNotesByPriority(priority: Int): List<Note> = notes.filter { it.priority == priority }

    fun searchByTitle(searchString: String): List<Note> =
        notes.filter { it.title.contains(searchString, ignoreCase = true) }

    fun deleteNote(id: Int): Boolean {
        return notes.removeIf {it.id == id}
    }

    fun updateNote(id: Int, updated: Note): Boolean{
        val index = notes.indexOfFirst {it.id == id}
        if (index != -1) {
            updated.id = id
            notes[index] = updated
            return true
        }
        return false
    }

    fun findNote(id: Int): Note? = notes.find {it.id == id}

    fun archiveNote(id: Int): Boolean {
        val note = findNote(id)
        if (note != null && !note.isArchived) {
            note.isArchived = true
            return true
        }
        return false
    }

    fun numberOfNotes(): Int = notes.size

    fun numberOfArchivedNotes(): Int = notes.asSequence().count { it.isArchived }

    fun numberOfActiveNotes(): Int = notes.asSequence().count { !it.isArchived }

    fun numberOfNotesByCategory(category: String): Int = notes.asSequence().count { it.category == category }

    fun numberOfNotesByPriority(priority: Int): Int = notes.asSequence().count { it.priority == priority }

    fun load() {
        val array = serializer.read(Array<Note>::class.java)
        notes = array.toCollection(ArrayList())
        lastId = (notes.maxOfOrNull { it.id } ?: -1) + 1
    }

    @Throws(Exception::class)
    fun store() {
        serializer.write(notes)
    }
}
