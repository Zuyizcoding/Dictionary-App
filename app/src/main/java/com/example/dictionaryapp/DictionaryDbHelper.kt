package com.example.dictionaryapp

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DictionaryDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "dictionary.db"
        const val DATABASE_VERSION = 1

        const val TABLE_NAME = "words"
        const val COLUMN_ID = "id"
        const val COLUMN_WORD = "word"
        const val COLUMN_DEFINITION = "definition"

        private val CREATE_TABLE = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_WORD TEXT NOT NULL,
                $COLUMN_DEFINITION TEXT NOT NULL
            )
        """.trimIndent()

        // 15 IT-specific English terms
        private val IT_WORDS = listOf(
            Pair("algorithm",
                "A finite set of well-defined, step-by-step instructions used to solve a problem or accomplish a computational task."),
            Pair("bandwidth",
                "The maximum rate of data transfer across a network path, typically measured in bits per second (bps)."),
            Pair("cache",
                "A high-speed temporary storage layer that stores copies of frequently accessed data to reduce retrieval time from slower storage."),
            Pair("compiler",
                "A software tool that translates high-level source code written by a programmer into low-level machine code executable by a computer."),
            Pair("database",
                "An organized, structured collection of data stored electronically and managed by a Database Management System (DBMS)."),
            Pair("encryption",
                "The process of converting plaintext data into an unreadable ciphertext format using a cryptographic algorithm to prevent unauthorized access."),
            Pair("firewall",
                "A network security system that monitors and controls incoming and outgoing network traffic based on predefined security rules."),
            Pair("kernel",
                "The core component of an operating system that manages system resources, hardware communication, and process scheduling."),
            Pair("latency",
                "The time delay between a user action and the system's response, or the delay in data transmission across a network."),
            Pair("middleware",
                "Software that acts as a bridge between different applications, systems, or services, enabling communication and data exchange."),
            Pair("protocol",
                "A standardized set of rules and conventions that define how data is transmitted, formatted, and processed between devices in a network."),
            Pair("query",
                "A request sent to a database to retrieve, insert, update, or delete specific data, commonly written in SQL (Structured Query Language)."),
            Pair("runtime",
                "The period during which a program is executing on a computer; also refers to the runtime environment that provides resources for program execution."),
            Pair("stack",
                "A linear data structure that follows LIFO (Last In, First Out) order; also refers to a set of technologies used together in software development."),
            Pair("virtualization",
                "The creation of virtual versions of physical resources such as servers, storage, or networks, allowing multiple virtual instances on one physical machine.")
        )
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_TABLE)
        prepopulate(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    private fun prepopulate(db: SQLiteDatabase) {
        db.beginTransaction()
        try {
            for ((word, definition) in IT_WORDS) {
                val values = ContentValues().apply {
                    put(COLUMN_WORD, word)
                    put(COLUMN_DEFINITION, definition)
                }
                db.insert(TABLE_NAME, null, values)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    /**
     * Search for an exact word match (case-insensitive).
     * Returns a Cursor — caller must close it after use.
     */
    fun searchExact(word: String): Cursor {
        return readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_NAME WHERE $COLUMN_WORD = ? COLLATE NOCASE",
            arrayOf(word.trim())
        )
    }

    /**
     * Search for words containing the query as a substring (case-insensitive).
     * Returns a Cursor — caller must close it after use.
     */
    fun searchLike(word: String): Cursor {
        return readableDatabase.rawQuery(
            "SELECT * FROM $TABLE_NAME WHERE $COLUMN_WORD LIKE ? COLLATE NOCASE",
            arrayOf("%${word.trim()}%")
        )
    }
}
