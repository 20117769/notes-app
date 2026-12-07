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
- KDoc comments on the classes and functions, a Dokka documentation site, a Jacoco coverage report, ktlint code style checks and a fat jar with all dependencies
- A GitHub Actions workflow that builds the project, runs the tests and builds the documentation on every push and pull request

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

Kotlin on JDK 25, Gradle (Kotlin DSL), JUnit 5 through `kotlin("test")`, kotlin-logging and slf4j-simple, Jackson for JSON and XML, Dokka, Jacoco and ktlint.

## Running it

Clone the repo, open it in IntelliJ IDEA, wait for Gradle to import, then run `main` in `Main.kt`.

Or build the fat jar and run it from the terminal:

```
./gradlew build
java -jar build/libs/notes-app-1.0.jar
```

## Saving and loading

Choose 20 to save and 21 to load. Notes, items and the note-item links go to `notes.json`, `items.json` and `noteItems.json` in the project folder. To use XML instead, give each service an `XMLSerializer` in `Main.kt`. After a load, new notes and items carry on from the highest saved id. The data files are listed in `.gitignore`, so they are not committed.

## Running the tests

In IntelliJ run the test classes, or use the terminal in the project folder:

```
./gradlew test
```

## Gradle tasks

| Task | What it does |
| --- | --- |
| `./gradlew build` | Compiles the code, runs the tests and builds the fat jar in `build/libs` |
| `./gradlew test` | Runs the JUnit tests and then writes the Jacoco coverage report to `build/reports/jacoco/test/html` |
| `./gradlew dokkaGenerateHtml` | Builds the KDoc documentation site in `build/dokka/html` |
| `./gradlew ktlintCheck` | Checks the code style |
| `./gradlew ktlintFormat` | Fixes the code style problems that can be fixed automatically |

## GitHub Actions

The workflow in `.github/workflows/build-test-report.yml` is called CI. It runs on every push and pull request to `main`, and it can be started by hand from the Actions tab. It has three jobs, one after the other:

1. `build` runs `./gradlew build -x test` and uploads the fat jar as the artifact **Jar with Dependencies**.
2. `test` runs the JUnit tests and uploads the artifacts **Test report** and **Code Coverage report**.
3. `documentation` runs `./gradlew dokkaGenerateHtml` and uploads the artifact **KDoc Documentation Site**.

## Releases

- V1.0: console menu to add, list, update and delete notes, safe input, logging
- V2.0: tests for `NoteService`, find by id, archive a note, counting functions
- V3.0: listing functions, JSON and XML persistence, archive and list menu items, a fix for duplicate ids after loading
- V4.0: listing and counting rewritten with lambdas, search notes by title
- V5.0: items and note items (many to many), item search and report, saving and loading of all three lists
- V6.0: KDoc, Dokka, Jacoco, ktlint, a fat jar and the GitHub Actions workflow

## How I work on it

Each change goes through the GitHub flow: issue, branch, pull request, merge, close the issue, delete the branch.
