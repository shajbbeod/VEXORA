package com.vexora.editor

import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.effect.SpeedChangeEffect
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import java.io.File
import java.io.FileInputStream
import java.io.OutputStream
import java.util.Locale

@UnstableApi
class MainActivity : AppCompatActivity() {
    private var player: ExoPlayer? = null
    private var sourceUri: Uri? = null
    private var durationMs = 0L
    private var trimStartMs = 0L
    private var trimEndMs = 0L
    private lateinit var playerView: PlayerView
    private lateinit var status: TextView
    private lateinit var startLabel: TextView
    private lateinit var endLabel: TextView
    private lateinit var startBar: SeekBar
    private lateinit var endBar: SeekBar
    private lateinit var exportButton: Button
    private lateinit var speedLabel: TextView
    private var playbackSpeed = 1.0f
    private var rotationDegrees = 0

    private val pickVideo = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) { }
            loadVideo(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildEditor()
        player = ExoPlayer.Builder(this).build().also {
            playerView.player = it
        }
    }

    private fun buildEditor() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(12))
            setBackgroundColor(0xFF09090F.toInt())
        }
        val brand = TextView(this).apply {
            text = "VEXORA"
            textSize = 25f
            setTextColor(0xFFFFFFFF.toInt())
            typeface = android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.BOLD)
        }
        root.addView(brand)
        root.addView(TextView(this).apply {
            text = "Editor de vídeo · Proyecto nuevo"
            textSize = 13f
            setTextColor(0xFF9CA3AF.toInt())
            setPadding(0, 0, 0, dp(12))
        })
        playerView = PlayerView(this).apply {
            useController = true
            setBackgroundColor(0xFF000000.toInt())
        }
        root.addView(playerView, LinearLayout.LayoutParams(-1, 0, 1.0f))
        status = TextView(this).apply {
            text = "Importa un vídeo para comenzar"
            textSize = 13f
            setTextColor(0xFFE5E7EB.toInt())
            setPadding(0, dp(12), 0, dp(8))
        }
        root.addView(status)
        val import = makeButton("＋  Importar vídeo") {
            pickVideo.launch(arrayOf("video/*"))
        }
        root.addView(import, matchWrap())
        startLabel = label("Inicio: 00:00.0")
        root.addView(startLabel)
        startBar = SeekBar(this).apply {
            max = 1000
            isEnabled = false
            progressTintList = android.content.res.ColorStateList.valueOf(0xFF8B5CF6.toInt())
            setOnSeekBarChangeListener(seekListener(true))
        }
        root.addView(startBar, matchWrap())
        endLabel = label("Final: 00:00.0")
        root.addView(endLabel)
        endBar = SeekBar(this).apply {
            max = 1000
            isEnabled = false
            progressTintList = android.content.res.ColorStateList.valueOf(0xFF22D3EE.toInt())
            setOnSeekBarChangeListener(seekListener(false))
        }
        root.addView(endBar, matchWrap())
        speedLabel = label("Velocidad: 1.0x")
        root.addView(speedLabel)
        val speedBar = SeekBar(this).apply {
            max = 150
            progress = 50
            isEnabled = false
            progressTintList = android.content.res.ColorStateList.valueOf(0xFFA78BFA.toInt())
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (!fromUser) return
                    playbackSpeed = 0.5f + progress / 100f
                    speedLabel.text = "Velocidad: ${String.format(Locale.US, "%.2f", playbackSpeed)}x"
                    player?.setPlaybackSpeed(playbackSpeed)
                }
                override fun onStartTrackingTouch(bar: SeekBar?) {}
                override fun onStopTrackingTouch(bar: SeekBar?) {}
            })
        }
        root.addView(speedBar, matchWrap())
        val editTools = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val rotateButton = makeButton("Girar 90°") {
            rotationDegrees = (rotationDegrees + 90) % 360
            status.text = "Rotación de exportación: ${rotationDegrees}°"
        }
        editTools.addView(rotateButton, LinearLayout.LayoutParams(0, dp(50), 1f))
        editTools.addView(makeButton("Velocidad normal") {
            playbackSpeed = 1f
            speedBar.progress = 50
            player?.setPlaybackSpeed(1f)
            speedLabel.text = "Velocidad: 1.00x"
        }, LinearLayout.LayoutParams(0, dp(50), 1f))
        root.addView(editTools)
        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        controls.addView(makeButton("Restablecer") { resetTrim() }, LinearLayout.LayoutParams(0, dp(50), 1f))
        exportButton = makeButton("Exportar MP4") { exportTrimmedVideo() }
        exportButton.isEnabled = false
        controls.addView(exportButton, LinearLayout.LayoutParams(0, dp(50), 1f))
        root.addView(controls)
        setContentView(root)
    }

    private fun seekListener(isStart: Boolean) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
            if (!fromUser || durationMs <= 0) return
            val value = durationMs * progress / 1000L
            if (isStart) {
                trimStartMs = value.coerceAtMost(trimEndMs - 500L)
                startLabel.text = "Inicio: ${formatTime(trimStartMs)}"
            } else {
                trimEndMs = value.coerceAtLeast(trimStartMs + 500L).coerceAtMost(durationMs)
                endLabel.text = "Final: ${formatTime(trimEndMs)}"
            }
            player?.seekTo(if (isStart) trimStartMs else trimEndMs)
        }
        override fun onStartTrackingTouch(bar: SeekBar?) {}
        override fun onStopTrackingTouch(bar: SeekBar?) {}
    }

    private fun loadVideo(uri: Uri) {
        sourceUri = uri
        val retriever = android.media.MediaMetadataRetriever()
        try {
            retriever.setDataSource(this, uri)
            durationMs = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        } catch (e: Exception) {
            status.text = "No se pudo leer el vídeo: ${e.localizedMessage ?: "formato no compatible"}"
            return
        } finally {
            try { retriever.release() } catch (_: Exception) {}
        }
        if (durationMs < 1000L) {
            status.text = "El vídeo no tiene una duración válida."
            return
        }
        trimStartMs = 0L
        trimEndMs = durationMs
        startBar.isEnabled = true
        endBar.isEnabled = true
        startBar.progress = 0
        endBar.progress = 1000
        exportButton.isEnabled = true
        speedBarEnable(true)
        startLabel.text = "Inicio: ${formatTime(trimStartMs)}"
        endLabel.text = "Final: ${formatTime(trimEndMs)}"
        status.text = "Vídeo cargado · ${formatTime(durationMs)} · Ajusta inicio y final"
        player?.setMediaItem(MediaItem.fromUri(uri))
        player?.prepare()
        player?.playWhenReady = true
    }

    private fun speedBarEnable(enabled: Boolean) {\n        speedLabel.isEnabled = enabled\n    }\n\n    private fun resetTrim() {
        if (sourceUri == null) return
        trimStartMs = 0L
        trimEndMs = durationMs
        startBar.progress = 0
        endBar.progress = 1000
        startLabel.text = "Inicio: 00:00.0"
        endLabel.text = "Final: ${formatTime(durationMs)}"
        player?.seekTo(0)
    }

    private fun exportTrimmedVideo() {
        val uri = sourceUri ?: return
        if (trimEndMs - trimStartMs < 500L) {
            Toast.makeText(this, "Selecciona un tramo de al menos medio segundo.", Toast.LENGTH_SHORT).show()
            return
        }
        exportButton.isEnabled = false
        status.text = "Preparando exportación…"
        val output = File(cacheDir, "vexora_export_${System.currentTimeMillis()}.mp4")
        val clipped = MediaItem.Builder().setUri(uri)
            .setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(trimStartMs)
                    .setEndPositionMs(trimEndMs)
                    .build()
            ).build()
        val videoEffects = mutableListOf<androidx.media3.common.Effect>()\n        if (playbackSpeed != 1.0f) videoEffects.add(SpeedChangeEffect(playbackSpeed))\n        if (rotationDegrees != 0) videoEffects.add(ScaleAndRotateTransformation.Builder().setRotationDegrees(rotationDegrees.toFloat()).build())\n        val edited = EditedMediaItem.Builder(clipped).setEffects(Effects(emptyList(), videoEffects)).build()
        val transformer = Transformer.Builder(this)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: androidx.media3.transformer.Composition, exportResult: ExportResult) {
                    runOnUiThread {
                        try {
                            val saved = saveToGallery(output)
                            status.text = "Exportación completada · Guardado en Vídeos"
                            Toast.makeText(this@MainActivity, "Vídeo guardado en la galería", Toast.LENGTH_LONG).show()
                            shareVideo(saved)
                        } catch (e: Exception) {
                            status.text = "Exportado, pero no se pudo guardar: ${e.localizedMessage}"
                        } finally {
                            exportButton.isEnabled = true
                            output.delete()
                        }
                    }
                }
                override fun onError(composition: androidx.media3.transformer.Composition, exportResult: ExportResult, exportException: ExportException) {
                    runOnUiThread {
                        status.text = "Error al exportar: ${exportException.localizedMessage ?: "inténtalo de nuevo"}"
                        exportButton.isEnabled = true
                        output.delete()
                    }
                }
            }).build()
        try {
            transformer.start(edited, output.absolutePath)
        } catch (e: Exception) {
            exportButton.isEnabled = true
            status.text = "No se pudo iniciar la exportación: ${e.localizedMessage}"
            output.delete()
        }
    }

    private fun saveToGallery(file: File): Uri {
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, "VEXORA_${System.currentTimeMillis()}.mp4")
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= 29) put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/VEXORA")
        }
        val resolver = contentResolver
        val collection = if (Build.VERSION.SDK_INT >= 29) MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY) else MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val uri = resolver.insert(collection, values) ?: throw IllegalStateException("No se pudo crear el archivo en la galería")
        try {
            resolver.openOutputStream(uri)?.use { out: OutputStream ->
                FileInputStream(file).use { input -> input.copyTo(out) }
            } ?: throw IllegalStateException("No se pudo escribir el vídeo")
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
        return uri
    }

    private fun shareVideo(uri: Uri) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try { startActivity(Intent.createChooser(intent, "Compartir vídeo")) } catch (_: Exception) {}
    }

    private fun makeButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        isAllCaps = false
        textSize = 14f
        setOnClickListener { action() }
    }

    private fun label(text: String) = TextView(this).apply {
        this.text = text
        textSize = 13f
        setTextColor(0xFFD1D5DB.toInt())
        setPadding(0, dp(5), 0, 0)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun formatTime(ms: Long): String {
        val seconds = ms / 1000.0
        return String.format(Locale.US, "%02d:%04.1f", (seconds / 60).toInt(), seconds % 60)
    }

    override fun onDestroy() {
        playerView.player = null
        player?.release()
        player = null
        super.onDestroy()
    }
}
