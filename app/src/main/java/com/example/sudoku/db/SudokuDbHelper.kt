package com.example.sudoku.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

private const val DB_NAME = "sudoku.db"
private const val DB_VERSION = 5  // увеличиваем версию

class SudokuDbHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        // levels с новым полем solution_field
        db.execSQL(
            """
            CREATE TABLE levels (
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              number INTEGER NOT NULL UNIQUE,
              difficulty TEXT NOT NULL,
              start_field TEXT NOT NULL,
              solution_field TEXT NOT NULL
            );
            """.trimIndent()
        )

        // users
        db.execSQL(
            """
            CREATE TABLE users (
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              username TEXT NOT NULL UNIQUE,
              password_hash TEXT NOT NULL,
              completed_levels TEXT,
              created_at INTEGER
            );
            """.trimIndent()
        )

        // progress
        db.execSQL(
            """
            CREATE TABLE user_progress (
              id INTEGER PRIMARY KEY AUTOINCREMENT,
              user_id INTEGER NOT NULL,
              level_id INTEGER NOT NULL,
              completed_at INTEGER,
              UNIQUE(user_id, level_id),
              FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE,
              FOREIGN KEY(level_id) REFERENCES levels(id) ON DELETE CASCADE
            );
            """.trimIndent()
        )

        // Примерные уровни: добавляем solution_field
        val sampleLevels = listOf(
            // Triple(number, difficulty, start_field) -> теперь используем Quad(number,diff,start,solution)
            listOf(
                1 to "easy" to "530070000600195000098000060800060003400803001700020006060000280000419005000080079",
                2 to "easy" to "200080300060070084030500209000105408000000000402706000301007040720040060004010003",
                3 to "medium" to "000260701680070090190004500820100040004602900050003028009300074040050036703018000"
            )
        )

        db.beginTransaction()
        try {
            val cv = ContentValues()
            val testLevels = listOf(
                Quad(1, "easy",
                    "530070000600195000098000060800060003400803001700020006060000280000419005000080079",
                    "534678912672195348198342567859761423426853791713924856961537284287419635345286179"),
                Quad(2, "easy",
                    "200080300060070084030500209000105408000000000402706000301007040720040060004010003",
                    "245981376169273584837564219976125438518439627432786951391857642724694165684312793"),
                Quad(3, "medium",
                    "000260701680070090190004500820100040004602900050003028009300074040050036703018000",
                    "435269781682571493197834562826195347374682915951743628519326874248957136763418259")
            )

            for (lvl in testLevels) {
                cv.clear()
                cv.put("number", lvl.number)
                cv.put("difficulty", lvl.difficulty)
                cv.put("start_field", lvl.startField)
                cv.put("solution_field", lvl.solutionField)
                db.insert("levels", null, cv)
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS user_progress")
        db.execSQL("DROP TABLE IF EXISTS users")
        db.execSQL("DROP TABLE IF EXISTS levels")
        onCreate(db)
    }

    /** Вспомогательный data-класс для уровней с start + solution */
    data class Quad(val number: Int, val difficulty: String, val startField: String, val solutionField: String)
}
