package service

import model.Item
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class ItemServiceTest {

    private lateinit var emptyItemService: ItemService
    private lateinit var populatedItemService: ItemService

    @BeforeEach
    fun setUp() {
        emptyItemService = ItemService()
        populatedItemService = ItemService()
        populatedItemService.addItem(Item(0, "Complete JUnit tests", false))
        populatedItemService.addItem(Item(0, "Write README", true))
        populatedItemService.addItem(Item(0, "Submit assignment", false))
    }

    @AfterEach
    fun tearDown() {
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
}
