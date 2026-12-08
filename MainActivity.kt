package com.oxide.panel

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.Context

private const val BG = 0xFF090909.toInt()
private const val PANEL = 0xFF171717.toInt()
private const val RED = 0xFFE32636.toInt()
private const val WHITE = 0xFFF2F2F2.toInt()
private const val MUTED = 0xFFAAAAAA.toInt()

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = BG
        window.navigationBarColor = BG
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(BG)
            setPadding(dp(16), dp(14), dp(16), dp(18))
        }
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)

        text(root, "OXIDE", 30, RED, true)
        text(root, "EXTERNAL PANEL  •  ANDROID", 11, MUTED, true)
        text(root, "Painel independente com prévia visual simulada", 12, MUTED, false)
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, dp(14), 0, dp(10)) }
        root.addView(tabs)
        listOf("INÍCIO", "ESP", "AIM", "PERFIS").forEach { label ->
            val b = Button(this).apply {
                text = label; textSize = 10f; setTextColor(WHITE)
                setBackgroundColor(PANEL); isAllCaps = false
                setOnClickListener { Toast.makeText(this@MainActivity, "$label selecionado", Toast.LENGTH_SHORT).show() }
            }
            tabs.addView(b, LinearLayout.LayoutParams(0, dp(44), 1f).apply { marginEnd = dp(4) })
        }
        section(root, "PRÉVIA • SANDBOX")
        root.addView(Preview(this), LinearLayout.LayoutParams(-1, dp(230)))
        section(root, "CONFIGURAÇÕES ESP")
        toggle(root, "ESP habilitado", true)
        toggle(root, "Caixas 2D", true)
        toggle(root, "Nome do alvo", true)
        toggle(root, "Distância", true)
        toggle(root, "Barra de vida", true)
        toggle(root, "Esqueleto", false)
        toggle(root, "Identificação de equipe", false)
        section(root, "CONFIGURAÇÕES AIM • VISUAL")
        toggle(root, "Exibir círculo FOV na prévia", true)
        slider(root, "Campo de visão (FOV)", 10, 180, 90)
        slider(root, "Suavização (perfil)", 1, 20, 8)
        section(root, "PERFIS")
        val save = Button(this).apply {
            text = "SALVAR CONFIGURAÇÕES"; setTextColor(WHITE); setBackgroundColor(RED)
            setOnClickListener {
                val prefs = getSharedPreferences("oxide", MODE_PRIVATE)
                prefs.edit().putBoolean("saved", true).apply()
                Toast.makeText(this@MainActivity, "Configurações locais salvas", Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(save, LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(8) })
        text(root, "Aviso: a prévia é simulada. O app não acessa, modifica ou automatiza jogos.", 11, MUTED, false)
    }
    private fun text(parent: LinearLayout, value: String, size: Int, color: Int, bold: Boolean) {
        parent.addView(TextView(this).apply {
            text = value; textSize = size.toFloat(); setTextColor(color)
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(3), 0, dp(3))
        })
    }
    private fun section(parent: LinearLayout, value: String) {
        parent.addView(TextView(this).apply {
            text = value; textSize = 13f; setTextColor(RED)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(16), 0, dp(8))
        })
    }
    private fun toggle(parent: LinearLayout, label: String, initial: Boolean) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(PANEL); setPadding(dp(12), dp(4), dp(10), dp(4))
        }
        row.addView(TextView(this).apply { text = label; textSize = 14f; setTextColor(WHITE) },
            LinearLayout.LayoutParams(0, dp(48), 1f))
        row.addView(Switch(this).apply { isChecked = initial; buttonTint() })
        parent.addView(row, LinearLayout.LayoutParams(-1, dp(56)).apply { bottomMargin = dp(5) })
    }
    private fun Switch.buttonTint() {
        // Native Android switch styling is intentionally kept dependency-free.
    }
    private fun slider(parent: LinearLayout, label: String, min: Int, max: Int, value: Int) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(PANEL); setPadding(dp(12), dp(8), dp(12), dp(6)) }
        box.addView(TextView(this).apply { text = label; textSize = 13f; setTextColor(WHITE) })
        box.addView(SeekBar(this).apply { this.max = max-min; progress = value-min })
        parent.addView(box, LinearLayout.LayoutParams(-1, dp(76)).apply { bottomMargin = dp(5) })
    }
}

class Preview(context: Context) : View(context) {
    private val p = Paint(3)
    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        c.drawColor(0xFF101010.toInt())
        val w = width.toFloat(); val h = height.toFloat()
        p.color = 0xFF333333.toInt(); p.style = Paint.Style.STROKE; p.strokeWidth = 1f
        for (i in 1..5) c.drawLine(w*i/6, 0f, w*i/6, h, p)
        for (i in 1..4) c.drawLine(0f, h*i/5, w, h*i/5, p)
        p.color = RED; p.strokeWidth = 3f
        c.drawRect(w*.29f, h*.20f, w*.48f, h*.78f, p)
        p.style = Paint.Style.FILL; p.color = WHITE; p.textSize = 12f
        c.drawText("PLAYER", w*.29f, h*.16f, p)
        p.color = RED; c.drawRect(w*.29f, h*.81f, w*.44f, h*.84f, p)
        p.color = 0xFF45C46A.toInt(); c.drawRect(w*.29f, h*.81f, w*.40f, h*.84f, p)
        p.color = RED; p.style = Paint.Style.STROKE; p.strokeWidth = 2f
        c.drawCircle(w*.73f, h*.52f, h*.22f, p)
        p.style = Paint.Style.FILL; p.color = MUTED; p.textSize = 11f
        c.drawText("SIMULAÇÃO • 42 m", w*.29f, h*.91f, p)
    }
}
