package com.example.painelff

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val c = this
        window.statusBarColor = Ui.BG
        val p = Ui.dp(c, 20)

        val col = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL; setPadding(p, p * 2, p, p) }
        col.addView(Ui.badge(c, "STATUS: VISUAL"))
        col.addView(Ui.text(c, "Gerador de Sensi", 26f, Color.WHITE, true).apply { setPadding(0, p / 2, 0, 0) })
        col.addView(Ui.text(c, "Digite a marca do celular e gere uma sensibilidade.", 14f, Ui.MUTED)
            .apply { setPadding(0, Ui.dp(c, 4), 0, p) })

        val card = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            background = Ui.shape(c, Ui.CARD, 16, Ui.LINE)
            setPadding(p, p, p, p)
        }
        val input = Ui.input(c, "Ex: Samsung, Xiaomi, Motorola")
        val result = FrameLayout(c)
        card.addView(input)
        card.addView(Ui.button(c, "Gerar sensi") {
            val m = input.text.toString().trim()
            if (m.isNotEmpty()) { result.removeAllViews(); result.addView(Ui.sensiView(c, m)) }
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = Ui.dp(c, 12) })
        card.addView(result)
        col.addView(card)

        col.addView(Ui.button(c, "Abrir menu") {
            if (!Settings.canDrawOverlays(c)) {
                Toast.makeText(c, "Permita 'Sobrepor a outros apps' e toque de novo", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else startService(Intent(c, FloatingService::class.java))
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = Ui.dp(c, 16) })

        setContentView(ScrollView(c).apply { setBackgroundColor(Ui.BG); addView(col) })
    }
}
