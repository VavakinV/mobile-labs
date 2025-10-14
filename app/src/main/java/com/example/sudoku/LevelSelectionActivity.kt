package com.example.sudoku

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.example.sudoku.ui.screens.Level
import com.example.sudoku.ui.screens.LevelSelectionScreen

class LevelSelectionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                LevelSelectionScreen(
                    levels = generateDummyLevels(50),
                    onLevelSelected = { levelIndex ->
                        val data = Intent().apply {
                            putExtra(EXTRA_SELECTED_LEVEL, levelIndex)
                        }
                        setResult(Activity.RESULT_OK, data)
                        finish()
                    },
                    onBack = { finish() }
                )
            }
        }
    }

    private fun generateDummyLevels(count: Int): List<Level> {
        return List(count) { index ->
            Level(index + 1, "Уровень ${index + 1}", "Описание уровня ${index + 1}")
        }
    }

    companion object {
        const val EXTRA_SELECTED_LEVEL = "selected_level"
    }
}
