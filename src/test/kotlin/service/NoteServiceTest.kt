package service

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import model.Note
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested


class NoteServiceTest {

    private lateinit var emptyNoteService: NoteService
    private lateinit var populatedNoteService: NoteService
    private lateinit var note1: Note
    private lateinit var note2: Note
    private lateinit var note3: Note
    private lateinit var note4: Note
    private lateinit var note5: Note

    @BeforeEach
    fun setUp() {
        note1 = Note(0, "Test1", "Body1", 1, "Work", false)
        note2 = Note(0, "Test2", "Body2", 2, "Home", true)
        note3 = Note(0, "Test3", "Body3", 3, "College", false)
        note4 = Note(0, "Test4", "Body4", 4, "Social", true)
        note5 = Note(0, "Test5", "Body5", 5, "Work", false)

        emptyNoteService = NoteService()
        populatedNoteService = NoteService()

        populatedNoteService.addNote(note1)
        populatedNoteService.addNote(note2)
        populatedNoteService.addNote(note3)
        populatedNoteService.addNote(note4)
    }

    @Nested
    inner class AddNotes {
        @Test
        fun `add note to an empty service increases size correctly`() {
            //val emptyNoteService = NoteService()
            //val note1 = Note(0, "Test1", "Body1", 1, "Work", false)
            assertEquals(0, emptyNoteService.getNotes().size)
            emptyNoteService.addNote(note1)
            assertEquals(1, emptyNoteService.getNotes().size)
        }

        @Test
        fun `add note to an populated service increases size correctly`() {
            //val populatedNoteService = NoteService()
            //val note1 = Note(0, "Test1", "Body1", 1, "Work", false)
            //val note2 = Note(1, "Test2", "Body2", 2, "Work", false)
            //val note3 = Note(2, "Test3", "Body3", 3, "Work", false)
            //val note4 = Note(3, "Test4", "Body4", 4, "Work", false)
            //populatedNoteService.addNote(note1)
            //populatedNoteService.addNote(note2)
            //populatedNoteService.addNote(note3)
            assertEquals(4, populatedNoteService.getNotes().size)
            populatedNoteService.addNote(note5)
            assertEquals(5, populatedNoteService.getNotes().size)
        }

        @Test
        fun `add note stores correct values`() {
            //val emptyNoteService = NoteService()
            //val note1 = Note(0, "Test1", "Body1", 1, "Work", false)
            //emptyNoteService.addNote(note1)
            val retrievedNote = populatedNoteService.getNotes().first()
            assertEquals("Test1", retrievedNote.title)
            assertEquals("Body1", retrievedNote.body)
            assertEquals(1, retrievedNote.priority)
            assertEquals("Work", retrievedNote.category)
        }

        @Test
        fun `add note sets isArchived to false`() {
            //val emptyNoteService = NoteService()
            //val note1 = Note(0, "Test1", "Body1", 1, "Work", false)
            //val note2 = Note(1, "Test2", "Body2", 2, "Work", true)

            //emptyNoteService.addNote(note1)
            //emptyNoteService.addNote(note2)

            val retrievedNote1 = populatedNoteService.getNotes()[0]
            val retrievedNote2 = populatedNoteService.getNotes()[1]

            assertEquals(false, retrievedNote1.isArchived)
            assertEquals(false, retrievedNote2.isArchived)
        }

        @Test
        fun `ensure ids remain unique after multiple inserts`() {
            //val emptyNoteService = NoteService()
            //val note1 = Note(0, "Test1", "Body1", 1, "Work", false)
            //val note2 = Note(0, "Test2", "Body2", 2, "Work", false)
            //val note3 = Note(0, "Test3", "Body3", 3, "Work", false)
            //val note4 = Note(0, "Test4", "Body4", 4, "Work", false)
            //emptyNoteService.addNote(note1)
            //emptyNoteService.addNote(note2)
            assertEquals(0, populatedNoteService.getNotes().first().id)
            assertEquals(1, populatedNoteService.getNotes()[1].id)
            //emptyNoteService.addNote(note3)
            //emptyNoteService.addNote(note4)
            assertEquals(2, populatedNoteService.getNotes()[2].id)
            assertEquals(3, populatedNoteService.getNotes()[3].id)
        }
    }

    @Nested
    inner class GetNotes {
        @Test
        fun `getNotes returns an empty list when service is empty`() {
            assertTrue(emptyNoteService.getNotes().isEmpty())
        }

        @Test
        fun `getNotes returns all notes when service is populated`() {
            val retrievedNoteService: List<Note>
            retrievedNoteService = populatedNoteService.getNotes()
            assertEquals(4, retrievedNoteService.size)
        }
    }

    //deleting an existing note returns true
    //deleting a non-existent note returns false
    //deleting from an empty service returns false
    //deleting an existing note reduces the number of notes by one
    //deleting an existing note removes the correct note
    //deleting an existing note does not remove other notes
    @Nested
    inner class DeleteNotes {
        @Test
        fun `delete an existing note returns true`(){
            assertTrue(populatedNoteService.deleteNote(0))
        }
        @Test
        fun `delete a non-existing note returns false`(){
            assertFalse(populatedNoteService.deleteNote(4))
        }
        @Test
        fun `deleting from an empty service returns false`(){
            assertFalse(emptyNoteService.deleteNote(0))
        }
        @Test
        fun `deleting an existing note reduces the number of notes by one`(){
            populatedNoteService.deleteNote(0)
            assertEquals(3, populatedNoteService.getNotes().size)

        }
        @Test
        fun `deleting an existing note removes the correct note`(){
            populatedNoteService.deleteNote(0)
            assertFalse(populatedNoteService.getNotes().any {it.id == 0})
        }
        @Test
        fun `deleting an existing note does not remove other notes`(){
            populatedNoteService.deleteNote(0)
            assertTrue(populatedNoteService.getNotes().any {it.id == 1})
            assertTrue(populatedNoteService.getNotes().any {it.id == 2})
            assertTrue(populatedNoteService.getNotes().any {it.id == 3})
        }
    }

//    updating an existing note returns true
//    updating a non existant note returns false
//    updating from an empty service returns false
//    updating an existing note change its stored values
//    updating an existing note does not change the number of notes
//    updating an existing note preserves its id (note: this one will fail and you will have to make changes to updateNotes)
    @Nested
    inner class UpdateNotes{
        @Test
        fun `updating an existing note returns true`(){
            val updated = Note(0,"Updated Title", "Updated Body", 2, "Updated Work", false)
            assertTrue(populatedNoteService.updateNote(0, updated))
        }
        @Test
        fun `updating a non existant note returns false`(){
            val updated = Note(0,"Updated Title", "Updated Body", 2, "Updated Work", false)
            assertFalse(populatedNoteService.updateNote(4, updated))
        }
        @Test
        fun `updating from an empty service returns false`(){
            val updated = Note(0,"Updated Title", "Updated Body", 2, "Updated Work", false)
            assertFalse(emptyNoteService.updateNote(0, updated))
        }

        @Test
        fun `updating an existing note change its stored values`(){
            val updated = Note(0,"Updated Title", "Updated Body", 1, "Updated Work", true)
            populatedNoteService.updateNote(1, updated)

            assertEquals("Updated Title", populatedNoteService.getNotes()[1].title)
            assertEquals("Updated Body", populatedNoteService.getNotes()[1].body)
            assertEquals(1, populatedNoteService.getNotes()[1].priority)
            assertEquals("Updated Work", populatedNoteService.getNotes()[1].category)
            assertEquals(true, populatedNoteService.getNotes()[1].isArchived)
        }

        @Test
        fun `updating an existing note does not change the number of notes`(){
            val sizeBefore = populatedNoteService.getNotes().size
            val updated = Note(0,"Updated Title", "Updated Body", 1, "Updated Work", true)
            populatedNoteService.updateNote(1, updated)
            assertEquals(sizeBefore, populatedNoteService.getNotes().size)
        }
        @Test
        fun `updating an existing note preserves its id`(){
            val updated = Note(67,"Updated Title", "Updated Body", 1, "Updated Work", true)
            populatedNoteService.updateNote(1, updated)
            assertEquals(1, populatedNoteService.getNotes()[1].id)
        }
    }
}








