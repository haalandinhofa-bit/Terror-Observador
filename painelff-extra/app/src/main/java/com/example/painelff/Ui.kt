package com.example.painelff

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

object Ui {
    val BG = Color.parseColor("#0B0D12")
    val CARD = Color.parseColor("#151922")
    val FIELD = Color.parseColor("#0E1118")
    val LINE = Color.parseColor("#262C3A")
    val MUTED = Color.parseColor("#8B93A7")
    val ACCENT = Color.parseColor("#E5192B")
    fun dp(c: Context, v: Int) = (v * c.resources.displayMetrics.density).toInt()
    fun shape(c: Context, fill: Int, radius: Int, stroke: Int? = null) = GradientDrawable().apply {
        setColor(fill); cornerRadius = dp(c, radius).toFloat()
        if (stroke != null) setStroke(dp(c, 1), stroke)
    }
    fun text(c: Context, t: String, size: Float = 15f, color: Int = Color.WHITE, bold: Boolean = false) =
        TextView(c).apply {
            text = t; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }
    fun badge(c: Context, t: String) = text(c, t, 12f, Color.parseColor("#FFB347"), true).apply {
        background = shape(c, Color.parseColor("#3A2A10"), 20)
        setPadding(dp(c, 10), dp(c, 4), dp(c, 10), dp(c, 4))
    }
    fun button(c: Context, t: String, filled: Boolean = true, onClick: () -> Unit) = Button(c).apply {
        text = t; isAllCaps = false; setTextColor(Color.WHITE); setTypeface(typeface, Typeface.BOLD)
        background = shape(c, if (filled) ACCENT else Color.parseColor("#222838"), 12)
        stateListAnimator = null
        setOnClickListener { onClick() }
    }
    fun input(c: Context, hint: String) = EditText(c).apply {
        this.hint = hint; setHintTextColor(MUTED); setTextColor(Color.WHITE); textSize = 15f
        background = shape(c, FIELD, 12, LINE)
        setPadding(dp(c, 12), dp(c, 12), dp(c, 12), dp(c, 12)); setSingleLine()
    }
    fun toggle(c: Context, name: String, onChange: ((Boolean) -> Unit)? = null): View {
        val row = LinearLayout(c).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(c, 8), 0, dp(c, 8)) }
        row.addView(text(c, name), LinearLayout.LayoutParams(0, -2, 1f))
        val sw = Switch(c).apply {
            val st = arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf())
            thumbTintList = ColorStateList(st, intArrayOf(Color.WHITE, Color.parseColor("#BBBBBB")))
            trackTintList = ColorStateList(st, intArrayOf(ACCENT, Color.parseColor("#2A3040")))
            setOnCheckedChangeListener { _, on -> onChange?.invoke(on) }
        }
        row.addView(sw)
        return row
    }
    fun sensiView(c: Context, marca: String): View {
        val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(c, 12), 0, 0) }
        Sensi.gerar(marca).chunked(2).forEach { pair ->
            val row = LinearLayout(c)
            pair.forEach { (k, v) ->
                val cell = LinearLayout(c).apply {
                    orientation = LinearLayout.VERTICAL
                    background = shape(c, FIELD, 10, LINE)
                    setPadding(dp(c, 10), dp(c, 8), dp(c, 10), dp(c, 8))
                }
                cell.addView(text(c, k, 12f, MUTED))
                cell.addView(text(c, v.toString(), 20f, Color.WHITE, true))
                val lp = LinearLayout.LayoutParams(0, -2, 1f)
                lp.setMargins(dp(c, 4), dp(c, 4), dp(c, 4), dp(c, 4))
                row.addView(cell, lp)
            }
            col.addView(row)
        }
        return col
    }
    fun seek(c: Context, label: String, lo: Int, hi: Int, init: Int, onChange: (Int) -> Unit): View {
        val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(c, 6), dp(c, 6), dp(c, 6), 0) }
        col.addView(text(c, label, 13f, MUTED))
        col.addView(SeekBar(c).apply {
            this.max = hi - lo; progress = init - lo
            progressTintList = ColorStateList.valueOf(ACCENT)
            thumbTintList = ColorStateList.valueOf(ACCENT)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) { onChange(p + lo) }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        })
        return col
    }
    fun twoCols(c: Context, items: List<View>): View {
        val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        items.chunked(2).forEach { pair ->
            val row = LinearLayout(c)
            pair.forEach { row.addView(it, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(c, 6), 0, dp(c, 6), 0) }) }
            if (pair.size == 1) row.addView(View(c), LinearLayout.LayoutParams(0, 1, 1f))
            col.addView(row)
        }
        return col
    }
}
