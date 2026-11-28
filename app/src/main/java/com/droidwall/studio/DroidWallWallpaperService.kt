package com.droidwall.studio

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import org.json.JSONObject
import kotlin.math.*
import kotlin.random.Random

class DroidWallWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = WallpaperEngine()

    inner class WallpaperEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var visibleNow = false
        private var t = 0.0
        private var drops = FloatArray(100) { Random.nextFloat() * 100f }
        private val dots = List(90) { floatArrayOf(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 2f + 1f) }
        private val frame = object : Runnable { override fun run() { drawFrame(); if (visibleNow) handler.postDelayed(this, frameDelay()) } }

        private fun design(): JSONObject = getSharedPreferences("wallpaper", MODE_PRIVATE)
            .getString("design", "{}")?.let { JSONObject(it) } ?: JSONObject()
        private fun color(key: String, fallback: String): Int = try { Color.parseColor(design().optString(key, fallback)) } catch (_: Exception) { Color.parseColor(fallback) }
        private fun frameDelay(): Long = (1000L / design().optInt("fpsCap", 30).coerceIn(15, 60))

        override fun onVisibilityChanged(visible: Boolean) {
            visibleNow = visible
            handler.removeCallbacks(frame)
            if (visible) handler.post(frame)
        }
        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) { super.onSurfaceChanged(holder, format, width, height); drawFrame() }
        override fun onSurfaceDestroyed(holder: SurfaceHolder) { visibleNow = false; handler.removeCallbacks(frame); super.onSurfaceDestroyed(holder) }

        private fun drawFrame() {
            val holder: SurfaceHolder = surfaceHolder
            var c: Canvas? = null
            try {
                c = holder.lockCanvas() ?: return
                val w = c.width.toFloat(); val h = c.height.toFloat()
                val d = design(); val preset = d.optString("preset", "cyber_grid")
                val primary = color("primaryColor", "#06b6d4"); val secondary = color("secondaryColor", "#d946ef"); val bg = color("bgColor", "#090514")
                c.drawColor(bg)
                when (preset) {
                    "matrix_rain" -> drawMatrix(c, w, h, primary, d)
                    "liquid_aurora" -> drawAurora(c, w, h, primary, secondary)
                    "cosmic_nebula" -> drawCosmos(c, w, h, primary, secondary)
                    "custom_media" -> drawAurora(c, w, h, primary, secondary)
                    else -> drawCyber(c, w, h, primary, secondary, bg)
                }
                t += 0.035 * d.optDouble("speed", 1.0).coerceIn(0.1, 3.0)
            } catch (_: Exception) { } finally { if (c != null) holder.unlockCanvasAndPost(c) }
        }

        private fun drawMatrix(c: Canvas, w: Float, h: Float, primary: Int, d: JSONObject) {
            paint.textSize = 18f; paint.typeface = android.graphics.Typeface.MONOSPACE
            paint.color = primary
            val glyphs = d.optString("matrixGlyphs", "0123456789ABCDEF").ifEmpty { "01" }
            val cols = (w / 18f).toInt().coerceAtMost(drops.size)
            for (i in 0 until cols) {
                val x = i * 18f; val y = drops[i] * 18f
                paint.color = Color.WHITE; c.drawText(glyphs[Random.nextInt(glyphs.length)].toString(), x, y, paint)
                paint.color = primary; c.drawText(glyphs[Random.nextInt(glyphs.length)].toString(), x, y - 18f, paint)
                drops[i] += 0.45f * d.optDouble("speed", 1.0).toFloat()
                if (drops[i] * 18f > h && Random.nextFloat() > 0.97f) drops[i] = 0f
            }
        }
        private fun drawAurora(c: Canvas, w: Float, h: Float, a: Int, b: Int) {
            for (i in 0..5) {
                val x = w * (0.15f + i * 0.14f) + sin(t + i) .toFloat() * w * 0.12f
                val y = h * (0.2f + (i % 3) * 0.28f) + cos(t * 0.7 + i).toFloat() * 40f
                paint.shader = android.graphics.RadialGradient(x, y, w * 0.55f, intArrayOf(if (i % 2 == 0) a else b, Color.TRANSPARENT), null, android.graphics.Shader.TileMode.CLAMP)
                c.drawCircle(x, y, w * 0.55f, paint); paint.shader = null
            }
        }
        private fun drawCosmos(c: Canvas, w: Float, h: Float, a: Int, b: Int) {
            paint.color = a
            for (p in dots) {
                val x = ((p[0] + sin(t + p[1] * 8).toFloat() * 0.025f + 1f) % 1f) * w
                val y = ((p[1] + t.toFloat() * 0.012f + 1f) % 1f) * h
                paint.color = if (p[2] > 2f) b else a
                c.drawCircle(x, y, p[2], paint)
            }
        }
        private fun drawCyber(c: Canvas, w: Float, h: Float, a: Int, b: Int, bg: Int) {
            val horizon = h * 0.43f
            paint.shader = android.graphics.LinearGradient(0f, 0f, 0f, horizon, b, bg, android.graphics.Shader.TileMode.CLAMP)
            c.drawRect(0f, 0f, w, horizon, paint); paint.shader = null
            paint.shader = android.graphics.LinearGradient(0f, horizon - 90f, 0f, horizon + 100f, a, b, android.graphics.Shader.TileMode.CLAMP)
            c.drawCircle(w / 2f, horizon - 45f, min(w, h) * 0.2f, paint); paint.shader = null
            paint.color = a; paint.strokeWidth = 1.4f
            for (i in -10..10) { c.drawLine(w / 2f, horizon, w / 2f + i * w / 9f, h, paint) }
            for (i in 0..14) { val f = ((i / 14f + (t.toFloat() % 1f)) % 1f); val y = horizon + f * f * (h - horizon); paint.color = b; c.drawLine(0f, y, w, y, paint) }
        }
    }
}
