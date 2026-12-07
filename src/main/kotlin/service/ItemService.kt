package service

import model.Item
import persistence.Serializer

/**
 * Manages a list of [Item] objects: add, find, search and count them.
 * It uses a [Serializer] to save the items to a file and load them back.
 *
 * @property serializer the serializer used to read and write the items.
 * @constructor creates a service with an empty list of items that uses [serializerType] to store them.
 */
class ItemService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType
    private var items = ArrayList<Item>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    /**
     * Adds an [Item] to the list and gives it the next id.
     *
     * @param item the item to add.
     */
    fun addItem(item: Item) {
        item.id = getId()
        items.add(item)
    }

    /**
     * @return all the items.
     */
    fun getItems(): List<Item> = items

    /**
     * @param id the id of the item.
     * @return the item, or `null` if there is no item with that id.
     */
    fun findItem(id: Int): Item? = items.find { it.id == id }

    /**
     * Searches the items by description, ignoring upper and lower case.
     *
     * @param searchString the text to look for in the descriptions.
     * @return the items whose description contains [searchString].
     */
    fun searchByDescription(searchString: String): List<Item> = items.filter { it.description.contains(searchString, ignoreCase = true) }

    /**
     * @return the number of items.
     */
    fun numberOfItems(): Int = items.size

    /**
     * @return the number of items that are completed.
     */
    fun numberOfCompletedItems(): Int = items.asSequence().count { it.isCompleted }

    /**
     * @return the number of items that are not completed.
     */
    fun numberOfIncompleteItems(): Int = items.asSequence().count { !it.isCompleted }

    /**
     * Loads the items from the file and carries on numbering from the highest id that was loaded.
     */
    fun load() {
        val array = serializer.read(Array<Item>::class.java)
        items = array.toCollection(ArrayList())
        lastId = (items.maxOfOrNull { it.id } ?: -1) + 1
    }

    /**
     * Saves the items to the file.
     */
    @Throws(Exception::class)
    fun store() {
        serializer.write(items)
    }
}
