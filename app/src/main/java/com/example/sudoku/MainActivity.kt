package com.example.sudoku

import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.core.content.getSystemService
import com.example.sudoku.db.DatabaseAdapter
import com.example.sudoku.db.Level
import kotlin.math.sqrt

class MainActivity : BaseFragmentActivity(), CellBlockFragment.CellClickListener, SensorEventListener {

    private val blocks = Array(3) { arrayOfNulls<CellBlockFragment>(3) }

    private var selRow = -1
    private var selCol = -1

    private lateinit var dbAdapter: DatabaseAdapter
    private var currentUserId: Long = -1L

    private var currentLevel: Level? = null
    private var solutionField: String = ""

    // Поля акселерометра
    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var lastAccel = 0f
    private var currentAccel = 0f
    private var accel = 0f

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

        initBoardFragments()
        initKeyboard()

        val selectedNumber = intent.getIntExtra("selected_level_number", -1)
        if (selectedNumber != -1) {
            loadLevelByNumber(selectedNumber)
        } else {
            loadFirstUncompletedLevelOrFirst()
        }

        // Инициализация акселерометра
        sensorManager = getSystemService()
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        sensorManager?.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)

        lastAccel = SensorManager.GRAVITY_EARTH
        currentAccel = SensorManager.GRAVITY_EARTH
        accel = 0.0f
    }

    private fun initBoardFragments() {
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
    }

    private fun initKeyboard() {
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
    }

    // EventListener для сенсорв
    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        lastAccel = currentAccel
        currentAccel = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
        val delta = currentAccel - lastAccel
        accel = accel * 0.9f + delta

        val shakeThreshold = 10f
        if (accel > shakeThreshold) {
            clearSelectedCell()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun clearSelectedCell() {
        if (selRow == -1 || selCol == -1) return

        val br = selRow / 3
        val bc = selCol / 3
        val lr = selRow % 3
        val lc = selCol % 3

        if (blocks[br][bc]?.isCellLocked(lr, lc) == true) return

        blocks[br][bc]?.setCellValue(lr, lc, "", false)
        clearSelection()
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    override fun onPause() {
        super.onPause()
        sensorManager?.unregisterListener(this)
    }

    private fun loadLevelByNumber(number: Int) {
        val lvl = dbAdapter.getLevelByNumber(number)
        if (lvl == null) {
            Toast.makeText(this, "Уровень $number не найден", Toast.LENGTH_LONG).show()
            return
        }

        currentLevel = lvl
        solutionField = lvl.solutionField ?: ""
        loadLevelToBoard(lvl)

        Toast.makeText(this, "Загружен выбранный уровень №${lvl.number} (${lvl.difficulty})", Toast.LENGTH_SHORT).show()
    }

    private fun loadFirstUncompletedLevelOrFirst() {
        val levels: List<Level> = try { dbAdapter.getAllLevels() } catch (e: Exception) { emptyList() }
        if (levels.isEmpty()) {
            Toast.makeText(this, "Уровни не найдены в базе", Toast.LENGTH_LONG).show()
            return
        }

        val completedLevelIds: List<Int> = if (currentUserId != -1L) {
            try { dbAdapter.getCompletedLevelsForUser(currentUserId) } catch (e: Exception) { emptyList() }
        } else emptyList()

        val toLoad: Level? = levels.firstOrNull { !completedLevelIds.contains(it.id.toInt()) } ?: levels.firstOrNull()
        if (toLoad == null) {
            Toast.makeText(this, "Нет доступных уровней", Toast.LENGTH_LONG).show()
            return
        }

        currentLevel = toLoad
        solutionField = toLoad.solutionField ?: ""
        loadLevelToBoard(toLoad)

        Toast.makeText(this, "Загружен уровень №${toLoad.number} (${toLoad.difficulty})", Toast.LENGTH_SHORT).show()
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
            if (currentUserId != -1L) dbAdapter.markLevelCompleted(currentUserId, currentLevel!!.id)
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
        try { dbAdapter.close() } catch (_: Exception) {}
        sensorManager?.unregisterListener(this)
    }
}
