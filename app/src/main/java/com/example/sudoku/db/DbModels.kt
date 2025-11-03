package com.example.sudoku.db

data class Level(val id: Long, val number: Int, val difficulty: String, val startField: String, val solutionField: String)
data class User(val id: Long, val username: String, val createdAt: Long)
data class UserProgress(val id: Long, val userId: Long, val levelId: Long, val completedAt: Long?)
