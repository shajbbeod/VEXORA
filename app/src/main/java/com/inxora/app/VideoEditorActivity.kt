package com.inxora.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.max

private data class EditorLayer(
    val id: Long, val text: String, val font: String = "Roboto",
    val color: Color = Color.White, val size: Float = 32f,
    val alignment: String = "Centro", val animation: String = "Ninguna",
    val x: Float = 0f, val y: Float = 0f, val rotation: Float = 0f,
    val startMs: Long = 0L, val endMs: Long = Long.MAX_VALUE
)

class VideoEditorActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VideoEditorScreen { finish() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class, UnstableApi::class)
@Composable
private fun VideoEditorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var uri by remember { mutableStateOf<Uri?>(null) }
    var duration by remember { mutableLongStateOf(0L) }
    var position by remember { mutableLongStateOf(0L) }
    var playing by remember { mutableStateOf(false) }
    var fullScreen by remember { mutableStateOf(false) }
    var volume by remember { mutableFloatStateOf(1f) }
    var aspect by remember { mutableStateOf("Original") }
    var resolution by remember { mutableStateOf("1080p") }
    var layers by remember { mutableStateOf(listOf<EditorLayer>()) }
    var selectedId by remember { mutableStateOf<Long?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    var settings by remember { mutableStateOf(false) }
    var exportInfo by remember { mutableStateOf(false) }
    var exportError by remember { mutableStateOf<String?>(null) }
    var exportProgress by remember { mutableIntStateOf(0) }
    var activeExporter by remember { mutableStateOf<InxoraVideoExporter?>(null) }
    var exporting by remember { mutableStateOf(false) }
    val density = androidx.compose.ui.platform.LocalDensity.current

    val player = remember(uri) {
        uri?.let { ExoPlayer.Builder(context).build().apply { setMediaItem(MediaItem.fromUri(it)); prepare() } }
    }
    DisposableEffect(player) { onDispose { player?.release() } }
    LaunchedEffect(player) {
        while (isActive && player != null) {
            position = player.currentPosition.coerceAtLeast(0)
            duration = player.duration.takeIf { it > 0 } ?: duration
            playing = player.isPlaying
            delay(150)
        }
    }
    LaunchedEffect(player, volume) { player?.volume = volume }
    LaunchedEffect(exporting, activeExporter) {
        while (exporting) {
            activeExporter?.updateProgress()
            delay(350)
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { selected ->
        if (selected != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(selected, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            uri = selected
            position = 0L
            duration = 0L
        }
    }
    val chosen = layers.firstOrNull { it.id == selectedId }
    val bg = Color(0xFF090A10)
    val panel = Color(0xFF171923)
    val purple = Color(0xFF8067F5)

    MaterialTheme(colorScheme = darkColorScheme(primary = purple, background = bg, surface = panel)) {
        Column(Modifier.fillMaxSize().background(bg)) {
            if (!fullScreen) Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("‹ Biblioteca", color = Color.White) }
                Text("INXORA", Modifier.weight(1f), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                TextButton(onClick = { settings = !settings }) { Text("Ajustes", color = Color(0xFFB9ACFF)) }
            }
            Box(Modifier.fillMaxWidth().weight(if (fullScreen) 1f else 0.43f).padding(horizontal = 8.dp).clip(RoundedCornerShape(12.dp)).background(Color.Black), contentAlignment = Alignment.Center) {
                if (uri == null) Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Tu vídeo aparecerá aquí", color = Color.White)
                    Button(onClick = { picker.launch(arrayOf("video/*")) }) { Text("＋ Cargar vídeo") }
                } else {
                    AndroidView(factory = { PlayerView(it).apply { this.player = player; useController = false } }, update = { it.player = player }, modifier = Modifier.fillMaxSize())
                    layers.filter { position in it.startMs..it.endMs }.forEach { layer ->
                        val progress = if (layer.endMs > layer.startMs) ((position-layer.startMs).toFloat()/(layer.endMs-layer.startMs)).coerceIn(0f,1f) else 1f
                        Text(
                            layer.text, color = layer.color, fontSize = layer.size.sp, fontWeight = FontWeight.Bold,
                            fontFamily = editorFont(layer.font),
                            modifier = Modifier.align(Alignment.Center).offset(layer.x.dp, layer.y.dp)
                                .graphicsLayer {
                                    rotationZ = layer.rotation
                                    alpha = if (layer.animation == "Aparecer") progress else 1f
                                    val scale = if (layer.animation == "Zoom") .75f + .25f*progress else 1f
                                    scaleX = scale; scaleY = scale
                                }
                                .then(if (selectedId == layer.id) Modifier.border(1.dp, purple, RoundedCornerShape(4.dp)).padding(5.dp) else Modifier)
                                .pointerInput(layer.id) { detectDragGestures { change, drag ->
                                    change.consume()
                                    layers = layers.map { if (it.id == layer.id) it.copy(x=it.x+drag.x/density,y=it.y+drag.y/density) else it }
                                } }.clickable { selectedId = layer.id }
                        )
                    }
                }
                if (fullScreen) TextButton(onClick = { fullScreen = false }, Modifier.align(Alignment.TopEnd)) { Text("Cerrar", color = Color.White) }
            }
            if (!fullScreen) {
                Row(Modifier.fillMaxWidth().padding(horizontal=14.dp, vertical=4.dp), verticalAlignment=Alignment.CenterVertically) {
                    Text(time(position)+" / "+time(duration), color=Color.White, fontSize=13.sp)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick={ if (player?.isPlaying==true) player.pause() else player?.play() }, enabled=player!=null) { Text(if(playing) "Ⅱ" else "▶", color=Color.White, fontSize=24.sp) }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick={fullScreen=true}, enabled=uri!=null) { Text("⛶", color=Color.White, fontSize=22.sp) }
                }
                Slider(value=position.toFloat().coerceIn(0f,max(1f,duration.toFloat())), onValueChange={ player?.seekTo(it.toLong()) }, valueRange=0f..max(1f,duration.toFloat()), enabled=duration>0, modifier=Modifier.padding(horizontal=12.dp).height(22.dp))
                Row(Modifier.fillMaxWidth().padding(horizontal=14.dp), verticalAlignment=Alignment.CenterVertically) {
                    Button(onClick={picker.launch(arrayOf("video/*"))}, shape=RoundedCornerShape(12.dp)) { Text(if(uri==null) "＋ Vídeo" else "Cambiar vídeo") }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick={draft="Nuevo texto";showAdd=true}, enabled=uri!=null) { Text("＋ Agregar texto", color=Color(0xFFB9ACFF)) }
                }
                Text("LÍNEA DE TIEMPO", color=Color(0xFF9B9EAD), fontSize=10.sp, modifier=Modifier.padding(start=16.dp,top=4.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal=12.dp), horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                    layers.forEach { layer ->
                        Surface(color=if(layer.id==selectedId) Color(0xFF4935A0) else panel, shape=RoundedCornerShape(8.dp), modifier=Modifier.clickable { selectedId=layer.id }) {
                            Row(Modifier.padding(8.dp), verticalAlignment=Alignment.CenterVertically) {
                                Text("T "+layer.text, color=Color.White, maxLines=1)
                                TextButton(onClick={layers=layers.map{if(it.id==layer.id)it.copy(startMs=position)else it}}){Text("Inicio")}
                                TextButton(onClick={layers=layers.map{if(it.id==layer.id)it.copy(endMs=position.coerceAtLeast(it.startMs+250))else it}}){Text("Fin")}
                                TextButton(onClick={layers=layers.filterNot{it.id==layer.id};if(selectedId==layer.id)selectedId=null}){Text("×",color=Color(0xFFFF8D9A))}
                            }
                        }
                    }
                }
                if (chosen != null) {
                    Text("EDITAR TEXTO", color=Color(0xFF9B9EAD), fontSize=10.sp, modifier=Modifier.padding(start=16.dp,top=6.dp))
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement=Arrangement.SpaceEvenly) {
                        var fontMenu by remember { mutableStateOf(false) }
                        Box {
                            TextButton(onClick={fontMenu=true}){Text(chosen.font,color=Color.White)}
                            DropdownMenu(expanded=fontMenu,onDismissRequest={fontMenu=false}) {
                                listOf("Roboto","Montserrat","Poppins","Oswald","Anton","Lobster","Pacifico","Serif").forEach { f ->
                                    DropdownMenuItem(text={Text(f)},onClick={layers=layers.map{if(it.id==chosen.id)it.copy(font=f)else it};fontMenu=false})
                                }
                            }
                        }
                        listOf(Color.White,Color(0xFFFFD54F),Color(0xFFFF6B8A),Color(0xFF7CDEFF),Color(0xFF9B82FF),Color.Black).forEach { c ->
                            Surface(Modifier.padding(7.dp).size(25.dp).clickable{layers=layers.map{if(it.id==chosen.id)it.copy(color=c)else it}},shape=RoundedCornerShape(50),color=c,border=BorderStroke(1.dp,Color.Gray)){}
                        }
                        listOf("Izquierda","Centro","Derecha").forEach { a -> TextButton(onClick={layers=layers.map{if(it.id==chosen.id)it.copy(alignment=a)else it}}){Text(a.take(3),color=if(chosen.alignment==a)purple else Color.White)} }
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal=12.dp),verticalAlignment=Alignment.CenterVertically) {
                        Text("Tamaño",color=Color.White,fontSize=12.sp)
                        Slider(value=chosen.size,onValueChange={v->layers=layers.map{if(it.id==chosen.id)it.copy(size=v)else it}},valueRange=12f..72f,modifier=Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.Center) {
                        listOf("Ninguna","Aparecer","Deslizar","Zoom","Máquina de escribir").forEach { a ->
                            TextButton(onClick={layers=layers.map{if(it.id==chosen.id)it.copy(animation=a)else it}}){Text(a,color=if(chosen.animation==a)purple else Color.LightGray,fontSize=10.sp)}
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal=12.dp),verticalAlignment=Alignment.CenterVertically) {
                        Text("Girar",color=Color.White,fontSize=12.sp)
                        Slider(value=chosen.rotation,onValueChange={v->layers=layers.map{if(it.id==chosen.id)it.copy(rotation=v)else it}},valueRange=-180f..180f,modifier=Modifier.weight(1f))
                    }
                } else Text("Selecciona una capa de texto para editarla.",color=Color(0xFF85899A),fontSize=11.sp,modifier=Modifier.padding(12.dp))
                Row(Modifier.fillMaxWidth().padding(4.dp),horizontalArrangement=Arrangement.SpaceEvenly) {
                    TextButton(onClick={selectedId=layers.lastOrNull()?.id}){Text("Editar",color=Color(0xFFB9ACFF))}
                    TextButton(onClick={settings=!settings}){Text("Ajustes",color=Color.LightGray)}
                    TextButton(onClick={\n                        if (uri == null) { exportError = "Primero carga un vídeo." }\n                        else if (exporting) { exportError = "Ya hay una exportación en curso." }\n                        else {\n                            exportProgress = 0\n                            exporting = true\n                            val exportLayers = layers.map { layer ->\n                                ExportTextLayer(layer.text, layer.font, layer.color.toArgb(), with(density) { layer.size.sp.toPx().toInt() }, layer.rotation, (layer.x / 220f).coerceIn(-1f,1f), (layer.y / 220f).coerceIn(-1f,1f), layer.startMs, if(layer.endMs == Long.MAX_VALUE) duration else layer.endMs, layer.animation)\n                            }\n                            activeExporter = InxoraVideoExporter(context, uri!!, exportLayers, aspect, resolution,\n                                onProgress = { exportProgress = it },\n                                onComplete = { saved -> exporting = false; activeExporter = null; exportError = "Vídeo guardado en la galería: $saved" },\n                                onError = { message -> exporting = false; activeExporter = null; exportError = message }\n                            ).also { it.start() }\n                        }\n                    }, enabled = !exporting) { Text(if(exporting) "Exportando…" else "Exportar",color=Color.LightGray) }
                }
                if (exporting) Column(Modifier.fillMaxWidth().padding(horizontal=16.dp, vertical=6.dp)) {\n                    Text("Exportando vídeo: $exportProgress%", color=Color.White, fontSize=12.sp)\n                    LinearProgressIndicator(progress = { exportProgress / 100f }, modifier=Modifier.fillMaxWidth())\n                    TextButton(onClick={activeExporter?.cancel(); exporting=false; activeExporter=null}) { Text("Cancelar exportación", color=Color(0xFFFF9AA8)) }\n                }\n                if(settings) Column(Modifier.fillMaxWidth().background(panel).padding(8.dp)) {
                    Text("Relación de aspecto",color=Color.White)
                    Row { listOf("Original","16:9","9:16","1:1").forEach { TextButton(onClick={aspect=it}){Text(it,color=if(aspect==it)purple else Color.White)} } }
                    Text("Resolución: "+resolution,color=Color.White)
                    Row { listOf("720p","1080p").forEach { TextButton(onClick={resolution=it}){Text(it,color=if(resolution==it)purple else Color.White)} } }
                    Text("Volumen",color=Color.White); Slider(value=volume,onValueChange={volume=it},valueRange=0f..1f)
                }
            }
        }
    }
    if(showAdd) AlertDialog(onDismissRequest={showAdd=false},title={Text("Añadir texto")},text={OutlinedTextField(value=draft,onValueChange={draft=it},label={Text("Tu texto")})},confirmButton={TextButton(onClick={
        if(draft.isNotBlank()){val item=EditorLayer(System.currentTimeMillis(),draft,startMs=position,endMs=duration.takeIf{it>position}?:Long.MAX_VALUE);layers=layers+item;selectedId=item.id};showAdd=false
    }){Text("Añadir")}},dismissButton={TextButton(onClick={showAdd=false}){Text("Cancelar")}},containerColor=panel)
    exportError?.let { message -> AlertDialog(onDismissRequest={exportError=null},title={Text("Exportación")},text={Text(message)},confirmButton={TextButton(onClick={exportError=null}){Text("Aceptar")}},containerColor=panel) }
}

private fun editorFont(name:String)=when(name){"Serif"->FontFamily.Serif;"Roboto","Montserrat","Poppins","Oswald","Anton"->FontFamily.SansSerif;else->FontFamily.Default}
private fun time(ms:Long)="%02d:%02d".format(ms/60000,(ms/1000)%60)
