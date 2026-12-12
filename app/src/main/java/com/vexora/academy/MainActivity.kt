package com.vexora.academy

import android.os.Bundle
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
        "Anima un texto para que entre desde un lado y termine centrado.")
)

private val tabs = listOf("Inicio", "Cursos", "Buscar", "Guardados", "Perfil")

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
    Scaffold(
        containerColor = Ink,
        bottomBar = {
            if (current == null) NavigationBar(containerColor = Panel) {
                tabs.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = { Text(when (item) { "Inicio" -> "⌂"; "Cursos" -> "▤"; "Buscar" -> "⌕"; "Guardados" -> "♡"; else -> "●" }, fontSize = 18.sp) },
                        label = { Text(item, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        Surface(Modifier.fillMaxSize().padding(padding), color = Ink) {
            if (current != null) {
                LessonDetail(current, saved.contains(current.id), completed.contains(current.id),
                    { lessonId = null }, { toggleSave(current.id) }, { complete(current.id) })
            } else when (tab) {
                "Inicio" -> HomeScreen(completed.size, { lessonId = it }, { tab = "Cursos" })
                "Cursos" -> CoursesScreen { lessonId = it }
                "Buscar" -> SearchScreen(query, { query = it }) { lessonId = it }
                "Guardados" -> SavedScreen(lessons.filter { saved.contains(it.id) }) { lessonId = it }
                else -> ProfileScreen(completed.size)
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
private fun HomeScreen(done: Int, open: (String) -> Unit, courses: () -> Unit) {
    Page {
        Header()
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Aprende. Practica. Crea.", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Domina la edición de video desde tu celular, paso a paso.", color = Muted, fontSize = 14.sp)
        }
        Card(colors = CardDefaults.cardColors(containerColor = PanelAlt), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("TU CAMINO COMO EDITOR", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Cada gran editor comenzó aprendiendo lo básico.", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(done.toString() + " de " + lessons.size + " lecciones completadas", color = Muted, fontSize = 12.sp)
                LinearProgressIndicator(progress = done.toFloat() / lessons.size, modifier = Modifier.fillMaxWidth(), color = Mint)
                Button(onClick = { open("start") }, colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink)) {
                    Text("Comenzar primera clase", fontWeight = FontWeight.Bold)
                }
            }
        }
        Heading("Explora VEXORA", "Aprende a tu ritmo")
        listOf(
            "Cursos por niveles" to "Desde principiante hasta avanzado",
            "Tutoriales paso a paso" to "Aprende mirando y practicando",
            "Consejos de edición" to "Pequeños cambios, mejores videos",
            "Prácticas y retos" to "Aplica lo que acabas de aprender"
        ).forEachIndexed { index, item ->
            Card(Modifier.fillMaxWidth().clickable { if (index == 0) courses() else open(lessons[(index + 1).coerceAtMost(lessons.lastIndex)].id) },
                colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("0" + (index + 1), color = Mint, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.first, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(item.second, color = Muted, fontSize = 12.sp)
                    }
                    Text("›", color = Mint, fontSize = 26.sp)
                }
            }
        }
        Heading("Continúa aprendiendo", "Tu primera lección")
        LessonCard(lessons.first()) { open(lessons.first().id) }
    }
}

@Composable
private fun CoursesScreen(open: (String) -> Unit) {
    Page {
        Header()
        Text("Tu ruta de aprendizaje", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Avanza a tu ritmo. Cada nivel prepara las habilidades del siguiente.", color = Muted, fontSize = 13.sp)
        listOf("Principiante", "Básico", "Intermedio", "Avanzado").forEach { level ->
            val group = lessons.filter { it.level == level }
            if (group.isNotEmpty()) {
                Heading(level, group.size.toString() + " lección(es)")
                group.forEach { LessonCard(it) { open(it.id) } }
            }
        }
        Heading("Más aplicaciones", "Aprende herramientas móviles")
        listOf("CapCut", "Alight Motion", "VN Video Editor", "KineMaster", "PowerDirector").forEach {
            InfoCard(it, "Tutoriales organizados según las herramientas de cada editor")
        }
    }
}

@Composable
private fun SearchScreen(query: String, change: (String) -> Unit, open: (String) -> Unit) {
    val found = lessons.filter { (it.title + it.app + it.level + it.summary).contains(query, ignoreCase = true) }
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
private fun ProfileScreen(done: Int) {
    Page {
        Header()
        Text("Mi aprendizaje", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("PROGRESO GENERAL", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(done.toString() + " / " + lessons.size, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = done.toFloat() / lessons.size, modifier = Modifier.fillMaxWidth(), color = Mint)
                Text("Las lecciones completadas se guardan en este dispositivo.", color = Muted, fontSize = 12.sp)
            }
        }
        InfoCard("Nivel actual", if (done == 0) "Principiante · empieza con lo esencial" else "En formación · sigue practicando")
        InfoCard("Objetivo de VEXORA", "Aprender técnicas reales y mejorar con cada proyecto.")
    }
}

@Composable
private fun LessonDetail(lesson: Lesson, isSaved: Boolean, isDone: Boolean, back: () -> Unit, save: () -> Unit, finish: () -> Unit) {
    Page {
        TextButton(onClick = back) { Text("‹  Volver", color = Mint) }
        Text(lesson.app.uppercase(), color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(lesson.title, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text(lesson.level + "  ·  " + lesson.duration, color = Muted, fontSize = 12.sp)
        Text(lesson.summary, color = Color.White, fontSize = 15.sp)
        Card(colors = CardDefaults.cardColors(containerColor = PanelAlt), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("VIDEO TUTORIAL", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Box(Modifier.fillMaxWidth().height(150.dp).background(Ink, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("▶", color = Mint, fontSize = 38.sp)
                        Text("Demostración audiovisual", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("El video de esta clase se incorporará en la siguiente etapa.", color = Muted, fontSize = 10.sp)
                    }
                }
                Text("Mientras tanto, sigue la guía escrita y practica en tu editor.", color = Muted, fontSize = 11.sp)
            }
        }
        Heading("Paso a paso", lesson.steps.size.toString() + " pasos")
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
        InfoCard("TU PRÁCTICA", lesson.practice)
        Button(onClick = save, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = PanelAlt, contentColor = Mint)) {
            Text(if (isSaved) "♥  Guardado en favoritos" else "♡  Guardar lección")
        }
        Button(onClick = finish, modifier = Modifier.fillMaxWidth(), enabled = !isDone,
            colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink)) {
            Text(if (isDone) "Lección completada ✓" else "Marcar como completada", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LessonCard(lesson: Lesson, click: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = click), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(lesson.app, color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(lesson.level + " · " + lesson.duration, color = Muted, fontSize = 10.sp)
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
