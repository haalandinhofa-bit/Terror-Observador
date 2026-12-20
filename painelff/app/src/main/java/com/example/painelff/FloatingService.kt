package com.example.painelff

import android.app.Service
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.*
import android.widget.*

class FloatingService : Service() {
    private lateinit var wm: WindowManager
    private var panel: View? = null
    private var cross: View? = null
    private var bubble: View? = null
    private var barV: View? = null
    private var barH: View? = null
    private var crossLp: WindowManager.LayoutParams? = null
    private var crossColor = Color.parseColor("#2DFF6E")
    private var crossSize = 28
    private var crossX = 0
    private var crossY = 0
    private var trik: TextView? = null
    private var trikLp: WindowManager.LayoutParams? = null
    private var trikColor = Color.parseColor("#FF5A1F")
    private var trikSize = 56
    private var trikX = 400
    private var trikY = 300
    private var trikOn = false
    private var trikLocked = false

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
        // Cabeçalho (arrastável)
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

        // Aba Aim
        val aim = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        listOf("120 FPS", "Aimlock", "Aimbot", "No neck", "No recoil", "Acelerar a tela")
            .forEach { aim.addView(Ui.toggle(c, it)) }

        // Aba Config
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

        // Cor da mira
        cfg.addView(Ui.text(c, "Cor da mira", 13f, Ui.MUTED))
        val colorRow = LinearLayout(c).apply { setPadding(0, dp(6), 0, dp(4)) }
        listOf("#2DFF6E", "#FF3B30", "#FFFFFF", "#00E5FF", "#FFE600", "#FF4FD8", "#FF8A00").forEach { hex ->
            colorRow.addView(View(c).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL; setColor(Color.parseColor(hex)); setStroke(dp(1), Color.WHITE)
                }
                setOnClickListener { crossColor = Color.parseColor(hex); updateCross() }
            }, LinearLayout.LayoutParams(dp(30), dp(30)).apply { rightMargin = dp(8) })
        }
        cfg.addView(colorRow)

        // Ajuste de posição e tamanho
        fun seek(label: String, lo: Int, hi: Int, init: Int, onChange: (Int) -> Unit): View {
            val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(6), 0, 0) }
            col.addView(Ui.text(c, label, 13f, Ui.MUTED))
            col.addView(SeekBar(c).apply {
                this.max = hi - lo; progress = init - lo
                progressTintList = ColorStateList.valueOf(Ui.ACCENT)
                thumbTintList = ColorStateList.valueOf(Ui.ACCENT)
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) { onChange(p + lo) }
                    override fun onStartTrackingTouch(s: SeekBar?) {}
                    override fun onStopTrackingTouch(s: SeekBar?) {}
                })
            })
            return col
        }
        cfg.addView(seek("Posição horizontal da mira", -100, 100, 0) { crossX = it; updateCross() })
        cfg.addView(seek("Posição vertical da mira", -100, 100, 0) { crossY = it; updateCross() })
        cfg.addView(seek("Tamanho da mira", 12, 80, 28) { crossSize = it; updateCross() })

        // Botão Trik flutuante
        cfg.addView(Ui.text(c, "Botão Trik", 15f, Color.WHITE, true).apply { setPadding(0, dp(14), 0, 0) })
        cfg.addView(Ui.toggle(c, "Mostrar botão Trik") { on -> if (on) showTrik() else hideTrik() })
        cfg.addView(Ui.toggle(c, "Travar posição") { on -> trikLocked = on })
        cfg.addView(Ui.text(c, "Cor do Trik", 13f, Ui.MUTED))
        val trikColors = LinearLayout(c).apply { setPadding(0, dp(6), 0, dp(4)) }
        listOf("#FF5A1F", "#2DFF6E", "#FF3B30", "#00E5FF", "#FFE600", "#FF4FD8", "#8A5CFF").forEach { hex ->
            trikColors.addView(View(c).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL; setColor(Color.parseColor(hex)); setStroke(dp(1), Color.WHITE)
                }
                setOnClickListener { trikColor = Color.parseColor(hex); updateTrik() }
            }, LinearLayout.LayoutParams(dp(30), dp(30)).apply { rightMargin = dp(8) })
        }
        cfg.addView(trikColors)
        cfg.addView(seek("Tamanho do Trik", 36, 120, 56) { trikSize = it; updateTrik() })

        // Aba Info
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
        val inner = FrameLayout(c)
        panes.forEach { inner.addView(it) }
        val content = ScrollView(c).apply { setPadding(0, dp(8), 0, 0); addView(inner) }
        box.addView(content, LinearLayout.LayoutParams(-1, dp(250)))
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
        val v = FrameLayout(this)
        barV = View(this).apply { setBackgroundColor(crossColor) }
        barH = View(this).apply { setBackgroundColor(crossColor) }
        v.addView(barV, FrameLayout.LayoutParams(dp(2), -1, Gravity.CENTER))
        v.addView(barH, FrameLayout.LayoutParams(-1, dp(2), Gravity.CENTER))
        val s = dp(crossSize)
        val lp = WindowManager.LayoutParams(
            s, s, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER; x = dp(crossX); y = dp(crossY)
            if (Build.VERSION.SDK_INT >= 28)
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        crossLp = lp; cross = v; wm.addView(v, lp)
    }

    private fun updateCross() {
        val v = cross ?: return
        val lp = crossLp ?: return
        barV?.setBackgroundColor(crossColor); barH?.setBackgroundColor(crossColor)
        lp.width = dp(crossSize); lp.height = dp(crossSize); lp.x = dp(crossX); lp.y = dp(crossY)
        wm.updateViewLayout(v, lp)
    }

    private fun trikBg() = GradientDrawable().apply {
        shape = GradientDrawable.OVAL; setColor(trikColor)
        if (trikOn) setStroke(dp(3), Color.WHITE) else setStroke(dp(1), Color.parseColor("#66FFFFFF"))
    }

    private fun showTrik() {
        if (trik != null) return
        val t = TextView(this).apply {
            text = "TRIK"; setTextColor(Color.WHITE); setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER; textSize = trikSize / 5f; background = trikBg()
        }
        val lp = WindowManager.LayoutParams(
            dp(trikSize), dp(trikSize), WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = trikX; y = trikY }
        var dx = 0f; var dy = 0f; var sx = 0; var sy = 0; var moved = false
        t.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { dx = e.rawX; dy = e.rawY; sx = lp.x; sy = lp.y; moved = false }
                MotionEvent.ACTION_MOVE -> if (!trikLocked) {
                    if (Math.abs(e.rawX - dx) > dp(8) || Math.abs(e.rawY - dy) > dp(8)) moved = true
                    if (moved) {
                        lp.x = sx + (e.rawX - dx).toInt(); lp.y = sy + (e.rawY - dy).toInt()
                        trikX = lp.x; trikY = lp.y
                        wm.updateViewLayout(t, lp)
                    }
                }
                MotionEvent.ACTION_UP -> if (!moved) { trikOn = !trikOn; t.background = trikBg() }
            }
            true
        }
        trikLp = lp; trik = t; wm.addView(t, lp)
    }

    private fun updateTrik() {
        val t = trik ?: return
        val lp = trikLp ?: return
        t.background = trikBg(); t.textSize = trikSize / 5f
        lp.width = dp(trikSize); lp.height = dp(trikSize)
        wm.updateViewLayout(t, lp)
    }

    private fun hideTrik() { trik?.let { wm.removeView(it) }; trik = null }

    private fun hideCross() { cross?.let { wm.removeView(it) }; cross = null }

    override fun onDestroy() {
        hideBubble(); hideCross(); hideTrik(); panel?.let { wm.removeView(it) }; panel = null
        super.onDestroy()
    }
}