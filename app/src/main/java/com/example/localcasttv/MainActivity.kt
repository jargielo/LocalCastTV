package com.example.localcasttv

import android.content.Context
import android.content.Intent
import android.net.wifi.WifiManager
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.net.NetworkInterface
import java.util.Collections

class MainActivity : AppCompatActivity() {

    private lateinit var tvNetworkStatus: TextView
    private lateinit var btnSettings: Button
    private lateinit var containerSources: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvNetworkStatus = findViewById(R.id.tvNetworkStatus)
        btnSettings = findViewById(R.id.btnSettings)
        containerSources = findViewById(R.id.containerSources)

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        updateNetworkIp()
    }

    override fun onResume() {
        super.onResume()
        loadSources()
    }

    private fun updateNetworkIp() {
        try {
            val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
            for (intf in interfaces) {
                val addrs = Collections.list(intf.inetAddresses)
                for (addr in addrs) {
                    if (!addr.isLoopbackAddress) {
                        val sAddr = addr.hostAddress ?: continue
                        val isIPv4 = sAddr.indexOf(':') < 0
                        if (isIPv4) {
                            tvNetworkStatus.text = "IP TV: $sAddr"
                            return
                        }
                    }
                }
            }
        } catch (ignored: Exception) {}
        tvNetworkStatus.text = "Brak IP"
    }

    private fun loadSources() {
        containerSources.removeAllViews()
        val prefs = getSharedPreferences("LocalCastPrefs", Context.MODE_PRIVATE)
        
        // Dodaj domyślne jeśli brak
        val count = prefs.getInt("source_count", 0)
        val sources = mutableListOf<Pair<String, String>>()
        
        if (count == 0) {
            sources.add(Pair("Big Buck Bunny (Demo)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"))
            sources.add(Pair("Elephant Dream (Demo)", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"))
        } else {
            for (i in 0 until count) {
                val name = prefs.getString("source_name_$i", "Źródło $i") ?: ""
                val url = prefs.getString("source_url_$i", "") ?: ""
                if (url.isNotEmpty()) {
                    sources.add(Pair(name, url))
                }
            }
        }

        for (source in sources) {
            val card = Button(this).apply {
                text = source.first
                textSize = 18f
                setTextColor(resources.getColor(android.R.color.white, null))
                setBackgroundResource(R.drawable.card_background)
                gravity = Gravity.CENTER_VERTICAL or Gravity.START
                setPadding(32, 24, 32, 24)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, 0, 16)
                }
                setOnClickListener {
                    val intent = Intent(this@MainActivity, PlayerActivity::class.java).apply {
                        putExtra("video_title", source.first)
                        putExtra("video_url", source.second)
                    }
                    startActivity(intent)
                }
            }
            containerSources.addView(card)
        }
    }
}
