package service

import model.NoteItem

class NoteItemService {

    private var noteItems = ArrayList<NoteItem>()

    fun getNoteItems(): List<NoteItem> = noteItems

    fun addItemToNote(noteId: Int, itemId: Int): Boolean {
        if (noteItems.any { it.noteId == noteId && it.itemId == itemId }) {
            return false
        }
        noteItems.add(NoteItem(noteId, itemId))
        return true
    }

    fun getItemIdsForNote(noteId: Int): List<Int> =
        noteItems.filter { it.noteId == noteId }.map { it.itemId }

    fun numberOfNoteItems(): Int = noteItems.size
}
