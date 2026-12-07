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

    fun numberOfItems(): Int = items.size
}
