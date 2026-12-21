package com.example.painelff

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.*
import android.widget.*

class FloatingService : Service() {
    private lateinit var wm: WindowManager
    private val handler = Handler(Looper.getMainLooper())
    private var panel: View? = null
    private var bubble: View? = null
    private var cross: View? = null
    private var crossLp: WindowManager.LayoutParams? = null
    private var barV: View? = null
    private var barH: View? = null
    private var crossColor = Color.parseColor("#2DFF6E")
    private var crossSize = 28
    private var crossX = 0
    private var crossY = 0
    private var fov: View? = null
    private var fovLp: WindowManager.LayoutParams? = null
    private var fovRadius = 120
    override fun onBind(i: Intent?): IBinder? = null
    private fun dp(v: Int) = Ui.dp(this, v)
    private fun params(w: Int, focus: Boolean) = WindowManager.LayoutParams(
        w, WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        if (focus) WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
        else WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
        PixelFormat.TRANSLUCENT
    )
    private fun overlayParams(w: Int, h: Int) = WindowManager.LayoutParams(
        w, h, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.CENTER
        if (Build.VERSION.SDK_INT >= 28)
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
    }
    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showPanel()
    }
    private fun showPanel() {
        val c = this
        val w = minOf(dp(520), (resources.displayMetrics.widthPixels * 0.9).toInt())
        val lp = params(w, true).apply {
            gravity = Gravity.TOP or Gravity.START; x = dp(30); y = dp(20)
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
        }
        val box = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(10), dp(10), dp(10), dp(10))
            background = Ui.shape(c, Color.parseColor("#F20E0E12"), 16, Ui.ACCENT)
        }
        val aim = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        val toggles = mutableListOf<View>()
        listOf("120 FPS", "Aimlock", "Aimbot", "No neck", "No recoil", "Acelerar a tela")
            .forEach { toggles.add(Ui.toggle(c, it)) }
        toggles.add(Ui.toggle(c, "Exibir FOV") { on -> if (on) showFov() else hideFov() })
        aim.addView(Ui.twoCols(c, toggles))
        aim.addView(Ui.seek(c, "Regular FOV", 40, 300, 120) { fovRadius = it; updateFov() })

        val hs = LinearLayout(c).apply { gravity = Gravity.CENTER_VERTICAL }
        val doll = DollView(c)
        hs.addView(doll, LinearLayout.LayoutParams(dp(130), dp(180)))
        val opts = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), 0, 0, 0) }
        val dots = mutableListOf<View>()
        fun pick(i: Int) {
            doll.selected = i
            dots.forEachIndexed { j, d ->
                d.background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(if (j == i) Ui.ACCENT else Color.parseColor("#2A2A30"))
                    setStroke(dp(2), if (j == i) Color.WHITE else Ui.LINE)
                }
            }
        }
        listOf("HS Alto", "HS Pescoço", "HS Quadril").forEachIndexed { i, n ->
            val row = LinearLayout(c).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(10), 0, dp(10)) }
            val dot = View(c); dots.add(dot)
            row.addView(dot, LinearLayout.LayoutParams(dp(24), dp(24)).apply { rightMargin = dp(12) })
            row.addView(Ui.text(c, n, 17f))
            row.setOnClickListener { pick(i) }
            opts.addView(row)
        }
        hs.addView(opts)
        pick(0)

        val ger = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        val marca = Ui.input(c, "Marca do celular")
        val res = FrameLayout(c)
        ger.addView(Ui.text(c, "Gerador de sensi", 15f, Color.WHITE, true).apply { setPadding(0, 0, 0, dp(6)) })
        ger.addView(marca)
        ger.addView(Ui.button(c, "Gerar sensi") {
            val m = marca.text.toString().trim()
            if (m.isNotEmpty()) { res.removeAllViews(); res.addView(Ui.sensiView(c, m)) }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        ger.addView(res)
        ger.addView(Ui.text(c, "Mira", 15f, Color.WHITE, true).apply { setPadding(0, dp(14), 0, 0) })
        ger.addView(Ui.toggle(c, "Mostrar mira") { on -> if (on) showCross() else hideCross() })
        ger.addView(Ui.text(c, "Cor da mira", 13f, Ui.MUTED))
        val colorRow = LinearLayout(c).apply { setPadding(0, dp(6), 0, dp(4)) }
        listOf("#2DFF6E", "#FF3B30", "#FFFFFF", "#00E5FF", "#FFE600", "#FF4FD8", "#FF8A00").forEach { hex ->
            colorRow.addView(View(c).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL; setColor(Color.parseColor(hex)); setStroke(dp(1), Color.WHITE)
                }
                setOnClickListener { crossColor = Color.parseColor(hex); updateCross() }
            }, LinearLayout.LayoutParams(dp(30), dp(30)).apply { rightMargin = dp(8) })
        }
        ger.addView(colorRow)
        ger.addView(Ui.twoCols(c, listOf(
            Ui.seek(c, "Posição horizontal", -100, 100, 0) { crossX = it; updateCross() },
            Ui.seek(c, "Posição vertical", -100, 100, 0) { crossY = it; updateCross() }
        )))
        ger.addView(Ui.seek(c, "Tamanho da mira", 12, 80, 28) { crossSize = it; updateCross() })

        ger.addView(Ui.text(c, "Código por IA (simulação)", 15f, Color.WHITE, true).apply { setPadding(0, dp(14), 0, dp(4)) })
        ger.addView(Ui.text(c, "SIMULAÇÃO VISUAL: nenhum código é executado nem injetado.", 12f, Color.parseColor("#FFB347")))
        val term = TextView(c).apply {
            typeface = Typeface.MONOSPACE; textSize = 11f; setTextColor(Color.parseColor("#2DFF6E"))
            setPadding(dp(8), dp(6), dp(8), dp(6))
        }
        val termScroll = ScrollView(c).apply { setBackgroundColor(Color.BLACK); addView(term) }
        val sim = listOf(
            "[sim] iniciando demonstração visual...", "[sim] const marca = lerMarca();",
            "[sim] let dpi = calcularDpi(marca);", "[sim] for (i in 0..5) gerar(i);",
            "[sim] hash = sha(marca + \"demo\");", "[sim] render(painel, tema.vermelho);",
            "[sim] status = \"VISUAL\";", "[sim] fim da simulação. Nada foi alterado."
        )
        ger.addView(Ui.button(c, "Gerar código por IA (simulação)", false) {
            handler.removeCallbacksAndMessages(null)
            term.text = ""
            sim.forEachIndexed { i, line ->
                handler.postDelayed({
                    term.append(line + "\n"); termScroll.fullScroll(View.FOCUS_DOWN)
                }, i * 450L)
            }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        ger.addView(termScroll, LinearLayout.LayoutParams(-1, dp(90)).apply { topMargin = dp(6) })

        val info = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        info.addView(Ui.text(c, "Status", 13f, Ui.MUTED))
        info.addView(Ui.badge(c, "VISUAL"))
        info.addView(Ui.text(c, "Este app é apenas uma demonstração visual. Nenhum botão altera o jogo.", 14f, Color.LTGRAY)
            .apply { setPadding(0, dp(10), 0, 0) })

        val panes = listOf(aim, hs, ger, info)
        val bar = LinearLayout(c).apply { gravity = Gravity.CENTER_VERTICAL }
        val grip = Ui.text(c, "✥", 22f, Ui.ACCENT).apply { setPadding(dp(4), 0, dp(12), 0) }
        var dx = 0f; var dy = 0f; var sx = 0; var sy = 0
        grip.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { dx = e.rawX; dy = e.rawY; sx = lp.x; sy = lp.y }
                MotionEvent.ACTION_MOVE -> {
                    lp.x = sx + (e.rawX - dx).toInt(); lp.y = sy + (e.rawY - dy).toInt()
                    wm.updateViewLayout(box, lp)
                }
            }
            true
        }
        bar.addView(grip)
        val tabBtns = mutableListOf<Button>()
        fun select(i: Int) {
            panes.forEachIndexed { j, v -> v.visibility = if (i == j) View.VISIBLE else View.GONE }
            tabBtns.forEachIndexed { j, b ->
                b.background = Ui.shape(c, if (i == j) Ui.ACCENT else Color.parseColor("#1C1C22"), 10)
            }
        }
        listOf("🎯 Aim", "💀 HS", "⚙ Gerador", "ℹ Info").forEachIndexed { i, n ->
            val b = Ui.button(c, n) { select(i) }.apply { minHeight = 0; minimumHeight = 0; setPadding(0, dp(8), 0, dp(8)) }
            tabBtns.add(b)
            bar.addView(b, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(3), 0, dp(3), 0) })
        }
        bar.addView(Ui.text(c, "—", 22f).apply { setPadding(dp(12), 0, dp(10), 0); setOnClickListener { minimize() } })
        bar.addView(Ui.text(c, "✕", 20f).apply { setOnClickListener { stopSelf() } })
        box.addView(bar)
        val inner = FrameLayout(c)
        panes.forEach { inner.addView(it) }
        val content = ScrollView(c).apply { setPadding(0, dp(10), 0, 0); addView(inner) }
        box.addView(content, LinearLayout.LayoutParams(-1, dp(200)))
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
        val lp = overlayParams(dp(crossSize), dp(crossSize)).apply { x = dp(crossX); y = dp(crossY) }
        crossLp = lp; cross = v; wm.addView(v, lp)
    }
    private fun updateCross() {
        val v = cross ?: return
        val lp = crossLp ?: return
        barV?.setBackgroundColor(crossColor); barH?.setBackgroundColor(crossColor)
        lp.width = dp(crossSize); lp.height = dp(crossSize); lp.x = dp(crossX); lp.y = dp(crossY)
        wm.updateViewLayout(v, lp)
    }
    private fun hideCross() { cross?.let { wm.removeView(it) }; cross = null }
    private fun showFov() {
        if (fov != null) return
        val v = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL; setColor(Color.TRANSPARENT)
                setStroke(dp(3), Color.parseColor("#E5192B"))
            }
        }
        val lp = overlayParams(dp(fovRadius * 2), dp(fovRadius * 2))
        fovLp = lp; fov = v; wm.addView(v, lp)
    }
    private fun updateFov() {
        val v = fov ?: return
        val lp = fovLp ?: return
        lp.width = dp(fovRadius * 2); lp.height = dp(fovRadius * 2)
        wm.updateViewLayout(v, lp)
    }
    private fun hideFov() { fov?.let { wm.removeView(it) }; fov = null }
    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        hideBubble(); hideCross(); hideFov(); panel?.let { wm.removeView(it) }; panel = null
        super.onDestroy()
    }
}
