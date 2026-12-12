package com.vexora.editor

import android.content.Context
import android.graphics.Color
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.net.Uri
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Brightness
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.effect.StaticOverlaySettings
import androidx.media3.effect.TextOverlay
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Composition
import androidx.media3.transformer.Transformer
import java.io.File

/**
 * Renders the edits supported by Media3 into a new MP4 file.
 * The source file is never modified.
 */
@UnstableApi
class VexoraExportEngine(context: Context) {
    private val appContext = context.applicationContext

    fun export(
        source: Uri,
        destination: File,
        startMs: Int,
        endMs: Int,
        brightness: Int,
        rotation: Float,
        mirrored: Boolean,
        caption: String,
        muted: Boolean,
        onCompleted: (Result<File>) -> Unit
    ): Transformer {
        val clipping = MediaItem.ClippingConfiguration.Builder()
            .setStartPositionMs(startMs.toLong())
            .setEndPositionMs(endMs.toLong())
            .build()
        val mediaItem = MediaItem.Builder()
            .setUri(source)
            .setClippingConfiguration(clipping)
            .build()

        val videoEffects = mutableListOf<Effect>()
        if (brightness != 0) {
            videoEffects.add(Brightness((brightness / 50f).coerceIn(-1f, 1f)))
        }
        if (rotation % 360f != 0f || mirrored) {
            videoEffects.add(
                ScaleAndRotateTransformation.Builder()
                    .setRotationDegrees(((rotation % 360f) + 360f) % 360f)
                    .setScale(if (mirrored) -1f else 1f, 1f)
                    .build()
            )
        }
        if (caption.isNotBlank()) {
            val text = SpannableString(caption.trim()).apply {
                setSpan(
                    ForegroundColorSpan(Color.WHITE),
                    0,
                    length,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            val settings = StaticOverlaySettings.Builder()
                .setOverlayFrameAnchor(0f, -0.82f)
                .setBackgroundFrameAnchor(0f, -0.82f)
                .build()
            videoEffects.add(OverlayEffect(listOf(TextOverlay.createStaticTextOverlay(text, settings))))
        }

        val editedItem = EditedMediaItem.Builder(mediaItem)
            .setEffects(Effects(emptyList(), videoEffects))
            .setRemoveAudio(muted)
            .build()

        val transformer = Transformer.Builder(appContext)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    onCompleted(Result.success(destination))
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    onCompleted(Result.failure(exportException))
                }
            })
            .build()

        transformer.start(editedItem, destination.absolutePath)
        return transformer
    }
}
