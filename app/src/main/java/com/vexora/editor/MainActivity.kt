package com.vexora.editor

import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.graphics.Color
import android.graphics.Bitmap
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.FrameLayout
import android.media.MediaPlayer
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.VideoView
import android.widget.HorizontalScrollView
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.EditText
import java.io.File
import java.io.FileInputStream
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 13, 20)
    private val accent = Color.rgb(143, 92, 255)
    private val worker = Executors.newSingleThreadExecutor()
    private var sourceUri: Uri? = null
    private var durationMs = 0
    private var trimStartMs = 0
    private var trimEndMs = 0
    private var seeking = false
    private lateinit var preview: VideoView
    private lateinit var filmstrip: LinearLayout
    private lateinit var filmstripScroll: HorizontalScrollView
    private var scrubbingFilmstrip = false
    private var syncingFilmstrip = false
    private val thumbnailWorker = Executors.newSingleThreadExecutor()
    private lateinit var status: TextView
    private lateinit var position: TextView
    private lateinit var range: TextView
    private lateinit var timeline: SeekBar
    private lateinit var export: TextView
    private var previewPlayer: MediaPlayer? = null
    private var previewMuted = false
    private var previewSpeed = 1.0f
    private val splitPointsMs = mutableListOf<Int>()
    private val trimHistory = ArrayDeque<Pair<Int, Int>>()
    private val redoHistory = ArrayDeque<Pair<Int, Int>>()
    private var previewContainer: FrameLayout? = null
    private var filterOverlay: View? = null
    private var captionOverlay: TextView? = null
    private var pipPreview: VideoView? = null
    private var musicPlayer: MediaPlayer? = null
    private var previewRotation = 0f
    private var previewMirrored = false
    private var volumeLevel = 100
    private var brightnessLevel = 0
    private var animationScale = 1f
    private var animationOpacity = 1f
    private var selectedAspect = "Original"
    private val projectStore by lazy { VexoraProjectStore(this) }
    private var activeProjectId: String? = null
    private var projectToRestore: VexoraProject? = null
    private var activeProjectName: String = "Mi proyecto"
    private var musicUri: Uri? = null
    private var musicVolume = 80

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    override fun onBackPressed() {
        if (sourceUri != null && ::preview.isInitialized) {
            leaveEditor()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        worker.shutdown()
        thumbnailWorker.shutdown()
        releasePreview()
        try { musicPlayer?.release() } catch (_: Exception) { }
        try { pipPreview?.stopPlayback() } catch (_: Exception) { }
        super.onDestroy()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun column() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(18))
        setBackgroundColor(bg)
        minimumHeight = resources.displayMetrics.heightPixels
    }

    private fun label(value: String, size: Float, color: Int = Color.WHITE) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER_VERTICAL
        }

    private fun action(value: String, run: () -> Unit) =
        TextView(this).apply {
            text = value
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(13), dp(10), dp(13))
            background = GradientDrawable().apply {
                setColor(accent)
                cornerRadius = dp(10).toFloat()
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { run() }
        }

    private fun showHome() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(Color.BLACK)
        }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setBackgroundColor(Color.BLACK)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(label("▶ VEXORA", 30f, Color.WHITE).apply {
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        brand.addView(label("Professional Video Editor", 14f, Color.LTGRAY))
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(action("♛ PRO") { showProInfo() })
        header.addView(action("⚙") { showSettings() },
            LinearLayout.LayoutParams(dp(48), dp(44)).apply { setMargins(dp(5), 0, 0, 0) })
        header.addView(action("?") { toast("Ayuda de VEXORA") },
            LinearLayout.LayoutParams(dp(42), dp(44)).apply { setMargins(dp(5), 0, 0, 0) })
        page.addView(header)

        val banner = TextView(this).apply {
            text = "Crea · Edita · Comparte\nTus mejores videos     🎬"
            textSize = 23f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD_ITALIC)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(20), dp(18), dp(16), dp(18))
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(37, 10, 75), Color.rgb(15, 20, 75), Color.rgb(8, 35, 72))
            ).apply {
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), accent)
            }
        }
        page.addView(banner, LinearLayout.LayoutParams(-1, dp(132)).apply {
            setMargins(0, dp(16), 0, dp(12))
        })

        val newProject = TextView(this).apply {
            text = "▣   Nuevo Proyecto     ›\n      Comienza a editar tu video"
            textSize = 19f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(174, 0, 245), Color.rgb(49, 43, 255))
            ).apply { cornerRadius = dp(22).toFloat() }
            setOnClickListener { pickVideo() }
        }
        page.addView(newProject, LinearLayout.LayoutParams(-1, dp(78)).apply {
            setMargins(0, 0, 0, dp(12))
        })

        val tools = listOf(
            "✂" to "Recortar\ny Dividir",
            "▱" to "Efectos y\nFiltros",
            "T" to "Textos y\nSubtítulos",
            "♫" to "Música y\nSonidos",
            "◀▶" to "Transiciones",
            "✦" to "IA Creativa",
            "◴" to "Velocidad",
            "☺" to "Stickers y\nPegatinas",
            "▣" to "Lienzo y\nRelación",
            "⇧" to "Exportar"
        )
        val toolColors = intArrayOf(
            Color.CYAN, Color.rgb(185, 70, 255), 0xffffa000.toInt(),
            0xff76e52b.toInt(), 0xffff329f.toInt(), 0xffffc400.toInt(), 0xff00df68.toInt(),
            0xffff3c9c.toInt(), Color.CYAN, 0xff269cff.toInt()
        )
        for (rowIndex in 0..1) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (colIndex in 0..4) {
                val index = rowIndex * 5 + colIndex
                val item = tools[index]
                val tile = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setPadding(dp(3), dp(7), dp(3), dp(7))
                    background = GradientDrawable().apply {
                        setColor(Color.rgb(23, 22, 34))
                        cornerRadius = dp(15).toFloat()
                        setStroke(dp(1), Color.rgb(53, 50, 68))
                    }
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        if (sourceUri == null) {
                            pickVideo()
                        } else {
                            when (index) {
                                9 -> exportTrim()
                                0 -> showToolCenter("Recortar")
                                1 -> showToolCenter("Filtros")
                                2 -> showToolCenter("Texto")
                                3 -> showToolCenter("Volumen")
                                4 -> showToolCenter("Transiciones")
                                5 -> showToolCenter("Animación")
                                6 -> showToolCenter("Velocidad")
                                7 -> showToolCenter("Stickers")
                                8 -> showToolCenter("Lienzo")
                            }
                        }
                    }
                }
                tile.addView(label(item.first, 29f, toolColors[index]).apply {
                    gravity = Gravity.CENTER
                    setTypeface(null, android.graphics.Typeface.BOLD)
                })
                tile.addView(label(item.second, 12f, Color.WHITE).apply {
                    gravity = Gravity.CENTER
                    textAlignment = View.TEXT_ALIGNMENT_CENTER
                })
                row.addView(tile, LinearLayout.LayoutParams(0, dp(96), 1f).apply {
                    setMargins(dp(2), dp(3), dp(2), dp(3))
                })
            }
            page.addView(row)
        }

        val projectsTitle = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(12), 0, dp(7))
        }
        projectsTitle.addView(label("🔥 Tus Proyectos", 20f, Color.WHITE).apply {
            setTypeface(null, android.graphics.Typeface.BOLD)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        projectsTitle.addView(action("Ver todos  ›") { showProjects() })
        page.addView(projectsTitle)

        val projectStrip = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val savedProjects = projectStore.all()
        if (savedProjects.isEmpty()) {
            projectStrip.addView(label("Todavía no tienes proyectos guardados. Crea uno con Nuevo Proyecto.", 12f, Color.LTGRAY),
                LinearLayout.LayoutParams(dp(260), dp(76)))
        } else {
            savedProjects.take(12).forEachIndexed { index, project ->
                val colors = intArrayOf(Color.rgb(45, 30, 90), Color.rgb(10, 105, 130), Color.rgb(65, 45, 100), Color.rgb(35, 45, 110))
                val card = TextView(this).apply {
                    text = "▶\n${project.name}\n${clock(project.durationMs)}"
                    textSize = 13f
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER
                    background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        intArrayOf(colors[index % colors.size], Color.rgb(18, 18, 30))).apply {
                        cornerRadius = dp(12).toFloat()
                        setStroke(dp(1), Color.rgb(65, 60, 85))
                    }
                    setOnClickListener { openProject(project) }
                    setOnLongClickListener {
                        android.app.AlertDialog.Builder(this@MainActivity)
                            .setTitle(project.name).setMessage("¿Eliminar este proyecto guardado?")
                            .setNegativeButton("Cancelar", null)
                            .setPositiveButton("Eliminar") { _, _ -> projectStore.delete(project.id); showHome() }
                            .show()
                        true
                    }
                }
                projectStrip.addView(card, LinearLayout.LayoutParams(dp(132), dp(90)).apply {
                    setMargins(0, 0, dp(8), 0)
                })
            }
        }
        page.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(projectStrip)
        })

        scroll.addView(page)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(7), dp(4), dp(7))
            background = GradientDrawable().apply {
                setColor(Color.rgb(10, 9, 17))
                setStroke(dp(1), Color.rgb(75, 35, 125))
            }
        }
        listOf("⌂\nInicio", "▷\nPlantillas", "♛\nProyectos", "♙\nPerfil").forEachIndexed { index, title ->
            val item = TextView(this).apply {
                text = title
                textSize = 13f
                gravity = Gravity.CENTER
                setTextColor(if (index == 0) accent else Color.LTGRAY)
                setPadding(0, dp(3), 0, dp(3))
                setOnClickListener {
                    when (index) {
                        0 -> showHome()
                        1 -> showTemplates()
                        2 -> showProjects()
                        3 -> showProfile()
                    }
                }
            }
            nav.addView(item, LinearLayout.LayoutParams(0, dp(48), 1f))
        }
        root.addView(nav)
        setContentView(root)
    }

    private fun leaveEditor() {
        saveCurrentProject()
        releasePreview()
        sourceUri = null
        projectToRestore = null
        showHome()
    }

    private fun showProjects() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(18))
            setBackgroundColor(Color.BLACK)
        }
        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        header.addView(action("‹") { showHome() })
        header.addView(label("  Mis proyectos", 23f, Color.WHITE).apply {
            setTypeface(null, android.graphics.Typeface.BOLD)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(action("+ Nuevo") { pickVideo() })
        root.addView(header)
        root.addView(label("Tus ediciones guardadas en este dispositivo", 12f, Color.LTGRAY)
            .apply { setPadding(0, dp(10), 0, dp(12)) })
        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val projects = projectStore.all()
        if (projects.isEmpty()) {
            list.addView(label("Aún no hay proyectos. Pulsa Nuevo para importar un vídeo.", 14f, Color.LTGRAY)
                .apply { setPadding(dp(8), dp(24), dp(8), dp(24)) })
        }
        projects.forEach { project ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(13), dp(12), dp(13), dp(12))
                background = GradientDrawable().apply {
                    setColor(Color.rgb(24, 22, 34)); cornerRadius = dp(12).toFloat()
                    setStroke(dp(1), Color.rgb(70, 54, 96))
                }
            }
            card.addView(label(project.name, 16f, Color.WHITE).apply {
                setTypeface(null, android.graphics.Typeface.BOLD)
            })
            card.addView(label("Duración " + clock(project.durationMs) + " · Recorte " +
                clock(project.trimStartMs) + "–" + clock(project.trimEndMs) + " · " + project.aspect, 11f, Color.LTGRAY))
            val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            actions.addView(action("Abrir") { openProject(project) }, LinearLayout.LayoutParams(0, dp(40), 1f))
            actions.addView(action("Eliminar") {
                android.app.AlertDialog.Builder(this@MainActivity)
                    .setTitle("Eliminar proyecto")
                    .setMessage("Se eliminará el proyecto guardado, no el vídeo original.")
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Eliminar") { _, _ -> projectStore.delete(project.id); showProjects() }
                    .show()
            }, LinearLayout.LayoutParams(0, dp(40), 1f).apply { setMargins(dp(8), 0, 0, 0) })
            card.addView(actions, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp(9), 0, 0) })
            list.addView(card, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, dp(10)) })
        }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(action("Volver al inicio") { showHome() })
        setContentView(root)
    }

    private fun showTemplates() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(18))
            setBackgroundColor(Color.BLACK)
        }
        root.addView(action("‹ Volver") { showHome() })
        root.addView(label("Plantillas de edición", 24f, Color.WHITE).apply {
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(18), 0, dp(6))
        })
        root.addView(label("Guías de montaje para aplicar desde las herramientas del editor.", 12f, Color.LTGRAY))
        val templates = listOf(
            "Cinemático" to "Recorte pausado, tonos fríos y títulos discretos.",
            "Dinámico" to "Clips breves, cortes frecuentes y música marcada.",
            "Vertical social" to "Lienzo 9:16 para contenido móvil.",
            "Recuerdos" to "Secuencia tranquila con subtítulos."
        )
        templates.forEach { item ->
            root.addView(action(item.first + "\n" + item.second) {
                toast("Guía seleccionada: " + item.first + ". Importa un vídeo para comenzar.")
                pickVideo()
            }, LinearLayout.LayoutParams(-1, dp(72)).apply { setMargins(0, dp(10), 0, 0) })
        }
        setContentView(root)
    }

    private fun showProfile() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            setBackgroundColor(Color.BLACK)
        }
        root.addView(action("‹ Volver") { showHome() })
        root.addView(label("Perfil local", 25f, Color.WHITE).apply {
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(22), 0, dp(8))
        })
        root.addView(label("VEXORA · Editor de vídeo", 15f, Color.WHITE))
        root.addView(label("Tus proyectos se guardan en este dispositivo. No necesitas crear una cuenta para editar.", 12f, Color.LTGRAY)
            .apply { setPadding(0, dp(8), 0, dp(18)) })
        root.addView(action("Ajustes de VEXORA") { showSettings() })
        root.addView(action("Información y estado de funciones") { showProInfo() },
            LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp(8), 0, 0) })
        setContentView(root)
    }

    private fun showSettings() {
        val options = arrayOf("Calidad de vista previa", "Liberar recursos multimedia", "Información de VEXORA")
        android.app.AlertDialog.Builder(this)
            .setTitle("Ajustes de VEXORA")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> android.app.AlertDialog.Builder(this).setTitle("Vista previa")
                        .setMessage("La calidad de reproducción depende del vídeo original y de la capacidad del dispositivo. La exportación actual conserva los parámetros del archivo fuente.")
                        .setPositiveButton("Entendido", null).show()
                    1 -> {
                        try { musicPlayer?.pause(); pipPreview?.pause(); previewPlayer?.pause() } catch (_: Exception) { }
                        toast("Reproducción pausada. Los proyectos guardados se mantienen.")
                    }
                    2 -> showProInfo()
                }
            }.show()
    }

    private fun showProInfo() {
        android.app.AlertDialog.Builder(this)
            .setTitle("VEXORA · Editor de vídeo")
            .setMessage("VEXORA está en desarrollo. Puedes importar vídeos, editar el fragmento, organizar clips y guardar proyectos localmente. Las herramientas que todavía no se integran en el render final se irán habilitando por etapas.")
            .setPositiveButton("Continuar", null).show()
    }

    private fun showExportSettings() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Exportación")
            .setMessage("La exportación actual recorta el vídeo y conserva sus pistas compatibles. También aplica la rotación y omite el audio original si lo silencias. Los filtros, textos, stickers, PIP, velocidad, mezcla de música y proporción todavía requieren el motor de renderizado para quedar incorporados al MP4.")
            .setPositiveButton("Entendido", null).show()
    }

    private fun renameCurrentProject() {
        val field = EditText(this).apply {
            setText(activeProjectName)
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setPadding(dp(14), dp(10), dp(14), dp(10))
        }
        android.app.AlertDialog.Builder(this)
            .setTitle("Nombre del proyecto")
            .setView(field)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar") { _, _ ->
                val name = field.text.toString().trim()
                if (name.isNotEmpty()) {
                    activeProjectName = name.take(48)
                    if (durationMs > 0) saveCurrentProject()
                }
            }.show()
    }

    private fun saveCurrentProject(showToast: Boolean = true) {
        val uri = sourceUri ?: run { toast("Primero importa un vídeo."); return }
        if (durationMs <= 0) { toast("Espera a que termine de cargar el vídeo."); return }
        try {
            val id = activeProjectId ?: java.util.UUID.randomUUID().toString().also { activeProjectId = it }
            val project = VexoraProject(
                id = id,
                name = activeProjectName,
                sourceUri = uri.toString(),
                durationMs = durationMs,
                trimStartMs = trimStartMs.coerceIn(0, durationMs),
                trimEndMs = trimEndMs.coerceIn(trimStartMs + 1, durationMs),
                aspect = selectedAspect,
                updatedAt = System.currentTimeMillis(),
                musicUri = musicUri?.toString(),
                musicVolume = musicVolume,
                splitPointsMs = splitPointsMs.toList(),
                previewSpeed = previewSpeed,
                sourceVolume = volumeLevel,
                muted = previewMuted,
                rotation = previewRotation,
                mirrored = previewMirrored,
                brightness = brightnessLevel,
                filterColor = filterOverlay?.tag as? Int ?: Color.TRANSPARENT,
                caption = captionOverlay?.text?.toString() ?: "",
                animationScale = animationScale,
                animationOpacity = animationOpacity
            )
            projectStore.save(project)
            if (showToast) {
                status.text = "Proyecto guardado en este dispositivo."
                toast("Proyecto guardado.")
            }
        } catch (error: Exception) {
            status.text = "No se pudo guardar: ${error.message ?: "error"}"
        }
    }

    private fun openProject(project: VexoraProject) {
        try {
            val uri = Uri.parse(project.sourceUri)
            try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
            try { musicPlayer?.release() } catch (_: Exception) { }
            musicPlayer = null; musicUri = null
            activeProjectId = project.id
            activeProjectName = project.name
            projectToRestore = project
            sourceUri = uri
            showEditor(uri)
        } catch (_: Exception) {
            toast("No se puede acceder al vídeo original. Puede que haya sido movido o eliminado.")
            projectStore.delete(project.id)
            showHome()
        }
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun pickVideo() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "video/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, 100)
    }

    @Deprecated("Legacy callback for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && data?.data != null && requestCode == 101) {
            try { contentResolver.takePersistableUriPermission(data.data!!, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
            addPipPreview(data.data!!)
            return
        }
        if (resultCode == RESULT_OK && data?.data != null && requestCode == 102) {
            try { contentResolver.takePersistableUriPermission(data.data!!, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
            loadMusicTrack(data.data!!, true)
            if (durationMs > 0) saveCurrentProject()
            return
        }
        if (requestCode == 100 && resultCode == RESULT_OK) data?.data?.let { uri ->
            try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            catch (_: Exception) { }
            sourceUri = uri
            activeProjectId = null
            projectToRestore = null
            splitPointsMs.clear()
            activeProjectName = "Proyecto ${System.currentTimeMillis().toString().takeLast(6)}"
            try { musicPlayer?.release() } catch (_: Exception) { }
            musicPlayer = null; musicUri = null
            showEditor(uri)
        }
    }

    private fun showEditor(uri: Uri) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(7, 7, 12))
            setPadding(dp(8), dp(7), dp(8), dp(8))
        }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        top.addView(action("‹") { leaveEditor() }, LinearLayout.LayoutParams(dp(42), dp(42)))
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(label("VEXORA", 19f, Color.WHITE).apply { setTypeface(null, android.graphics.Typeface.BOLD) })
        brand.addView(label("Professional Video Editor", 9f, Color.LTGRAY))
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(7), 0, 0, 0) })
        top.addView(action("⚙") { showExportSettings() },
            LinearLayout.LayoutParams(dp(42), dp(40)).apply { setMargins(dp(3), 0, dp(3), 0) })
        top.addView(action("✎") { renameCurrentProject() },
            LinearLayout.LayoutParams(dp(42), dp(40)).apply { setMargins(dp(3), 0, dp(3), 0) })
        top.addView(action("▣") { saveCurrentProject() },
            LinearLayout.LayoutParams(dp(42), dp(40)).apply { setMargins(dp(3), 0, dp(3), 0) })
        export = action("⇧ Exportar") { exportTrim() }
        top.addView(export, LinearLayout.LayoutParams(dp(92), dp(40)))
        root.addView(top)

        root.addView(label("VISTA PREVIA", 10f, accent).apply { setPadding(dp(4), dp(8), 0, dp(4)) })
        val previewFrame = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(3, 3, 7))
            minimumHeight = dp(220)
            clipChildren = false
        }
        val previewHint = TextView(this).apply {
            text = "Selecciona un vídeo para ver la vista previa"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setBackgroundColor(Color.TRANSPARENT)
        }
        previewFrame.addView(previewHint, FrameLayout.LayoutParams(-1, -1))
        preview = VideoView(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
            visibility = View.VISIBLE
            keepScreenOn = true
        }
        previewFrame.addView(preview, FrameLayout.LayoutParams(-1, -1, Gravity.CENTER))
        previewContainer = previewFrame
        filterOverlay = View(this).apply { setBackgroundColor(Color.TRANSPARENT); isClickable = false }
        previewFrame.addView(filterOverlay, FrameLayout.LayoutParams(-1, -1))
        root.addView(previewFrame, LinearLayout.LayoutParams(-1, dp(260)).apply {
            setMargins(0, 0, 0, dp(5))
        })

        val playback = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), 0, dp(4), dp(2))
        }
        position = label("00:00 / 00:00", 12f, Color.WHITE)
        playback.addView(position, LinearLayout.LayoutParams(0, dp(38), 1f))
        playback.addView(action("◀") { seekPreview((currentPosition() - 5000).coerceAtLeast(0)) },
            LinearLayout.LayoutParams(dp(42), dp(36)).apply { setMargins(dp(3), 0, dp(3), 0) })
        playback.addView(action("▶") { try { preview.start(); startMusicAt(currentPosition()) } catch (_: Exception) { } },
            LinearLayout.LayoutParams(dp(48), dp(36)).apply { setMargins(dp(3), 0, dp(3), 0) })
        playback.addView(action("Ⅱ") { try { preview.pause(); musicPlayer?.pause() } catch (_: Exception) { } },
            LinearLayout.LayoutParams(dp(48), dp(36)).apply { setMargins(dp(3), 0, dp(3), 0) })
        playback.addView(action("▶|") { seekPreview((currentPosition() + 5000).coerceAtMost(durationMs)) },
            LinearLayout.LayoutParams(dp(42), dp(36)).apply { setMargins(dp(3), 0, dp(3), 0) })
        root.addView(playback)
        status = label("Vídeo cargado", 10f, Color.LTGRAY)
        root.addView(status)

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(7), dp(7), dp(7), dp(7))
            background = GradientDrawable().apply {
                setColor(Color.rgb(19, 18, 29)); cornerRadius = dp(12).toFloat()
                setStroke(dp(1), Color.rgb(62, 42, 91))
            }
        }
        panel.addView(label("LÍNEA DE TIEMPO", 11f, accent))
        timeline = SeekBar(this).apply {
            max = 1
            progressTintList = android.content.res.ColorStateList.valueOf(accent)
            thumbTintList = android.content.res.ColorStateList.valueOf(Color.rgb(213, 180, 255))
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onStartTrackingTouch(bar: SeekBar?) { seeking = true }
                override fun onStopTrackingTouch(bar: SeekBar?) { seeking = false; seekPreview(progress) }
                override fun onProgressChanged(bar: SeekBar?, value: Int, fromUser: Boolean) {
                    if (fromUser) position.text = "${clock(value)} / ${clock(durationMs)}"
                }
            })
        }
        panel.addView(timeline)
        panel.addView(label("00:00      •      00:05      •      00:10      •      00:15      •      00:20", 9f, Color.LTGRAY))
        // Línea de tiempo multipista: todas las pistas comparten el mismo desplazamiento.
        filmstrip = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val timelineContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(13, 12, 20))
        }
        val filmstripViewport = FrameLayout(this)
        filmstripScroll = object : HorizontalScrollView(this) {
            override fun onScrollChanged(l: Int, t: Int, oldl: Int, oldt: Int) {
                super.onScrollChanged(l, t, oldl, oldt)
                if (scrubbingFilmstrip && !syncingFilmstrip && durationMs > 0) {
                    val maxOffset = (getChildAt(0)?.width ?: 0) - width
                    if (maxOffset > 0) {
                        val target = ((scrollX.toFloat() / maxOffset) * durationMs).toInt().coerceIn(0, durationMs)
                        seekPreview(target)
                        if (::timeline.isInitialized) timeline.progress = target
                        if (::position.isInitialized) position.text = "${clock(target)} / ${clock(durationMs)}"
                    }
                }
            }
        }.apply {
            isHorizontalScrollBarEnabled = false
            isFillViewport = false
            overScrollMode = View.OVER_SCROLL_NEVER
            setOnTouchListener { _, event ->
                when (event.actionMasked) {
                    android.view.MotionEvent.ACTION_DOWN -> scrubbingFilmstrip = true
                    android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> {
                        scrubbingFilmstrip = false
                        val maxOffset = (getChildAt(0)?.width ?: 0) - width
                        if (maxOffset > 0 && durationMs > 0) {
                            seekPreview(((scrollX.toFloat() / maxOffset) * durationMs).toInt())
                        }
                    }
                }
                false
            }
            addView(timelineContent)
        }

        val audioTrack = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val textTrack = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val effectsTrack = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        timelineContent.addView(filmstrip, LinearLayout.LayoutParams(-2, dp(58)))
        fun addTrackClip(track: LinearLayout, title: String, tint: Int) {
            track.removeAllViews()
            val side = filmstripScroll.width.coerceAtLeast(dp(280)) / 2
            track.addView(View(this), LinearLayout.LayoutParams(side, dp(1)))
            val clip = TextView(this).apply {
                text = title
                textSize = 10f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(9), 0, dp(8), 0)
                background = GradientDrawable().apply {
                    setColor(tint)
                    cornerRadius = dp(5).toFloat()
                }
            }
            track.addView(clip, LinearLayout.LayoutParams(dp(16 * 64), dp(27)).apply {
                setMargins(dp(2), 0, dp(2), 0)
            })
            track.addView(View(this), LinearLayout.LayoutParams(side, dp(1)))
        }
        timelineContent.addView(audioTrack, LinearLayout.LayoutParams(-2, dp(35)))
        timelineContent.addView(textTrack, LinearLayout.LayoutParams(-2, dp(35)))
        timelineContent.addView(effectsTrack, LinearLayout.LayoutParams(-2, dp(35)))

        val timelineBody = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val trackLabels = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(16, 15, 23))
            addView(label("▣", 15f, Color.CYAN), LinearLayout.LayoutParams(dp(34), dp(58)))
            addView(label("♫", 15f, Color.rgb(0, 205, 190)), LinearLayout.LayoutParams(dp(34), dp(35)))
            addView(label("T", 15f, Color.rgb(184, 125, 255)), LinearLayout.LayoutParams(dp(34), dp(35)))
            addView(label("✦", 15f, Color.rgb(255, 164, 82)), LinearLayout.LayoutParams(dp(34), dp(35)))
        }
        timelineBody.addView(trackLabels)
        val timelineFrame = FrameLayout(this)
        timelineFrame.addView(filmstripScroll, FrameLayout.LayoutParams(-1, -1))
        // El cabezal permanece fijo mientras todas las pistas pasan por debajo.
        timelineFrame.addView(View(this).apply {
            setBackgroundColor(Color.WHITE)
            elevation = dp(8).toFloat()
            isClickable = false
        }, FrameLayout.LayoutParams(dp(2), -1, Gravity.CENTER))
        timelineBody.addView(timelineFrame, LinearLayout.LayoutParams(0, dp(163), 1f))
        panel.addView(timelineBody, LinearLayout.LayoutParams(-1, dp(163)))
        addTrackClip(audioTrack, "＋  Audio", Color.rgb(105, 48, 165))
        addTrackClip(textTrack, "＋  Texto / subtítulos", Color.rgb(40, 105, 155))
        addTrackClip(effectsTrack, "＋  Efectos / ajustes", Color.rgb(155, 78, 53))
        filmstripScroll.post {
            val side = filmstripScroll.width / 2
            addTrackClip(audioTrack, "＋  Audio", Color.rgb(105, 48, 165))
            addTrackClip(textTrack, "＋  Texto / subtítulos", Color.rgb(40, 105, 155))
            addTrackClip(effectsTrack, "＋  Efectos / ajustes", Color.rgb(155, 78, 53))
            if (filmstrip.childCount == 0) {
                filmstrip.addView(View(this), LinearLayout.LayoutParams(side, dp(1)))
                repeat(16) {
                    val placeholder = TextView(this).apply {
                        text = "VÍDEO"
                        textSize = 8f
                        gravity = Gravity.CENTER
                        setTextColor(Color.LTGRAY)
                        setBackgroundColor(Color.rgb(35, 33, 48))
                    }
                    filmstrip.addView(placeholder, LinearLayout.LayoutParams(dp(62), dp(54)).apply {
                        setMargins(dp(1), 0, dp(1), 0)
                    })
                }
                filmstrip.addView(View(this), LinearLayout.LayoutParams(side, dp(1)))
            }
        }
        root.addView(panel, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp(5), 0, dp(6)) })

        range = label("Fragmento: 00:00 – 00:00", 11f, accent)
        root.addView(range)
        val trimActions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        trimActions.addView(action("Marcar inicio") {
            rememberTrim()
            trimStartMs = currentPosition().coerceIn(0, (trimEndMs - 1).coerceAtLeast(0)); refreshRange()
        }, LinearLayout.LayoutParams(0, dp(39), 1f).apply { setMargins(0, 0, dp(4), 0) })
        trimActions.addView(action("Marcar final") {
            rememberTrim()
            trimEndMs = currentPosition().coerceIn((trimStartMs + 1).coerceAtMost(durationMs), durationMs); refreshRange()
        }, LinearLayout.LayoutParams(0, dp(39), 1f).apply { setMargins(dp(4), 0, 0, 0) })
        root.addView(trimActions)
        val historyActions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        historyActions.addView(action("↶ Deshacer") { undoTrim() },
            LinearLayout.LayoutParams(0, dp(36), 1f).apply { setMargins(0, dp(4), dp(4), 0) })
        historyActions.addView(action("↷ Rehacer") { redoTrim() },
            LinearLayout.LayoutParams(0, dp(36), 1f).apply { setMargins(dp(4), dp(4), 0, 0) })
        root.addView(historyActions)

        // Barra inferior estilo dock: iconos grandes, etiquetas y separadores.
        val dockScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setBackgroundColor(Color.rgb(8, 8, 14))
        }
        val dock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(3), dp(5), dp(3), dp(5))
        }
        val dockTools = listOf(
            "✂" to "Editar", "⌁" to "Dividir", "▣" to "Recortar",
            "◴" to "Velocidad", "◖" to "Volumen", "▣" to "Animación",
            "◉" to "Filtros", "☷" to "Ajustar", "▤" to "Eliminar",
            "⟳" to "Invertir", "▧" to "PIP", "•••" to "Más"
        )
        dockTools.forEachIndexed { index, pair ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(3), dp(4), dp(3))
                setBackgroundColor(if (index == 0) Color.rgb(37, 22, 65) else Color.TRANSPARENT)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    val names = listOf("Editar", "Dividir", "Recortar", "Velocidad", "Volumen", "Animación", "Filtros", "Ajustar", "Eliminar", "Invertir", "PIP", "Más")
                    showToolCenter(names[index])
                }
            }
            item.addView(TextView(this).apply {
                text = pair.first
                textSize = 29f
                setTextColor(if (index == 0) accent else Color.WHITE)
                gravity = Gravity.CENTER
                setTypeface(null, android.graphics.Typeface.BOLD)
            }, LinearLayout.LayoutParams(-1, dp(43)))
            item.addView(TextView(this).apply {
                text = pair.second
                textSize = 12f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
            }, LinearLayout.LayoutParams(-1, dp(24)))
            dock.addView(item, LinearLayout.LayoutParams(dp(88), dp(75)))
            if (index != dockTools.lastIndex) {
                dock.addView(View(this).apply {
                    setBackgroundColor(Color.rgb(43, 40, 55))
                }, LinearLayout.LayoutParams(dp(1), dp(62)))
            }
        }
        dockScroll.addView(dock)
        // La vista previa queda fuera de cualquier ScrollView: evita que SurfaceView
        // del reproductor se recorte o aparezca negra al desplazarse.
        val screen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(7, 7, 12))
        }
        screen.addView(root, LinearLayout.LayoutParams(-1, 0, 1f))
        screen.addView(dockScroll, LinearLayout.LayoutParams(-1, dp(82)))
        setContentView(screen)

        status.text = "Abriendo vídeo…"
        preview.setOnPreparedListener { mp ->
            try {
                previewPlayer = mp
                val volume = if (previewMuted) 0f else 1f
                mp.setVolume(volume, volume)
                if (Build.VERSION.SDK_INT >= 23) {
                    try { mp.playbackParams = mp.playbackParams.setSpeed(previewSpeed) } catch (_: Exception) { }
                }
                durationMs = mp.duration.coerceAtLeast(1)
                val restore = projectToRestore
                trimStartMs = restore?.trimStartMs?.coerceIn(0, durationMs - 1) ?: 0
                trimEndMs = restore?.trimEndMs?.coerceIn(trimStartMs + 1, durationMs) ?: durationMs
                selectedAspect = restore?.aspect ?: "Original"
                musicVolume = restore?.musicVolume ?: 80
                previewSpeed = restore?.previewSpeed ?: 1f
                volumeLevel = restore?.sourceVolume ?: 100
                previewMuted = restore?.muted ?: false
                previewRotation = restore?.rotation ?: 0f
                previewMirrored = restore?.mirrored ?: false
                brightnessLevel = restore?.brightness ?: 0
                animationScale = restore?.animationScale ?: 1f
                animationOpacity = restore?.animationOpacity ?: 1f
                splitPointsMs.clear()
                splitPointsMs.addAll(restore?.splitPointsMs.orEmpty().filter { it in 1 until durationMs }.distinct().sorted())
                applyAspectPreview()
                applyPreviewTransform()
                applyPreviewSpeed()
                preview.scaleX = if (previewMirrored) -animationScale else animationScale
                preview.scaleY = animationScale
                preview.alpha = animationOpacity
                setPreviewTint(restore?.filterColor ?: Color.TRANSPARENT)
                if (!restore?.caption.isNullOrBlank()) {
                    val caption = TextView(this).apply {
                        text = restore?.caption ?: ""
                        textSize = 22f
                        setTextColor(Color.WHITE)
                        setShadowLayer(dp(3).toFloat(), 1f, 1f, Color.BLACK)
                        gravity = Gravity.CENTER
                        setPadding(dp(8), dp(5), dp(8), dp(5))
                    }
                    previewContainer?.addView(caption, FrameLayout.LayoutParams(-1, -2, Gravity.CENTER))
                    captionOverlay = caption
                }
                try { mp.setVolume(if (previewMuted) 0f else volumeLevel / 100f, if (previewMuted) 0f else volumeLevel / 100f) } catch (_: Exception) { }
                val savedMusic = restore?.musicUri?.let { Uri.parse(it) }
                if (savedMusic != null && savedMusic != musicUri) loadMusicTrack(savedMusic, false)
                projectToRestore = null
                timeline.max = durationMs
                refreshRange()
                position.text = "00:00 / ${clock(durationMs)}"
                status.text = "Vídeo listo"
                if (activeProjectId == null) saveCurrentProject()
                previewHint.visibility = View.GONE
                preview.visibility = View.VISIBLE
                preview.requestLayout()
                previewFrame.requestLayout()
                loadFilmstrip(uri, durationMs)
                // Espera a que la superficie de vídeo esté creada antes de iniciar.
                preview.post {
                    if (!isFinishing && sourceUri == uri) {
                        try {
                            preview.seekTo(1)
                            preview.start()
                            startMusicAt(currentPosition())
                        } catch (_: Exception) {
                            status.text = "No se pudo iniciar la reproducción."
                        }
                    }
                }
            } catch (error: Exception) {
                status.text = "No se pudo iniciar el vídeo: ${error.message ?: "error multimedia"}"
            }
        }
        preview.setOnInfoListener { _, what, _ ->
            if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                previewHint.visibility = View.GONE
            }
            false
        }
        preview.setOnErrorListener { _, what, extra ->
            previewHint.visibility = View.VISIBLE
            previewHint.text = "No se pudo mostrar este vídeo. Prueba con un MP4 compatible."
            status.text = "Error al reproducir el vídeo ($what/$extra)."
            true
        }
        try {
            preview.setVideoURI(uri)
        } catch (error: Exception) {
            status.text = "No se pudo abrir el archivo: ${error.message ?: "error de lectura"}"
        }
        timeline.post(object : Runnable {
            override fun run() {
                if (sourceUri == uri && !seeking) {
                    val current = currentPosition().coerceAtLeast(0)
                    timeline.progress = current.coerceAtMost(timeline.max)
                    position.text = "${clock(current)} / ${clock(durationMs)}"
                    try {
                        musicPlayer?.let { track ->
                            if (track.isPlaying && kotlin.math.abs(track.currentPosition - current) > 450) track.seekTo(current)
                        }
                    } catch (_: Exception) { }
                    if (::filmstripScroll.isInitialized && !scrubbingFilmstrip && durationMs > 0) {
                        val maxOffset = (filmstripScroll.getChildAt(0)?.width ?: 0) - filmstripScroll.width
                        if (maxOffset > 0) {
                            val targetX = ((current.toFloat() / durationMs) * maxOffset).toInt()
                            if (kotlin.math.abs(filmstripScroll.scrollX - targetX) > dp(3)) {
                                syncingFilmstrip = true
                                filmstripScroll.scrollTo(targetX, 0)
                                syncingFilmstrip = false
                            }
                        }
                    }
                    timeline.postDelayed(this, 250)
                }
            }
        })
    }

    private fun loadFilmstrip(uri: Uri, duration: Int) {
        if (!::filmstrip.isInitialized || isFinishing) return
        // Toda modificación de vistas Android debe ejecutarse en el hilo principal.
        runOnUiThread {
            if (!isFinishing && sourceUri == uri && ::filmstrip.isInitialized) {
                filmstrip.removeAllViews()
                filmstrip.addView(label("Cargando miniaturas…", 10f, Color.LTGRAY))
            }
        }
        try {
        thumbnailWorker.execute {
            val bitmaps = ArrayList<Bitmap>()
            var retriever: MediaMetadataRetriever? = null
            try {
                retriever = MediaMetadataRetriever()
                retriever.setDataSource(this, uri)
                val count = 16
                for (i in 0 until count) {
                    val timeUs = (duration.coerceAtLeast(1).toLong() * 1000L * i) / count
                    val original = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    if (original != null) {
                        val width = 144
                        val height = (original.height.toFloat() * width / original.width.coerceAtLeast(1)).toInt().coerceIn(64, 144)
                        val small = Bitmap.createScaledBitmap(original, width, height, true)
                        if (small !== original) original.recycle()
                        bitmaps.add(small)
                    }
                }
            } catch (_: Exception) {
                bitmaps.forEach { if (!it.isRecycled) it.recycle() }
                bitmaps.clear()
            } finally {
                try { retriever?.release() } catch (_: Exception) { }
            }
            runOnUiThread {
                if (isFinishing || sourceUri != uri || !::filmstrip.isInitialized) {
                    bitmaps.forEach { if (!it.isRecycled) it.recycle() }
                    return@runOnUiThread
                }
                filmstrip.removeAllViews()
                if (bitmaps.isEmpty()) {
                    filmstrip.addView(label("Clip de vídeo", 11f, Color.WHITE))
                } else {
                    bitmaps.forEach { bitmap ->
                        val thumb = ImageView(this).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            setImageBitmap(bitmap)
                        }
                        filmstrip.addView(thumb, LinearLayout.LayoutParams(dp(62), dp(54)).apply {
                            setMargins(dp(1), 0, dp(1), 0)
                        })
                    }
                }
                filmstripScroll.post {
                    if (sourceUri == uri && filmstrip.childCount > 0) {
                        val side = filmstripScroll.width / 2
                        filmstrip.addView(View(this), 0, LinearLayout.LayoutParams(side, dp(1)))
                        filmstrip.addView(View(this), LinearLayout.LayoutParams(side, dp(1)))
                        filmstripScroll.scrollTo(0, 0)
                    }
                }
            }
        }
        } catch (_: java.util.concurrent.RejectedExecutionException) {
            // La actividad se está cerrando; no se inicia trabajo nuevo.
        }
    }

    private fun currentPosition(): Int = try { if (::preview.isInitialized) preview.currentPosition else 0 } catch (_: Exception) { 0 }

    private fun rememberTrim() {
        if (trimHistory.size >= 40) trimHistory.removeFirst()
        trimHistory.addLast(trimStartMs to trimEndMs)
        redoHistory.clear()
    }

    private fun undoTrim() {
        if (trimHistory.isEmpty()) { toast("No hay cambios para deshacer."); return }
        redoHistory.addLast(trimStartMs to trimEndMs)
        val previous = trimHistory.removeLast()
        trimStartMs = previous.first
        trimEndMs = previous.second
        refreshRange()
        seekPreview(trimStartMs)
        status.text = "Cambio de recorte deshecho."
    }

    private fun redoTrim() {
        if (redoHistory.isEmpty()) { toast("No hay cambios para rehacer."); return }
        trimHistory.addLast(trimStartMs to trimEndMs)
        val next = redoHistory.removeLast()
        trimStartMs = next.first
        trimEndMs = next.second
        refreshRange()
        seekPreview(trimStartMs)
        status.text = "Cambio de recorte restaurado."
    }

    private fun addSplitPoint() {
        if (durationMs < 2) { toast("El vídeo es demasiado corto para dividirlo."); return }
        val point = currentPosition().coerceIn(1, durationMs - 1)
        if (splitPointsMs.any { kotlin.math.abs(it - point) < 250 }) {
            toast("Mueve el cabezal al menos 0,25 s para crear otro corte.")
            return
        }
        splitPointsMs.add(point)
        splitPointsMs.sort()
        saveCurrentProject()
        status.text = "Punto de corte guardado en ${clock(point)}. ${splitPointsMs.size} corte(s)."
    }

    private fun clearSplitPoints() {
        if (splitPointsMs.isEmpty()) { toast("No hay puntos de corte."); return }
        splitPointsMs.clear()
        saveCurrentProject()
        status.text = "Puntos de corte eliminados del proyecto."
    }

    private fun cyclePreviewSpeed() {
        val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
        val current = speeds.indexOf(previewSpeed).takeIf { it >= 0 } ?: 2
        previewSpeed = speeds[(current + 1) % speeds.size]
        if (Build.VERSION.SDK_INT < 23) { toast("La velocidad requiere Android 6 o superior."); return }
        try {
            val player = previewPlayer ?: throw IllegalStateException()
            player.playbackParams = player.playbackParams.setSpeed(previewSpeed)
            status.text = "Vista previa a ${previewSpeed}×. La exportación conserva la velocidad original por ahora."
        } catch (_: Exception) {
            toast("No se pudo cambiar la velocidad de vista previa.")
        }
    }

    private fun togglePreviewVolume() {
        previewMuted = !previewMuted
        volumeLevel = if (previewMuted) 0 else 100
        val volume = if (previewMuted) 0f else 1f
        try { previewPlayer?.setVolume(volume, volume) } catch (_: Exception) { }
        saveCurrentProject(false)
        status.text = if (previewMuted) "Audio silenciado en la vista previa y en la próxima exportación." else "Audio de vista previa activado."
    }


    private fun showToolCenter(tool: String) {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(18))
            setBackgroundColor(Color.rgb(15, 14, 23))
        }
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(content) }
        fun section(title: String, hint: String? = null) {
            content.addView(label(title.uppercase(), 11f, accent).apply {
                setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, dp(13), 0, dp(5))
            })
            if (hint != null) content.addView(label(hint, 11f, Color.LTGRAY))
        }
        fun chip(text: String, onClick: () -> Unit) {
            content.addView(action(text, onClick).apply {
                textSize = 12f
                background = GradientDrawable().apply {
                    setColor(Color.rgb(43, 37, 59))
                    cornerRadius = dp(9).toFloat()
                    setStroke(dp(1), Color.rgb(83, 68, 111))
                }
            }, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, dp(4), 0, dp(4)) })
        }
        fun slider(title: String, maxValue: Int, initial: Int, suffix: String = "", changed: (Int) -> Unit) {
            val value = label(title + ": " + initial + suffix, 12f, Color.WHITE)
            content.addView(value)
            content.addView(SeekBar(this).apply {
                max = maxValue
                progress = initial.coerceIn(0, maxValue)
                progressTintList = android.content.res.ColorStateList.valueOf(accent)
                thumbTintList = android.content.res.ColorStateList.valueOf(Color.rgb(213, 180, 255))
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                    override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                    override fun onProgressChanged(seekBar: SeekBar?, amount: Int, fromUser: Boolean) {
                        value.text = title + ": " + amount + suffix
                        if (fromUser) changed(amount)
                    }
                })
            })
        }
        fun choices(vararg options: String, onPick: (String) -> Unit) {
            val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            options.forEach { option ->
                line.addView(TextView(this).apply {
                    text = option
                    textSize = 11f
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                    setPadding(dp(5), dp(12), dp(5), dp(12))
                    background = GradientDrawable().apply {
                        setColor(if (option == selectedAspect) accent else Color.rgb(43, 37, 59))
                        cornerRadius = dp(8).toFloat()
                    }
                    setOnClickListener { onPick(option) }
                }, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(2), dp(3), dp(2), dp(3)) })
            }
            content.addView(line)
        }
        content.addView(label(tool, 22f, Color.WHITE).apply { setTypeface(null, android.graphics.Typeface.BOLD) })
        content.addView(label("Centro de control · Ajustes de esta herramienta", 11f, Color.LTGRAY))
        when (tool) {
            "Editar", "Dividir", "Recortar" -> {
                section("Edición del clip", "Ajusta el fragmento y los puntos de corte de la línea de tiempo.")
                chip("Marcar inicio en el cabezal") {
                    rememberTrim()
                    trimStartMs = currentPosition().coerceIn(0, (trimEndMs - 1).coerceAtLeast(0))
                    refreshRange()
                }
                chip("Marcar final en el cabezal") {
                    rememberTrim()
                    trimEndMs = currentPosition().coerceIn((trimStartMs + 1).coerceAtMost(durationMs), durationMs)
                    refreshRange()
                }
                chip("Dividir en la posición actual") { addSplitPoint() }
                chip("Quitar marcadores de división") { clearSplitPoints() }
                chip("Exportar cortes como clips separados") { exportSplitClips() }
                section("Fragmento seleccionado", "Inicio " + clock(trimStartMs) + " · Final " + clock(trimEndMs))
                slider("Inicio (segundos)", (durationMs / 1000).coerceAtLeast(1), trimStartMs / 1000) {
                    rememberTrim(); trimStartMs = (it * 1000).coerceIn(0, (trimEndMs - 1).coerceAtLeast(0)); refreshRange()
                }
                slider("Final (segundos)", (durationMs / 1000).coerceAtLeast(1), trimEndMs / 1000) {
                    rememberTrim(); trimEndMs = (it * 1000).coerceIn((trimStartMs + 1).coerceAtMost(durationMs), durationMs); refreshRange()
                }
                chip("Deshacer") { undoTrim() }
                chip("Rehacer") { redoTrim() }
            }
            "Transiciones" -> {
                section("Transiciones entre clips", "Los marcadores de corte están disponibles. Las transiciones visuales se habilitarán cuando el motor de composición esté integrado.")
                chip("Añadir punto de corte") { addSplitPoint() }
                chip("Quitar puntos de corte") { clearSplitPoints() }
                content.addView(label("No se exportan fundidos ni transiciones todavía.", 10f, Color.LTGRAY))
            }
            "Velocidad" -> {
                section("Velocidad de reproducción", "La velocidad se aplica a la vista previa. El archivo exportado conserva la velocidad original por ahora.")
                slider("Velocidad", 175, ((previewSpeed - 0.25f) * 100).toInt(), "×") {
                    previewSpeed = (0.25f + it / 100f).coerceIn(0.25f, 2f); applyPreviewSpeed(); saveCurrentProject(false)
                }
                choices("0.5×", "1×", "1.5×", "2×") {
                    previewSpeed = it.removeSuffix("×").toFloat(); applyPreviewSpeed(); saveCurrentProject(false)
                }
            }
            "Volumen" -> {
                section("Audio original", "Controla el sonido del vídeo durante la vista previa.")
                slider("Volumen", 100, volumeLevel, "%") {
                    volumeLevel = it; previewMuted = it == 0
                    try { previewPlayer?.setVolume(it / 100f, it / 100f) } catch (_: Exception) { }
                    saveCurrentProject(false)
                }
                chip("Silenciar / activar audio") {
                    previewMuted = !previewMuted; volumeLevel = if (previewMuted) 0 else 100
                    try { previewPlayer?.setVolume(volumeLevel / 100f, volumeLevel / 100f) } catch (_: Exception) { }
                }
                slider("Volumen de música", 100, musicVolume, "%") {
                    musicVolume = it
                    try { musicPlayer?.setVolume(it / 100f, it / 100f) } catch (_: Exception) { }
                    saveCurrentProject(false)
                }
                chip("Quitar pista de música") {
                    try { musicPlayer?.stop(); musicPlayer?.release() } catch (_: Exception) { }
                    musicPlayer = null; musicUri = null; saveCurrentProject()
                    status.text = "Pista musical retirada del proyecto."
                }
                content.addView(label("La pista musical se escucha en la vista previa; todavía no se mezcla dentro del MP4 exportado.", 10f, Color.LTGRAY))
                chip("Añadir pista de música") {
                    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE); type = "audio/*"
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                    }
                    startActivityForResult(intent, 102)
                }
            }
            "Filtros" -> {
                section("Estilos de color", "El filtro se aplica como capa de color en la vista previa.")
                listOf("Original" to Color.TRANSPARENT, "Cálido" to 0x44ff8a35, "Frío" to 0x443c8dff,
                    "Cine" to 0x553c235f, "Vintage" to 0x44b77a38, "B/N" to 0x55000000).forEach { preset ->
                    chip(preset.first) { setPreviewTint(preset.second.toInt()); saveCurrentProject(false); status.text = "Filtro " + preset.first + " aplicado." }
                }
                slider("Intensidad", 100, 55, "%") {
                    val base = (filterOverlay?.tag as? Int ?: Color.TRANSPARENT) and 0x00ffffff
                    setPreviewTint(((it * 0.85f).toInt().coerceIn(0, 220) shl 24) or base)
                }
            }
            "Ajustar" -> {
                section("Imagen", "Brillo, giro y espejo se procesan al exportar el MP4.")
                slider("Brillo", 100, brightnessLevel + 50, "%") {
                    brightnessLevel = it - 50
                    val alpha = kotlin.math.abs(brightnessLevel) * 2
                    setPreviewTint(if (brightnessLevel >= 0) (alpha shl 24) or 0x00ffffff else (alpha shl 24))
                    saveCurrentProject(false)
                }
                slider("Rotación", 360, (previewRotation.toInt() + 360) % 360, "°") {
                    previewRotation = it.toFloat(); applyPreviewTransform(); saveCurrentProject(false)
                }
                chip("Espejo horizontal") { previewMirrored = !previewMirrored; applyPreviewTransform(); saveCurrentProject(false) }
                chip("Restablecer imagen") {
                    brightnessLevel = 0; previewRotation = 0f; previewMirrored = false
                    setPreviewTint(Color.TRANSPARENT); applyPreviewTransform()
                }
            }
            "Animación" -> {
                section("Movimiento", "Ajusta escala y opacidad del clip en la vista previa.")
                slider("Escala", 150, 100, "%") { animationScale = it / 100f; preview.scaleX = animationScale; preview.scaleY = animationScale; saveCurrentProject(false) }
                slider("Opacidad", 100, 100, "%") { animationOpacity = it / 100f; preview.alpha = animationOpacity; saveCurrentProject(false) }
                choices("Suave", "Zoom", "Giro") {
                    when (it) {
                        "Suave" -> preview.alpha = 0.65f
                        "Zoom" -> { preview.scaleX = 1.12f; preview.scaleY = 1.12f }
                        else -> preview.rotation = previewRotation + 8f
                    }
                }
                chip("Restablecer animación") {
                    preview.alpha = 1f; preview.scaleX = 1f; preview.scaleY = 1f; applyPreviewTransform()
                }
            }
            "Eliminar" -> {
                section("Eliminar elementos", "El archivo original no se borra.")
                chip("Eliminar marcador más cercano") {
                    if (splitPointsMs.isEmpty()) toast("No hay marcadores.")
                    else {
                        val nearest = splitPointsMs.minByOrNull { kotlin.math.abs(it - currentPosition()) }
                        if (nearest != null) splitPointsMs.remove(nearest)
                        saveCurrentProject()
                        status.text = "Marcador eliminado."
                    }
                }
                chip("Eliminar todos los marcadores") { clearSplitPoints() }
            }
            "Invertir" -> {
                section("Transformación", "El giro y el espejo se incorporan al MP4 exportado.")
                chip("Girar 90°") { previewRotation = (previewRotation + 90f) % 360f; applyPreviewTransform() }
                chip("Girar 180°") { previewRotation = (previewRotation + 180f) % 360f; applyPreviewTransform() }
                chip("Espejo horizontal") { previewMirrored = !previewMirrored; applyPreviewTransform() }
                chip("Restablecer") { previewRotation = 0f; previewMirrored = false; applyPreviewTransform() }
                content.addView(label("La transformación aún no se incorpora al archivo exportado.", 10f, Color.LTGRAY))
            }
            "PIP" -> {
                section("Vídeo sobre vídeo", "Añade un segundo vídeo flotante a la vista previa.")
                chip("Seleccionar vídeo PIP") {
                    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE); type = "video/*"
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                    }
                    startActivityForResult(intent, 101)
                }
                slider("Tamaño PIP", 100, 35, "%") {
                    pipPreview?.let { pip ->
                        (pip.layoutParams as? FrameLayout.LayoutParams)?.let { params ->
                            params.width = dp(90 + it * 2); params.height = dp(60 + it); pip.layoutParams = params
                        }
                    }
                }
                chip("Quitar PIP") {
                    previewContainer?.let { container -> pipPreview?.let { container.removeView(it) } }; pipPreview = null
                }
                content.addView(label("PIP se muestra en la vista previa; falta incorporarlo a la exportación.", 10f, Color.LTGRAY))
            }
            "Más" -> {
                section("Herramientas adicionales")
                chip("Añadir texto / subtítulo") { showToolCenter("Texto") }
                chip("Añadir sticker") { showToolCenter("Stickers") }
                chip("Lienzo y proporción") { showToolCenter("Lienzo") }
                chip("Exportar fragmento") { exportTrim() }
            }
            "Texto" -> {
                section("Texto sobre el vídeo")
                val editor = EditText(this).apply {
                    setText(captionOverlay?.text ?: ""); hint = "Escribe tu texto"
                    setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY)
                    setPadding(dp(12), dp(10), dp(12), dp(10))
                    background = GradientDrawable().apply { setColor(Color.rgb(38, 35, 50)); cornerRadius = dp(8).toFloat() }
                }
                content.addView(editor)
                chip("Aplicar texto a la vista previa") {
                    val container = previewContainer ?: return@chip
                    val caption = captionOverlay ?: TextView(this).also { captionOverlay = it; container.addView(it) }
                    caption.text = editor.text.toString().trim(); caption.textSize = 22f
                    saveCurrentProject()
                    caption.setTextColor(Color.WHITE); caption.setShadowLayer(dp(3).toFloat(), 1f, 1f, Color.BLACK)
                    caption.gravity = Gravity.CENTER; caption.setPadding(dp(8), dp(5), dp(8), dp(5))
                    caption.layoutParams = FrameLayout.LayoutParams(-1, -2, Gravity.CENTER); caption.bringToFront()
                }
                content.addView(label("El texto se incorpora al MP4 exportado.", 10f, Color.LTGRAY))
            }
            "Stickers" -> {
                section("Pegatinas")
                choices("⭐", "🔥", "❤️", "✨") {
                    val container = previewContainer ?: return@choices
                    val sticker = captionOverlay ?: TextView(this).also { captionOverlay = it; container.addView(it) }
                    sticker.text = it; sticker.textSize = 42f; sticker.gravity = Gravity.CENTER
                    sticker.setShadowLayer(dp(3).toFloat(), 1f, 1f, Color.BLACK); sticker.bringToFront()
                }
            }
            "Lienzo" -> {
                section("Relación de aspecto")
                choices("Original", "9:16", "16:9", "1:1") {
                    selectedAspect = it
                    applyAspectPreview()
                    saveCurrentProject()
                }
            }
        }
        val dialog = android.app.AlertDialog.Builder(this).setView(scroll)
            .setNegativeButton("Cerrar", null).setPositiveButton("Restablecer", null).create()
        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                when (tool) {
                    "Velocidad" -> { previewSpeed = 1f; applyPreviewSpeed() }
                    "Volumen" -> { volumeLevel = 100; previewMuted = false; try { previewPlayer?.setVolume(1f, 1f) } catch (_: Exception) { } }
                    "Filtros", "Ajustar" -> { brightnessLevel = 0; setPreviewTint(Color.TRANSPARENT) }
                    "Animación" -> { preview.alpha = 1f; preview.scaleX = 1f; preview.scaleY = 1f }
                    "Invertir" -> { previewRotation = 0f; previewMirrored = false; applyPreviewTransform() }
                }
            }
        }
        dialog.setCanceledOnTouchOutside(true)
        dialog.show()
        // Panel compacto anclado abajo: mantiene visible la vista previa y reduce
        // la zona que tapa de la línea de tiempo mientras se ajusta una herramienta.
        dialog.window?.apply {
            setLayout(-1, (resources.displayMetrics.heightPixels * 0.44f).toInt())
            setGravity(Gravity.BOTTOM)
            setBackgroundDrawable(GradientDrawable().apply {
                setColor(Color.rgb(15, 14, 23))
                cornerRadii = floatArrayOf(
                    dp(18).toFloat(), dp(18).toFloat(),
                    dp(18).toFloat(), dp(18).toFloat(),
                    0f, 0f, 0f, 0f
                )
                setStroke(dp(1), Color.rgb(83, 68, 111))
            })
            addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            attributes = attributes.apply { dimAmount = 0.18f }
        }
    }

    private fun setPreviewTint(color: Int) {
        filterOverlay?.tag = color
        filterOverlay?.setBackgroundColor(color)
        filterOverlay?.bringToFront()
        captionOverlay?.bringToFront()
    }

    private fun applyPreviewSpeed() {
        if (Build.VERSION.SDK_INT < 23) { toast("La velocidad requiere Android 6 o superior."); return }
        try {
            previewPlayer?.let { it.playbackParams = it.playbackParams.setSpeed(previewSpeed) }
            status.text = "Vista previa a " + "%.2f".format(previewSpeed) + "×."
        } catch (_: Exception) { toast("No se pudo aplicar la velocidad.") }
    }

    private fun applyAspectPreview() {
        val frame = previewContainer ?: return
        frame.layoutParams = frame.layoutParams.apply {
            height = when (selectedAspect) {
                "9:16" -> dp(300)
                "16:9" -> dp(170)
                "1:1" -> dp(230)
                else -> dp(260)
            }
        }
        frame.requestLayout()
    }

    private fun applyPreviewTransform() {
        if (!::preview.isInitialized) return
        preview.rotation = previewRotation
        preview.scaleX = if (previewMirrored) -1f else 1f
        preview.scaleY = 1f
    }

    private fun addPipPreview(uri: Uri) {
        val container = previewContainer ?: return
        pipPreview?.let { container.removeView(it) }
        val pip = VideoView(this).apply {
            setBackgroundColor(Color.BLACK); setVideoURI(uri)
            setOnPreparedListener { player -> try { player.setVolume(0f, 0f) } catch (_: Exception) { }; start() }
        }
        container.addView(pip, FrameLayout.LayoutParams(dp(126), dp(84), Gravity.RIGHT or Gravity.TOP).apply {
            setMargins(0, dp(12), dp(12), 0)
        })
        pipPreview = pip; pip.bringToFront(); captionOverlay?.bringToFront()
    }

    private fun showMoreTools() {
        val options = arrayOf("Añadir audio", "Añadir texto", "Relación de aspecto", "Exportar fragmento")
        android.app.AlertDialog.Builder(this).setTitle("Más herramientas")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showToolCenter("Volumen")
                    1 -> showToolCenter("Texto")
                    2 -> showToolCenter("Lienzo")
                    3 -> exportTrim()
                }
            }.show()
    }

    private fun seekPreview(ms: Int) {
        val target = ms.coerceAtLeast(0)
        try { if (::preview.isInitialized) preview.seekTo(target) } catch (_: Exception) { }
        try { musicPlayer?.seekTo(target) } catch (_: Exception) { }
    }

    private fun loadMusicTrack(uri: Uri, startWhenReady: Boolean) {
        try { musicPlayer?.release() } catch (_: Exception) { }
        musicUri = uri
        musicPlayer = MediaPlayer().apply {
            setDataSource(this@MainActivity, uri)
            isLooping = true
            setOnPreparedListener { player ->
                try {
                    player.setVolume(musicVolume / 100f, musicVolume / 100f)
                    player.seekTo(currentPosition().coerceAtLeast(0))
                    if (startWhenReady && ::preview.isInitialized && preview.isPlaying) player.start()
                    status.text = "Pista de audio cargada."
                    saveCurrentProject()
                } catch (_: Exception) { status.text = "No se pudo iniciar la pista de audio." }
            }
            setOnErrorListener { _, _, _ -> status.text = "No se pudo reproducir la pista musical."; true }
            prepareAsync()
        }
    }

    private fun startMusicAt(positionMs: Int) {
        try {
            musicPlayer?.let { player ->
                player.seekTo(positionMs.coerceAtLeast(0))
                if (!player.isPlaying) player.start()
            }
        } catch (_: Exception) { }
    }

    private fun releasePreview() {
        previewPlayer = null
        try { musicPlayer?.pause() } catch (_: Exception) { }
        try { if (::preview.isInitialized) preview.stopPlayback() } catch (_: Exception) { }
    }

    private fun clock(ms: Int): String {
        val seconds = (ms / 1000).coerceAtLeast(0)
        return "%02d:%02d".format(seconds / 60, seconds % 60)
    }

    private fun refreshRange() {
        if (::range.isInitialized) range.text =
            "Fragmento: ${clock(trimStartMs)} – ${clock(trimEndMs)}"
    }

    private var activeExportTransformer: androidx.media3.transformer.Transformer? = null

    @OptIn(androidx.media3.common.util.UnstableApi::class)
    private fun exportTrim() {
        val input = sourceUri ?: return
        if (trimEndMs <= trimStartMs) {
            status.text = "El final debe estar después del inicio."
            return
        }
        export.isEnabled = false
        status.text = "Renderizando MP4 con tus ajustes…"
        val output = File(cacheDir, "vexora_render_${System.currentTimeMillis()}.mp4")
        try {
            activeExportTransformer = VexoraExportEngine(this).export(
                source = input,
                destination = output,
                startMs = trimStartMs,
                endMs = trimEndMs,
                brightness = brightnessLevel,
                rotation = previewRotation,
                mirrored = previewMirrored,
                caption = captionOverlay?.text?.toString().orEmpty(),
                muted = previewMuted || volumeLevel <= 0
            ) { result ->
                runOnUiThread {
                    activeExportTransformer = null
                    result.onSuccess { rendered ->
                        try {
                            saveVideo(rendered)
                            status.text = "Video renderizado y guardado en Movies/VEXORA."
                        } catch (error: Exception) {
                            status.text = "El render terminó, pero no se pudo guardar: ${error.message ?: "error"}"
                        } finally {
                            rendered.delete()
                            export.isEnabled = true
                        }
                    }.onFailure { error ->
                        output.delete()
                        status.text = "Falló el render: ${error.message ?: "formato no compatible"}"
                        export.isEnabled = true
                    }
                }
            }
        } catch (error: Exception) {
            output.delete()
            status.text = "No se pudo iniciar el render: ${error.message ?: "error"}"
            export.isEnabled = true
        }
    }

    private fun exportSplitClips() {
        val input = sourceUri ?: return
        val cuts = splitPointsMs.filter { it > trimStartMs && it < trimEndMs }.distinct().sorted()
        val boundaries = listOf(trimStartMs) + cuts + listOf(trimEndMs)
        if (boundaries.size < 3) {
            toast("Añade al menos un punto de división dentro del fragmento seleccionado.")
            return
        }
        export.isEnabled = false
        status.text = "Exportando " + (boundaries.size - 1) + " clips separados…"
        worker.execute {
            var completed = 0
            var temp: File? = null
            try {
                for (index in 0 until boundaries.lastIndex) {
                    val start = boundaries[index].toLong() * 1000L
                    val end = boundaries[index + 1].toLong() * 1000L
                    if (end <= start) continue
                    val outputFile = File(cacheDir, "vexora_split_${System.currentTimeMillis()}_${index}.mp4")
                    temp = outputFile
                    remuxClip(input, outputFile, start, end)
                    saveVideo(outputFile, "VEXORA_Parte_${index + 1}_${System.currentTimeMillis()}.mp4")
                    outputFile.delete()
                    temp = null
                    completed++
                }
                runOnUiThread {
                    status.text = "Se guardaron " + completed + " clips en Movies/VEXORA."
                    export.isEnabled = true
                }
            } catch (error: Exception) {
                runOnUiThread {
                    status.text = "Se guardaron " + completed + " clips; falló el siguiente: " + (error.message ?: "error de exportación")
                    export.isEnabled = true
                }
            } finally { temp?.delete() }
        }
    }

    private fun remuxClip(uri: Uri, file: File, startUs: Long, endUs: Long) {
        val extractor = MediaExtractor()
        var muxer: MediaMuxer? = null
        try {
            extractor.setDataSource(this, uri, null)
            val tracks = HashMap<Int, Int>()
            val metadata = MediaMetadataRetriever()
            var rotation = 0
            try {
                metadata.setDataSource(this, uri)
                rotation = metadata.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
            } finally { metadata.release() }
            muxer = MediaMuxer(file.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val outputRotation = ((rotation + previewRotation.toInt()) % 360 + 360) % 360
            if (outputRotation != 0) muxer.setOrientationHint(outputRotation)
            for (index in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(index)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("video/") || (mime.startsWith("audio/") && volumeLevel > 0)) {
                    tracks[index] = muxer.addTrack(format)
                }
            }
            check(tracks.isNotEmpty()) { "No se encontraron pistas compatibles." }
            tracks.keys.forEach { extractor.selectTrack(it) }
            extractor.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
            val outputBaseUs = extractor.sampleTime.takeIf { it >= 0L } ?: startUs
            muxer.start()
            val buffer = java.nio.ByteBuffer.allocate(4 * 1024 * 1024)
            val info = android.media.MediaCodec.BufferInfo()
            while (true) {
                buffer.clear()
                val track = extractor.sampleTrackIndex
                if (track < 0) break
                val time = extractor.sampleTime
                if (time > endUs) break
                if (tracks.containsKey(track)) {
                    val size = extractor.readSampleData(buffer, 0)
                    if (size < 0) break
                    if (time >= outputBaseUs) {
                        info.set(0, size, time - outputBaseUs, extractor.sampleFlags)
                        muxer.writeSampleData(tracks[track]!!, buffer, info)
                    }
                }
                if (!extractor.advance()) break
            }
            muxer.stop()
        } finally {
            try { muxer?.release() } catch (_: Exception) { }
            extractor.release()
        }
    }

    private fun saveVideo(file: File, displayName: String? = null) {
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, displayName ?: "VEXORA_${System.currentTimeMillis()}.mp4")
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= 29) {
                put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/VEXORA")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
        }
        val collection = if (Build.VERSION.SDK_INT >= 29)
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        else MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val destination = contentResolver.insert(collection, values)
            ?: error("No se pudo crear el archivo en la galería.")
        try {
            contentResolver.openOutputStream(destination)?.use { output ->
                FileInputStream(file).use { it.copyTo(output) }
            } ?: error("No se pudo escribir el video.")
            if (Build.VERSION.SDK_INT >= 29) {
                contentResolver.update(destination, ContentValues().apply {
                    put(MediaStore.Video.Media.IS_PENDING, 0)
                }, null, null)
            }
        } catch (e: Exception) {
            contentResolver.delete(destination, null, null)
            throw e
        }
    }
}