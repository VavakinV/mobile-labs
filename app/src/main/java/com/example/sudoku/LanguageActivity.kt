package com.example.sudoku

import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Button
import androidx.activity.ComponentActivity
import com.example.sudoku.com.example.sudoku.MainMenuActivity
import java.util.*

class LanguageActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_language)

        val btnRu = findViewById<Button>(R.id.btnRu)
        val btnEn = findViewById<Button>(R.id.btnEn)

        btnRu.setOnClickListener { setLocale("ru") }
        btnEn.setOnClickListener { setLocale("en") }
    }

    private fun setLocale(language: String) {
        // Устанавливаем локаль
        val locale = Locale(language)
        Locale.setDefault(locale)
        val config = Configuration()
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)

        // Сохраняем выбор языка
        val prefs: SharedPreferences = getSharedPreferences("settings", MODE_PRIVATE)
        prefs.edit().putString("lang", language).apply()

        // Перезапускаем главное меню
        val intent = Intent(this, MainMenuActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}
