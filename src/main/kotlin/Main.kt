import io.github.oshai.kotlinlogging.KotlinLogging
import model.Note
import persistence.JSONSerializer
import persistence.XMLSerializer
import model.Item
import service.ItemService
import service.NoteItemService
import service.NoteService
import utils.readNextBoolean
import utils.readNextChar
import utils.readNextInt
import utils.readNextLine
import java.io.File

private val logger = KotlinLogging.logger {}

//val noteService = NoteService(XMLSerializer(File("notes.xml")))
val noteService = NoteService(JSONSerializer(File("notes.json")))
val itemService = ItemService(JSONSerializer(File("items.json")))
val noteItemService = NoteItemService(JSONSerializer(File("noteItems.json")))

fun mainMenu(): Int {
    print("""
         > ----------------------------------
         > |        NOTE KEEPER APP         |
         > ----------------------------------
         > | NOTE MENU                      |
         > |   1) Add a note                |
         > |   2) List notes                |
         > |   3) Update a note             |
         > |   4) Delete a note             |
         > |   5) Archive a note            |
         > |   6) Search notes              |
         > |   7) Add item to a note        |
         > |   8) View items for a note     |
         > ----------------------------------
         > | ITEM MENU                      |
         > |   10) Add an item              |
         > |   11) List all items           |
         > |   12) Search items             |
         > |   13) Item report              |
         > ----------------------------------
         > |   20) Save notes and items     |
         > |   21) Load notes and items     |
         > ----------------------------------
         > |   0) Exit                      |
         > ----------------------------------
         > """.trimMargin(">"))
    return readNextInt("==>> ")
}

fun runMenu() {
    var input: Int
    do {
        input = mainMenu()
        when (input) {
            1 -> addNote()
            2 -> listNotes()
            3 -> updateNote()
            4 -> deleteNote()
            5 -> archiveNote()
            6 -> searchNotes()
            7 -> addItemToNote()
            8 -> viewItemsForNote()
            10 -> addItem()
            11 -> listItems()
            12 -> searchItems()
            13 -> itemReport()
            20 -> save()
            21 -> load()
            0 -> println("Exiting App")
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun main(){
    logger.info { "Notes App Started" }
    runMenu()
    logger.info { "Notes App Exiting" }
}

fun addNote() {
    val title = readNextLine("Title: ")

    val body = readNextLine("Body: ")

    val priority = readNextInt("Priority (1-5): ")

    val category = readNextLine("Category: ")

    noteService.addNote(
        Note(0, title, body, priority, category, false)
    )
    println("Note added")
}

fun listNotes() {
    if (noteService.numberOfNotes() == 0) {
        println("No notes stored")
        return
    }
    val option = readNextInt(
        """
         > --------------------------------
         > |   1) View ALL notes          |
         > |   2) View ACTIVE notes       |
         > |   3) View ARCHIVED notes     |
         > --------------------------------
         > ==>> """.trimMargin(">")
    )
    when (option) {
        1 -> listAllNotes()
        2 -> listActiveNotes()
        3 -> listArchivedNotes()
        else -> println("Invalid option entered: $option")
    }
}

fun listAllNotes() {
    println("Number of notes: ${noteService.numberOfNotes()}")
    noteService.getNotes().forEach { println(it) }
}

fun listActiveNotes() {
    println("Number of active notes: ${noteService.numberOfActiveNotes()}")
    noteService.getActiveNotes().forEach { println(it) }
}

fun listArchivedNotes() {
    println("Number of archived notes: ${noteService.numberOfArchivedNotes()}")
    noteService.getArchivedNotes().forEach { println(it) }
}

fun searchNotes() {
    val searchTitle = readNextLine("Enter the title to search by: ")
    val results = noteService.searchByTitle(searchTitle)
    if (results.isEmpty()) {
        println("No notes found")
    } else {
        results.forEach { println(it) }
    }
}

fun archiveNote() {
    if (noteService.numberOfActiveNotes() == 0) {
        println("No active notes to archive")
        return
    }
    noteService.getActiveNotes().forEach { println(it) }
    val id = readNextInt("Enter the id of the note to archive: ")
    if (noteService.archiveNote(id)) {
        println("Archive successful")
    } else {
        println("Archive failed")
    }
}

fun deleteNote() {
    val id =readNextInt("Enter ID to delete: ")

    if (noteService.deleteNote(id)){
        println("Note deleted")
    } else {
        println("Not found")
    }
}

fun updateNote() {

    val id = readNextInt("Enter ID to update: ")

    if (noteService.findNote(id) == null) {
        println("Not found")
        return
    }

    val title = readNextLine("Enter Title: ")

    val body = readNextLine("Enter Body: ")

    val priority = readNextInt("Priority (1-5): ")

    val category = readNextLine("Enter Category: ")

    val isArchived = readNextBoolean("Is archived (y/n): ")

    val updated = Note(id, title, body, priority, category, isArchived)

    if (noteService.updateNote(id, updated)) {
        println("Note updated")
    } else {
        println("Not updated")
    }
}

fun save() {
    try {
        noteService.store()
        itemService.store()
        noteItemService.store()
    } catch (e: Exception) {
        System.err.println("Error writing to file: $e")
    }
}

fun load() {
    try {
        noteService.load()
        itemService.load()
        noteItemService.load()
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
    }
}

fun addItem() {
    val description = readNextLine("Description: ")
    itemService.addItem(Item(0, description, false))
    println("Item added")
}

fun listItems() {
    if (itemService.numberOfItems() == 0) {
        println("No items stored")
    } else {
        itemService.getItems().forEach { println(it) }
    }
}

fun searchItems() {
    val search = readNextLine("Search for: ")
    val results = itemService.searchByDescription(search)
    if (results.isEmpty()) {
        println("No items found")
    } else {
        results.forEach { println(it) }
    }
}

fun itemReport() {
    println("-------------------------")
    println("ITEM REPORT")
    println("-------------------------")
    println("Total Items: ${itemService.numberOfItems()}")
    println("Completed Items: ${itemService.numberOfCompletedItems()}")
    println("Incomplete Items: ${itemService.numberOfIncompleteItems()}")
    println("-------------------------")
}

fun addItemToNote() {
    val noteId = readNextInt("Enter the id of the note: ")
    if (noteService.findNote(noteId) == null) {
        println("Note not found")
        return
    }
    val itemId = readNextInt("Enter the id of the item: ")
    if (itemService.findItem(itemId) == null) {
        println("Item not found")
        return
    }
    if (noteItemService.addItemToNote(noteId, itemId)) {
        println("Item added to the note")
    } else {
        println("That item is already on the note")
    }
}

fun viewItemsForNote() {
    val noteId = readNextInt("Enter the id of the note: ")
    val note = noteService.findNote(noteId)
    if (note == null) {
        println("Note not found")
        return
    }
    val items = noteItemService.getItemIdsForNote(noteId).mapNotNull { itemService.findItem(it) }
    println(note.title)
    if (items.isEmpty()) {
        println("  No items on this note")
    } else {
        items.forEach { println("  - ${it.description} (completed: ${it.isCompleted})") }
    }
}
