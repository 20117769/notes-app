package service

import model.Item

class ItemService {

    private var items = ArrayList<Item>()
    private var lastId = 0

    private fun getId(): Int = lastId++

    fun addItem(item: Item) {
        item.id = getId()
        items.add(item)
    }

    fun getItems(): List<Item> = items

    fun findItem(id: Int): Item? = items.find { it.id == id }

    fun searchByDescription(searchString: String): List<Item> =
        items.filter { it.description.contains(searchString, ignoreCase = true) }

    fun numberOfItems(): Int = items.size

    fun numberOfCompletedItems(): Int = items.asSequence().count { it.isCompleted }

    fun numberOfIncompleteItems(): Int = items.asSequence().count { !it.isCompleted }
}
