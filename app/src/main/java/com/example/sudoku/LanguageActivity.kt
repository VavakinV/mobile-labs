package com.example.sudoku

import android.content.Intent
import android.content.SharedPreferences
import android.content.res.Configuration
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.activity.ComponentActivity
import com.example.sudoku.MainMenuActivity
import java.util.*

class LanguageActivity : ComponentActivity() {

    private val langs = listOf("Русский" to "ru", "English" to "en")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_language)

        val list = findViewById<ListView>(R.id.languagesList)

        val names = langs.map { it.first }

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, names)
        list.adapter = adapter

        list.setOnItemClickListener { _, _, position, _ ->
            val localeCode = langs[position].second
            setLocale(localeCode)
        }
    }

    private fun setLocale(language: String) {
        val locale = Locale(language)
        Locale.setDefault(locale)
        val config = Configuration()
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)

        val prefs: SharedPreferences = getSharedPreferences("settings", MODE_PRIVATE)
        prefs.edit().putString("lang", language).apply()

        val intent = Intent(this, MainMenuActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}
