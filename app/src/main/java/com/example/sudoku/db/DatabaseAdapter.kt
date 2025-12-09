package com.example.sudoku.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.util.Log
import java.security.MessageDigest
import java.util.*

class DatabaseAdapter(context: Context) {
    private val dbHelper = SudokuDbHelper(context)

    fun createUser(username: String, plainPassword: String): Long {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("username", username)
            put("password_hash", sha256(plainPassword))
            put("created_at", System.currentTimeMillis() / 1000L)
        }
        return db.insert("users", null, cv) // returns rowId or -1
    }

    fun getUserByUsername(username: String): User? {
        val db = dbHelper.readableDatabase
        val c = db.query("users", arrayOf("id", "username", "created_at"),
            "username = ?", arrayOf(username), null, null, null)
        c.use {
            if (it.moveToFirst()) {
                val id = it.getLong(0)
                val name = it.getString(1)
                val created = it.getLong(2)
                return User(id, name, created)
            }
        }
        return null
    }

    fun validateUser(username: String, plainPassword: String): Long {
        val db = dbHelper.readableDatabase
        val cursor = db.query("users", arrayOf("id", "password_hash"), "username = ?", arrayOf(username), null, null, null)
        cursor.use {
            if (it.moveToFirst()) {
                val id = it.getLong(0)
                val storedHash = it.getString(1)
                if (storedHash == sha256(plainPassword)) return id
            }
        }
        return -1L
    }

    fun insertLevel(number: Int, difficulty: String, startField81: String, solutionField81: String) : Long {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("number", number)
            put("difficulty", difficulty)
            put("start_field", startField81)
            put("solution_field", solutionField81)
        }
        return db.insertWithOnConflict("levels", null, cv, android.database.sqlite.SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getLevelByNumber(number: Int): Level? {
        val db = dbHelper.readableDatabase
        val cols = arrayOf("id", "number", "difficulty", "start_field", "solution_field")
        val c = db.query("levels", cols, "number = ?", arrayOf(number.toString()), null, null, null)
        c.use {
            if (it.moveToFirst()) {
                val id = it.getLong(0)
                val num = it.getInt(1)
                val diff = it.getString(2) ?: ""
                val start = it.getString(3) ?: ""
                val solution = it.getString(4) ?: ""
                return Level(id, num, diff, start, solution)
            }
        }
        return null
    }

    fun getAllLevels(): List<Level> {
        val out = mutableListOf<Level>()
        val db = dbHelper.readableDatabase
        val cols = arrayOf("id", "number", "difficulty", "start_field", "solution_field")
        val c = db.query("levels", cols, null, null, null, null, "number ASC")
        c.use {
            while (it.moveToNext()) {
                val id = it.getLong(0)
                val num = it.getInt(1)
                val diff = it.getString(2) ?: ""
                val start = it.getString(3) ?: ""
                val solution = it.getString(4) ?: ""
                out.add(Level(id, num, diff, start, solution))
            }
        }
        return out
    }

    fun markLevelCompleted(userId: Long, levelId: Long): Long {
        val db = dbHelper.writableDatabase
        val cv = ContentValues().apply {
            put("user_id", userId)
            put("level_id", levelId)
            put("completed_at", System.currentTimeMillis() / 1000L)
        }
        return db.insertWithOnConflict("user_progress", null, cv, android.database.sqlite.SQLiteDatabase.CONFLICT_IGNORE)
    }

    fun isLevelCompleted(userId: Long, levelId: Long): Boolean {
        val db = dbHelper.readableDatabase
        val c = db.query("user_progress", arrayOf("id"), "user_id=? AND level_id=?", arrayOf(userId.toString(), levelId.toString()), null, null, null)
        c.use { return it.moveToFirst() }
    }

    fun getCompletedLevelsForUser(userId: Long): List<Int> {
        val out = mutableListOf<Int>()
        val db = dbHelper.readableDatabase
        val c = db.query("user_progress", arrayOf("level_id"), "user_id=?", arrayOf(userId.toString()), null, null, null)
        c.use {
            while (it.moveToNext()) {
                out.add(it.getInt(0))
            }
        }
        return out
    }

    fun checkUser(username: String, password: String): Long {
        val db = dbHelper.readableDatabase

        val hashedPassword = password.hashCode().toString()

        val cursor = db.rawQuery(
            "SELECT id FROM users WHERE username = ? AND password_hash = ?",
            arrayOf(username, hashedPassword)
        )

        var userId = -1L
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(0)
        }
        cursor.close()
        db.close()
        return userId
    }

    fun checkUserExists(username: String): Boolean {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT id FROM users WHERE username = ?",
            arrayOf(username)
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        db.close()
        return exists
    }

    fun addUser(username: String, password: String): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("username", username)
            put("password_hash", password.hashCode().toString())
            put("completed_levels", "")
        }
        val result = db.insert("users", null, values)
        db.close()

        Log.e("DB", "Ошибка вставки пользователя: $username")
        return result
    }


    fun close() {
        dbHelper.close()
    }

    companion object {
        fun sha256(input: String): String {
            val md = MessageDigest.getInstance("SHA-256")
            val digest = md.digest(input.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }
    }
}
