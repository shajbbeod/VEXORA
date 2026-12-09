package com.vexora.editor

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.VideoView

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 13, 20)
    private val panel = Color.rgb(25, 27, 39)
    private val accent = Color.rgb(143, 92, 255)
    private lateinit var preview: VideoView
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    private fun baseColumn(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(22, 28, 22, 22)
        setBackgroundColor(bg)
    }

    private fun text(value: String, size: Float, color: Int = Color.WHITE): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER_VERTICAL
        }

    private fun button(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setBackgroundColor(accent)
            setOnClickListener { action() }
        }

    private fun showHome() {
        val root = baseColumn()
        root.addView(text("VEXORA", 32f, accent))
        root.addView(text("PROFESSIONAL VIDEO EDITOR", 12f))
        root.addView(text("Crea. Edita. Comparte.", 20f).apply {
            setPadding(0, 34, 0, 24)
        })
        root.addView(button("＋  Nuevo proyecto") { openVideoPicker() })
        root.addView(text("Tus proyectos aparecerán aquí.", 14f, Color.LTGRAY).apply {
            setPadding(0, 28, 0, 0)
        })
        setContentView(root)
    }

    private fun openVideoPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "video/*"
        }
        startActivityForResult(intent, 100)
    }

    @Deprecated("Legacy callback kept for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                showEditor(uri)
            }
        }
    }

    private fun showEditor(uri: Uri) {
        val root = baseColumn()
        root.addView(text("VEXORA  /  EDITOR", 21f, accent))
        preview = VideoView(this)
        preview.setVideoURI(uri)
        root.addView(preview, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ).apply { setMargins(0, 18, 0, 12) })
        preview.setOnPreparedListener { it.isLooping = true; preview.start() }

        status = text("Clip cargado · Vista previa", 13f, Color.LTGRAY)
        root.addView(status)

        val tools = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        listOf("Recortar", "Dividir", "Audio", "Texto").forEach { name ->
            tools.addView(Button(this).apply {
                text = name
                textSize = 11f
                setOnClickListener {
                    status.text = "$name: herramienta en desarrollo."
                }
            }, LinearLayout.LayoutParams(0, 54, 1f))
        }
        root.addView(tools)
        root.addView(text("PISTA DE VIDEO", 12f, accent).apply {
            setPadding(0, 18, 0, 6)
        })
        root.addView(text("━━━━━━━━━━━━━━━━━━━━━━━━━━━━", 17f, Color.LTGRAY))
        root.addView(button("＋  Añadir otro clip") { openVideoPicker() })
        root.addView(button("←  Inicio") { showHome() })
        setContentView(root)
    }
}
