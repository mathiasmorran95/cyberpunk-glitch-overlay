package com.cyber.glitch

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.View
import android.view.WindowManager
import kotlin.random.Random

class GlitchService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: GlitchView

    override fun onCreate() {
        super.onCreate()
        startForegroundNotification()

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        overlayView = GlitchView(this)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )

        windowManager.addView(overlayView, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::overlayView.isInitialized) {
            overlayView.stop()
            windowManager.removeView(overlayView)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startForegroundNotification() {
        val channelId = "glitch_overlay_channel"
        val channel = NotificationChannel(
            channelId,
            "Glitch Overlay",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)

        val notification = Notification.Builder(this, channelId)
            .setContentTitle("Glitch Overlay активен")
            .setContentText("Нажмите в приложении, чтобы остановить")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .build()

        startForeground(1, notification)
    }
}

class GlitchView(context: android.content.Context) : View(context) {

    private val handler = Handler(Looper.getMainLooper())
    private val paint = Paint()
    private val scanlinePaint = Paint().apply {
        color = Color.argb(18, 0, 255, 255)
        strokeWidth = 2f
    }

    private var activeBurst = false

    private val ticker = object : Runnable {
        override fun run() {
            // 20% шанс короткой глитч-вспышки, иначе чистый экран с лёгкими сканлайнами
            activeBurst = Random.nextFloat() < 0.20f
            invalidate()
            val delay = if (activeBurst) Random.nextLong(60, 140) else Random.nextLong(220, 700)
            handler.postDelayed(this, delay)
        }
    }

    init {
        handler.post(ticker)
    }

    fun stop() {
        handler.removeCallbacks(ticker)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        // Тонкие ЭЛТ-сканлайны по всему экрану
        var y = 0f
        while (y < h) {
            canvas.drawLine(0f, y, w, y, scanlinePaint)
            y += 14f
        }

        // Редкие киберпанк глитч-полосы и битые блоки
        if (activeBurst) {
            val colors = intArrayOf(
                Color.argb(95, 255, 0, 85),    // неон-маджента
                Color.argb(90, 0, 240, 255),   // кибер-циан
                Color.argb(75, 255, 255, 255)  // белый шум
            )

            repeat(Random.nextInt(3, 9)) {
                paint.color = colors.random()
                val top = Random.nextFloat() * h
                val barHeight = Random.nextFloat() * 28f + 4f
                val left = if (Random.nextBoolean()) 0f else Random.nextFloat() * (w * 0.6f)
                val right = left + Random.nextFloat() * (w * 0.8f) + 60f
                canvas.drawRect(left, top, right, top + barHeight, paint)
            }
        }
    }
}
