package service

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import model.Note
import persistence.JSONSerializer
import persistence.XMLSerializer
import java.io.File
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

        emptyNoteService = NoteService(XMLSerializer(File("notes.xml")))
        populatedNoteService = NoteService(XMLSerializer(File("empty-notes.xml")))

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
            val retrievedNote = populatedNoteService.findNote(0)
            assertEquals("Test1", retrievedNote?.title)
            assertEquals("Body1", retrievedNote?.body)
            assertEquals(1, retrievedNote?.priority)
            assertEquals("Work", retrievedNote?.category)
        }

        @Test
        fun `add note sets isArchived to false`() {
            //val emptyNoteService = NoteService()
            //val note1 = Note(0, "Test1", "Body1", 1, "Work", false)
            //val note2 = Note(1, "Test2", "Body2", 2, "Work", true)

            //emptyNoteService.addNote(note1)
            //emptyNoteService.addNote(note2)

            val retrievedNote1 = populatedNoteService.findNote(0)
            val retrievedNote2 = populatedNoteService.findNote(1)

            assertEquals(false, retrievedNote1?.isArchived)
            assertEquals(false, retrievedNote2?.isArchived)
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
            //emptyNoteService.addNote(note3)
            //emptyNoteService.addNote(note4)
            val ids = populatedNoteService.getNotes().map { it.id }
            assertEquals(listOf(0, 1, 2, 3), ids)
            assertEquals(ids.size, ids.distinct().size)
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

        @Test
        fun `getActiveNotes returns only non archived notes`() {
            populatedNoteService.archiveNote(note1.id)
            populatedNoteService.archiveNote(note3.id)

            val activeList = populatedNoteService.getActiveNotes()

            assertEquals(2, activeList.size)
            assertTrue(activeList.all { !it.isArchived })
        }

        @Test
        fun `getActiveNotes returns empty list when no notes are stored`() {
            val activeList = emptyNoteService.getActiveNotes()
            assertTrue(activeList.isEmpty())
        }

        @Test
        fun `getActiveNotes returns empty list when all notes are archived`() {
            populatedNoteService.archiveNote(note1.id)
            populatedNoteService.archiveNote(note2.id)
            populatedNoteService.archiveNote(note3.id)
            populatedNoteService.archiveNote(note4.id)

            val activeList = populatedNoteService.getActiveNotes()

            assertTrue(activeList.isEmpty())
        }

        @Test
        fun `getActiveNotes returns all notes when none are archived`() {
            val activeList = populatedNoteService.getActiveNotes()

            assertEquals(4, activeList.size)
            assertTrue(activeList.none { it.isArchived })
        }

        @Test
        fun `getActiveNotes preserves correct count and content`() {
            populatedNoteService.archiveNote(note2.id)

            val activeList = populatedNoteService.getActiveNotes()

            assertEquals(3, activeList.size)
            assertTrue(activeList.all { !it.isArchived })

            assertTrue(activeList.contains(note1))
            assertTrue(activeList.contains(note3))
            assertTrue(activeList.contains(note4))
        }

        @Test
        fun `getNotesByCategory handles empty list`() {
            val result = emptyNoteService.getNotesByCategory("Work")
            assertTrue(result.isEmpty())
        }

        @Test
        fun `getNotesByCategory returns all matching notes when all match`() {
            emptyNoteService.addNote(Note(0, "A", "Body A", 1, "Work", false))
            emptyNoteService.addNote(Note(0, "B", "Body B", 2, "Work", false))
            emptyNoteService.addNote(Note(0, "C", "Body C", 3, "Work", false))

            assertEquals(3, emptyNoteService.numberOfNotes())
            val result = emptyNoteService.getNotesByCategory("Work")

            assertEquals(3, result.size)
            assertTrue(result.all { it.category == "Work" })
        }

        @Test
        fun `getNotesByCategory returns no notes when the category is not in the list`() {
            val result = populatedNoteService.getNotesByCategory("Invalid Category")
            assertTrue(result.isEmpty())
        }

        @Test
        fun `getNotesByCategory returns matching categories regardless of case`() {
            val result = populatedNoteService.getNotesByCategory("home")
            assertEquals(1, result.size)
            assertTrue(result.all { it.category == "Home" })
        }

        @Test
        fun `getNotesByCategory excludes notes whose categories do not match`() {
            assertEquals(4, populatedNoteService.numberOfNotes())

            val result = populatedNoteService.getNotesByCategory("Work")
            assertEquals(1, result.size)

            assertTrue(result.contains(note1))
            assertFalse(result.contains(note2))
            assertFalse(result.contains(note3))
            assertFalse(result.contains(note4))
        }

        @Test
        fun `getArchivedNotes returns empty list when no notes are stored`() {
            assertTrue(emptyNoteService.getArchivedNotes().isEmpty())
        }

        @Test
        fun `getArchivedNotes returns empty list when none are archived`() {
            assertTrue(populatedNoteService.getArchivedNotes().isEmpty())
        }

        @Test
        fun `getArchivedNotes returns only archived notes`() {
            populatedNoteService.archiveNote(note1.id)
            populatedNoteService.archiveNote(note3.id)

            val archivedList = populatedNoteService.getArchivedNotes()

            assertEquals(2, archivedList.size)
            assertTrue(archivedList.all { it.isArchived })
            assertTrue(archivedList.contains(note1))
            assertTrue(archivedList.contains(note3))
        }

        @Test
        fun `getArchivedNotes returns all notes when all are archived`() {
            populatedNoteService.archiveNote(note1.id)
            populatedNoteService.archiveNote(note2.id)
            populatedNoteService.archiveNote(note3.id)
            populatedNoteService.archiveNote(note4.id)

            assertEquals(4, populatedNoteService.getArchivedNotes().size)
        }

        @Test
        fun `getArchivedNotes excludes active notes`() {
            populatedNoteService.archiveNote(note2.id)

            val archivedList = populatedNoteService.getArchivedNotes()

            assertEquals(1, archivedList.size)
            assertTrue(archivedList.contains(note2))
            assertFalse(archivedList.contains(note1))
        }

        @Test
        fun `active and archived lists add up to the number of notes`() {
            populatedNoteService.archiveNote(note1.id)
            populatedNoteService.archiveNote(note4.id)

            val total = populatedNoteService.getActiveNotes().size + populatedNoteService.getArchivedNotes().size

            assertEquals(populatedNoteService.numberOfNotes(), total)
        }

        @Test
        fun `getNotesByPriority returns empty list when no notes are stored`() {
            assertTrue(emptyNoteService.getNotesByPriority(1).isEmpty())
        }

        @Test
        fun `getNotesByPriority returns the note with the matching priority`() {
            val result = populatedNoteService.getNotesByPriority(3)

            assertEquals(1, result.size)
            assertTrue(result.contains(note3))
        }

        @Test
        fun `getNotesByPriority returns all notes with the same priority`() {
            emptyNoteService.addNote(Note(0, "A", "Body A", 2, "Work", false))
            emptyNoteService.addNote(Note(0, "B", "Body B", 2, "Home", false))
            emptyNoteService.addNote(Note(0, "C", "Body C", 5, "Work", false))

            val result = emptyNoteService.getNotesByPriority(2)

            assertEquals(2, result.size)
            assertTrue(result.all { it.priority == 2 })
        }

        @Test
        fun `getNotesByPriority returns no notes when the priority is not used`() {
            assertTrue(populatedNoteService.getNotesByPriority(5).isEmpty())
        }

        @Test
        fun `getNotesByPriority excludes notes with other priorities`() {
            val result = populatedNoteService.getNotesByPriority(1)

            assertEquals(1, result.size)
            assertTrue(result.contains(note1))
            assertFalse(result.contains(note2))
            assertFalse(result.contains(note3))
            assertFalse(result.contains(note4))
        }

        @Test
        fun `getNotesByPriority includes archived notes`() {
            populatedNoteService.archiveNote(note3.id)

            val result = populatedNoteService.getNotesByPriority(3)

            assertEquals(1, result.size)
            assertTrue(result[0].isArchived)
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

            val retrievedNote = populatedNoteService.findNote(1)
            assertEquals("Updated Title", retrievedNote?.title)
            assertEquals("Updated Body", retrievedNote?.body)
            assertEquals(1, retrievedNote?.priority)
            assertEquals("Updated Work", retrievedNote?.category)
            assertEquals(true, retrievedNote?.isArchived)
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
            assertEquals(1, populatedNoteService.findNote(1)?.id)
            assertNull(populatedNoteService.findNote(67))
        }
    }

    @Nested
    inner class FindNotes {
        @Test
        fun `findNote returns the note when the id exists`() {
            val retrievedNote = populatedNoteService.findNote(2)
            assertNotNull(retrievedNote)
            assertEquals(2, retrievedNote?.id)
        }

        @Test
        fun `findNote returns the correct note`() {
            val retrievedNote = populatedNoteService.findNote(2)
            assertEquals("Test3", retrievedNote?.title)
            assertEquals("Body3", retrievedNote?.body)
            assertEquals(3, retrievedNote?.priority)
            assertEquals("College", retrievedNote?.category)
        }

        @Test
        fun `findNote returns null when the id does not exist`() {
            assertNull(populatedNoteService.findNote(99))
        }

        @Test
        fun `findNote returns null when the service is empty`() {
            assertNull(emptyNoteService.findNote(0))
        }

        @Test
        fun `findNote returns null after the note is deleted`() {
            populatedNoteService.deleteNote(1)
            assertNull(populatedNoteService.findNote(1))
        }
    }

    @Nested
    inner class ArchiveNotes {
        @Test
        fun `archiveNote returns true when the note is active`() {
            assertTrue(populatedNoteService.archiveNote(0))
        }

        @Test
        fun `archiveNote sets isArchived to true`() {
            populatedNoteService.archiveNote(0)
            assertEquals(true, populatedNoteService.findNote(0)?.isArchived)
        }

        @Test
        fun `archiveNote does not archive other notes`() {
            populatedNoteService.archiveNote(0)
            assertEquals(false, populatedNoteService.findNote(1)?.isArchived)
            assertEquals(false, populatedNoteService.findNote(2)?.isArchived)
            assertEquals(false, populatedNoteService.findNote(3)?.isArchived)
        }

        @Test
        fun `archiveNote returns false when the note is already archived`() {
            populatedNoteService.archiveNote(0)
            assertFalse(populatedNoteService.archiveNote(0))
        }

        @Test
        fun `archiveNote returns false when the id does not exist`() {
            assertFalse(populatedNoteService.archiveNote(99))
        }

        @Test
        fun `archiveNote returns false when the service is empty`() {
            assertFalse(emptyNoteService.archiveNote(0))
        }
    }

    @Nested
    inner class CountNotes {
        @Test
        fun `numberOfNotes returns 0 when the service is empty`() {
            assertEquals(0, emptyNoteService.numberOfNotes())
        }

        @Test
        fun `numberOfNotes returns the number of stored notes when populated`() {
            assertEquals(4, populatedNoteService.numberOfNotes())
        }

        @Test
        fun `numberOfNotes increases by one after adding a note`() {
            populatedNoteService.addNote(note5)
            assertEquals(5, populatedNoteService.numberOfNotes())
        }

        @Test
        fun `numberOfNotes decreases by one after deleting a note`() {
            populatedNoteService.deleteNote(0)
            assertEquals(3, populatedNoteService.numberOfNotes())
        }

        @Test
        fun `numberOfActiveNotes returns 0 when the service is empty`() {
            assertEquals(0, emptyNoteService.numberOfActiveNotes())
        }

        @Test
        fun `numberOfActiveNotes returns all notes when none are archived`() {
            assertEquals(4, populatedNoteService.numberOfActiveNotes())
        }

        @Test
        fun `numberOfActiveNotes ignores archived notes`() {
            populatedNoteService.archiveNote(0)
            populatedNoteService.archiveNote(2)
            assertEquals(2, populatedNoteService.numberOfActiveNotes())
        }

        @Test
        fun `numberOfActiveNotes returns 0 when all notes are archived`() {
            populatedNoteService.archiveNote(0)
            populatedNoteService.archiveNote(1)
            populatedNoteService.archiveNote(2)
            populatedNoteService.archiveNote(3)
            assertEquals(0, populatedNoteService.numberOfActiveNotes())
        }

        @Test
        fun `numberOfArchivedNotes returns 0 when the service is empty`() {
            assertEquals(0, emptyNoteService.numberOfArchivedNotes())
        }

        @Test
        fun `numberOfArchivedNotes returns 0 when none are archived`() {
            assertEquals(0, populatedNoteService.numberOfArchivedNotes())
        }

        @Test
        fun `numberOfArchivedNotes counts only archived notes`() {
            populatedNoteService.archiveNote(1)
            populatedNoteService.archiveNote(3)
            assertEquals(2, populatedNoteService.numberOfArchivedNotes())
        }

        @Test
        fun `numberOfArchivedNotes returns all notes when all are archived`() {
            populatedNoteService.archiveNote(0)
            populatedNoteService.archiveNote(1)
            populatedNoteService.archiveNote(2)
            populatedNoteService.archiveNote(3)
            assertEquals(4, populatedNoteService.numberOfArchivedNotes())
        }

        @Test
        fun `active and archived counts add up to the number of notes`() {
            populatedNoteService.archiveNote(1)
            assertEquals(
                populatedNoteService.numberOfNotes(),
                populatedNoteService.numberOfActiveNotes() + populatedNoteService.numberOfArchivedNotes()
            )
        }

        @Test
        fun `numberOfNotesByCategory returns 0 when the service is empty`() {
            assertEquals(0, emptyNoteService.numberOfNotesByCategory("Work"))
        }

        @Test
        fun `numberOfNotesByCategory returns 1 when one note matches`() {
            assertEquals(1, populatedNoteService.numberOfNotesByCategory("Work"))
        }

        @Test
        fun `numberOfNotesByCategory returns 2 when two notes match`() {
            populatedNoteService.addNote(note5)
            assertEquals(2, populatedNoteService.numberOfNotesByCategory("Work"))
        }

        @Test
        fun `numberOfNotesByCategory returns 0 when no note matches`() {
            assertEquals(0, populatedNoteService.numberOfNotesByCategory("Holiday"))
        }

        @Test
        fun `numberOfNotesByPriority returns 0 when the service is empty`() {
            assertEquals(0, emptyNoteService.numberOfNotesByPriority(1))
        }

        @Test
        fun `numberOfNotesByPriority returns 1 when one note matches`() {
            assertEquals(1, populatedNoteService.numberOfNotesByPriority(3))
        }

        @Test
        fun `numberOfNotesByPriority returns 0 when no note matches`() {
            assertEquals(0, populatedNoteService.numberOfNotesByPriority(5))
        }

        @Test
        fun `numberOfNotesByPriority counts a note added with that priority`() {
            populatedNoteService.addNote(note5)
            assertEquals(1, populatedNoteService.numberOfNotesByPriority(5))
        }
    }

    @Nested
    inner class PersistenceTests {

        @Test
        fun `saving and loading an empty collection in XML doesn't crash app`() {
            val storingNotes = NoteService(XMLSerializer(File("notes.xml")))
            storingNotes.store()

            val loadedNotes = NoteService(XMLSerializer(File("notes.xml")))
            loadedNotes.load()

            assertEquals(0, storingNotes.numberOfNotes())
            assertEquals(0, loadedNotes.numberOfNotes())
            assertEquals(storingNotes.numberOfNotes(), loadedNotes.numberOfNotes())
        }

        @Test
        fun `saving notes to XML and then loading them doesn't loose data`() {
            val storingNotes = NoteService(XMLSerializer(File("notes.xml")))
            storingNotes.addNote(note1)
            storingNotes.addNote(note2)
            storingNotes.addNote(note3)
            storingNotes.store()

            val loadedNotes = NoteService(XMLSerializer(File("notes.xml")))
            loadedNotes.load()

            assertEquals(3, storingNotes.numberOfNotes())
            assertEquals(3, loadedNotes.numberOfNotes())
            assertEquals(storingNotes.numberOfNotes(), loadedNotes.numberOfNotes())
            assertEquals(storingNotes.findNote(0), loadedNotes.findNote(0))
            assertEquals(storingNotes.findNote(1), loadedNotes.findNote(1))
            assertEquals(storingNotes.findNote(2), loadedNotes.findNote(2))
        }

        @Test
        fun `saving and loading an empty collection in JSON doesn't crash app`() {
            val storingNotes = NoteService(JSONSerializer(File("notes.json")))
            storingNotes.store()

            val loadedNotes = NoteService(JSONSerializer(File("notes.json")))
            loadedNotes.load()

            assertEquals(0, storingNotes.numberOfNotes())
            assertEquals(0, loadedNotes.numberOfNotes())
            assertEquals(storingNotes.numberOfNotes(), loadedNotes.numberOfNotes())
        }

        @Test
        fun `saving notes to JSON and then loading them doesn't loose data`() {
            val storingNotes = NoteService(JSONSerializer(File("notes.json")))
            storingNotes.addNote(note1)
            storingNotes.addNote(note2)
            storingNotes.addNote(note3)
            storingNotes.store()

            val loadedNotes = NoteService(JSONSerializer(File("notes.json")))
            loadedNotes.load()

            assertEquals(3, storingNotes.numberOfNotes())
            assertEquals(3, loadedNotes.numberOfNotes())
            assertEquals(storingNotes.numberOfNotes(), loadedNotes.numberOfNotes())
            assertEquals(storingNotes.findNote(0), loadedNotes.findNote(0))
            assertEquals(storingNotes.findNote(1), loadedNotes.findNote(1))
            assertEquals(storingNotes.findNote(2), loadedNotes.findNote(2))
        }

        @Test
        fun `new notes get unique ids after loading from XML`() {
            val storingNotes = NoteService(XMLSerializer(File("notes.xml")))
            storingNotes.addNote(Note(0, "Id A", "Body A", 1, "Work", false))
            storingNotes.addNote(Note(0, "Id B", "Body B", 2, "Home", false))
            storingNotes.store()

            val loadedNotes = NoteService(XMLSerializer(File("notes.xml")))
            loadedNotes.load()
            loadedNotes.addNote(Note(0, "Id C", "Body C", 3, "College", false))

            assertEquals(3, loadedNotes.numberOfNotes())
            assertEquals(3, loadedNotes.getNotes().map { it.id }.toSet().size)
            assertEquals("Id C", loadedNotes.findNote(2)?.title)
            assertEquals("Id A", loadedNotes.findNote(0)?.title)
        }

        @Test
        fun `new notes get unique ids after loading from JSON`() {
            val storingNotes = NoteService(JSONSerializer(File("notes.json")))
            storingNotes.addNote(Note(0, "Id A", "Body A", 1, "Work", false))
            storingNotes.addNote(Note(0, "Id B", "Body B", 2, "Home", false))
            storingNotes.store()

            val loadedNotes = NoteService(JSONSerializer(File("notes.json")))
            loadedNotes.load()
            loadedNotes.addNote(Note(0, "Id C", "Body C", 3, "College", false))

            assertEquals(3, loadedNotes.numberOfNotes())
            assertEquals(3, loadedNotes.getNotes().map { it.id }.toSet().size)
            assertEquals("Id C", loadedNotes.findNote(2)?.title)
            assertEquals("Id A", loadedNotes.findNote(0)?.title)
        }

        @Test
        fun `loading an empty file starts ids again from zero`() {
            val storingNotes = NoteService(JSONSerializer(File("notes.json")))
            storingNotes.store()

            val loadedNotes = NoteService(JSONSerializer(File("notes.json")))
            loadedNotes.load()
            loadedNotes.addNote(Note(0, "First", "Body", 1, "Work", false))

            assertEquals(0, loadedNotes.getNotes()[0].id)
        }

        @Test
        fun `archived status is kept after saving and loading in XML`() {
            val storingNotes = NoteService(XMLSerializer(File("notes.xml")))
            storingNotes.addNote(Note(0, "Arch A", "Body A", 1, "Work", false))
            storingNotes.addNote(Note(0, "Arch B", "Body B", 2, "Home", false))
            storingNotes.archiveNote(1)
            storingNotes.store()

            val loadedNotes = NoteService(XMLSerializer(File("notes.xml")))
            loadedNotes.load()

            assertEquals(false, loadedNotes.findNote(0)?.isArchived)
            assertEquals(true, loadedNotes.findNote(1)?.isArchived)
            assertEquals(1, loadedNotes.numberOfArchivedNotes())
        }

        @Test
        fun `archived status is kept after saving and loading in JSON`() {
            val storingNotes = NoteService(JSONSerializer(File("notes.json")))
            storingNotes.addNote(Note(0, "Arch A", "Body A", 1, "Work", false))
            storingNotes.addNote(Note(0, "Arch B", "Body B", 2, "Home", false))
            storingNotes.archiveNote(1)
            storingNotes.store()

            val loadedNotes = NoteService(JSONSerializer(File("notes.json")))
            loadedNotes.load()

            assertEquals(false, loadedNotes.findNote(0)?.isArchived)
            assertEquals(true, loadedNotes.findNote(1)?.isArchived)
            assertEquals(1, loadedNotes.numberOfArchivedNotes())
        }
    }

    @Nested
    inner class SearchTests {

        @Test
        fun `searching an empty collection returns no notes`() {
            assertEquals(0, emptyNoteService.searchByTitle("Test").size)
        }

        @Test
        fun `searching for a title that is not stored returns no notes`() {
            assertEquals(0, populatedNoteService.searchByTitle("xyz").size)
        }

        @Test
        fun `searching for a full title returns the matching note`() {
            val results = populatedNoteService.searchByTitle("Test1")
            assertEquals(1, results.size)
            assertEquals("Test1", results[0].title)
        }

        @Test
        fun `searching for part of a title returns the notes that contain it`() {
            assertEquals(4, populatedNoteService.searchByTitle("est").size)
            assertEquals(1, populatedNoteService.searchByTitle("st3").size)
        }

        @Test
        fun `searching ignores upper and lower case`() {
            val results = populatedNoteService.searchByTitle("tEsT2")
            assertEquals(1, results.size)
            assertEquals("Test2", results[0].title)
        }
    }
}
