package com.example.sudoku

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.gridlayout.widget.GridLayout

class CellBlockFragment : Fragment() {

    private val cells = Array(3) { arrayOfNulls<TextView>(3) }
    private val locked = Array(3) { BooleanArray(3) { false } }

    private var blockRow = 0
    private var blockCol = 0

    interface CellClickListener {
        fun onCellClicked(globalRow: Int, globalCol: Int)
    }

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val gridLayout = GridLayout(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            rowCount = 3
            columnCount = 3
            val pad = (2 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }

        for (i in 0..2) {
            for (j in 0..2) {
                val tv = TextView(requireContext()).apply {
                    text = ""
                    textSize = 20f
                    setTextColor(Color.BLACK)
                    gravity = Gravity.CENTER
                    setBackgroundResource(R.drawable.cell_border)
                    isClickable = true
                    isFocusable = true

                    setOnClickListener {
                        val globalRow = blockRow * 3 + i
                        val globalCol = blockCol * 3 + j
                        (activity as? CellClickListener)?.onCellClicked(globalRow, globalCol)
                    }
                }

                val lp = GridLayout.LayoutParams(
                    GridLayout.spec(i, 1f),
                    GridLayout.spec(j, 1f)
                ).apply {
                    width = 0
                    height = 0
                    val m = (1 * resources.displayMetrics.density).toInt()
                    setMargins(m, m, m, m)
                }

                tv.layoutParams = lp
                gridLayout.addView(tv)
                cells[i][j] = tv
            }
        }

        return gridLayout
    }

    fun setBlockPosition(br: Int, bc: Int) {
        blockRow = br
        blockCol = bc
    }

    fun setCellValue(localRow: Int, localCol: Int, value: String, isLocked: Boolean = false) {
        if (localRow !in 0..2 || localCol !in 0..2) return
        cells[localRow][localCol]?.text = value
        setCellLocked(localRow, localCol, isLocked)
    }

    fun setCellLocked(localRow: Int, localCol: Int, lock: Boolean) {
        if (localRow !in 0..2 || localCol !in 0..2) return
        locked[localRow][localCol] = lock
        // визуально отличаем
        val tv = cells[localRow][localCol] ?: return
        if (lock) {
            // заданная (locked) ячейка фон
            tv.setBackgroundResource(R.drawable.cell_given)
            tv.setTextColor(Color.DKGRAY)
        } else {
            tv.setBackgroundResource(R.drawable.cell_border)
            tv.setTextColor(Color.BLACK)
        }
    }

    fun isCellLocked(localRow: Int, localCol: Int): Boolean {
        return if (localRow in 0..2 && localCol in 0..2) locked[localRow][localCol] else false
    }

    fun getCell(localRow: Int, localCol: Int): TextView? {
        return if (localRow in 0..2 && localCol in 0..2) cells[localRow][localCol] else null
    }

    fun getCellValue(row: Int, col: Int): String {
        val value = cells[row][col]?.text?.toString() ?: ""
        return if (value.isEmpty()) "0" else value
    }

    fun highlightCell(localRow: Int, localCol: Int, highlight: Boolean) {
        val tv = getCell(localRow, localCol) ?: return
        if (highlight) {
            tv.setBackgroundResource(R.drawable.cell_selected)
        } else {
            // возвращаем фон в зависимости от locked
            if (isCellLocked(localRow, localCol)) tv.setBackgroundResource(R.drawable.cell_given)
            else tv.setBackgroundResource(R.drawable.cell_border)
        }
    }
}
