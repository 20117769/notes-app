# Notes App

A console notes app in Kotlin, made for the Software Development Tools module at SETU. I'm building it a lab at a time, using Git and GitHub, Gradle and JUnit 5.

## What it does

- Add a note with a title, body, priority (1-5) and category
- List notes: all, active or archived, with a count
- Update a note by its id
- Delete a note by its id
- Archive a note, and count notes: all, active, archived, by category and by priority
- Filter notes by category and by priority
- Search notes by title, ignoring upper and lower case
- Add items (a description and a completed flag), list them, search them and print an item report
- Put an item on a note, and view the items on a note. A note can have many items and an item can be on many notes
- Save notes, items and the links between them to files and load them back, as JSON (default) or XML
- Asks again if you type a bad number or a bad yes/no answer, so the app doesn't crash
- Logs when the app starts and exits (kotlin-logging with slf4j-simple)
- JUnit 5 tests for the note, item and note item services, including saving and loading (112 tests)

## Menu

```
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
```

## Project layout

- `model`: `Note` (id, title, body, priority, category, isArchived), `Item` (id, description, isCompleted) and `NoteItem`, the join record that holds a note id and an item id
- `service`: `NoteService`, `ItemService` and `NoteItemService`. They add, find, list, search and count, and they `load` and `store` their data. The list, search and count functions use Kotlin lambdas
- `persistence`: the `Serializer` interface with `JSONSerializer` and `XMLSerializer`
- `utils`: `UserInput`, helpers for reading from the console safely
- `src/test`: JUnit tests for the three services

## Built with

Kotlin on JDK 25, Gradle (Kotlin DSL), JUnit 5 through `kotlin("test")`, kotlin-logging and slf4j-simple, and Jackson for JSON and XML.

## Running it

Clone the repo, open it in IntelliJ IDEA, wait for Gradle to import, then run `main` in `Main.kt`.

## Saving and loading

Choose 20 to save and 21 to load. Notes, items and the note-item links go to `notes.json`, `items.json` and `noteItems.json` in the project folder. To use XML instead, give each service an `XMLSerializer` in `Main.kt`. After a load, new notes and items carry on from the highest saved id. The data files are listed in `.gitignore`, so they are not committed.

## Running the tests

In IntelliJ run the test classes, or use the terminal in the project folder:

```
./gradlew test
```

## Releases

- V1.0: console menu to add, list, update and delete notes, safe input, logging
- V2.0: tests for `NoteService`, find by id, archive a note, counting functions
- V3.0: listing functions, JSON and XML persistence, archive and list menu items, a fix for duplicate ids after loading
- V4.0: listing and counting rewritten with lambdas, search notes by title
- V5.0: items and note items (many to many), item search and report, saving and loading of all three lists

## How I work on it

Each change goes through the GitHub flow: issue, branch, pull request, merge, close the issue, delete the branch.
