package com.cyber.glitch

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0D0D12"))
            setPadding(64, 64, 64, 64)
        }

        val title = TextView(this).apply {
            text = "CYBERPUNK GLITCH\nOVERLAY"
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#00F0FF"))
            setPadding(0, 0, 0, 48)
        }

        val startBtn = Button(this).apply {
            text = "ЗАПУСТИТЬ ГЛИТЧ"
            setBackgroundColor(Color.parseColor("#FF0055"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                } else {
                    startForegroundService(Intent(this@MainActivity, GlitchService::class.java))
                }
            }
        }

        val stopBtn = Button(this).apply {
            text = "ОСТАНОВИТЬ"
            setBackgroundColor(Color.parseColor("#222230"))
            setTextColor(Color.parseColor("#00F0FF"))
            setOnClickListener {
                stopService(Intent(this@MainActivity, GlitchService::class.java))
            }
        }

        layout.addView(title)
        layout.addView(startBtn)
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 32 }
        layout.addView(stopBtn, params)

        setContentView(layout)
    }
}
