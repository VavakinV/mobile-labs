package com.example.sudoku.com.example.sudoku

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.ComponentActivity
import com.example.sudoku.LevelSelectionActivity
import com.example.sudoku.LoginActivity
import com.example.sudoku.MainActivity
import com.example.sudoku.R

class MainMenuActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        val playButton = findViewById<Button>(R.id.playButton)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val levelsButton = findViewById<Button>(R.id.levelsButton)

        playButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        loginButton.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        levelsButton.setOnClickListener {
            val intent = Intent(this, LevelSelectionActivity::class.java)
            startActivity(intent)
        }
    }
}
