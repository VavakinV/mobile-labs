package com.example.sudoku.utils

/** Преобразует 2D Int? массив 9x9 в строку 81 символ ('0' для пустой). */
fun boardToString(board: Array<Array<Int?>>): String {
    val sb = StringBuilder(81)
    for (r in 0..8) for (c in 0..8) {
        val v = board[r][c]
        sb.append(v?.toString() ?: "0")
    }
    return sb.toString()
}

/** Преобразует строку 81 символ в 2D массива Int? 9x9 */
fun stringToBoard(s: String): Array<Array<Int?>> {
    val board = Array(9) { arrayOfNulls<Int?>(9) }
    val str = s.padEnd(81, '0')
    for (i in 0 until 81) {
        val ch = str[i]
        val r = i / 9
        val c = i % 9
        board[r][c] = if (ch in '1'..'9') ch.digitToInt() else null
    }
    return board
}
