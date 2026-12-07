package service

import model.Item
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.JSONSerializer
import persistence.XMLSerializer
import java.io.File

class ItemServiceTest {
    private lateinit var emptyItemService: ItemService
    private lateinit var populatedItemService: ItemService

    @BeforeEach
    fun setUp() {
        emptyItemService = ItemService(XMLSerializer(File("items.xml")))
        populatedItemService = ItemService(XMLSerializer(File("empty-items.xml")))
        populatedItemService.addItem(Item(0, "Complete JUnit tests", false))
        populatedItemService.addItem(Item(0, "Write README", true))
        populatedItemService.addItem(Item(0, "Submit assignment", false))
    }

    @Nested
    inner class AddItems {
        @Test
        fun `adding an item to an empty service increases the size to 1`() {
            emptyItemService.addItem(Item(0, "New item", false))
            assertEquals(1, emptyItemService.numberOfItems())
        }

        @Test
        fun `adding items gives each one a different id starting at 0`() {
            assertEquals(0, populatedItemService.getItems()[0].id)
            assertEquals(1, populatedItemService.getItems()[1].id)
            assertEquals(2, populatedItemService.getItems()[2].id)
        }
    }

    @Nested
    inner class GetItems {
        @Test
        fun `getting items from an empty service returns an empty list`() {
            assertTrue(emptyItemService.getItems().isEmpty())
        }

        @Test
        fun `getting items from a populated service returns all of them`() {
            assertEquals(3, populatedItemService.getItems().size)
        }
    }

    @Nested
    inner class FindItems {
        @Test
        fun `finding an item with an id that does not exist returns null`() {
            assertNull(populatedItemService.findItem(99))
            assertNull(emptyItemService.findItem(0))
        }

        @Test
        fun `finding an item with a valid id returns that item`() {
            val item = populatedItemService.findItem(1)
            assertNotNull(item)
            assertEquals("Write README", item?.description)
        }
    }

    @Nested
    inner class SearchItems {
        @Test
        fun `searching an empty service returns no items`() {
            assertEquals(0, emptyItemService.searchByDescription("junit").size)
        }

        @Test
        fun `searching for a description that is not stored returns no items`() {
            assertEquals(0, populatedItemService.searchByDescription("xyz").size)
        }

        @Test
        fun `searching ignores upper and lower case`() {
            val results = populatedItemService.searchByDescription("junit")
            assertEquals(1, results.size)
            assertEquals("Complete JUnit tests", results[0].description)
        }

        @Test
        fun `searching for part of a description returns every item that contains it`() {
            assertEquals(2, populatedItemService.searchByDescription("S").size)
        }
    }

    @Nested
    inner class ItemReport {
        @Test
        fun `an empty service has no completed or incomplete items`() {
            assertEquals(0, emptyItemService.numberOfItems())
            assertEquals(0, emptyItemService.numberOfCompletedItems())
            assertEquals(0, emptyItemService.numberOfIncompleteItems())
        }

        @Test
        fun `completed and incomplete items are counted separately`() {
            assertEquals(3, populatedItemService.numberOfItems())
            assertEquals(1, populatedItemService.numberOfCompletedItems())
            assertEquals(2, populatedItemService.numberOfIncompleteItems())
        }
    }

    @Nested
    inner class PersistenceTests {
        @Test
        fun `saving and loading an empty collection in XML doesn't crash app`() {
            val storing = ItemService(XMLSerializer(File("items.xml")))
            storing.store()

            val loaded = ItemService(XMLSerializer(File("items.xml")))
            loaded.load()

            assertEquals(0, loaded.numberOfItems())
        }

        @Test
        fun `saving items to XML and then loading them doesn't lose data`() {
            val storing = ItemService(XMLSerializer(File("items.xml")))
            storing.addItem(Item(0, "Complete JUnit tests", false))
            storing.addItem(Item(0, "Write README", true))
            storing.store()

            val loaded = ItemService(XMLSerializer(File("items.xml")))
            loaded.load()

            assertEquals(2, loaded.numberOfItems())
            assertEquals(storing.findItem(0), loaded.findItem(0))
            assertEquals(storing.findItem(1), loaded.findItem(1))
            assertTrue(loaded.findItem(1)!!.isCompleted)
        }

        @Test
        fun `saving items to JSON and then loading them doesn't lose data`() {
            val storing = ItemService(JSONSerializer(File("items.json")))
            storing.addItem(Item(0, "Complete JUnit tests", false))
            storing.addItem(Item(0, "Write README", true))
            storing.store()

            val loaded = ItemService(JSONSerializer(File("items.json")))
            loaded.load()

            assertEquals(2, loaded.numberOfItems())
            assertEquals(storing.findItem(0), loaded.findItem(0))
            assertEquals(storing.findItem(1), loaded.findItem(1))
        }

        @Test
        fun `new items get unique ids after loading`() {
            val storing = ItemService(JSONSerializer(File("items.json")))
            storing.addItem(Item(0, "First", false))
            storing.addItem(Item(0, "Second", false))
            storing.store()

            val loaded = ItemService(JSONSerializer(File("items.json")))
            loaded.load()
            loaded.addItem(Item(0, "Third", false))

            assertEquals(
                3,
                loaded
                    .getItems()
                    .map { it.id }
                    .toSet()
                    .size,
            )
            assertEquals("Third", loaded.findItem(2)?.description)
        }
    }
}
