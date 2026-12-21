package com.example.painelff

import android.content.Context
import android.graphics.*
import android.view.View

class DollView(ctx: Context) : View(ctx) {
    var selected = 0
        set(v) { field = v; invalidate() }
    private val skin = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E8C9A8") }
    private val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#5A4A55") }
    private val pants = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#3A3440") }
    private val hl = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E5192B") }
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; color = Color.WHITE; strokeWidth = 4f
    }
    override fun onDraw(c: Canvas) {
        val cx = width / 2f
        val u = height / 10f
        val headY = u * 1.1f
        c.drawCircle(cx, headY, u * 0.8f, if (selected == 0) hl else skin)
        c.drawRect(cx - u * .25f, u * 1.8f, cx + u * .25f, u * 2.3f, if (selected == 1) hl else skin)
        c.drawRoundRect(RectF(cx - u, u * 2.3f, cx + u, u * 5.2f), u * .3f, u * .3f, body)
        c.drawRoundRect(RectF(cx - u * 1.6f, u * 2.4f, cx - u * 1.1f, u * 5.0f), u * .2f, u * .2f, body)
        c.drawRoundRect(RectF(cx + u * 1.1f, u * 2.4f, cx + u * 1.6f, u * 5.0f), u * .2f, u * .2f, body)
        c.drawRect(cx - u, u * 5.2f, cx + u, u * 6.2f, if (selected == 2) hl else pants)
        c.drawRoundRect(RectF(cx - u, u * 6.2f, cx - u * .1f, u * 9.6f), u * .2f, u * .2f, pants)
        c.drawRoundRect(RectF(cx + u * .1f, u * 6.2f, cx + u, u * 9.6f), u * .2f, u * .2f, pants)
        val ty = when (selected) { 0 -> headY; 1 -> u * 2.05f; else -> u * 5.7f }
        c.drawCircle(cx, ty, u * 1.2f, ring)
    }
}
