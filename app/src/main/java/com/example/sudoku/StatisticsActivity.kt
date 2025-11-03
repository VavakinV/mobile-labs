package com.example.sudoku

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.example.sudoku.db.DatabaseAdapter
import com.example.sudoku.db.Level

class StatisticsActivity : ComponentActivity() {

    private lateinit var dbAdapter: DatabaseAdapter
    private var currentUserId: Long = -1L

    private lateinit var levelsListView: ListView
    private lateinit var completedCountText: TextView
    private lateinit var totalLevelsText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistics)

        dbAdapter = DatabaseAdapter(this)

        // Получаем userId из intent или prefs
        currentUserId = intent.getLongExtra("userId", -1L)
        if (currentUserId == -1L) {
            val prefs = getSharedPreferences("settings", MODE_PRIVATE)
            currentUserId = prefs.getLong("userId", -1L)
        }

        levelsListView = findViewById(R.id.completedLevelsList)
        completedCountText = findViewById(R.id.completedCount)
        totalLevelsText = findViewById(R.id.totalLevels)

        loadStatistics()
    }

    private fun loadStatistics() {
        if (currentUserId == -1L) {
            Toast.makeText(this, "Пользователь не найден", Toast.LENGTH_SHORT).show()
            return
        }

        // Получаем все уровни
        val allLevels: List<Level> = dbAdapter.getAllLevels()
        totalLevelsText.text = "Всего уровней: ${allLevels.size}"

        // Получаем список пройденных уровней
        val completedLevelIds = dbAdapter.getCompletedLevelsForUser(currentUserId)
        completedCountText.text = "Пройдено уровней: ${completedLevelIds.size}"

        // Преобразуем в список для ListView (номер + сложность)
        val completedLevels: List<String> = allLevels.filter { completedLevelIds.contains(it.id.toInt()) }
            .map { "Уровень ${it.number} (${it.difficulty})" }

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, completedLevels)
        levelsListView.adapter = adapter
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            dbAdapter.close()
        } catch (_: Exception) { }
    }
}
