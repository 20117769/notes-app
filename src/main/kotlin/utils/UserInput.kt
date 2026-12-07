package utils

/**
 * Asks until the user types a whole number.
 *
 * @param prompt the text to show before reading.
 * @return the number that was typed.
 */
fun readNextInt(prompt: String = ""): Int {
    while (true) {
        print(prompt)

        val value = readln().trim().toIntOrNull()
        if (value != null) {
            return value
        }

        println("Please enter a valid integer.")
    }
}

/**
 * Asks until the user types a decimal number.
 *
 * @param prompt the text to show before reading.
 * @return the number that was typed.
 */
fun readNextDouble(prompt: String = ""): Double {
    while (true) {
        print(prompt)

        val value = readln().trim().toDoubleOrNull()
        if (value != null) {
            return value
        }

        println("Please enter a valid number.")
    }
}

/**
 * Asks until the user types a decimal number.
 *
 * @param prompt the text to show before reading.
 * @return the number that was typed.
 */
fun readNextFloat(prompt: String = ""): Float {
    while (true) {
        print(prompt)

        val value = readln().trim().toFloatOrNull()
        if (value != null) {
            return value
        }

        println("Please enter a valid number.")
    }
}

/**
 * Reads a line of text.
 *
 * @param prompt the text to show before reading.
 * @return the line that was typed.
 */
fun readNextLine(prompt: String = ""): String {
    print(prompt)
    return readln()
}

/**
 * Asks until the user types exactly one character.
 *
 * @param prompt the text to show before reading.
 * @return the character that was typed.
 */
fun readNextChar(prompt: String = ""): Char {
    while (true) {
        print(prompt)
        val input = readln().trim()

        if (input.length == 1) {
            return input[0]
        }

        println("Please enter exactly one character.")
    }
}

/**
 * Asks until the user types y, yes, true, n, no or false.
 *
 * @param prompt the text to show before reading.
 * @return `true` for y, yes or true and `false` for n, no or false.
 */
fun readNextBoolean(prompt: String = ""): Boolean {
    while (true) {
        print(prompt)
        when (readlnOrNull()?.trim()?.lowercase()) {
            "yes", "y", "true" -> return true
            "no", "n", "false" -> return false
            else -> println("Please enter y or n.")
        }
    }
}
