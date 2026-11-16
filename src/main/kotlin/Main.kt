import io.github.oshai.kotlinlogging.KotlinLogging
import model.Note
import service.NoteService
import utils.readNextBoolean
import utils.readNextChar
import utils.readNextInt
import utils.readNextLine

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
    return readNextInt("==>> ")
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
    val notes = noteService.getNotes()

    if (notes.isEmpty()) {
        println("Notes not found")
    } else {
        notes.forEach {println(it)}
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