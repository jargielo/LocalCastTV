package com.example.localcasttv

import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    private lateinit var etSourceName: EditText
    private lateinit var etSourceUrl: EditText
    private lateinit var btnAddSource: Button
    private lateinit var containerSavedSources: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        etSourceName = findViewById(R.id.etSourceName)
        etSourceUrl = findViewById(R.id.etSourceUrl)
        btnAddSource = findViewById(R.id.btnAddSource)
        containerSavedSources = findViewById(R.id.containerSavedSources)

        btnAddSource.setOnClickListener {
            val name = etSourceName.text.toString().trim()
            val url = etSourceUrl.text.toString().trim()
            if (name.isNotEmpty() && url.isNotEmpty()) {
                saveSource(name, url)
                etSourceName.setText("")
                etSourceUrl.setText("")
                loadSavedSources()
            }
        }

        loadSavedSources()
    }

    private fun saveSource(name: String, url: String) {
        val prefs = getSharedPreferences("LocalCastPrefs", Context.MODE_PRIVATE)
        val count = prefs.getInt("source_count", 0)
        prefs.edit().apply {
            putString("source_name_$count", name)
            putString("source_url_$count", url)
            putInt("source_count", count + 1)
            apply()
        }
    }

    private fun loadSavedSources() {
        containerSavedSources.removeAllViews()
        val prefs = getSharedPreferences("LocalCastPrefs", Context.MODE_PRIVATE)
        val count = prefs.getInt("source_count", 0)

        for (i in 0 until count) {
            val name = prefs.getString("source_name_$i", "") ?: ""
            val url = prefs.getString("source_url_$i", "") ?: ""
            if (name.isNotEmpty()) {
                val btn = Button(this).apply {
                    text = "Usuń: $name ($url)"
                    textSize = 14f
                    setTextColor(resources.getColor(android.R.color.white, null))
                    setBackgroundResource(R.drawable.card_background)
                    gravity = Gravity.CENTER_VERTICAL or Gravity.START
                    setPadding(24, 16, 24, 16)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        setMargins(0, 0, 0, 12)
                    }
                    setOnClickListener {
                        prefs.edit().remove("source_name_$i").remove("source_url_$i").apply()
                        loadSavedSources()
                    }
                }
                containerSavedSources.addView(btn)
            }
        }
    }
}
