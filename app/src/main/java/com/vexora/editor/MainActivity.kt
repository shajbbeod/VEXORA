package com.vexora.editor

import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.FrameLayout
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
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.VideoView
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
    private lateinit var status: TextView
    private lateinit var position: TextView
    private lateinit var range: TextView
    private lateinit var timeline: SeekBar
    private lateinit var export: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHome()
    }

    override fun onDestroy() {
        worker.shutdown()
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
        val root = column()
        root.addView(label("VEXORA", 34f, accent))
        root.addView(label("PROFESSIONAL VIDEO EDITOR", 12f))
        root.addView(label("Crea. Edita. Comparte.", 21f).apply {
            setPadding(0, 34, 0, 24)
        })
        root.addView(action("＋ Nuevo proyecto") { pickVideo() })
        root.addView(label("Importa un video para comenzar.", 14f, Color.LTGRAY).apply {
            setPadding(0, 28, 0, 0)
        })
        setContentView(root)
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
        val root = column().apply {
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }

        val workspace = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
        }

        val left = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, -1, 2.2f)
        }
        left.addView(label("VEXORA  /  EDITOR", 21f, accent))
        left.addView(label("Vista previa", 12f, Color.LTGRAY))
        val previewFrame = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        preview = VideoView(this).apply {
            setBackgroundColor(Color.BLACK)
            setOnErrorListener { _, what, extra ->
                status.text = "No se pudo reproducir este formato ($what/$extra)."
                true
            }
        }
        previewFrame.addView(preview, FrameLayout.LayoutParams(-1, -1, Gravity.CENTER))
        left.addView(previewFrame, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            setMargins(0, dp(5), dp(8), dp(5))
        })

        val right = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(5), dp(2), dp(2))
            layoutParams = LinearLayout.LayoutParams(0, -1, 1f)
            background = GradientDrawable().apply {
                setColor(Color.rgb(24, 25, 38))
                cornerRadius = dp(12).toFloat()
            }
        }
        right.addView(label("PROPIEDADES DEL CLIP", 15f, accent))
        status = label("Video cargado. Marca el inicio y el final.", 12f, Color.LTGRAY)
        right.addView(status)
        position = label("00:00 / 00:00", 12f, Color.LTGRAY)
        right.addView(position)

        val playback = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        playback.addView(action("▶") { preview.start() }, LinearLayout.LayoutParams(0, dp(44), 1f).apply {
            setMargins(0, dp(5), dp(4), dp(5))
        })
        playback.addView(action("Ⅱ") { preview.pause() }, LinearLayout.LayoutParams(0, dp(44), 1f).apply {
            setMargins(dp(4), dp(5), 0, dp(5))
        })
        right.addView(playback)

        range = label("", 12f, accent)
        right.addView(range)
        right.addView(action("Marcar inicio") {
            trimStartMs = preview.currentPosition.coerceIn(0, trimEndMs)
            refreshRange()
        }, LinearLayout.LayoutParams(-1, dp(42)).apply { setMargins(0, dp(4), 0, dp(4)) })
        right.addView(action("Marcar final") {
            trimEndMs = preview.currentPosition.coerceIn(trimStartMs, durationMs)
            refreshRange()
        }, LinearLayout.LayoutParams(-1, dp(42)).apply { setMargins(0, dp(4), 0, dp(4)) })
        export = action("Exportar MP4") { exportTrim() }
        right.addView(export, LinearLayout.LayoutParams(-1, dp(48)).apply {
            setMargins(0, dp(8), 0, dp(5))
        })
        right.addView(action("＋ Añadir clip") { pickVideo() },
            LinearLayout.LayoutParams(-1, dp(42)).apply { setMargins(0, dp(4), 0, dp(4)) })
        right.addView(action("← Inicio") { preview.stopPlayback(); showHome() },
            LinearLayout.LayoutParams(-1, dp(42)).apply { setMargins(0, dp(4), 0, dp(4)) })

        workspace.addView(left)
        workspace.addView(right)
        root.addView(workspace)

        val timelinePanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(5), dp(4), 0)
        }
        timelinePanel.addView(label("LÍNEA DE TIEMPO  ·  VIDEO", 12f, accent))
        timeline = SeekBar(this).apply {
            max = 1
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onStartTrackingTouch(bar: SeekBar?) { seeking = true }
                override fun onStopTrackingTouch(bar: SeekBar?) {
                    seeking = false
                    preview.seekTo(progress)
                }
                override fun onProgressChanged(bar: SeekBar?, value: Int, fromUser: Boolean) {
                    if (fromUser) position.text = "${clock(value)} / ${clock(durationMs)}"
                }
            })
        }
        timelinePanel.addView(timeline)
        timelinePanel.addView(label("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━", 13f, Color.LTGRAY))
        root.addView(timelinePanel, LinearLayout.LayoutParams(-1, dp(88)))
        setContentView(root)

        preview.setVideoURI(uri)
        preview.setOnPreparedListener { player ->
            durationMs = player.duration.coerceAtLeast(1)
            trimStartMs = 0
            trimEndMs = durationMs
            timeline.max = durationMs
            refreshRange()
            preview.start()
        }

        timeline.post(object : Runnable {
            override fun run() {
                if (sourceUri == uri && !seeking) {
                    val current = preview.currentPosition.coerceAtLeast(0)
                    timeline.progress = current.coerceAtMost(timeline.max)
                    position.text = "${clock(current)} / ${clock(durationMs)}"
                    timeline.postDelayed(this, 250)
                }
            }
        })
    }

    private fun clock(ms: Int): String {
        val seconds = (ms / 1000).coerceAtLeast(0)
        return "%02d:%02d".format(seconds / 60, seconds % 60)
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
