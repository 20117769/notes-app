# Notes App

A console notes app in Kotlin, made for the Software Development Tools module at SETU. I'm building it a lab at a time, using Git and GitHub, Gradle and JUnit 5.

## What it does

- Add a note with a title, body, priority (1-5) and category
- List all notes
- Update a note by its id
- Delete a note by its id
- Asks again if you type a bad number or a bad yes/no answer, so the app doesn't crash
- Logs when the app starts and exits (kotlin-logging with slf4j-simple)
- Archive a note, and count notes: all, active, archived, by category and by priority
- JUnit 5 tests for add, get, update, delete, find, archive and the counting functions

## Menu

```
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
```

## Project layout

- `model`: the `Note` data class (id, title, body, priority, category, isArchived)
- `service`: `NoteService` with add, get, update, delete, find, archive and the counting functions
- `utils`: `UserInput`, helpers for reading from the console safely
- `src/test`: the JUnit tests for `NoteService`

## Built with

Kotlin on JDK 25, Gradle (Kotlin DSL), JUnit 5 through `kotlin("test")`, kotlin-logging and slf4j-simple.

## Running it

Clone the repo, open it in IntelliJ IDEA, wait for Gradle to import, then run `main` in `Main.kt`.

## Running the tests

In IntelliJ run the `NoteServiceTest` class, or use the terminal in the project folder:

```
./gradlew test
```

## Releases

- V1.0: console menu to add, list, update and delete notes, safe input, logging
- V2.0: tests for `NoteService`, find by id, archive a note, counting functions

## How I work on it

Each change goes through the GitHub flow: issue, branch, pull request, merge, close the issue, delete the branch.
