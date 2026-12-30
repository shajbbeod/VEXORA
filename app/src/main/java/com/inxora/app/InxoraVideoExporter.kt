package com.inxora.app

import android.content.ContentValues
import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Spannable
import android.text.SpannableString
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.text.style.TypefaceSpan
import androidx.media3.common.MediaItem
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.Presentation
import androidx.media3.effect.StaticOverlaySettings
import androidx.media3.effect.TextOverlay
import androidx.media3.effect.TextureOverlay
import androidx.media3.common.util.UnstableApi
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import com.google.common.collect.ImmutableList
import java.io.File
import java.io.FileInputStream

internal data class ExportTextLayer(
    val text: String,
    val font: String,
    val color: Int,
    val sizePx: Int,
    val rotation: Float,
    val x: Float,
    val y: Float,
    val startMs: Long,
    val endMs: Long,
    val animation: String
)

@UnstableApi
internal class InxoraVideoExporter(
    private val context: Context,
    private val input: Uri,
    private val layers: List<ExportTextLayer>,
    private val aspect: String,
    private val resolution: String,
    private val onProgress: (Int) -> Unit,
    private val onComplete: (Uri) -> Unit,
    private val onError: (String) -> Unit
) {
    private var transformer: Transformer? = null
    private var outputFile: File? = null
    private var finished = false

    fun start() {
        try {
            val cacheOutput = File(context.cacheDir, "inxora_export_${System.currentTimeMillis()}.mp4")
            outputFile = cacheOutput
            val overlays = ImmutableList.builder<TextureOverlay>()
            layers.forEach { layer -> overlays.add(TimedTextOverlay(layer)) }

            val videoEffects = mutableListOf<androidx.media3.common.Effect>()
            if (aspect != "Original") {
                val ratio = when (aspect) {
                    "16:9" -> 16f / 9f
                    "9:16" -> 9f / 16f
                    "1:1" -> 1f
                    else -> 0f
                }
                if (ratio > 0f) {
                    videoEffects.add(Presentation.createForAspectRatio(ratio, Presentation.LAYOUT_SCALE_TO_FIT))
                }
            }
            when (resolution) {
                "720p" -> videoEffects.add(Presentation.createForHeight(720))
                "1080p" -> videoEffects.add(Presentation.createForHeight(1080))
            }
            if (layers.isNotEmpty()) videoEffects.add(OverlayEffect(overlays.build()))

            val edited = EditedMediaItem.Builder(MediaItem.fromUri(input))
                .setEffects(Effects(emptyList(), videoEffects))
                .build()

            val listener = object : Transformer.Listener {
                override fun onCompleted(composition: androidx.media3.transformer.Composition, exportResult: ExportResult) {
                    if (finished) return
                    finished = true
                    publishToGallery(cacheOutput)
                }

                override fun onError(
                    composition: androidx.media3.transformer.Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    if (finished) return
                    finished = true
                    cacheOutput.delete()
                    onError(exportException.message ?: "No se pudo exportar el vídeo.")
                }
            }
            transformer = Transformer.Builder(context).addListener(listener).build()
            transformer!!.start(edited, cacheOutput.absolutePath)
        } catch (error: Exception) {
            finished = true
            outputFile?.delete()
            onError(error.message ?: "No se pudo iniciar la exportación.")
        }
    }

    fun updateProgress(): Boolean {
        val active = transformer ?: return false
        return try {
            val holder = ProgressHolder()
            if (active.getProgress(holder) == Transformer.PROGRESS_STATE_AVAILABLE) {
                onProgress(holder.progress.coerceIn(0, 100))
            }
            !finished
        } catch (_: Exception) { !finished }
    }

    fun cancel() {
        if (finished) return
        finished = true
        runCatching { transformer?.cancel() }
        outputFile?.delete()
        onError("Exportación cancelada.")
    }

    private fun publishToGallery(file: File) {
        try {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, "INXORA_${System.currentTimeMillis()}.mp4")
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/INXORA")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("No se pudo crear el vídeo en la galería.")
            try {
                resolver.openOutputStream(uri)?.use { output ->
                    FileInputStream(file).use { inputStream -> inputStream.copyTo(output) }
                } ?: error("No se pudo guardar el vídeo en la galería.")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val ready = ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) }
                    resolver.update(uri, ready, null, null)
                }
                file.delete()
                onProgress(100)
                onComplete(uri)
            } catch (error: Exception) {
                resolver.delete(uri, null, null)
                throw error
            }
        } catch (error: Exception) {
            file.delete()
            onError(error.message ?: "El vídeo se exportó, pero no se pudo guardar en la galería.")
        }
    }
}

@UnstableApi
private class TimedTextOverlay(private val layer: ExportTextLayer) : TextOverlay() {
    override fun getText(presentationTimeUs: Long): SpannableString {
        val ms = presentationTimeUs / 1000L
        if (ms < layer.startMs || ms > layer.endMs) return SpannableString("")
        val elapsed = (ms - layer.startMs).coerceAtLeast(0L)
        val visibleText = when (layer.animation) {
            "Máquina de escribir" -> {
                val count = ((elapsed / 70L).toInt()).coerceIn(0, layer.text.length)
                layer.text.take(count)
            }
            else -> layer.text
        }
        return SpannableString(visibleText).apply {
            if (isNotEmpty()) {
                setSpan(ForegroundColorSpan(layer.color), 0, length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                setSpan(AbsoluteSizeSpan(layer.sizePx, true), 0, length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                setSpan(StyleSpan(Typeface.BOLD), 0, length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                val family = when (layer.font) {
                    "Serif", "Playfair Display", "Merriweather", "Lora" -> "serif"
                    "Oswald" -> "sans-serif-condensed"
                    "Anton", "Archivo Black", "Montserrat", "Poppins" -> "sans-serif"
                    "Lobster", "Pacifico", "Dancing Script" -> "cursive"
                    else -> "sans-serif"
                }
                setSpan(TypefaceSpan(family), 0, length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
    }

    override fun getOverlaySettings(presentationTimeUs: Long): androidx.media3.common.OverlaySettings {
        val ms = presentationTimeUs / 1000L
        val elapsed = (ms - layer.startMs).coerceAtLeast(0L)
        val duration = (layer.endMs - layer.startMs).coerceAtLeast(1L)
        val progress = (elapsed.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
        val alpha = when (layer.animation) {
            "Aparecer" -> progress
            else -> 1f
        }
        val scale = when (layer.animation) {
            "Zoom" -> 0.75f + 0.25f * progress
            else -> 1f
        }
        val slide = if (layer.animation == "Deslizar") (1f - progress) * 0.35f else 0f
        return StaticOverlaySettings.Builder()
            .setBackgroundFrameAnchor(
                (layer.x + slide).coerceIn(-1f, 1f),
                layer.y.coerceIn(-1f, 1f)
            )
            .setRotationDegrees(layer.rotation)
            .setScale(scale, scale)
            .setAlphaScale(alpha)
            .build()
    }
}
