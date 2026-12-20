package com.example.painelff

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.*
import android.widget.*

class FloatingService : Service() {
    private lateinit var wm: WindowManager
    private var panel: View? = null
    private var cross: View? = null
    private var bubble: View? = null

    override fun onBind(i: Intent?): IBinder? = null
    private fun dp(v: Int) = Ui.dp(this, v)

    private fun params(w: Int, focus: Boolean) = WindowManager.LayoutParams(
        w, WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        if (focus) WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
        else WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
        PixelFormat.TRANSLUCENT
    )

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showPanel()
    }

    private fun showPanel() {
        val c = this
        val lp = params(dp(300), true).apply {
            gravity = Gravity.TOP or Gravity.START; x = dp(20); y = dp(120)
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
        }
        val box = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(14))
            background = Ui.shape(c, Color.parseColor("#F2121620"), 18, Ui.ACCENT)
        }
        val head = LinearLayout(c).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, 0, 0, dp(8)) }
        head.addView(Ui.text(c, "Painel", 18f, Color.WHITE, true))
        head.addView(Ui.badge(c, "VISUAL"), LinearLayout.LayoutParams(-2, -2).apply { leftMargin = dp(8) })
        head.addView(View(c), LinearLayout.LayoutParams(0, 1, 1f))
        head.addView(Ui.text(c, "—", 22f).apply { setPadding(dp(12), 0, dp(12), 0); setOnClickListener { minimize() } })
        head.addView(Ui.text(c, "✕", 20f).apply { setOnClickListener { stopSelf() } })
        var dx = 0f; var dy = 0f; var sx = 0; var sy = 0
        head.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { dx = e.rawX; dy = e.rawY; sx = lp.x; sy = lp.y }
                MotionEvent.ACTION_MOVE -> {
                    lp.x = sx + (e.rawX - dx).toInt(); lp.y = sy + (e.rawY - dy).toInt()
                    wm.updateViewLayout(box, lp)
                }
            }
            true
        }
        box.addView(head)

        val aim = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        listOf("120 FPS", "Aimlock", "Aimbot", "No neck", "No recoil", "Acelerar a tela")
            .forEach { aim.addView(Ui.toggle(c, it)) }

        val cfg = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        val marca = Ui.input(c, "Marca do celular")
        val res = FrameLayout(c)
        cfg.addView(Ui.text(c, "Gerador de sensi", 15f, Color.WHITE, true).apply { setPadding(0, 0, 0, dp(6)) })
        cfg.addView(marca)
        cfg.addView(Ui.button(c, "Gerar", false) {
            val m = marca.text.toString().trim()
            if (m.isNotEmpty()) { res.removeAllViews(); res.addView(Ui.sensiView(c, m)) }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        cfg.addView(res)
        cfg.addView(Ui.toggle(c, "Mira") { on -> if (on) showCross() else hideCross() })

        val info = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        info.addView(Ui.text(c, "Status", 13f, Ui.MUTED))
        info.addView(Ui.badge(c, "VISUAL"))
        info.addView(Ui.text(c, "Este app é apenas uma demonstração visual. Nenhum botão altera o jogo.", 13f, Color.LTGRAY)
            .apply { setPadding(0, dp(10), 0, 0) })

        val panes = listOf(aim, cfg, info)
        val tabs = LinearLayout(c)
        val tabBtns = mutableListOf<Button>()
        fun select(i: Int) {
            panes.forEachIndexed { j, v -> v.visibility = if (i == j) View.VISIBLE else View.GONE }
            tabBtns.forEachIndexed { j, b ->
                b.background = Ui.shape(c, if (i == j) Ui.ACCENT else Ui.FIELD, 10, if (i == j) null else Ui.LINE)
            }
        }
        listOf("Aim", "Config", "Info").forEachIndexed { i, n ->
            val b = Ui.button(c, n) { select(i) }.apply { minHeight = 0; minimumHeight = 0; setPadding(0, dp(8), 0, dp(8)) }
            tabBtns.add(b)
            tabs.addView(b, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(3), 0, dp(3), 0) })
        }
        box.addView(tabs)
        val content = FrameLayout(c).apply { setPadding(0, dp(8), 0, 0) }
        panes.forEach { content.addView(it) }
        box.addView(content)
        select(0)
        panel = box
        wm.addView(box, lp)
    }

    private fun circle(color: Int, size: Int) = View(this).apply {
        background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(color) }
        layoutParams = FrameLayout.LayoutParams(size, size, Gravity.CENTER)
    }

    private fun minimize() {
        val p = panel ?: return
        val plp = p.layoutParams as WindowManager.LayoutParams
        p.visibility = View.GONE
        val b = FrameLayout(this)
        b.addView(circle(Color.parseColor("#B3666666"), dp(60)))
        b.addView(circle(Color.parseColor("#CC999999"), dp(50)))
        b.addView(circle(Color.WHITE, dp(39)))
        val lp = WindowManager.LayoutParams(dp(60), dp(60),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = plp.x; y = plp.y }
        var dx = 0f; var dy = 0f; var sx = 0; var sy = 0; var moved = false
        b.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { dx = e.rawX; dy = e.rawY; sx = lp.x; sy = lp.y; moved = false }
                MotionEvent.ACTION_MOVE -> {
                    if (Math.abs(e.rawX - dx) > dp(8) || Math.abs(e.rawY - dy) > dp(8)) moved = true
                    if (moved) { lp.x = sx + (e.rawX - dx).toInt(); lp.y = sy + (e.rawY - dy).toInt(); wm.updateViewLayout(b, lp) }
                }
                MotionEvent.ACTION_UP -> if (!moved) {
                    plp.x = lp.x; plp.y = lp.y
                    wm.updateViewLayout(p, plp)
                    p.visibility = View.VISIBLE
                    hideBubble()
                }
            }
            true
        }
        bubble = b
        wm.addView(b, lp)
    }

    private fun hideBubble() { bubble?.let { wm.removeView(it) }; bubble = null }

    private fun showCross() {
        if (cross != null) return
        val s = dp(28)
        val v = FrameLayout(this)
        v.addView(View(this).apply { setBackgroundColor(Color.GREEN) }, FrameLayout.LayoutParams(dp(2), s, Gravity.CENTER))
        v.addView(View(this).apply { setBackgroundColor(Color.GREEN) }, FrameLayout.LayoutParams(s, dp(2), Gravity.CENTER))
        val lp = params(s, false).apply { height = s; gravity = Gravity.CENTER }
        cross = v; wm.addView(v, lp)
    }

    private fun hideCross() { cross?.let { wm.removeView(it) }; cross = null }

    override fun onDestroy() {
        hideBubble(); hideCross(); panel?.let { wm.removeView(it) }; panel = null
        super.onDestroy()
    }
}
