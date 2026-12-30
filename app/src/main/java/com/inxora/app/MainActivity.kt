package com.inxora.app

import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.googlefonts.Font as GoogleFontFile
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import java.io.File

private data class FontEntry(val name: String, val category: String, val sample: String, val style: FontFamily = FontFamily.Default, val imported: Boolean = false)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { InxoraApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InxoraApp() {
    val context = LocalContext.current
    val categories = listOf("Todas", "Sans serif", "Serif", "Display", "Manuscritas", "Mis fuentes")
    val googleFontProvider = remember {
        GoogleFont.Provider(
            providerAuthority = "com.google.android.gms.fonts",
            providerPackage = "com.google.android.gms",
            certificates = R.array.com_google_android_gms_fonts_certs
        )
    }

    // Fuentes reales de Google Fonts. Se descargan bajo demanda y quedan en caché del proveedor.
    val fonts = remember { mutableStateListOf(
        FontEntry("Roboto", "Sans serif", "Aa Bb Cc 123", FontFamily(GoogleFontFile(GoogleFont("Roboto"), googleFontProvider))),
        FontEntry("Open Sans", "Sans serif", "Lectura clara y moderna", FontFamily(GoogleFontFile(GoogleFont("Open Sans"), googleFontProvider))),
        FontEntry("Montserrat", "Sans serif", "PORTADAS Y TÍTULOS", FontFamily(GoogleFontFile(GoogleFont("Montserrat"), googleFontProvider, weight = FontWeight.Bold))),
        FontEntry("Poppins", "Sans serif", "Diseño limpio y actual", FontFamily(GoogleFontFile(GoogleFont("Poppins"), googleFontProvider))),
        FontEntry("Lato", "Sans serif", "Aa Bb Cc 123", FontFamily(GoogleFontFile(GoogleFont("Lato"), googleFontProvider))),
        FontEntry("Nunito", "Sans serif", "Amable y redondeada", FontFamily(GoogleFontFile(GoogleFont("Nunito"), googleFontProvider))),
        FontEntry("Raleway", "Sans serif", "Estilo minimalista", FontFamily(GoogleFontFile(GoogleFont("Raleway"), googleFontProvider))),
        FontEntry("Oswald", "Display", "TÍTULOS CON FUERZA", FontFamily(GoogleFontFile(GoogleFont("Oswald"), googleFontProvider, weight = FontWeight.Bold))),
        FontEntry("Bebas Neue", "Display", "IMPACTO VISUAL", FontFamily(GoogleFontFile(GoogleFont("Bebas Neue"), googleFontProvider))),
        FontEntry("Anton", "Display", "TEXTO DE GRAN IMPACTO", FontFamily(GoogleFontFile(GoogleFont("Anton"), googleFontProvider))),
        FontEntry("Archivo Black", "Display", "DISEÑO DESTACADO", FontFamily(GoogleFontFile(GoogleFont("Archivo Black"), googleFontProvider))),
        FontEntry("Playfair Display", "Serif", "Elegancia editorial", FontFamily(GoogleFontFile(GoogleFont("Playfair Display"), googleFontProvider))),
        FontEntry("Merriweather", "Serif", "Lectura clásica", FontFamily(GoogleFontFile(GoogleFont("Merriweather"), googleFontProvider))),
        FontEntry("Lora", "Serif", "Un toque literario", FontFamily(GoogleFontFile(GoogleFont("Lora"), googleFontProvider))),
        FontEntry("Lobster", "Manuscritas", "Una firma con estilo", FontFamily(GoogleFontFile(GoogleFont("Lobster"), googleFontProvider))),
        FontEntry("Pacifico", "Manuscritas", "Creatividad y personalidad", FontFamily(GoogleFontFile(GoogleFont("Pacifico"), googleFontProvider))),
        FontEntry("Dancing Script", "Manuscritas", "Escritura elegante", FontFamily(GoogleFontFile(GoogleFont("Dancing Script"), googleFontProvider)))
    ) }
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todas") }
    var favorites by remember { mutableStateOf(setOf<String>()) }
    var showFavorites by remember { mutableStateOf(false) }
    var selectedFont by remember { mutableStateOf<FontEntry?>(null) }
    var previewText by remember { mutableStateOf("Escribe tu texto aquí") }


    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val name = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.') ?: "Fuente importada"
                val file = File(context.cacheDir, "font_" + System.currentTimeMillis() + ".font")
                context.contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use { output -> input.copyTo(output) } } ?: error("No se pudo leer el archivo")
                val typeface = Typeface.createFromFile(file)
                fonts.add(FontEntry(name, "Mis fuentes", "Vista previa Aa 123", FontFamily(typeface), true))
                selectedCategory = "Mis fuentes"
            }.onFailure {
                android.widget.Toast.makeText(context, "No se pudo importar esa fuente", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    val visibleFonts = fonts.filter { font ->
        (selectedCategory == "Todas" || font.category == selectedCategory) &&
        (!showFavorites || font.name in favorites) &&
        (font.name.contains(query, true) || font.sample.contains(query, true))
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF8B7CFF), background = Color(0xFF0D0E14), surface = Color(0xFF171923))) {
        Scaffold(containerColor = Color(0xFF0D0E14)) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(22.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("INXORA", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text("Tu espacio creativo de tipografías", color = Color(0xFF9A9CAD), fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        TextButton(onClick = { context.startActivity(Intent(context, VideoEditorActivity::class.java)) }) { Text("Editor de vídeo", color = Color(0xFFB7ADFF)) }
                        TextButton(onClick = { showFavorites = !showFavorites }) { Text(if (showFavorites) "Ver todas" else "♡ Favoritos", color = Color(0xFFB7ADFF)) }
                    }
                }
                Spacer(Modifier.height(20.dp))
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Buscar fuentes...", color = Color(0xFF85899A)) }, singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFF8B7CFF), unfocusedBorderColor = Color(0xFF303342), cursorColor = Color(0xFFB7ADFF))
                )
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Explorar categorías", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { importLauncher.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream", "*/*")) }) { Text("+ Importar", color = Color(0xFFB7ADFF)) }
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { category ->
                        val active = selectedCategory == category
                        Surface(color = if (active) Color(0xFF8B7CFF) else Color(0xFF1B1E2A), shape = RoundedCornerShape(50), modifier = Modifier.clickable { selectedCategory = category }) {
                            Text(category, color = if (active) Color.White else Color(0xFFB9BBC8), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (showFavorites) "Mis favoritos" else "Biblioteca de fuentes", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("${visibleFonts.size} fuentes", color = Color(0xFF85899A), fontSize = 12.sp)
                }
                Spacer(Modifier.height(12.dp))
                if (visibleFonts.isEmpty()) {
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { Text("No hay fuentes en esta categoría todavía.", color = Color(0xFF9295A5)) }
                } else {
                    LazyVerticalGrid(columns = GridCells.Fixed(2), contentPadding = PaddingValues(bottom = 24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                        gridItems(visibleFonts, key = { it.name }) { font ->
                            Surface(color = Color(0xFF191C27), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().clickable { selectedFont = font }) {
                                Column(Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(font.name, color = Color(0xFFE4E4EF), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                        TextButton(contentPadding = PaddingValues(0.dp), onClick = { favorites = if (font.name in favorites) favorites - font.name else favorites + font.name }) {
                                            Text(if (font.name in favorites) "♥" else "♡", color = Color(0xFFB7ADFF), fontSize = 18.sp)
                                        }
                                    }
                                    Text("Aa", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Bold, fontFamily = font.style)
                                    Text(font.sample, color = Color(0xFF9B9EAD), fontSize = 10.sp, fontFamily = font.style, maxLines = 1)
                                    Spacer(Modifier.height(8.dp))
                                    Text(font.category, color = Color(0xFF9D91FF), fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        selectedFont?.let { font ->
            AlertDialog(onDismissRequest = { selectedFont = null }, containerColor = Color(0xFF191C27),
                title = { Text(font.name, color = Color.White) },
                text = { Column {
                    Text("Vista previa en tiempo real", color = Color(0xFFB7B9C7), fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = previewText,
                        onValueChange = { previewText = it },
                        label = { Text("Escribe algo para probar") },
                        singleLine = false,
                        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = font.style, fontSize = 23.sp, color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF8B7CFF), unfocusedBorderColor = Color(0xFF45485A)
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Aa Bb Cc Dd 123456789", color = Color.White, fontSize = 27.sp, fontFamily = font.style)
                    Text("Categoría: ${font.category}", color = Color(0xFFB7B9C7))
                    if (font.imported) Text("Fuente importada en esta sesión.", color = Color(0xFF9D91FF), fontSize = 12.sp)
                } },
                confirmButton = { TextButton(onClick = { selectedFont = null }) { Text("Cerrar") } })
        }
    }
}
