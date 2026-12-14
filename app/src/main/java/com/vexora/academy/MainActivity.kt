package com.vexora.academy

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val Ink = Color(0xFF0D111B)
private val Panel = Color(0xFF171F2E)
private val PanelAlt = Color(0xFF202B3D)
private val Mint = Color(0xFF72E0B8)
private val Muted = Color(0xFFADB8C9)

private data class Lesson(
    val id: String, val title: String, val app: String, val level: String,
    val duration: String, val summary: String, val steps: List<String>,
    val tip: String, val practice: String
)

private val lessons = listOf(
    Lesson("start", "Conoce la línea de tiempo", "Conceptos básicos", "Principiante", "4 min",
        "La línea de tiempo organiza clips, sonidos y textos en el orden en que aparecen.",
        listOf("Abre un proyecto nuevo en tu editor.", "Importa un video desde la galería.", "Ubica la línea de tiempo en la parte inferior.", "Desliza el indicador para recorrer el video.", "Toca un clip para seleccionarlo."),
        "Acerca la línea de tiempo con dos dedos cuando necesites ajustes precisos.",
        "Importa un video corto e identifica dónde comienza y termina cada clip."),
    Lesson("cut", "Cortar y dividir un video", "CapCut · VN · KineMaster", "Principiante", "6 min",
        "Aprende a quitar partes que no necesitas y a separar un clip en segmentos.",
        listOf("Crea un proyecto e importa un video.", "Mueve el indicador al punto donde quieres separar.", "Selecciona la herramienta Dividir o Split.", "Selecciona el fragmento que no necesitas y elimínalo.", "Reproduce el resultado para comprobar que el corte sea fluido."),
        "Haz cortes siguiendo el movimiento o el ritmo para que el cambio se sienta natural.",
        "Crea un video de 15 segundos usando tres fragmentos del mismo clip."),
    Lesson("music", "Agregar música y ajustar volumen", "CapCut · VN · PowerDirector", "Básico", "7 min",
        "Añade una pista musical y equilibra su volumen con el audio original.",
        listOf("Abre la sección Audio o Música.", "Selecciona una pista permitida para tu proyecto.", "Alinea el inicio de la música con el video.", "Ajusta el volumen de la música.", "Comprueba que las voces se entiendan."),
        "La música debe acompañar el video, no tapar las voces ni los sonidos importantes.",
        "Crea una secuencia breve con música de fondo y conserva un sonido original."),
    Lesson("text", "Crear textos y subtítulos", "CapCut · Alight Motion · VN", "Básico", "8 min",
        "Usa texto legible para destacar ideas y ayudar a entender el contenido.",
        listOf("Abre la herramienta Texto.", "Escribe una frase corta y fácil de leer.", "Elige un tamaño que se vea bien en pantalla.", "Coloca el texto sin tapar elementos importantes.", "Ajusta su duración para que coincida con la voz."),
        "Usa buen contraste y evita llenar la pantalla con demasiadas palabras.",
        "Añade un título y subtitula una frase de tu video."),
    Lesson("speed", "Cambiar la velocidad del clip", "CapCut · VN · KineMaster", "Intermedio", "6 min",
        "Controla el ritmo de una escena usando velocidad normal, rápida o lenta.",
        listOf("Selecciona el clip en la línea de tiempo.", "Abre la opción Velocidad.", "Prueba un ajuste uniforme para acelerar o ralentizar.", "Revisa la duración final del clip.", "Reproduce el resultado y comprueba el movimiento."),
        "Usa la cámara lenta para destacar un momento, no para ralentizar todo sin motivo.",
        "Crea dos versiones de una misma escena: una rápida y otra lenta."),
    Lesson("keyframes", "Primeros pasos con keyframes", "Alight Motion · CapCut", "Avanzado", "9 min",
        "Los fotogramas clave permiten animar posición, escala y otros valores con el tiempo.",
        listOf("Selecciona una capa o clip compatible.", "Coloca el indicador en el punto inicial.", "Activa el control de fotograma clave.", "Avanza en el tiempo y cambia posición o escala.", "Reproduce la animación y ajusta el movimiento."),
        "Comienza con dos keyframes y movimientos pequeños; después añade precisión.",
        "Anima un texto para que entre desde un lado y termine centrado."),
    Lesson("framing", "Encuadre y composición", "CapCut · VN · KineMaster", "Principiante", "5 min",
        "Organiza lo que aparece en pantalla para dirigir la atención hacia el sujeto principal.",
        listOf("Abre la vista previa del clip.", "Activa la cuadrícula si tu editor la incluye.", "Ubica el sujeto sin pegarlo siempre al borde.", "Deja espacio hacia donde mira o se mueve.", "Revisa que el horizonte y los elementos importantes estén bien colocados."),
        "Un encuadre sencillo y claro suele funcionar mejor que uno lleno de elementos.",
        "Graba el mismo objeto desde tres encuadres y compara cuál comunica mejor."),
    Lesson("transitions", "Transiciones limpias", "CapCut · VN · Alight Motion", "Básico", "6 min",
        "Conecta dos clips sin distraer al espectador de lo que está sucediendo.",
        listOf("Coloca dos clips consecutivos.", "Abre el control de transición entre ellos.", "Prueba primero un fundido sencillo.", "Ajusta la duración para que no interrumpa la acción.", "Compara la transición con un corte directo."),
        "No necesitas una transición llamativa en cada corte; la continuidad es lo más importante.",
        "Crea una secuencia de cuatro clips y utiliza como máximo dos transiciones discretas."),
    Lesson("color", "Corrección de color básica", "CapCut · VN · PowerDirector", "Intermedio", "8 min",
        "Equilibra luz, contraste y temperatura para que la imagen se vea natural y consistente.",
        listOf("Abre los ajustes de imagen del clip.", "Corrige primero la exposición.", "Ajusta el contraste sin perder detalle.", "Corrige la temperatura si la imagen se ve demasiado fría o cálida.", "Compara antes y después y repite ajustes coherentes en clips similares."),
        "Haz cambios pequeños: subir todos los controles al máximo no mejora la imagen.",
        "Corrige tres clips grabados en el mismo lugar para que parezcan parte de una sola escena."),
    Lesson("voice", "Limpiar y equilibrar la voz", "CapCut · VN · KineMaster", "Básico", "7 min",
        "Haz que la voz se entienda y mantenga un volumen estable durante el video.",
        listOf("Escucha el audio original con auriculares.", "Baja la música mientras haya diálogo.", "Prueba la reducción de ruido si hay ruido constante.", "Ajusta el volumen para evitar saltos entre frases.", "Escucha el resultado también desde el altavoz del teléfono."),
        "La claridad de la voz importa más que añadir muchos efectos.",
        "Graba una frase, añade música suave y comprueba que cada palabra se entienda."),
    Lesson("overlays", "Capas, imágenes y stickers", "CapCut · Alight Motion · KineMaster", "Intermedio", "8 min",
        "Añade elementos sobre el video y controla cuándo aparecen y desaparecen.",
        listOf("Importa tu video principal.", "Añade una imagen como superposición o capa.", "Ajusta su tamaño y posición en la vista previa.", "Recorta su duración en la línea de tiempo.", "Comprueba que no tape información importante."),
        "Mantén alineados los elementos y evita llenar la pantalla de stickers.",
        "Crea una etiqueta de texto que aparezca unos segundos y luego desaparezca."),
    Lesson("export", "Exportar con buena calidad", "CapCut · VN · PowerDirector", "Intermedio", "6 min",
        "Elige ajustes de exportación adecuados para compartir tu video.",
        listOf("Abre las opciones de exportación.", "Elige la resolución según el material original y el destino.", "Mantén una frecuencia de fotogramas coherente con el proyecto.", "Comprueba que tengas espacio disponible.", "Reproduce el archivo exportado para revisar imagen y sonido."),
        "Exportar a más resolución no recupera detalles que no existen en el original.",
        "Exporta una prueba y revisa que no haya cortes, audio bajo ni textos fuera de pantalla."),
    Lesson("story", "Dar ritmo y contar una historia", "CapCut · VN · KineMaster", "Intermedio", "9 min",
        "Ordena tus planos para que el video tenga inicio, desarrollo y cierre.",
        listOf("Define en una frase qué quieres comunicar.", "Elige un plano inicial que presente la idea.", "Ordena los clips para que cada uno aporte información.", "Elimina pausas que no añadan nada.", "Termina con una imagen o frase que cierre la idea."),
        "Antes de añadir efectos, comprueba que la secuencia se entienda sin explicaciones.",
        "Crea una historia de 20 segundos con inicio, desarrollo y cierre."),
    Lesson("keyframes-motion", "Animar con keyframes y curvas", "Alight Motion · CapCut", "Avanzado", "10 min",
        "Mejora el movimiento de textos y objetos controlando cómo aceleran y frenan.",
        listOf("Selecciona una capa compatible.", "Crea un keyframe en la posición inicial.", "Avanza en el tiempo y cambia posición o escala.", "Abre el control de curvas o suavizado si está disponible.", "Prueba una entrada suave y revisa el resultado."),
        "Los movimientos cortos y consistentes suelen verse más profesionales.",
        "Anima un título con entrada suave, pausa y salida.")
)


private data class GuidedProject(
    val id: String, val title: String, val level: String, val duration: String,
    val description: String, val outcome: String, val steps: List<String>
)

private val guidedProjects = listOf(
    GuidedProject("short-reel", "Reel dinámico de 15 segundos", "Principiante", "30–40 min",
        "Crea un video vertical breve con ritmo, título y música equilibrada.",
        "Un reel vertical listo para compartir.",
        listOf("Define una idea sencilla y elige tres o cuatro clips verticales.", "Crea un proyecto 9:16 e importa los clips en orden: inicio, acción y cierre.", "Recorta pausas y organiza los cortes para mantener un ritmo claro.", "Añade un título corto y comprueba que se lea sin tapar el sujeto.", "Agrega música permitida y ajusta el volumen para no tapar el audio importante.", "Reproduce el video completo, corrige detalles y exporta con ajustes adecuados al material.")),
    GuidedProject("mini-tutorial", "Tutorial con voz y subtítulos", "Intermedio", "45–60 min",
        "Explica un consejo en pocos pasos usando narración, textos y apoyos visuales.",
        "Un tutorial vertical claro, con voz entendible y subtítulos sincronizados.",
        listOf("Escribe una idea principal y divídela en tres pasos breves.", "Graba una introducción y una explicación corta en un lugar tranquilo.", "Importa los clips y ordena la explicación de principio a fin.", "Recorta silencios y coloca imágenes o acercamientos que apoyen cada paso.", "Añade subtítulos legibles y sincronízalos con la voz.", "Coloca música suave, equilibra los niveles y revisa que cada palabra se entienda.", "Exporta una prueba y comprueba texto, audio y encuadre en el teléfono.")),
    GuidedProject("cinematic", "Montaje cinematográfico", "Avanzado", "60–90 min",
        "Construye una secuencia con intención visual, continuidad y acabado consistente.",
        "Una pieza breve con color coherente, transiciones discretas y cierre definido.",
        listOf("Elige una emoción o idea y reúne planos variados que la comuniquen.", "Ordena los planos en una progresión visual con inicio, desarrollo y cierre.", "Ajusta duración y cortes siguiendo la acción, evitando transiciones innecesarias.", "Revisa encuadres y continuidad entre planos.", "Corrige exposición y temperatura para mantener un color consistente.", "Añade ambiente o música y equilibra el sonido.", "Usa títulos o movimiento solo donde aporten a la historia.", "Reproduce el montaje completo, ajusta los detalles y exporta una versión final."))
)

private val tabs = listOf("Inicio", "Cursos", "Proyectos", "Kit", "Buscar", "Guardados", "Perfil")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VexoraTheme { VexoraApp() } }
    }
}

@Composable
private fun VexoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Mint, onPrimary = Ink, background = Ink, surface = Panel,
        onSurface = Color.White, secondary = Mint
    ), content = content)
}

@Composable
private fun VexoraApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("vexora_progress", 0) }
    var saved by remember { mutableStateOf(prefs.getStringSet("saved", emptySet())?.toSet() ?: emptySet()) }
    var completed by remember { mutableStateOf(prefs.getStringSet("completed", emptySet())?.toSet() ?: emptySet()) }
    var tab by rememberSaveable { mutableStateOf("Inicio") }
    var lessonId by rememberSaveable { mutableStateOf<String?>(null) }
    var projectId by rememberSaveable { mutableStateOf<String?>(null) }
    var query by rememberSaveable { mutableStateOf("") }

    fun toggleSave(id: String) {
        val next = if (saved.contains(id)) saved - id else saved + id
        saved = next
        prefs.edit().putStringSet("saved", next).apply()
    }
    fun complete(id: String) {
        val next = completed + id
        completed = next
        prefs.edit().putStringSet("completed", next).apply()
    }

    val current = lessons.firstOrNull { it.id == lessonId }
    val currentProject = guidedProjects.firstOrNull { it.id == projectId }
    Scaffold(
        containerColor = Ink,
        bottomBar = {
            if (current == null && currentProject == null) NavigationBar(containerColor = Panel) {
                tabs.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = { Text(when (item) { "Inicio" -> "⌂"; "Cursos" -> "▤"; "Proyectos" -> "▶"; "Buscar" -> "⌕"; "Guardados" -> "♡"; "Kit" -> "⚒"; else -> "●" }, fontSize = 18.sp) },
                        label = { Text(item, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        Surface(Modifier.fillMaxSize().padding(padding), color = Ink) {
            if (currentProject != null) {
                GuidedProjectDetail(currentProject, prefs, { projectId = null })
            } else if (current != null) {
                LessonDetail(current, saved.contains(current.id), completed.contains(current.id),
                    { lessonId = null }, { toggleSave(current.id) }, { complete(current.id) })
            } else when (tab) {
                "Inicio" -> HomeScreen(completed.size, lessons.firstOrNull { it.id !in completed }?.id ?: "start", { lessonId = it }, { tab = "Cursos" })
                "Cursos" -> CoursesScreen { lessonId = it }
                "Proyectos" -> GuidedProjectsScreen { projectId = it }
                "Buscar" -> SearchScreen(query, { query = it }) { lessonId = it }
                "Guardados" -> SavedScreen(lessons.filter { saved.contains(it.id) }) { lessonId = it }
                "Kit" -> ToolkitScreen(prefs)
                else -> ProfileScreen(completed.size, saved.size)
            }
        }
    }
}

@Composable
private fun Page(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp), content = content
    )
}

@Composable
private fun Header() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text("VEXORA", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
            Text("ACADEMIA DE EDICIÓN MÓVIL", color = Mint, fontSize = 9.sp, letterSpacing = 1.4.sp)
        }
        Box(Modifier.size(42.dp).background(PanelAlt, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Text("V", color = Mint, fontSize = 22.sp, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun HomeScreen(done: Int, nextLesson: String, open: (String) -> Unit, courses: () -> Unit) {
    val progress = (done.toFloat() / lessons.size).coerceIn(0f, 1f)
    val next = lessons.firstOrNull { it.id == nextLesson } ?: lessons.first()
    Page {
        Header()
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("BIENVENIDO A VEXORA", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("¿Qué vamos a crear hoy?", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 32.sp)
            Text("Aprende a editar desde tu teléfono, practica a tu ritmo y convierte tus ideas en videos.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        }
        Card(colors = CardDefaults.cardColors(containerColor = PanelAlt), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.fillMaxWidth().padding(19.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("TU CAMINO COMO EDITOR", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text(if (done == 0) "Empieza con lo esencial" else if (done >= lessons.size) "¡Has completado la ruta!" else "Cada lección te acerca a tu objetivo", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("$done de ${lessons.size} lecciones", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Tu progreso de aprendizaje", color = Muted, fontSize = 11.sp)
                    }
                    Text("${(progress * 100).toInt()}%", color = Mint, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                }
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Mint, trackColor = Panel)
                Button(onClick = { open(next.id) }, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink),
                    shape = RoundedCornerShape(13.dp)) {
                    Text(if (done == 0) "COMENZAR MI PRIMERA LECCIÓN  →" else if (done >= lessons.size) "REPASAR LECCIONES  →" else "CONTINUAR APRENDIENDO  →", fontWeight = FontWeight.Bold)
                }
            }
        }
        Heading("¿Qué quieres mejorar?", "Accesos rápidos a las áreas de edición")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HomeAction("Cortes y ritmo", "Domina la línea de tiempo", "✂", Modifier.weight(1f)) { open("cut") }
            HomeAction("Textos y subtítulos", "Haz tu video más claro", "T", Modifier.weight(1f)) { open("text") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HomeAction("Audio y color", "Mejora el acabado", "♫", Modifier.weight(1f)) { open("color") }
            HomeAction("Animación", "Keyframes y movimiento", "✧", Modifier.weight(1f)) { open("keyframes") }
        }

        Heading("RECURSOS PARA EDITAR", "Material externo para usar en tus proyectos")
        Text("Explora música, efectos, fondos, overlays, transiciones, tipografías y plantillas desde sitios especializados.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ResourceTile("Música", "Pistas para tus videos", "♫", "https://pixabay.com/music/", Modifier.weight(1f))
            ResourceTile("Efectos de sonido", "Ambientes y sonidos", "♫", "https://pixabay.com/sound-effects/", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ResourceTile("Fondos y videos", "Clips y fondos visuales", "▧", "https://www.pexels.com/videos/", Modifier.weight(1f))
            ResourceTile("Overlays", "Texturas y elementos", "✧", "https://mixkit.co/free-stock-video/", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ResourceTile("Transiciones", "Ideas y plantillas", "⇄", "https://mixkit.co/free-video-templates/", Modifier.weight(1f))
            ResourceTile("Fuentes y títulos", "Tipografías para texto", "T", "https://fonts.google.com/", Modifier.weight(1f))
        }
        ResourceTile("Plantillas CapCut", "Diseños para adaptar a tu estilo", "▣", "https://www.capcut.com/templates", Modifier.fillMaxWidth())
        Text("Antes de publicar, revisa la licencia, atribución y condiciones de cada recurso. La disponibilidad y los permisos pueden cambiar según el archivo y su autor.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp)

        Card(Modifier.fillMaxWidth().clickable { courses() }, colors = CardDefaults.cardColors(containerColor = PanelAlt), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("PROYECTOS GUIADOS", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("Aprende creando videos completos", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("De la idea a la exportación, paso a paso.", color = Muted, fontSize = 12.sp)
            }
        }
        Heading("Retoma tu aprendizaje", "Lección sugerida para continuar")
        Card(Modifier.fillMaxWidth().clickable { open(next.id) }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("SIGUIENTE EN TU RUTA", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(next.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(next.summary, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(next.level + " · " + next.duration, color = Muted, fontSize = 10.sp)
                    Text("Abrir lección  ›", color = Mint, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("RETO VEXORA", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Crea una edición de 15 segundos", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Combina tres clips, un título fácil de leer y música equilibrada. Practica con las herramientas que ya tienes.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                TextButton(onClick = { open("story") }, contentPadding = PaddingValues(0.dp)) {
                    Text("APRENDER A DAR RITMO  →", color = Mint, fontWeight = FontWeight.Bold)
                }
            }
        }
        InfoCard("CONSEJO DE HOY", "Primero cuenta bien tu historia. Después añade efectos: una edición clara empieza con buenos cortes, audio equilibrado y un objetivo.")
        OutlinedButton(onClick = courses, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Mint)) {
            Text("EXPLORAR TODOS LOS CURSOS")
        }
    }
}

@Composable
private fun ResourceTile(title: String, subtitle: String, symbol: String, url: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Card(
        modifier = modifier.clickable {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        },
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(symbol, color = Mint, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
            Text("EXPLORAR ↗", color = Mint, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HomeAction(title: String, subtitle: String, symbol: String, modifier: Modifier = Modifier, click: () -> Unit) {
    Card(modifier.clickable(onClick = click), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(symbol, color = Mint, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun CoursesScreen(open: (String) -> Unit) {
    var selectedApp by rememberSaveable { mutableStateOf("Todas") }
    var selectedLevel by rememberSaveable { mutableStateOf("Todos") }
    var selectedDuration by rememberSaveable { mutableStateOf("Cualquiera") }
    var applied by rememberSaveable { mutableStateOf(false) }
    val apps = listOf("Todas", "CapCut", "Alight Motion", "VN", "KineMaster", "PowerDirector")
    val levels = listOf("Todos", "Principiante", "Básico", "Intermedio", "Avanzado")
    val durations = listOf("Cualquiera", "≤ 5 min", "6–8 min", "≥ 9 min")
    val filtered = lessons.filter { lesson ->
        val minutes = lesson.duration.substringBefore(" ").toIntOrNull() ?: 0
        (selectedApp == "Todas" || lesson.app.contains(selectedApp, ignoreCase = true)) &&
            (selectedLevel == "Todos" || lesson.level == selectedLevel) &&
            when (selectedDuration) {
                "≤ 5 min" -> minutes <= 5
                "6–8 min" -> minutes in 6..8
                "≥ 9 min" -> minutes >= 9
                else -> true
            }
    }
    val alternatives = lessons.filter { lesson ->
        selectedApp == "Todas" || lesson.app.contains(selectedApp, ignoreCase = true)
    }.takeIf { it.isNotEmpty() } ?: lessons.take(4)

    Page {
        Header()
        Text("Tu ruta de aprendizaje", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Elige tus preferencias y VEXORA preparará las lecciones que coincidan contigo.", color = Muted, fontSize = 13.sp)
        Heading("Elige tu editor", "Muestra las lecciones compatibles")
        apps.chunked(3).forEach { rowApps ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowApps.forEach { app ->
                    FilterChip(selected = selectedApp == app, onClick = { selectedApp = app; applied = false },
                        label = { Text(app, fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Mint, selectedLabelColor = Ink, labelColor = Muted))
                }
            }
        }
        Heading("Dificultad por colores", "Verde: principiante · Amarillo: intermedio · Rojo: avanzado")
        DifficultyLegend()
        Heading("Filtrar por nivel", "Elige tu experiencia actual")
        levels.chunked(3).forEach { rowLevels ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                rowLevels.forEach { level ->
                    FilterChip(selected = selectedLevel == level, onClick = { selectedLevel = level; applied = false },
                        label = { Text(level, fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Mint, selectedLabelColor = Ink, labelColor = Muted))
                }
            }
        }
        Heading("Duración", "Tiempo aproximado de cada lección")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            durations.forEach { duration ->
                FilterChip(selected = selectedDuration == duration, onClick = { selectedDuration = duration; applied = false },
                    label = { Text(duration, fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Mint, selectedLabelColor = Ink, labelColor = Muted))
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("RESUMEN DE TU BÚSQUEDA", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Editor: $selectedApp", color = Color.White, fontSize = 13.sp)
                Text("Nivel: $selectedLevel", color = Color.White, fontSize = 13.sp)
                Text("Duración: $selectedDuration", color = Color.White, fontSize = 13.sp)
                Button(onClick = { applied = true }, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink), shape = RoundedCornerShape(13.dp)) {
                    Text(if (applied) "Actualizar resultados" else "Ver tutoriales  →", fontWeight = FontWeight.Bold)
                }
            }
        }
        if (applied) {
            Heading("Resultados", "${filtered.size} lecciones encontradas")
            if (filtered.isNotEmpty()) {
                listOf("Principiante", "Básico", "Intermedio", "Avanzado").forEach { level ->
                    val group = filtered.filter { it.level == level }
                    if (group.isNotEmpty()) {
                        Heading(level, "${group.size} lección(es)")
                        group.forEach { LessonCard(it) { open(it.id) } }
                    }
                }
            } else {
                InfoCard("Aún no hay una lección con todos esos filtros", "No vamos a inventar cursos. Puedes revisar estas alternativas disponibles o modificar tus filtros.")
                Heading("Alternativas disponibles", "Lecciones reales del catálogo")
                alternatives.forEach { LessonCard(it) { open(it.id) } }
                TextButton(onClick = { selectedLevel = "Todos"; selectedDuration = "Cualquiera"; applied = true }) {
                    Text("Ver todas las lecciones de este editor", color = Mint)
                }
            }
        } else {
            Text("Selecciona tus preferencias y pulsa «Ver tutoriales» para consultar los resultados.", color = Muted, fontSize = 12.sp)
        }
        Heading("Editores compatibles", "Contenido para aprender en móvil")
        Text("CapCut · Alight Motion · VN Video Editor · KineMaster · PowerDirector", color = Muted, fontSize = 12.sp)
    }
}


@Composable
private fun GuidedProjectsScreen(open: (String) -> Unit) {
    Page {
        Header()
        Text("Aprende creando", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Proyectos completos para aplicar lo aprendido. Cada ruta termina con una revisión y exportación.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        guidedProjects.forEach { project ->
            Card(Modifier.fillMaxWidth().clickable { open(project.id) }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DifficultyTag(project.level)
                        Text(project.duration, color = Muted, fontSize = 10.sp)
                    }
                    Text(project.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(project.description, color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
                    Text(project.steps.size.toString() + " etapas · Abrir proyecto  ›", color = Mint, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        InfoCard("Consejo", "Puedes realizar los proyectos con CapCut, VN, Alight Motion, KineMaster o PowerDirector. Los nombres de las herramientas pueden variar.")
    }
}

@Composable
private fun GuidedProjectDetail(project: GuidedProject, prefs: android.content.SharedPreferences, back: () -> Unit) {
    var checked by remember(project.id) {
        mutableStateOf(prefs.getStringSet("project_${project.id}", emptySet())?.toSet() ?: emptySet())
    }
    val done = checked.size.coerceAtMost(project.steps.size)
    Page {
        TextButton(onClick = back) { Text("‹  Volver a proyectos", color = Mint) }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("PROYECTO GUIADO", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            DifficultyTag(project.level)
        }
        Text(project.title, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp)
        Text(project.description, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
        Card(colors = CardDefaults.cardColors(containerColor = PanelAlt), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("RESULTADO FINAL", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(project.outcome, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(project.duration + " · ${project.steps.size} etapas", color = Muted, fontSize = 11.sp)
            }
        }
        Heading("Tu recorrido", "Marca cada etapa cuando la hayas realizado en tu editor.")
        LinearProgressIndicator(progress = { done / project.steps.size.toFloat() }, modifier = Modifier.fillMaxWidth(), color = Mint, trackColor = Panel)
        Text("$done de ${project.steps.size} etapas completadas", color = Mint, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        project.steps.forEachIndexed { index, step ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().clickable {
                    val key = index.toString()
                    val next = if (checked.contains(key)) checked - key else checked + key
                    checked = next
                    prefs.edit().putStringSet("project_${project.id}", next).apply()
                }.padding(10.dp), verticalAlignment = Alignment.Top) {
                    Checkbox(checked = checked.contains(index.toString()), onCheckedChange = { value ->
                        val key = index.toString()
                        val next = if (value) checked + key else checked - key
                        checked = next
                        prefs.edit().putStringSet("project_${project.id}", next).apply()
                    }, colors = CheckboxDefaults.colors(checkedColor = Mint))
                    Column(Modifier.weight(1f).padding(top = 9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("ETAPA ${index + 1}", color = Mint, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(step, color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
        if (done == project.steps.size) {
            InfoCard("¡Proyecto terminado!", "Has marcado todas las etapas. Reproduce el archivo exportado una última vez y guarda tu versión final.")
            OutlinedButton(onClick = {
                checked = emptySet()
                prefs.edit().remove("project_${project.id}").apply()
            }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Mint)) {
                Text("Reiniciar proyecto")
            }
        } else {
            Text("Tu avance se guarda automáticamente en este teléfono. Puedes salir y retomarlo después.", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SearchScreen(query: String, change: (String) -> Unit, open: (String) -> Unit) {
    val found = lessons.filter { lesson ->
        (lesson.title + lesson.app + lesson.level + lesson.summary + lesson.steps.joinToString(" ") + lesson.practice)
            .contains(query.trim(), ignoreCase = true)
    }
    Page {
        Header()
        Text("Encuentra una lección", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = query, onValueChange = change, modifier = Modifier.fillMaxWidth(),
            label = { Text("Buscar tutorial, técnica o aplicación") }, singleLine = true)
        Text(found.size.toString() + " resultado(s)", color = Muted, fontSize = 12.sp)
        found.forEach { LessonCard(it) { open(it.id) } }
        if (found.isEmpty()) Text("No encontramos resultados. Prueba con otra palabra.", color = Muted)
    }
}

@Composable
private fun SavedScreen(saved: List<Lesson>, open: (String) -> Unit) {
    Page {
        Header()
        Text("Tus lecciones guardadas", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Guarda tutoriales para encontrarlos fácilmente después.", color = Muted, fontSize = 13.sp)
        if (saved.isEmpty()) InfoCard("Todavía no tienes favoritos", "Abre una lección y pulsa Guardar para verla aquí.")
        else saved.forEach { LessonCard(it) { open(it.id) } }
    }
}

@Composable
private fun ProfileScreen(done: Int, savedCount: Int) {
    val safeDone = done.coerceIn(0, lessons.size)
    val progress = safeDone.toFloat() / lessons.size.toFloat()
    val percent = (progress * 100).toInt()
    val levelMessage = when {
        safeDone == 0 -> "Principiante · empieza con los fundamentos"
        safeDone < 4 -> "Principiante · estás construyendo tu base"
        safeDone < 9 -> "Intermedio · ya dominas varias técnicas"
        safeDone < lessons.size -> "Avanzando · sigue practicando y perfeccionando"
        else -> "Ruta completada · puedes repasar y crear tus propios proyectos"
    }
    Page {
        Header()
        Text("Mi aprendizaje", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Tu espacio para seguir creciendo como editor móvil.", color = Muted, fontSize = 13.sp)
        Card(colors = CardDefaults.cardColors(containerColor = PanelAlt), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Text("TU PROGRESO GENERAL", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("$safeDone de ${lessons.size}", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
                        Text("lecciones completadas", color = Muted, fontSize = 11.sp)
                    }
                    Text("$percent%", color = Mint, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                }
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Mint, trackColor = Panel)
                Text("El avance se conserva en este teléfono.", color = Muted, fontSize = 11.sp)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("GUARDADOS", color = Mint, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(savedCount.toString(), color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("Lecciones favoritas", color = Muted, fontSize = 10.sp)
                }
            }
            Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("PENDIENTES", color = Mint, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text((lessons.size - safeDone).toString(), color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("Por aprender", color = Muted, fontSize = 10.sp)
                }
            }
        }
        InfoCard("Tu nivel de aprendizaje", levelMessage)
        Heading("Tu ruta", "Técnicas incluidas en la academia")
        listOf(
            "Fundamentos" to lessons.count { it.level == "Principiante" || it.level == "Básico" },
            "Edición intermedia" to lessons.count { it.level == "Intermedio" },
            "Técnicas avanzadas" to lessons.count { it.level == "Avanzado" }
        ).forEach { (label, total) ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(13.dp)) {
                Row(Modifier.fillMaxWidth().padding(13.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("$total lecciones", color = Mint, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        InfoCard("Objetivo de VEXORA", "Aprender técnicas reales, practicar dentro de tu editor móvil y aplicar lo aprendido en proyectos completos.")
    }
}

@Composable
private fun ToolkitScreen(prefs: android.content.SharedPreferences) {
    val checklist = listOf(
        "El video empieza directamente con algo interesante.",
        "Los cortes no dejan pausas innecesarias.",
        "La voz se entiende por encima de la música.",
        "Los textos se leen y no quedan fuera del encuadre.",
        "El color se ve coherente entre los clips.",
        "No hay pantallas negras ni clips accidentales.",
        "La resolución y los FPS son adecuados al material.",
        "Vi el archivo exportado completo antes de compartirlo."
    )
    var checked by remember { mutableStateOf(prefs.getStringSet("export_checklist", emptySet())?.toSet() ?: emptySet()) }
    var topic by rememberSaveable { mutableStateOf(prefs.getString("planner_topic", "") ?: "") }
    var hook by rememberSaveable { mutableStateOf(prefs.getString("planner_hook", "") ?: "") }
    var ending by rememberSaveable { mutableStateOf(prefs.getString("planner_ending", "") ?: "") }
    var ideaIndex by rememberSaveable { mutableIntStateOf(0) }
    var glossaryQuery by rememberSaveable { mutableStateOf("") }
    val ideas = listOf(
        "Antes y después: muestra el cambio y explica tres ajustes.",
        "Error común: enseña el problema y luego la forma de corregirlo.",
        "Un truco en 20 segundos: una técnica, una demostración y un resultado.",
        "Detrás de la edición: muestra cómo organizaste los clips.",
        "Reto creativo: cuenta una mini historia usando solo cinco planos.",
        "Comparación: corte directo frente a transición suave."
    )
    val glossary = listOf(
        "Línea de tiempo" to "Área donde ordenas video, audio, textos y capas.",
        "Recorte" to "Ajustar el inicio o final de un clip sin dividirlo.",
        "Dividir" to "Separar un clip en dos partes desde un punto elegido.",
        "Keyframe" to "Punto que guarda un valor para animar cambios con el tiempo.",
        "FPS" to "Cantidad de fotogramas mostrados por segundo.",
        "Resolución" to "Cantidad de píxeles de ancho y alto del video.",
        "Bitrate" to "Datos usados por segundo; influye en tamaño y calidad.",
        "Máscara" to "Limita qué parte de una capa queda visible.",
        "Croma" to "Permite retirar un color uniforme del fondo.",
        "Wipe" to "Transición que revela una escena desplazando otra.",
        "J-cut" to "El audio de la siguiente escena comienza antes del cambio visual.",
        "L-cut" to "El audio de una escena continúa mientras ya vemos la siguiente."
    )
    val filteredGlossary = glossary.filter { (term, meaning) -> (term + meaning).contains(glossaryQuery.trim(), ignoreCase = true) }
    Page {
        Header()
        Text("Kit del editor", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Herramientas rápidas para planear, editar y revisar tus videos.", color = Muted, fontSize = 13.sp)
        Heading("Checklist antes de exportar", "Marca cada punto después de comprobarlo en tu editor.")
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LinearProgressIndicator(progress = { checked.size.coerceAtMost(checklist.size) / checklist.size.toFloat() }, modifier = Modifier.fillMaxWidth(), color = Mint, trackColor = PanelAlt)
                Text("${checked.size.coerceAtMost(checklist.size)} de ${checklist.size} revisiones", color = Mint, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                checklist.forEachIndexed { index, item ->
                    Row(Modifier.fillMaxWidth().clickable {
                        val key = index.toString()
                        val next = if (checked.contains(key)) checked - key else checked + key
                        checked = next
                        prefs.edit().putStringSet("export_checklist", next).apply()
                    }.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = checked.contains(index.toString()), onCheckedChange = { value ->
                            val key = index.toString()
                            val next = if (value) checked + key else checked - key
                            checked = next
                            prefs.edit().putStringSet("export_checklist", next).apply()
                        }, colors = CheckboxDefaults.colors(checkedColor = Mint))
                        Text(item, color = Color.White, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                }
                TextButton(onClick = { checked = emptySet(); prefs.edit().remove("export_checklist").apply() }) { Text("Reiniciar checklist", color = Mint) }
            }
        }
        Heading("Planifica tu próximo video", "Guarda una idea antes de abrir tu editor.")
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(value = topic, onValueChange = { topic = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Tema del video") }, singleLine = true)
                OutlinedTextField(value = hook, onValueChange = { hook = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Gancho inicial") }, minLines = 2)
                OutlinedTextField(value = ending, onValueChange = { ending = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Cierre o llamada a la acción") }, minLines = 2)
                Button(onClick = { prefs.edit().putString("planner_topic", topic).putString("planner_hook", hook).putString("planner_ending", ending).apply() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink)) {
                    Text("GUARDAR MI PLAN", fontWeight = FontWeight.Bold)
                }
                Text("El borrador se guarda en este teléfono.", color = Muted, fontSize = 10.sp)
            }
        }
        Heading("Generador de ideas", "Sugerencias para practicar distintas técnicas.")
        Card(colors = CardDefaults.cardColors(containerColor = PanelAlt), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("IDEA PARA PROBAR", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(ideas[ideaIndex], color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
                OutlinedButton(onClick = { ideaIndex = (ideaIndex + 1) % ideas.size }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Mint)) { Text("OTRA IDEA  ↻") }
            }
        }
        Heading("Guía rápida de formatos", "Elige la proporción según dónde publicarás.")
        listOf(
            Triple("9:16 · Vertical", "Historias, Shorts y TikTok", "1080 × 1920 px como referencia"),
            Triple("16:9 · Horizontal", "YouTube tradicional y pantallas", "1920 × 1080 px como referencia"),
            Triple("1:1 · Cuadrado", "Publicaciones cuadradas", "1080 × 1080 px como referencia"),
            Triple("4:5 · Retrato", "Publicaciones verticales de feed", "1080 × 1350 px como referencia")
        ).forEach { item -> InfoCard(item.first, "${item.second}. ${item.third}. Comprueba siempre los requisitos actuales de la plataforma.") }
        Heading("Glosario de edición", "Busca términos que aparecen en las herramientas.")
        OutlinedTextField(value = glossaryQuery, onValueChange = { glossaryQuery = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Buscar un término") }, singleLine = true)
        filteredGlossary.forEach { (term, meaning) -> InfoCard(term, meaning) }
        if (filteredGlossary.isEmpty()) Text("No encontramos ese término. Prueba otra palabra.", color = Muted, fontSize = 12.sp)
        InfoCard("Consejo profesional", "Guarda una copia del proyecto antes de hacer cambios grandes. Trabaja por etapas y revisa el resultado después de cada ajuste.")
    }
}

@Composable
private fun LessonDetail(lesson: Lesson, isSaved: Boolean, isDone: Boolean, back: () -> Unit, save: () -> Unit, finish: () -> Unit) {
    val context = LocalContext.current
    val exercisePrefs = remember { context.getSharedPreferences("vexora_exercises", 0) }
    val exerciseSteps = remember(lesson.id) { exerciseStepsFor(lesson.id) }
    var checkedSteps by remember(lesson.id) {
        mutableStateOf(exercisePrefs.getStringSet("steps_${lesson.id}", emptySet())?.toSet() ?: emptySet())
    }
    val exerciseReady = checkedSteps.size == exerciseSteps.size
    Page {
        TextButton(onClick = back) { Text("‹  Volver", color = Mint) }
        Text(lesson.app.uppercase(), color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(lesson.title, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            DifficultyTag(lesson.level)
            Text(lesson.duration, color = Muted, fontSize = 12.sp)
        }
        Text(lesson.summary, color = Color.White, fontSize = 15.sp)
        InteractiveWorkshop(lesson)
        MobileEditingGuide(lesson)
        TutorialResources(lesson)
        VisualDemo(lesson)
        KnowledgeCheck(lesson)
        Heading("Aprende haciéndolo", "Sigue estos pasos en tu editor")
        lesson.steps.forEachIndexed { index, step ->
            Row(verticalAlignment = Alignment.Top) {
                Box(Modifier.size(28.dp).background(PanelAlt, RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
                    Text((index + 1).toString(), color = Mint, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Text(step, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f).padding(top = 4.dp))
            }
        }
        InfoCard("CONSEJO VEXORA", lesson.tip)
        Card(colors = CardDefaults.cardColors(containerColor = PanelAlt), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("PRÁCTICA GUIADA", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(lesson.practice, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text("Realiza las tareas en tu editor móvil. Tu avance se guarda automáticamente en este teléfono.", color = Muted, fontSize = 12.sp)
                exerciseSteps.forEachIndexed { index, instruction ->
                    Row(
                        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).clickable {
                            val key = index.toString()
                            val next = if (checkedSteps.contains(key)) checkedSteps - key else checkedSteps + key
                            checkedSteps = next
                            exercisePrefs.edit().putStringSet("steps_${lesson.id}", next).apply()
                        }.padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = checkedSteps.contains(index.toString()),
                            onCheckedChange = { checked ->
                                val key = index.toString()
                                val next = if (checked) checkedSteps + key else checkedSteps - key
                                checkedSteps = next
                                exercisePrefs.edit().putStringSet("steps_${lesson.id}", next).apply()
                            },
                            colors = CheckboxDefaults.colors(checkedColor = Mint)
                        )
                        Column(Modifier.weight(1f).padding(top = 9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("PASO ${index + 1}", color = Mint, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(instruction, color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { checkedSteps.size.coerceAtMost(exerciseSteps.size) / exerciseSteps.size.toFloat() },
                    modifier = Modifier.fillMaxWidth(), color = Mint, trackColor = Panel
                )
                Text(
                    if (exerciseReady) "¡Reto completado! Ya puedes registrar esta lección."
                    else "Progreso del reto: ${checkedSteps.size.coerceAtMost(exerciseSteps.size)} de ${exerciseSteps.size} pasos",
                    color = if (exerciseReady) Mint else Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
            }
        }
        Button(onClick = save, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = PanelAlt, contentColor = Mint)) {
            Text(if (isSaved) "♥  Guardado en favoritos" else "♡  Guardar lección")
        }
        Button(onClick = finish, modifier = Modifier.fillMaxWidth(), enabled = !isDone && exerciseReady,
            colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink)) {
            Text(if (isDone) "Lección completada ✓" else "Completar ejercicio y guardar progreso", fontWeight = FontWeight.Bold)
        }
    }
}




private fun exerciseStepsFor(id: String): List<String> = when (id) {
    "start" -> listOf("Crea un proyecto e importa un video corto de tu galería.", "Localiza la pista de video y mueve el cabezal hasta tres momentos distintos.", "Amplía la línea de tiempo y distingue el inicio y el final del clip.", "Reproduce el proyecto y confirma que puedes ubicar cada momento.")
    "cut" -> listOf("Importa un clip de entre 15 y 30 segundos.", "Marca dos puntos donde quieras quitar pausas o partes repetidas.", "Divide el clip en esos puntos y elimina solo los fragmentos que sobran.", "Reproduce la unión de los cortes y ajusta si el movimiento salta.")
    "music" -> listOf("Importa un video que tenga sonido original y añade una pista musical.", "Alinea la música con el comienzo de la secuencia.", "Baja la música hasta que acompañe sin cubrir la voz o el sonido importante.", "Escucha con auriculares y con el altavoz del teléfono para comprobar el equilibrio.")
    "text" -> listOf("Elige una frase breve que resuma el video.", "Añade la frase como título y crea un subtítulo para una línea hablada.", "Ajusta tamaño, contraste y posición para no tapar al sujeto.", "Reproduce y comprueba que el texto aparezca y desaparezca a tiempo.")
    "speed" -> listOf("Duplica un clip corto para conservar una versión original.", "En la primera copia deja la velocidad normal y en la segunda prueba una velocidad distinta.", "Compara cómo cambia la duración y la sensación del movimiento.", "Reproduce ambas versiones y elige la que mejor comunica la escena.")
    "keyframes", "keyframes-motion" -> listOf("Añade un texto o una imagen como capa en tu proyecto.", "Coloca el cabezal al inicio y crea el primer fotograma clave.", "Avanza unos segundos y cambia ligeramente la posición o escala para crear el segundo.", "Reproduce la animación y suaviza el movimiento si tu editor ofrece curvas.")
    "framing" -> listOf("Selecciona un clip donde se vea claramente el sujeto principal.", "Prueba un encuadre centrado y otro dejando espacio hacia la dirección del movimiento.", "Revisa que no cortes elementos importantes ni distraigas con el fondo.", "Compara las dos versiones y conserva la composición más clara.")
    "transitions" -> listOf("Coloca cuatro clips en el orden de tu pequeña historia.", "Deja un corte directo entre dos clips y añade un fundido corto entre otros dos.", "Ajusta la duración para que la transición no frene la acción.", "Reproduce ambas uniones y conserva solo la transición que ayude a la continuidad.")
    "color" -> listOf("Elige tres clips grabados en condiciones de luz parecidas.", "Corrige primero la exposición del clip que se vea más oscuro o claro.", "Ajusta contraste y temperatura con cambios pequeños en los otros clips.", "Compara antes y después para comprobar que los tres clips se vean coherentes.")
    "voice" -> listOf("Graba una frase corta en un lugar tranquilo y añádela al proyecto.", "Coloca música de fondo en una pista separada.", "Ajusta los niveles para que cada palabra se entienda sin que la música desaparezca por completo.", "Escucha el resultado con auriculares y altavoz y corrige saltos de volumen.")
    "overlays" -> listOf("Importa un video principal y añade una imagen o sticker como capa superior.", "Cambia el tamaño y coloca la capa sin ocultar lo importante.", "Recorta su duración para que aparezca solo durante el momento elegido.", "Reproduce la secuencia y verifica que la capa entre y salga correctamente.")
    "export" -> listOf("Abre un proyecto terminado y revisa que no falten clips ni audio.", "Selecciona una resolución y una frecuencia de fotogramas adecuadas al material original.", "Exporta una versión de prueba con espacio suficiente en el teléfono.", "Reproduce el archivo exportado completo y revisa imagen, sonido y textos.")
    "story" -> listOf("Elige una idea que puedas contar en unos 20 segundos.", "Ordena los clips en inicio, desarrollo y cierre.", "Recorta pausas que no aporten y conserva los momentos que expliquen la idea.", "Reproduce sin detenerte y comprueba que la historia se entienda.")
    else -> listOf("Prepara un clip corto y crea un proyecto nuevo.", "Aplica la técnica principal que acabas de aprender.", "Ajusta el resultado con cambios pequeños y compara con el original.", "Reproduce el proyecto completo y anota qué mejorarías.")
}


private data class LessonQuiz(val question: String, val options: List<String>, val answer: Int, val explanation: String)

private fun quizFor(lessonId: String): LessonQuiz = when (lessonId) {
    "start" -> LessonQuiz("¿Para qué sirve la línea de tiempo?", listOf("Organizar clips y pistas en el tiempo", "Cambiar el brillo del teléfono", "Guardar contactos"), 0, "La línea de tiempo muestra cuándo aparece cada clip, audio o texto.")
    "cut" -> LessonQuiz("¿Qué haces para separar un clip en dos partes?", listOf("Cambiar el volumen", "Usar Dividir en el punto elegido", "Exportar el proyecto"), 1, "La herramienta Dividir crea segmentos en la posición del indicador.")
    "music" -> LessonQuiz("¿Cómo debe quedar la música cuando hay diálogo?", listOf("Debe tapar la voz", "Siempre al máximo", "A un nivel que acompañe sin tapar la voz"), 2, "La voz debe seguir siendo clara y entendible.")
    "text" -> LessonQuiz("¿Qué ayuda a que un subtítulo se lea mejor?", listOf("Buen contraste y pocas palabras", "Usar muchos estilos a la vez", "Ponerlo sobre toda la pantalla"), 0, "El contraste y la sencillez facilitan la lectura.")
    "speed" -> LessonQuiz("¿Qué puede ocurrir al acelerar un clip?", listOf("Aumenta su duración", "Disminuye su duración", "Se convierte en una imagen"), 1, "Al reproducirse más rápido, el clip normalmente dura menos.")
    "keyframes", "keyframes-motion" -> LessonQuiz("¿Para qué sirven dos keyframes?", listOf("Para borrar el audio", "Para cambiar el formato del archivo", "Para definir valores en distintos momentos y crear movimiento"), 2, "El editor interpola los cambios entre los puntos clave.")
    "framing" -> LessonQuiz("¿Qué busca un buen encuadre?", listOf("Dirigir la atención y ordenar la imagen", "Llenar cada espacio con objetos", "Ocultar siempre al sujeto"), 0, "La composición ayuda a entender qué es importante en la escena.")
    "transitions" -> LessonQuiz("¿Cuándo conviene usar una transición?", listOf("Entre cada fotograma", "Cuando ayuda a conectar dos escenas", "Para ocultar todos los cortes"), 1, "La transición debe apoyar la continuidad, no distraer.")
    "color" -> LessonQuiz("¿Qué conviene corregir primero en una imagen?", listOf("Añadir muchos filtros", "Saturar al máximo", "Equilibrar la exposición"), 2, "Primero revisa la luz; después ajusta contraste y temperatura.")
    "voice" -> LessonQuiz("¿Qué es prioritario al mezclar voz y música?", listOf("Que la voz se entienda", "Que ambos sonidos estén al máximo", "Eliminar toda la voz"), 0, "La música debe acompañar y no competir con el diálogo.")
    "overlays" -> LessonQuiz("¿Qué es una superposición?", listOf("Un archivo de exportación", "Un elemento colocado sobre el video principal", "Una herramienta para cargar batería"), 1, "Las capas permiten colocar texto, imágenes y otros elementos sobre el clip.")
    "export" -> LessonQuiz("¿Qué debes hacer después de exportar?", listOf("Borrar el proyecto sin revisar", "Asumir que quedó perfecto", "Reproducir el archivo y comprobar imagen y sonido"), 2, "Revisar el archivo final permite detectar errores antes de compartirlo.")
    "story" -> LessonQuiz("¿Qué estructura ayuda a contar una historia breve?", listOf("Inicio, desarrollo y cierre", "Solo efectos", "Clips en orden aleatorio"), 0, "Una secuencia clara permite seguir la idea del video.")
    else -> LessonQuiz("¿Cuál es una buena forma de aprender una técnica nueva?", listOf("Probarla y revisar el resultado", "Saltar la práctica", "Cambiar todo al azar"), 0, "Practicar y revisar te ayuda a entender qué hace cada ajuste.")
}

@Composable
private fun KnowledgeCheck(lesson: Lesson) {
    val quiz = remember(lesson.id) { quizFor(lesson.id) }
    var selected by rememberSaveable(lesson.id) { mutableStateOf(-1) }
    Card(colors = CardDefaults.cardColors(containerColor = PanelAlt), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("COMPRUEBA LO APRENDIDO", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(quiz.question, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            quiz.options.forEachIndexed { index, option ->
                Row(Modifier.fillMaxWidth().clickable { selected = index }, verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selected == index, onClick = { selected = index }, colors = RadioButtonDefaults.colors(selectedColor = Mint, unselectedColor = Muted))
                    Text(option, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                }
            }
            if (selected >= 0) {
                val correct = selected == quiz.answer
                Text(if (correct) "¡Correcto!" else "Todavía no. Inténtalo otra vez.", color = if (correct) Mint else Color(0xFFFFC078), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(quiz.explanation, color = Muted, fontSize = 12.sp)
                if (!correct) TextButton(onClick = { selected = -1 }) { Text("Volver a responder", color = Mint) }
            }
        }
    }
}


private data class TutorialVideoInfo(val videoId: String, val startSeconds: Int, val chapter: String)

private fun tutorialVideoFor(lessonId: String): TutorialVideoInfo {
    val start = when (lessonId) {
        "start", "framing" -> 387
        "cut" -> 539
        "music" -> 1399
        "voice" -> 815
        "text" -> 1752
        "speed" -> 1264
        "keyframes", "keyframes-motion" -> 1115
        "transitions" -> 974
        "color" -> 599
        "overlays" -> 1619
        "export" -> 1949
        "story" -> 129
        else -> 387
    }
    val chapter = when (lessonId) {
        "start" -> "Línea de tiempo e interfaz"
        "cut" -> "Dividir y cortar clips"
        "music" -> "Música y audio"
        "voice" -> "Volumen y audio"
        "text" -> "Subtítulos"
        "speed" -> "Movimiento y curvas"
        "keyframes", "keyframes-motion" -> "Fotogramas clave"
        "framing" -> "Interfaz y composición"
        "transitions" -> "Transiciones"
        "color" -> "Filtros y ajustes visuales"
        "overlays" -> "Efectos y capas"
        "export" -> "Cierre y revisión"
        "story" -> "Introducción al montaje"
        else -> "Tutorial general"
    }
    return TutorialVideoInfo("3IDgHdkCj4c", start, chapter)
}

@Composable
private fun InteractiveWorkshop(lesson: Lesson) {
    var selectedStage by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    var playhead by rememberSaveable(lesson.id) { mutableFloatStateOf(0.35f) }
    val stages = when (lesson.id) {
        "cut" -> listOf("Antes del corte", "Dividir el clip", "Revisar la unión")
        "music", "voice" -> listOf("Escuchar audio", "Equilibrar niveles", "Comprobar mezcla")
        "text" -> listOf("Añadir título", "Ajustar posición", "Sincronizar duración")
        "speed" -> listOf("Velocidad normal", "Cambiar velocidad", "Comparar ritmo")
        "keyframes", "keyframes-motion" -> listOf("Punto inicial", "Cambiar posición", "Previsualizar movimiento")
        "color" -> listOf("Imagen original", "Ajustar luz", "Comparar resultado")
        "transitions" -> listOf("Primer clip", "Elegir transición", "Reproducir unión")
        "overlays" -> listOf("Video principal", "Añadir capa", "Ajustar duración")
        "export" -> listOf("Preparar proyecto", "Elegir exportación", "Revisar archivo")
        "framing" -> listOf("Ver encuadre", "Ajustar formato", "Comprobar sujeto")
        "story" -> listOf("Inicio", "Desarrollo", "Cierre")
        else -> listOf("Preparar", "Editar", "Revisar")
    }
    val explanations = when (lesson.id) {
        "cut" -> listOf("Ubica el momento exacto donde quieres separar la toma.", "La herramienta Dividir crea dos segmentos en el indicador.", "Reproduce unos segundos antes y después para comprobar continuidad.")
        "music", "voice" -> listOf("Escucha primero la voz y el sonido original.", "Baja la música hasta que acompañe sin cubrir lo importante.", "Comprueba la mezcla con el altavoz del teléfono y auriculares.")
        "text" -> listOf("Escribe una frase breve que aporte información.", "Coloca el texto en una zona libre y con buen contraste.", "Ajusta el bloque de texto para que coincida con la frase hablada.")
        "speed" -> listOf("Observa la duración y el movimiento originales.", "Cambia la velocidad del clip y observa cómo cambia su duración.", "Compara ambas versiones y conserva la que comunique mejor.")
        "keyframes", "keyframes-motion" -> listOf("Define el estado inicial de la capa.", "Avanza en el tiempo y modifica posición o escala para crear otro punto clave.", "Reproduce y ajusta el movimiento para que sea fluido.")
        "color" -> listOf("Observa la exposición y el balance de color originales.", "Corrige primero la luz y después el contraste y la temperatura.", "Compara antes y después sin perder detalles.")
        "transitions" -> listOf("Coloca dos clips consecutivos en la línea de tiempo.", "Añade una transición discreta si ayuda a conectar las escenas.", "Compara con un corte directo y evita efectos innecesarios.")
        "overlays" -> listOf("Mantén el video principal como pista base.", "Añade una imagen, texto o video en una pista superior.", "Ajusta posición y duración de la capa.")
        "export" -> listOf("Revisa que el montaje y el audio estén completos.", "Selecciona una resolución y frecuencia coherentes con el material.", "Reproduce el archivo exportado para verificarlo.")
        "framing" -> listOf("Identifica el sujeto y los elementos que deben permanecer visibles.", "Selecciona la proporción del proyecto y ajusta escala y posición.", "Comprueba que no se corte información importante.")
        "story" -> listOf("Presenta la idea con un plano que sitúe al espectador.", "Ordena los planos para desarrollar la idea sin pausas innecesarias.", "Cierra con una imagen o frase que complete el mensaje.")
        else -> listOf("Prepara el clip o proyecto que vas a trabajar.", "Aplica el ajuste principal de esta lección.", "Reproduce el resultado y corrige lo necesario.")
    }
    Card(colors = CardDefaults.cardColors(containerColor = PanelAlt), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text("TALLER INTERACTIVO", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("Explora el proceso", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Simulación didáctica: toca cada etapa y mueve el indicador para entender cómo se organiza una edición. No controla tu editor real.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                stages.forEachIndexed { index, stage ->
                    Column(Modifier.weight(1f).background(if (selectedStage == index) Panel else Ink, RoundedCornerShape(10.dp)).clickable { selectedStage = index }.padding(9.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("0${index + 1}", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(stage, color = Color.White, fontSize = 10.sp, lineHeight = 13.sp)
                    }
                }
            }
            Text("VISTA DE LÍNEA DE TIEMPO", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().height(24.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.weight(0.38f).fillMaxHeight().background(Mint.copy(alpha = 0.75f), RoundedCornerShape(5.dp)))
                Box(Modifier.weight(0.34f).fillMaxHeight().background(Color(0xFF4D9CE8), RoundedCornerShape(5.dp)))
                Box(Modifier.weight(0.28f).fillMaxHeight().background(Color(0xFFB18AE8), RoundedCornerShape(5.dp)))
            }
            Text("Posición del indicador: ${(playhead * 100).toInt()}%", color = Muted, fontSize = 11.sp)
            Slider(value = playhead, onValueChange = { playhead = it }, colors = SliderDefaults.colors(thumbColor = Mint, activeTrackColor = Mint))
            InfoCard(stages[selectedStage], explanations[selectedStage])
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { selectedStage = (selectedStage - 1).coerceAtLeast(0) }, enabled = selectedStage > 0) { Text("Anterior", color = Mint) }
                TextButton(onClick = { selectedStage = (selectedStage + 1).coerceAtMost(2) }, enabled = selectedStage < 2) { Text("Siguiente", color = Mint) }
            }
        }
    }
}

@Composable
private fun MobileEditingGuide(lesson: Lesson) {
    val actions = when (lesson.id) {
        "start" -> listOf("Pulsa Nuevo proyecto y elige un video de tu galería.", "Localiza la pista de video en la parte inferior.", "Arrastra el cabezal para recorrer el clip y toca el clip para seleccionarlo.")
        "cut" -> listOf("Selecciona el clip en la línea de tiempo.", "Mueve el cabezal al punto del corte.", "Pulsa Dividir / Split; selecciona el fragmento sobrante y elimínalo.")
        "music" -> listOf("Abre Audio o Música y añade una pista.", "Ajusta el inicio de la pista en la línea de tiempo.", "Selecciona la pista y baja su volumen hasta que no tape la voz.")
        "text" -> listOf("Abre Texto y elige Añadir texto.", "Escribe una frase breve y ajusta tamaño, color y posición.", "Estira o recorta el bloque de texto para sincronizarlo con la voz.")
        "speed" -> listOf("Selecciona el clip que quieres modificar.", "Abre Velocidad y elige Normal o Curva si está disponible.", "Previsualiza el resultado y comprueba que el movimiento se vea natural.")
        "keyframes", "keyframes-motion" -> listOf("Selecciona un clip, texto o capa compatible.", "Coloca el cabezal al inicio y pulsa el icono de fotograma clave si aparece.", "Avanza en la línea de tiempo, cambia posición o escala y reproduce la animación.")
        "framing" -> listOf("Selecciona el clip y abre Recortar / Formato.", "Elige la proporción del proyecto, por ejemplo 9:16 para video vertical.", "Ajusta escala y posición para mantener visible el sujeto; previsualiza antes de confirmar.")
        "transitions" -> listOf("Coloca dos clips uno junto al otro.", "Pulsa el pequeño control entre ambos clips para abrir Transición.", "Prueba una transición sencilla, ajusta su duración y compara con un corte directo.")
        "color" -> listOf("Selecciona un clip y abre Ajustar / Ajustes.", "Modifica exposición o brillo primero; después revisa contraste y temperatura.", "Compara antes y después y repite ajustes moderados en clips de la misma escena.")
        "voice" -> listOf("Selecciona el audio o graba una voz en off desde Audio.", "Si existe la opción, prueba reducción de ruido con moderación.", "Ajusta el volumen de voz y música y escucha el resultado con el altavoz del teléfono.")
        "overlays" -> listOf("Abre Superposición / Overlay o añade una nueva capa.", "Importa una imagen o video y ajusta tamaño y posición en la vista previa.", "Recorta la duración de esa capa desde su pista en la línea de tiempo.")
        "export" -> listOf("Pulsa Exportar y revisa las opciones disponibles.", "Elige resolución y fotogramas por segundo compatibles con el material original.", "Guarda el archivo y reprodúcelo desde la galería para revisar imagen y sonido.")
        "story" -> listOf("Ordena los clips para mostrar inicio, desarrollo y cierre.", "Recorta pausas y repeticiones desde la línea de tiempo.", "Reproduce la secuencia completa y comprueba que se entienda sin explicaciones.")
        else -> listOf("Abre tu proyecto y selecciona el clip o capa que vas a editar.", "Busca la herramienta indicada en la barra inferior o menú de edición.", "Previsualiza el cambio antes de exportar.")
    }
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("TUTORIAL PARA EDITAR DESDE EL CELULAR", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("Qué tocar en tu editor", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Guía práctica orientativa para CapCut, VN y editores móviles similares. La ubicación y el nombre de algunas herramientas pueden cambiar según la versión.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
            actions.forEachIndexed { index, action ->
                Row(Modifier.fillMaxWidth().background(PanelAlt, RoundedCornerShape(12.dp)).padding(11.dp), verticalAlignment = Alignment.Top) {
                    Box(Modifier.size(26.dp).background(Mint.copy(alpha = 0.18f), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                        Text("${index + 1}", color = Mint, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(action, color = Color.White, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
                }
            }
            Text("No es una grabación de pantalla: es una guía de navegación. Practica cada acción dentro de tu aplicación.", color = Muted, fontSize = 10.sp)
        }
    }
}


private fun officialGuideFor(lessonId: String): Pair<String, String> = when (lessonId) {
    "cut" -> "https://www.capcut.com/es-es/resource/como-recortar-una-parte-de-un-video" to "Guía oficial: recortar y dividir clips"
    "text" -> "https://www.capcut.com/es-es/resource/how-to-add-subtitle-in-capcut" to "Guía oficial: subtítulos en móvil"
    "start", "story" -> "https://www.capcut.com/es-es/resource/como-editar-un-video-desde-cero" to "Guía oficial: editar desde cero"
    "music", "voice" -> "https://www.capcut.com/es-es/resource/como-editar-un-video-desde-cero" to "Guía oficial: audio y montaje"
    "speed", "keyframes", "keyframes-motion", "transitions", "color", "overlays" ->
        "https://www.capcut.com/es-es/resource/how-to-use-capcut" to "Guía oficial: herramientas de edición"
    "export" -> "https://www.capcut.com/es-es/resource/capcut-app" to "Guía oficial: exportar y guardar"
    else -> "https://www.capcut.com/es-es/resource/capcut-tutorial-for-beginners" to "Guía oficial para principiantes"
}

@Composable
private fun TutorialResources(lesson: Lesson) {
    val context = LocalContext.current
    val video = tutorialVideoFor(lesson.id)
    val (guideUrl, guideTitle) = officialGuideFor(lesson.id)
    fun openExternal(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }
    Card(colors = CardDefaults.cardColors(containerColor = PanelAlt), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("MATERIAL REAL DE APRENDIZAJE", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("Mira la herramienta en uso", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Estos recursos se abren fuera de VEXORA para evitar el reproductor integrado que presentó fallos. El video es de un creador externo y la guía escrita pertenece al centro de ayuda de CapCut.", color = Muted, fontSize = 12.sp, lineHeight = 17.sp)
            Button(
                onClick = { openExternal("https://www.youtube.com/watch?v=${video.videoId}&t=${video.startSeconds}s") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("▶  VER VIDEO REAL · ${video.chapter}", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { openExternal(guideUrl) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Mint),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("VER GUÍA OFICIAL CON IMÁGENES  ↗")
            }
            Text(guideTitle, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text("Las imágenes y los nombres de botones pueden variar según la versión de CapCut y el teléfono. VEXORA no presenta estas páginas externas como capturas propias.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun VisualDemo(lesson: Lesson) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("DEMOSTRACIÓN VISUAL", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Text(when (lesson.id) {
                "cut" -> "Un clip, tres momentos"
                "music", "voice" -> "Equilibrio de sonido"
                "text" -> "Texto dentro del encuadre"
                "speed" -> "Compara el ritmo"
                "keyframes", "keyframes-motion" -> "Movimiento con puntos clave"
                "color" -> "Ajuste antes y después"
                "transitions" -> "Conectar dos escenas"
                "overlays" -> "Capas en la composición"
                "export" -> "Revisión antes de exportar"
                "framing" -> "Composición sencilla"
                "story" -> "Orden de una historia"
                else -> "Así se organiza tu edición"
            }, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            when (lesson.id) {
                "cut", "start", "story" -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        DemoBlock("INICIO", Mint, Modifier.weight(1f))
                        DemoBlock("ACCIÓN", Color(0xFF4D9CE8), Modifier.weight(1f))
                        DemoBlock("CIERRE", Color(0xFFB18AE8), Modifier.weight(1f))
                    }
                    Text("Línea de tiempo: cada bloque representa una parte del video. Ordena y recorta para contar mejor la idea.", color = Muted, fontSize = 12.sp)
                }
                "music", "voice" -> {
                    DemoTrack("VOZ / AUDIO ORIGINAL", listOf(0.7f, 0.9f, 0.6f, 0.8f, 0.5f), Mint)
                    DemoTrack("MÚSICA DE FONDO", listOf(0.25f, 0.3f, 0.2f, 0.28f, 0.22f), Color(0xFF4D9CE8))
                    Text("La voz debe destacar. La música acompaña a un volumen más bajo.", color = Muted, fontSize = 12.sp)
                }
                "text" -> {
                    Box(Modifier.fillMaxWidth().height(112.dp).background(Color(0xFF34465C), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("TU VIDEO", color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp)
                            Text("UN TÍTULO CLARO", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            Text("Subtítulo fácil de leer", color = Mint, fontSize = 11.sp)
                        }
                    }
                    Text("Contraste alto, pocas palabras y espacio alrededor del texto.", color = Muted, fontSize = 12.sp)
                }
                "speed" -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DemoBlock("1×\nNORMAL", Mint, Modifier.weight(1f))
                        DemoBlock("2×\nRÁPIDO", Color(0xFF4D9CE8), Modifier.weight(1f))
                        DemoBlock("0.5×\nLENTO", Color(0xFFB18AE8), Modifier.weight(1f))
                    }
                    Text("La velocidad cambia la duración y la sensación del movimiento.", color = Muted, fontSize = 12.sp)
                }
                "keyframes", "keyframes-motion" -> {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        DemoPoint("INICIO", "●")
                        Text("················", color = Muted)
                        DemoPoint("FINAL", "◆")
                    }
                    Text("Define un valor al inicio y otro después. El editor interpola el movimiento entre ambos.", color = Muted, fontSize = 12.sp)
                }
                "color" -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DemoBlock("ANTES\nFRÍO", Color(0xFF5D7894), Modifier.weight(1f))
                        DemoBlock("DESPUÉS\nEQUILIBRADO", Color(0xFFB58B62), Modifier.weight(1f))
                    }
                    Text("Ajusta poco a poco exposición, contraste y temperatura. Compara siempre el resultado.", color = Muted, fontSize = 12.sp)
                }
                "transitions" -> {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        DemoBlock("ESCENA A", Mint, Modifier.weight(1f))
                        Text("  ⇢  ", color = Color.White, fontSize = 18.sp)
                        DemoBlock("ESCENA B", Color(0xFF4D9CE8), Modifier.weight(1f))
                    }
                    Text("Prueba un corte directo y un fundido corto. Elige el que mantenga mejor la continuidad.", color = Muted, fontSize = 12.sp)
                }
                "overlays" -> {
                    DemoBlock("CAPA SUPERIOR: TEXTO / IMAGEN", Color(0xFFB18AE8), Modifier.fillMaxWidth())
                    DemoBlock("VIDEO PRINCIPAL", Mint, Modifier.fillMaxWidth())
                    Text("Las capas se apilan y pueden tener posiciones y duraciones diferentes.", color = Muted, fontSize = 12.sp)
                }
                else -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DemoBlock("PREPARAR", Mint, Modifier.weight(1f))
                        DemoBlock("EDITAR", Color(0xFF4D9CE8), Modifier.weight(1f))
                        DemoBlock("REVISAR", Color(0xFFB18AE8), Modifier.weight(1f))
                    }
                    Text("Observa el ejemplo y reproduce el mismo proceso en tu editor móvil.", color = Muted, fontSize = 12.sp)
                }
            }
            Text("Ejemplo ilustrativo · Los nombres de botones pueden variar según la aplicación.", color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun DemoBlock(label: String, color: Color, modifier: Modifier = Modifier) {
    Box(modifier.height(58.dp).background(color.copy(alpha = 0.22f), RoundedCornerShape(10.dp)).padding(7.dp), contentAlignment = Alignment.Center) {
        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun DemoTrack(label: String, levels: List<Float>, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().height(28.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            levels.forEach { level ->
                Box(Modifier.weight(1f).fillMaxHeight(level).background(color, RoundedCornerShape(4.dp)))
            }
        }
    }
}

@Composable
private fun DemoPoint(label: String, symbol: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(symbol, color = Mint, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

private fun difficultyColor(level: String): Color = when (level.lowercase()) {
    "principiante", "básico", "basico" -> Color(0xFF16A34A)
    "intermedio" -> Color(0xFFEAB308)
    "avanzado" -> Color(0xFFDC2626)
    else -> Muted
}

@Composable
private fun DifficultyTag(level: String) {
    val color = difficultyColor(level)
    val textColor = if (level.equals("Intermedio", true)) Color(0xFFFFE9A6) else color
    Surface(color = color.copy(alpha = 0.16f), contentColor = textColor, shape = RoundedCornerShape(50)) {
        Row(Modifier.padding(horizontal = 9.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(Modifier.size(7.dp).background(color, RoundedCornerShape(50)))
            Text(level, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DifficultyLegend() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
        DifficultyTag("Principiante")
        DifficultyTag("Intermedio")
        DifficultyTag("Avanzado")
    }
}

@Composable
private fun LessonCard(lesson: Lesson, click: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = click), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(lesson.app, color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    DifficultyTag(lesson.level)
                    Text(lesson.duration, color = Muted, fontSize = 10.sp)
                }
            }
            Text(lesson.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(lesson.summary, color = Muted, fontSize = 12.sp)
            Text("Abrir lección  ›", color = Mint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun Heading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun InfoCard(title: String, subtitle: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
    }
}
