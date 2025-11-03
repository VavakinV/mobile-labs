package com.example.sudoku

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.example.sudoku.db.DatabaseAdapter
import java.util.Locale

class MainMenuActivity : ComponentActivity() {

    private lateinit var dbAdapter: DatabaseAdapter
    private var currentUserId: Long = -1L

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

        dbAdapter = DatabaseAdapter(this)

        currentUserId = prefs.getLong("userId", -1L)

        setContentView(R.layout.activity_menu)

        val playButton = findViewById<Button>(R.id.playButton)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val levelsButton = findViewById<Button>(R.id.levelsButton)
        val languageButton = findViewById<ImageButton>(R.id.languageButton)
        val statsButton = findViewById<ImageButton>(R.id.statsButton)

        playButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            if (currentUserId != -1L) intent.putExtra("userId", currentUserId)
            startActivity(intent)
        }

        loginButton.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        levelsButton.setOnClickListener {
            val intent = Intent(this, LevelSelectionActivity::class.java)
            if (currentUserId != -1L) intent.putExtra("userId", currentUserId)
            startActivity(intent)
        }

        languageButton.setOnClickListener {
            val intent = Intent(this, LanguageActivity::class.java)
            startActivity(intent)
        }

        statsButton.setOnClickListener {
            if (currentUserId == -1L) {
                Toast.makeText(this, "Пожалуйста, войдите в систему", Toast.LENGTH_SHORT).show()
            } else {
                val intent = Intent(this, StatisticsActivity::class.java)
                intent.putExtra("userId", currentUserId)
                startActivity(intent)
            }
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            dbAdapter.close()
        } catch (ignored: Exception) { /* safe close */ }
    }
}
