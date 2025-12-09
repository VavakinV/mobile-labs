package com.example.sudoku

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import com.example.sudoku.db.DatabaseAdapter
import com.example.sudoku.db.Level

class LevelSelectionActivity : BaseActivity() {

    private lateinit var db: DatabaseAdapter
    private lateinit var listView: ListView
    private var levels: List<Level> = emptyList()

    private var currentUserId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_level_selection)

        listView = findViewById(R.id.levelListView)
        db = DatabaseAdapter(this)

        // Получаем userId (из intent или prefs)
        currentUserId = intent.getLongExtra("userId", -1L)
        if (currentUserId == -1L) {
            val prefs = getSharedPreferences("settings", MODE_PRIVATE)
            currentUserId = prefs.getLong("userId", -1L)
        }

        loadLevels()
    }

    private fun loadLevels() {
        try {
            levels = db.getAllLevels()
        } catch (e: Exception) {
            levels = emptyList()
            e.printStackTrace()
        }

        if (levels.isEmpty()) {
            Toast.makeText(this, "В базе нет уровней", Toast.LENGTH_LONG).show()
            return
        }

        val titles = levels.map { "Уровень ${it.number} (${it.difficulty})" }

        listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, titles)

        listView.setOnItemClickListener { _, _, position, _ ->
            // Защита от двойного клика: отключаем обработчик на время
            listView.isEnabled = false
            try {
                val selected = levels[position]
                val intent = Intent(this, MainActivity::class.java).apply {
                    putExtra("selected_level_number", selected.number)
                    if (currentUserId != -1L) putExtra("userId", currentUserId)
                }
                startActivity(intent)
                // завершаем selection, чтобы не возвращаться назад
                finish()
            } catch (ex: Exception) {
                ex.printStackTrace()
                Toast.makeText(this, "Не удалось открыть уровень: ${ex.message}", Toast.LENGTH_LONG).show()
                // ре-активируем список, чтобы можно было попробовать снова
                listView.isEnabled = true
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try { db.close() } catch (_: Exception) {}
    }
}
