package com.example.sudoku

import android.os.Bundle
import androidx.activity.ComponentActivity
import android.widget.TextView
import androidx.gridlayout.widget.GridLayout
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.sudoku.ui.theme.SudokuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val sudokuBoard = findViewById<GridLayout>(R.id.sudokuBoard)
        sudokuBoard.rowCount = 9
        sudokuBoard.columnCount = 9

        for (i in 0 until 9) {
            for (j in 0 until 9) {
                val cell = TextView(this)
                cell.setBackgroundResource(R.drawable.cell_border)
                cell.text = ""
                cell.gravity = android.view.Gravity.CENTER

                val param = GridLayout.LayoutParams().apply {
                    rowSpec = GridLayout.spec(i, 1f)
                    columnSpec = GridLayout.spec(j, 1f)
                    width = 0
                    height = 0
                    setMargins(1, 1, 1, 1)
                }

                cell.layoutParams = param
                sudokuBoard.addView(cell)
            }
        }
    }
}