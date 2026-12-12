package com.vexora.editor

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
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
    private val trimHistory = ArrayList<Pair<Int, Int>>()
    private val trimRedoHistory = ArrayList<Pair<Int, Int>>()
    private var seeking = false
    private lateinit var preview: VideoView
    private lateinit var filmstrip: LinearLayout
    private lateinit var filmstripScroll: HorizontalScrollView
    private var scrubbingFilmstrip = false
    private var nextThumbnailMarkIsStart = true
    private val filmstripThumbs = ArrayList<ImageView>()
    private var syncingFilmstrip = false
    private val thumbnailWorker = Executors.newSingleThreadExecutor()
    private lateinit var status: TextView
    private lateinit var position: TextView
    private lateinit var range: TextView
    private lateinit var timeline: SeekBar
    private lateinit var export: TextView
    private var waitingForStoragePermission = false
    private var projectHistory = EditorHistory()
    private var selectedClipId: String? = null
    private var nextClipNumber = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    override fun onDestroy() {
        worker.shutdown()
        thumbnailWorker.shutdown()
        releasePreview()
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
        header.addView(action("♛ PRO") { toast("VEXORA PRO: próximamente") })
        header.addView(action("⚙") { toast("Ajustes: próximamente") },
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
                        if (index == 0 || index == 9) pickVideo()
                        else toast("Abre un proyecto para usar esta herramienta.")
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
        projectsTitle.addView(label("Ver todos  ›", 14f, Color.WHITE))
        page.addView(projectsTitle)

        val projectStrip = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val projectNames = listOf("Proyecto nuevo", "Video de playa", "Ciudad", "Mi edición")
        val projectColors = intArrayOf(
            Color.rgb(45, 30, 90), Color.rgb(10, 105, 130),
            Color.rgb(160, 80, 50), Color.rgb(35, 45, 110)
        )
        projectNames.forEachIndexed { index, name ->
            val card = TextView(this).apply {
                text = "▶\n$name\n00:00"
                textSize = 13f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                background = GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    intArrayOf(projectColors[index], Color.rgb(18, 18, 30))
                ).apply {
                    cornerRadius = dp(12).toFloat()
                    setStroke(dp(1), Color.rgb(65, 60, 85))
                }
                setOnClickListener { pickVideo() }
            }
            projectStrip.addView(card, LinearLayout.LayoutParams(dp(132), dp(90)).apply {
                setMargins(0, 0, dp(8), 0)
            })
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
                    if (index == 2) toast("Tus proyectos aparecerán aquí.")
                    else if (index != 0) toast("$title: próximamente")
                }
            }
            nav.addView(item, LinearLayout.LayoutParams(0, dp(48), 1f))
        }
        root.addView(nav)
        setContentView(root)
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
        if (requestCode == 100 && resultCode == RESULT_OK) data?.data?.let { uri ->
            try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            catch (_: Exception) { }
            sourceUri = uri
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
        top.addView(action("‹") { releasePreview(); showHome() }, LinearLayout.LayoutParams(dp(42), dp(42)))
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        brand.addView(label("VEXORA", 19f, Color.WHITE).apply { setTypeface(null, android.graphics.Typeface.BOLD) })
        brand.addView(label("Professional Video Editor", 9f, Color.LTGRAY))
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f).apply { setMargins(dp(7), 0, 0, 0) })
        top.addView(action("1080P⌄") { toast("Resolución: próximamente configurable.") },
            LinearLayout.LayoutParams(dp(82), dp(40)).apply { setMargins(dp(3), 0, dp(3), 0) })
        top.addView(action("▣") { toast("Proyecto guardado en esta sesión.") },
            LinearLayout.LayoutParams(dp(42), dp(40)).apply { setMargins(dp(3), 0, dp(3), 0) })
        export = action("⇧ Exportar") { exportTrim() }
        top.addView(export, LinearLayout.LayoutParams(dp(92), dp(40)))
        root.addView(top)

        // Controles compactos de historial, fuera del área de vista previa.
        val historyBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(2), dp(4), dp(2))
        }
        historyBar.addView(label("HISTORIAL", 9f, Color.LTGRAY), LinearLayout.LayoutParams(0, dp(30), 1f))
        historyBar.addView(action("↶") { undoTrim() }, LinearLayout.LayoutParams(dp(38), dp(30)).apply { setMargins(dp(3), 0, dp(3), 0) })
        historyBar.addView(action("↷") { redoTrim() }, LinearLayout.LayoutParams(dp(38), dp(30)).apply { setMargins(dp(3), 0, 0, 0) })
        root.addView(historyBar)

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
        playback.addView(action("▶") { try { preview.start() } catch (_: Exception) { } },
            LinearLayout.LayoutParams(dp(48), dp(36)).apply { setMargins(dp(3), 0, dp(3), 0) })
        playback.addView(action("Ⅱ") { try { preview.pause() } catch (_: Exception) { } },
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

        val clipControls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(7), dp(6), dp(7), dp(6))
            background = GradientDrawable().apply {
                setColor(Color.rgb(19, 18, 29))
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), Color.rgb(62, 42, 91))
            }
        }
        clipControls.addView(label("CLIPS DEL PROYECTO", 10f, accent))
        val clipList = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        clipControls.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(clipList)
        })
        fun refreshClipList() {
            clipList.removeAllViews()
            if (projectHistory.current.clips.isEmpty()) {
                clipList.addView(label("Sin clips", 11f, Color.LTGRAY))
                return
            }
            projectHistory.current.clips.sortedBy { it.order }.forEach { clip ->
                val selected = clip.id == selectedClipId
                clipList.addView(action("${if (selected) "● " else ""}Clip ${clip.order + 1} · ${clock(clip.durationMs.toInt())}") {
                    selectedClipId = clip.id
                    seekPreview(clip.sourceStartMs.toInt())
                    refreshClipList()
                }.apply {
                    background = GradientDrawable().apply {
                        setColor(if (selected) Color.rgb(92, 48, 155) else Color.rgb(43, 40, 55))
                        cornerRadius = dp(8).toFloat()
                    }
                }, LinearLayout.LayoutParams(-2, dp(38)).apply { setMargins(0, 0, dp(5), 0) })
            }
        }
        val clipActions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        clipActions.addView(action("✂ Dividir aquí") {
            val clip = projectHistory.current.clips.firstOrNull { it.id == selectedClipId }
            if (clip == null) toast("Selecciona un clip.")
            else {
                val splitAt = currentPosition().toLong() - clip.sourceStartMs
                try {
                    val rightId = "clip_${nextClipNumber++}"
                    projectHistory.apply { it.splitClip(clip.id, splitAt, rightId) }
                    selectedClipId = rightId
                    refreshClipList()
                    toast("Clip dividido en dos segmentos.")
                } catch (error: IllegalArgumentException) {
                    toast(error.message ?: "Coloca el cursor dentro del clip.")
                }
            }
        }, LinearLayout.LayoutParams(0, dp(38), 1f).apply { setMargins(0, 0, dp(4), 0) })
        clipActions.addView(action("Eliminar") {
            val id = selectedClipId
            if (id == null) toast("Selecciona un clip.")
            else if (projectHistory.current.clips.size <= 1) toast("El proyecto debe conservar al menos un clip.")
            else {
                projectHistory.apply { it.removeClip(id) }
                selectedClipId = projectHistory.current.clips.minByOrNull { it.order }?.id
                refreshClipList()
                toast("Clip eliminado del montaje.")
            }
        }, LinearLayout.LayoutParams(0, dp(38), 1f))
        clipControls.addView(clipActions)
        val reorderActions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        reorderActions.addView(action("← Mover") {
            val id = selectedClipId
            val clips = projectHistory.current.clips.sortedBy { it.order }
            val index = clips.indexOfFirst { it.id == id }
            if (index > 0) {
                projectHistory.apply { it.moveClip(id!!, index - 1) }
                refreshClipList()
            } else toast("Este clip ya está al principio.")
        }, LinearLayout.LayoutParams(0, dp(34), 1f).apply { setMargins(0, dp(4), dp(4), 0) })
        reorderActions.addView(action("Mover →") {
            val id = selectedClipId
            val clips = projectHistory.current.clips.sortedBy { it.order }
            val index = clips.indexOfFirst { it.id == id }
            if (index >= 0 && index < clips.lastIndex) {
                projectHistory.apply { it.moveClip(id!!, index + 1) }
                refreshClipList()
            } else toast("Este clip ya está al final.")
        }, LinearLayout.LayoutParams(0, dp(34), 1f).apply { setMargins(dp(4), dp(4), 0, 0) })
        clipControls.addView(reorderActions)
        val clipHistoryActions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        clipHistoryActions.addView(action("↶ Deshacer clip") {
            if (projectHistory.undo()) {
                if (projectHistory.current.clips.none { it.id == selectedClipId }) {
                    selectedClipId = projectHistory.current.clips.minByOrNull { it.order }?.id
                }
                refreshClipList()
                toast("Edición de clips deshecha.")
            } else toast("No hay ediciones de clips para deshacer.")
        }, LinearLayout.LayoutParams(0, dp(34), 1f).apply { setMargins(0, dp(4), dp(4), 0) })
        clipHistoryActions.addView(action("↷ Rehacer clip") {
            if (projectHistory.redo()) {
                if (projectHistory.current.clips.none { it.id == selectedClipId }) {
                    selectedClipId = projectHistory.current.clips.minByOrNull { it.order }?.id
                }
                refreshClipList()
                toast("Edición de clips restaurada.")
            } else toast("No hay ediciones de clips para rehacer.")
        }, LinearLayout.LayoutParams(0, dp(34), 1f).apply { setMargins(dp(4), dp(4), 0, 0) })
        clipControls.addView(clipHistoryActions)
        root.addView(clipControls, LinearLayout.LayoutParams(-1, -2).apply {
            setMargins(0, dp(4), 0, dp(5))
        })

        range = label("Fragmento: 00:00 – 00:00", 11f, accent)
        root.addView(range)
        val trimActions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        trimActions.addView(action("Marcar inicio") {
            recordTrimHistory()
            trimStartMs = currentPosition().coerceIn(0, trimEndMs); refreshRange()
        }, LinearLayout.LayoutParams(0, dp(39), 1f).apply { setMargins(0, 0, dp(4), 0) })
        trimActions.addView(action("Marcar final") {
            recordTrimHistory()
            trimEndMs = currentPosition().coerceIn(trimStartMs, durationMs); refreshRange()
        }, LinearLayout.LayoutParams(0, dp(39), 1f).apply { setMargins(dp(4), 0, 0, 0) })
        root.addView(trimActions)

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
                    when (index) {
                        0 -> toast("Editar clip seleccionado.")
                        1 -> toast("Divide el clip desde el panel Clips del proyecto.")
                        2 -> toast("Usa Marcar inicio y Marcar final para recortar.")
                        3 -> toast("Velocidad: función en desarrollo.")
                        4 -> toast("Volumen: función en desarrollo.")
                        5 -> toast("Animación: función en desarrollo.")
                        6 -> toast("Filtros: función en desarrollo.")
                        7 -> toast("Ajustes: función en desarrollo.")
                        8 -> toast("Elimina el clip desde el panel Clips del proyecto.")
                        9 -> toast("Invertir vídeo: función en desarrollo.")
                        10 -> toast("PIP: función en desarrollo.")
                        else -> toast("Más herramientas próximamente.")
                    }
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
                durationMs = mp.duration.coerceAtLeast(1)
                trimStartMs = 0
                trimEndMs = durationMs
                nextThumbnailMarkIsStart = true
                trimHistory.clear()
                trimRedoHistory.clear()
                projectHistory = EditorHistory()
                val initialClipId = "clip_0"
                projectHistory.apply {
                    it.addClip(EditorClip(initialClipId, uri.toString(), 0L, durationMs.toLong(), 0))
                }
                selectedClipId = initialClipId
                nextClipNumber = 1
                refreshClipList()
                timeline.max = durationMs
                refreshRange()
                position.text = "00:00 / ${clock(durationMs)}"
                status.text = "Vídeo listo"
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
                filmstripThumbs.clear()
                if (bitmaps.isEmpty()) {
                    filmstrip.addView(label("Clip de vídeo", 11f, Color.WHITE))
                } else {
                    bitmaps.forEachIndexed { index, bitmap ->
                        val thumb = ImageView(this).apply {
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            setImageBitmap(bitmap)
                            isClickable = true
                            isFocusable = true
                            setOnClickListener { markTrimFromThumbnail(index) }
                        }
                        filmstripThumbs.add(thumb)
                        filmstrip.addView(thumb, LinearLayout.LayoutParams(dp(62), dp(54)).apply {
                            setMargins(dp(1), 0, dp(1), 0)
                        })
                    }
                    refreshFilmstripMarkers()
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

    private fun markTrimFromThumbnail(index: Int) {
        if (filmstripThumbs.isEmpty() || durationMs <= 0) return
        val tappedTime = if (filmstripThumbs.size == 1) 0
            else (durationMs.toLong() * index / (filmstripThumbs.size - 1)).toInt()

        recordTrimHistory()
        if (nextThumbnailMarkIsStart) {
            trimStartMs = tappedTime.coerceIn(0, (durationMs - 1).coerceAtLeast(0))
            if (trimEndMs <= trimStartMs) trimEndMs = durationMs
            nextThumbnailMarkIsStart = false
            toast("Principio marcado: ${clock(trimStartMs)}. Toca otra miniatura para marcar el final.")
        } else {
            val selectedEnd = tappedTime.coerceIn(1, durationMs)
            if (selectedEnd > trimStartMs) {
                trimEndMs = selectedEnd
            } else {
                val previousStart = trimStartMs
                trimStartMs = selectedEnd.coerceAtMost((durationMs - 1).coerceAtLeast(0))
                trimEndMs = previousStart.coerceAtLeast(trimStartMs + 1)
            }
            nextThumbnailMarkIsStart = true
            toast("Fragmento marcado: ${clock(trimStartMs)} – ${clock(trimEndMs)}")
        }
        refreshRange()
        refreshFilmstripMarkers()
        seekPreview(tappedTime)
        if (::timeline.isInitialized) timeline.progress = tappedTime.coerceIn(0, timeline.max)
        if (::position.isInitialized) position.text = "${clock(tappedTime)} / ${clock(durationMs)}"
        try { if (::preview.isInitialized) preview.pause() } catch (_: Exception) { }
    }

    private fun refreshFilmstripMarkers() {
        if (filmstripThumbs.isEmpty() || durationMs <= 0) return
        val lastIndex = (filmstripThumbs.size - 1).coerceAtLeast(1)
        filmstripThumbs.forEachIndexed { index, thumb ->
            val time = (durationMs.toLong() * index / lastIndex).toInt()
            val isStart = kotlin.math.abs(time - trimStartMs) <= durationMs / lastIndex / 2
            val isEnd = kotlin.math.abs(time - trimEndMs) <= durationMs / lastIndex / 2
            val stroke = when {
                isStart -> Color.rgb(0, 220, 150)
                isEnd -> Color.rgb(255, 170, 55)
                else -> Color.TRANSPARENT
            }
            thumb.setPadding(dp(2), dp(2), dp(2), dp(2))
            thumb.background = GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                cornerRadius = dp(4).toFloat()
                setStroke(dp(if (isStart || isEnd) 3 else 0), stroke)
            }
        }
    }

    private fun currentPosition(): Int = try { if (::preview.isInitialized) preview.currentPosition else 0 } catch (_: Exception) { 0 }

    private fun seekPreview(ms: Int) {
        try { if (::preview.isInitialized) preview.seekTo(ms.coerceAtLeast(0)) } catch (_: Exception) { }
    }

    private fun releasePreview() {
        try { if (::preview.isInitialized) preview.stopPlayback() } catch (_: Exception) { }
    }

    private fun clock(ms: Int): String {
        val seconds = (ms / 1000).coerceAtLeast(0)
        return "%02d:%02d".format(seconds / 60, seconds % 60)
    }

    private fun recordTrimHistory() {
        trimHistory.add(trimStartMs to trimEndMs)
        if (trimHistory.size > 50) trimHistory.removeAt(0)
        trimRedoHistory.clear()
    }

    private fun undoTrim() {
        if (trimHistory.isEmpty()) {
            toast("No hay cambios para deshacer.")
            return
        }
        trimRedoHistory.add(trimStartMs to trimEndMs)
        val previous = trimHistory.removeAt(trimHistory.lastIndex)
        trimStartMs = previous.first
        trimEndMs = previous.second
        refreshRange()
        refreshFilmstripMarkers()
        seekPreview(trimStartMs)
        if (::timeline.isInitialized) timeline.progress = trimStartMs.coerceIn(0, timeline.max)
        if (::position.isInitialized) position.text = "${clock(trimStartMs)} / ${clock(durationMs)}"
        toast("Cambio deshecho.")
    }

    private fun redoTrim() {
        if (trimRedoHistory.isEmpty()) {
            toast("No hay cambios para rehacer.")
            return
        }
        trimHistory.add(trimStartMs to trimEndMs)
        val next = trimRedoHistory.removeAt(trimRedoHistory.lastIndex)
        trimStartMs = next.first
        trimEndMs = next.second
        refreshRange()
        refreshFilmstripMarkers()
        seekPreview(trimStartMs)
        if (::timeline.isInitialized) timeline.progress = trimStartMs.coerceIn(0, timeline.max)
        if (::position.isInitialized) position.text = "${clock(trimStartMs)} / ${clock(durationMs)}"
        toast("Cambio restaurado.")
    }

    private fun refreshRange() {
        if (::range.isInitialized) range.text =
            "Fragmento: ${clock(trimStartMs)} – ${clock(trimEndMs)}"
    }

    private fun exportTrim() {
        val input = sourceUri ?: return
        if (trimEndMs <= trimStartMs) {
            status.text = "El final debe estar después del inicio."
            return
        }
        export.isEnabled = false
        status.text = "Exportando… Mantén VEXORA abierto."
        val startUs = trimStartMs * 1000L
        val endUs = trimEndMs * 1000L
        worker.execute {
            var temp: File? = null
            try {
                temp = File(cacheDir, "vexora_${System.currentTimeMillis()}.mp4")
                remuxClip(input, temp, startUs, endUs)
                saveVideo(temp)
                runOnUiThread {
                    status.text = "Exportado en la galería: Movies/VEXORA."
                    export.isEnabled = true
                }
            } catch (error: Exception) {
                runOnUiThread {
                    status.text = "No se pudo exportar: ${error.message ?: "archivo incompatible"}"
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
            if (rotation != 0) muxer.setOrientationHint(rotation)
            for (index in 0 until extractor.trackCount) {
                val format = extractor.getTrackFormat(index)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("video/") || mime.startsWith("audio/")) {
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

    private fun saveVideo(file: File) {
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, "VEXORA_${System.currentTimeMillis()}.mp4")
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