package com.example.sudoku

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import com.example.sudoku.com.example.sudoku.MainMenuActivity

class MainActivity : FragmentActivity(), CellBlockFragment.CellClickListener {

    private val blocks = Array(3) { arrayOfNulls<CellBlockFragment>(3) }

    private var selRow = -1
    private var selCol = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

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

        // клавиатура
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

        // Моковые стартовые данные: непустые — помечаем locked = true
        val mockData = arrayOf(
            arrayOf("5","3","","","","","","",""),
            arrayOf("6","","","","1","9","5","",""),
            arrayOf("","9","8","","","","","6",""),
            arrayOf("8","","","","6","","","","3"),
            arrayOf("4","","","8","","3","","","1"),
            arrayOf("7","","","","2","","","","6"),
            arrayOf("","6","","","","","","","2"),
            arrayOf("","8","","4","1","9","","","5"),
            arrayOf("","","","","8","","","7","9")
        )
        for (r in 0 until 9) {
            for (c in 0 until 9) {
                val v = mockData[r][c]
                if (v.isNotEmpty()) {
                    // глобальные -> локальные координаты
                    val br = r / 3
                    val bc = c / 3
                    val lr = r % 3
                    val lc = c % 3
                    blocks[br][bc]?.setCellValue(lr, lc, v, true) // locked = true
                }
            }
        }
    }

    override fun onCellClicked(globalRow: Int, globalCol: Int) {
        // если клик по той же ячейке — ничего не делаем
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

        // проверяем locked
        val isLocked = blocks[br][bc]?.isCellLocked(lr, lc) ?: false
        if (isLocked) {
            // опционально — уведомление пользователю
            Toast.makeText(this, getString(R.string.cell_locked_toast, value), Toast.LENGTH_SHORT).show()
            // не меняем значение
            return
        }

        // ставим значение (changeable)
        blocks[br][bc]?.setCellValue(lr, lc, value, false) // не блокируем
        // можно оставить выделение или снять — сейчас снимаем
        clearSelection()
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

    // Удобная обёртка, если нужно программно поставить значение (например, из БД)
    fun setCellValue(globalRow: Int, globalCol: Int, value: String, lock: Boolean = false) {
        val br = globalRow / 3
        val bc = globalCol / 3
        val lr = globalRow % 3
        val lc = globalCol % 3
        blocks[br][bc]?.setCellValue(lr, lc, value, lock)
    }
}
