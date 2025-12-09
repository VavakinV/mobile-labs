package com.example.sudoku.utils

fun boardToString(board: Array<Array<Int?>>): String {
    val sb = StringBuilder(81)
    for (r in 0..8) for (c in 0..8) {
        val v = board[r][c]
        sb.append(v?.toString() ?: "0")
    }
    return sb.toString()
}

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
