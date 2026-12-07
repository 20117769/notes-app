package service

import persistence.JSONSerializer
import persistence.XMLSerializer
import java.io.File
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class NoteItemServiceTest {

    private lateinit var noteItemService: NoteItemService

    @BeforeEach
    fun setUp() {
        noteItemService = NoteItemService(XMLSerializer(File("empty-noteItems.xml")))
        noteItemService.addItemToNote(1, 1)
        noteItemService.addItemToNote(1, 2)
        noteItemService.addItemToNote(1, 3)
        noteItemService.addItemToNote(2, 1)
        noteItemService.addItemToNote(2, 2)
    }

    @Nested
    inner class AddItemToNote {

        @Test
        fun `adding an item to a note returns true and stores the relationship`() {
            assertTrue(noteItemService.addItemToNote(3, 1))
            assertEquals(6, noteItemService.numberOfNoteItems())
            assertTrue(noteItemService.getItemIdsForNote(3).contains(1))
        }

        @Test
        fun `adding the same item to the same note twice returns false`() {
            assertFalse(noteItemService.addItemToNote(1, 3))
            assertEquals(5, noteItemService.numberOfNoteItems())
        }

        @Test
        fun `the same item can be on more than one note`() {
            assertTrue(noteItemService.getItemIdsForNote(1).contains(1))
            assertTrue(noteItemService.getItemIdsForNote(2).contains(1))
        }
    }

    @Nested
    inner class GetItemIdsForNote {

        @Test
        fun `a note with items returns all of its item ids`() {
            assertEquals(listOf(1, 2, 3), noteItemService.getItemIdsForNote(1))
            assertEquals(listOf(1, 2), noteItemService.getItemIdsForNote(2))
        }

        @Test
        fun `a note with no items returns an empty list`() {
            assertTrue(noteItemService.getItemIdsForNote(99).isEmpty())
        }
    }

    @Nested
    inner class PersistenceTests {

        @Test
        fun `saving and loading an empty collection in XML doesn't crash app`() {
            val storing = NoteItemService(XMLSerializer(File("noteItems.xml")))
            storing.store()

            val loaded = NoteItemService(XMLSerializer(File("noteItems.xml")))
            loaded.load()

            assertEquals(0, loaded.numberOfNoteItems())
        }

        @Test
        fun `saving note items to XML and then loading them keeps the relationships`() {
            val xmlService = NoteItemService(XMLSerializer(File("noteItems.xml")))
            xmlService.addItemToNote(1, 1)
            xmlService.addItemToNote(1, 2)
            xmlService.addItemToNote(2, 1)
            xmlService.store()

            val loaded = NoteItemService(XMLSerializer(File("noteItems.xml")))
            loaded.load()

            assertEquals(3, loaded.numberOfNoteItems())
            assertEquals(listOf(1, 2), loaded.getItemIdsForNote(1))
            assertEquals(listOf(1), loaded.getItemIdsForNote(2))
        }

        @Test
        fun `saving note items to JSON and then loading them keeps the relationships`() {
            val storing = NoteItemService(JSONSerializer(File("noteItems.json")))
            storing.addItemToNote(1, 1)
            storing.addItemToNote(1, 2)
            storing.addItemToNote(2, 1)
            storing.store()

            val loaded = NoteItemService(JSONSerializer(File("noteItems.json")))
            loaded.load()

            assertEquals(3, loaded.numberOfNoteItems())
            assertEquals(listOf(1, 2), loaded.getItemIdsForNote(1))
            assertEquals(listOf(1), loaded.getItemIdsForNote(2))
        }

        @Test
        fun `a loaded relationship still blocks a duplicate`() {
            val storing = NoteItemService(JSONSerializer(File("noteItems.json")))
            storing.addItemToNote(1, 1)
            storing.store()

            val loaded = NoteItemService(JSONSerializer(File("noteItems.json")))
            loaded.load()

            assertFalse(loaded.addItemToNote(1, 1))
        }
    }
}
