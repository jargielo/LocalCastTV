package com.example.localcasttv

import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.widget.TextView
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity

class PlayerActivity : AppCompatActivity() {

    private lateinit var videoView: VideoView
    private lateinit var tvPlayerTitle: TextView
    private lateinit var tvPlayerStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        videoView = findViewById(R.id.videoView)
        tvPlayerTitle = findViewById(R.id.tvPlayerTitle)
        tvPlayerStatus = findViewById(R.id.tvPlayerStatus)

        val title = intent.getStringExtra("video_title") ?: "Strumień"
        val url = intent.getStringExtra("video_url") ?: ""

        tvPlayerTitle.text = title

        if (url.isNotEmpty()) {
            val uri = Uri.parse(url)
            videoView.setVideoURI(uri)
            videoView.setOnPreparedListener { mp ->
                mp.start()
                tvPlayerStatus.text = "Odtwarzanie aktywne (OK/Strzałki sterują)"
            }
            videoView.setOnErrorListener { _, what, extra ->
                tvPlayerStatus.text = "Błąd odtwarzania ($what, $extra)"
                true
            }
        } else {
            tvPlayerStatus.text = "Błędny adres URL"
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                if (videoView.isPlaying) {
                    videoView.pause()
                    tvPlayerStatus.text = "Pauza"
                } else {
                    videoView.start()
                    tvPlayerStatus.text = "Odtwarzanie"
                }
                return true
            }
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                val current = videoView.currentPosition
                val newPos = maxOf(0, current - 10000)
                videoView.seekTo(newPos)
                tvPlayerStatus.text = "Przewinięto w tył (-10s)"
                return true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                val current = videoView.currentPosition
                val duration = videoView.duration
                val newPos = minOf(duration, current + 10000)
                videoView.seekTo(newPos)
                tvPlayerStatus.text = "Przewinięto w przód (+10s)"
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }
}
