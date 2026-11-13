import io.github.oshai.kotlinlogging.KotlinLogging
import model.Note
import service.NoteService
import utils.readNextInt

private val logger = KotlinLogging.logger {}

val noteService = NoteService()

fun mainMenu(): Int {
    print("""
         > ----------------------------------
         > |        NOTE KEEPER APP         |
         > ----------------------------------
         > | NOTE MENU                      |
         > |   1) Add a note                |
         > |   2) List all notes            |
         > |   3) Update a note             |
         > |   4) Delete a note             |
         > ----------------------------------
         > |   0) Exit                      |
         > ----------------------------------
         > """.trimMargin(">"))
    return readNextInt("==>>")
}

fun runMenu(){
    var input : Int
    do {
        input = mainMenu()
        when(input) {
            1 -> addNote()//println("Add note will be coded here")
            2 -> listNotes()//println("List note will be coded here")
            3 -> updateNote()//println("Update note will be coded here")
            4 -> deleteNote()//println("Delete note will be coded here")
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
    print("Title: ")
    val title = readlnOrNull() ?: ""

    print("Body: ")
    val body = readlnOrNull() ?: ""

    print("Priority (1-5): ")
    val priority = readlnOrNull()?.toIntOrNull() ?: 1

    print("Category: ")
    val category = readlnOrNull() ?: ""

    noteService.addNote(
        Note(0, title, body, priority, category, false)
    )
    println("Note added")
}

fun listNotes() {
    println(noteService.getNotes())
}

fun deleteNote() {
    print("Enter ID to delete: ")
    val id = readln().toInt()

    if (noteService.deleteNote(id)){
        println("Note deleted")
    } else {
        println("Not found")
    }
}

fun updateNote() {


    print("Enter ID to update: ")
    val id = readln().toInt()

    if (noteService.findNote(id) == null) {
        println("Not found")
        return
    }

    print("Enter Title: ")
    val title = readlnOrNull() ?: ""

    print("Enter Body: ")
    val body = readlnOrNull() ?: ""

    print("Enter Priority (1-5): ")
    val priority = readlnOrNull()?.toIntOrNull() ?: 1

    print("Enter Category: ")
    val category = readlnOrNull() ?: ""

    print("Is archived (y/n): ")
    val isArchived = when (readlnOrNull()?.lowercase()) {
        "y", "yes", "true" -> true
        else -> false
    }
    val updated = Note(id, title, body, priority, category, isArchived)

    if (noteService.updateNote(id, updated)) {
        println("Note updated")
    } else {
        println("Not updated")
    }
}