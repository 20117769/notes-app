package persistence

/**
 * Reads and writes objects to a file so the app can save and load its data.
 *
 */
interface Serializer {
    /**
     * Writes [obj] to the file.
     *
     * @param obj the object to store, for example a list of notes.
     */
    fun write(obj: Any?)

    /**
     * Reads an object of type [classType] from the file.
     *
     * @param classType the class of the object to read, for example `Array<Note>::class.java`.
     * @return the object that was read.
     */
    fun <T> read(classType: Class<T>): T
}
