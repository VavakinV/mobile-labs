package com.example.sudoku.com.example.sudoku

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.activity.ComponentActivity
import com.example.sudoku.LanguageActivity
import com.example.sudoku.LevelSelectionActivity
import com.example.sudoku.LoginActivity
import com.example.sudoku.MainActivity
import com.example.sudoku.R
import java.util.Locale

class MainMenuActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val lang = prefs.getString("lang", Locale.getDefault().language)
        lang?.let {
            val locale = Locale(it)
            Locale.setDefault(locale)
            val config = Configuration()
            config.setLocale(locale)
            resources.updateConfiguration(config, resources.displayMetrics)
        }

        setContentView(R.layout.activity_menu)

        val playButton = findViewById<Button>(R.id.playButton)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val levelsButton = findViewById<Button>(R.id.levelsButton)
        val languageButton = findViewById<ImageButton>(R.id.languageButton)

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

        languageButton.setOnClickListener {
            var intent = Intent(this, LanguageActivity::class.java)
            startActivity(intent)
        }
    }
}
