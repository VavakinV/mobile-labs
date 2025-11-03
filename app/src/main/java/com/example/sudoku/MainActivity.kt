package com.example.sudoku

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import com.example.sudoku.db.DatabaseAdapter
import com.example.sudoku.db.Level

class MainActivity : FragmentActivity(), CellBlockFragment.CellClickListener {

    private val blocks = Array(3) { arrayOfNulls<CellBlockFragment>(3) }

    private var selRow = -1
    private var selCol = -1

    private lateinit var dbAdapter: DatabaseAdapter
    private var currentUserId: Long = -1L

    private var currentLevel: Level? = null
    private var solutionField: String = "" // хранит решение текущего уровня

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbAdapter = DatabaseAdapter(this)

        currentUserId = intent.getLongExtra("userId", -1L)
        if (currentUserId == -1L) {
            val prefs = getSharedPreferences("settings", MODE_PRIVATE)
            currentUserId = prefs.getLong("userId", -1L)
        }

        findViewById<ImageButton>(R.id.backToMenuButton).setOnClickListener {
            startActivity(Intent(this, MainMenuActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            })
            finish()
        }

        val ids = arrayOf(
            intArrayOf(R.id.block00, R.id.block01, R.id.block02),
            intArrayOf(R.id.block10, R.id.block11, R.id.block12),
            intArrayOf(R.id.block20, R.id.block21, R.id.block22)
        )
        for (r in 0..2) for (c in 0..2) {
            val frag = supportFragmentManager.findFragmentById(ids[r][c]) as? CellBlockFragment
            frag?.setBlockPosition(r, c)
            blocks[r][c] = frag
        }

        val keyIds = arrayOf(
            R.id.buttonOne, R.id.buttonTwo, R.id.buttonThree,
            R.id.buttonFour, R.id.buttonFive, R.id.buttonSix,
            R.id.buttonSeven, R.id.buttonEight, R.id.buttonNine
        )
        for ((i, kid) in keyIds.withIndex()) {
            findViewById<Button>(kid).setOnClickListener {
                onKeyboardPressed((i + 1).toString())
            }
        }

        loadFirstUncompletedLevelOrFirst()
    }

    private fun loadFirstUncompletedLevelOrFirst() {
        val levels: List<Level> = try {
            dbAdapter.getAllLevels()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }

        if (levels.isEmpty()) {
            Toast.makeText(this, "Уровни не найдены в базе", Toast.LENGTH_LONG).show()
            return
        }

        val completedLevelIds: List<Int> = if (currentUserId != -1L) {
            try {
                dbAdapter.getCompletedLevelsForUser(currentUserId)
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        } else emptyList()

        val toLoad: Level? = levels.firstOrNull { lvl -> !completedLevelIds.contains(lvl.id.toInt()) }
            ?: levels.firstOrNull()

        if (toLoad == null) {
            Toast.makeText(this, "Нет доступных уровней", Toast.LENGTH_LONG).show()
            return
        }

        currentLevel = toLoad
        solutionField = toLoad.solutionField ?: "" // сохраняем решение
        loadLevelToBoard(toLoad)
    }

    private fun loadLevelToBoard(level: Level) {
        val field = level.startField ?: ""
        val s = field.padEnd(81, '0')

        for (index in 0 until 81) {
            val ch = s[index]
            val r = index / 9
            val c = index % 9
            val br = r / 3
            val bc = c / 3
            val lr = r % 3
            val lc = c % 3
            val value = if (ch in '1'..'9') ch.toString() else ""
            blocks[br][bc]?.setCellValue(lr, lc, value, value.isNotEmpty())
        }
        Toast.makeText(this, "Загружен уровень №${level.number} (${level.difficulty})", Toast.LENGTH_SHORT).show()
    }

    override fun onCellClicked(globalRow: Int, globalCol: Int) {
        if (selRow == globalRow && selCol == globalCol) return

        clearSelection()

        selRow = globalRow
        selCol = globalCol
        val br = selRow / 3
        val bc = selCol / 3
        val lr = selRow % 3
        val lc = selCol % 3
        blocks[br][bc]?.highlightCell(lr, lc, true)
    }

    private fun onKeyboardPressed(value: String) {
        if (selRow == -1 || selCol == -1) return

        val br = selRow / 3
        val bc = selCol / 3
        val lr = selRow % 3
        val lc = selCol % 3

        val isLocked = blocks[br][bc]?.isCellLocked(lr, lc) ?: false
        if (isLocked) {
            Toast.makeText(this, getString(R.string.cell_locked_toast, value), Toast.LENGTH_SHORT).show()
            return
        }

        blocks[br][bc]?.setCellValue(lr, lc, value, false)
        clearSelection()

        // Проверка завершения уровня
        checkLevelCompletion()
    }

    private fun checkLevelCompletion() {
        if (currentLevel == null || solutionField.isEmpty()) return

        val sb = StringBuilder()
        for (r in 0 until 9) {
            for (c in 0 until 9) {
                val br = r / 3
                val bc = c / 3
                val lr = r % 3
                val lc = c % 3
                val v = blocks[br][bc]?.getCellValue(lr, lc) ?: "0"
                sb.append(if (v.isEmpty()) "0" else v)
            }
        }

        val currentField = sb.toString()
        if (currentField == solutionField) {
            // уровень пройден
            if (currentUserId != -1L) {
                dbAdapter.markLevelCompleted(currentUserId, currentLevel!!.id)
            }
            Toast.makeText(this, "Поздравляем! Уровень пройден!", Toast.LENGTH_LONG).show()
        }
    }

    private fun clearSelection() {
        if (selRow == -1 || selCol == -1) return
        val br = selRow / 3
        val bc = selCol / 3
        val lr = selRow % 3
        val lc = selCol % 3
        blocks[br][bc]?.highlightCell(lr, lc, false)
        selRow = -1
        selCol = -1
    }

    fun setCellValue(globalRow: Int, globalCol: Int, value: String, lock: Boolean = false) {
        val br = globalRow / 3
        val bc = globalCol / 3
        val lr = globalRow % 3
        val lc = globalCol % 3
        blocks[br][bc]?.setCellValue(lr, lc, value, lock)
    }

    override fun onDestroy() {
        super.onDestroy()
        try { dbAdapter.close() } catch (_: Exception) { }
    }
}
