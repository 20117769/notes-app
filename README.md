# Notes App

A console-based notes application written in Kotlin, built for the **Software Development Tools** module at SETU.

The app lets you create and manage notes from a text menu. It is developed step by step using Git and GitHub (issues, branches, pull requests), Gradle and JUnit 5.

## Features

- **Add a note** with a title, body, priority (1-5) and category
- **List all notes** in a readable format
- **Update a note** by its id
- **Delete a note** by its id
- **Robust console input**: invalid numbers and yes/no answers are re-prompted instead of crashing the app
- **Logging** of application start and exit using kotlin-logging and slf4j-simple
- **Archive a note** and **count notes** (all, active, archived, by category, by priority) in the service layer
- **Unit tests** (JUnit 5) for add, get, update, delete, find, archive and counting functions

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

## Project structure

| Package | Contents |
|---|---|
| `model` | `Note` data class (id, title, body, priority, category, isArchived) |
| `service` | `NoteService` with the application logic (add, get, update, delete, find, archive, count) |
| `utils` | `UserInput` helper functions for safe console reads |
| `src/test` | JUnit 5 tests for `NoteService` |

## Technologies

- Kotlin (JVM, JDK 25 toolchain)
- Gradle (Kotlin DSL)
- JUnit 5 (via `kotlin("test")`)
- kotlin-logging and slf4j-simple

## How to run

1. Clone the repository and open it in IntelliJ IDEA.
2. Let Gradle import the project.
3. Run the `main` function in `Main.kt`.

## How to run the tests

From IntelliJ, run the `NoteServiceTest` class, or from a terminal in the project folder:

```
./gradlew test
```

## Releases

| Version | Contents |
|---|---|
| V1.0 | Console menu to add, list, update and delete notes, robust input, logging |
| V2.0 | JUnit 5 tests for `NoteService`, find by id, archive a note and counting functions |

## Development workflow

Every change follows the GitHub flow: **Issue - Branch - Pull Request - Merge - Close Issue - Delete Branch**.
