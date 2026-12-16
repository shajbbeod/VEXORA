package com.aiko.companion

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private data class ChatMessage(val text: String, val fromAiko: Boolean)

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var speaker: TextToSpeech? = null
    private var speakerReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        speaker = TextToSpeech(this, this)
        setContent { AikoScreen(onSpeak = ::speak) }
    }

    override fun onInit(status: Int) {
        speakerReady = status == TextToSpeech.SUCCESS
        if (speakerReady) {
            val result = speaker?.setLanguage(Locale("es", "ES"))
            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED) {
                speaker?.setLanguage(Locale("es", "US"))
            }
        }
    }

    private fun speak(text: String) {
        if (speakerReady) speaker?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "aiko_message")
    }

    override fun onDestroy() {
        speaker?.stop()
        speaker?.shutdown()
        speaker = null
        super.onDestroy()
    }
}

@Composable
private fun AikoScreen(onSpeak: (String) -> Unit) {
    var draft by remember { mutableStateOf("") }
    val messages = remember {
        mutableStateListOf(
            ChatMessage("¡Hola! Soy Aiko. Esta es mi primera versión. ¿De qué te gustaría hablar?", true)
        )
    }

    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = Color(0xFF10111B)) {
            Column(
                Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text("AIKO", color = Color(0xFFFF91CC), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Tu compañera virtual", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 25.sp)
                    Text("Etapa 1 · Prototipo conversacional", color = Color(0xFFB9B8C8), fontSize = 12.sp)
                }

                Surface(
                    Modifier.weight(1f).fillMaxWidth(),
                    color = Color(0xFF1A1C2B),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    LazyColumn(
                        Modifier.fillMaxSize().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                Modifier.fillMaxWidth(),
                                color = Color(0xFF29253B),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(
                                    Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("✦", color = Color(0xFFFF91CC), fontSize = 42.sp)
                                    Text("AIKO", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    Image(
                                        painter = painterResource(id = R.drawable.aiko_avatar),
                                        contentDescription = "Retrato provisional de Aiko",
                                        modifier = Modifier.fillMaxWidth().height(250.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                    Text("Retrato provisional · modelo 3D pendiente", color = Color(0xFFB9B8C8), fontSize = 12.sp)
                                }
                            }
                        }
                        items(messages) { message ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = if (message.fromAiko) Arrangement.Start else Arrangement.End
                            ) {
                                Surface(
                                    color = if (message.fromAiko) Color(0xFF302A46) else Color(0xFF75416C),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(message.text, Modifier.padding(12.dp), color = Color.White, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Escribe un mensaje…") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )
                    Button(onClick = {
                        val question = draft.trim()
                        if (question.isNotEmpty()) {
                            messages.add(ChatMessage(question, false))
                            val reply = demoReply(question)
                            messages.add(ChatMessage(reply, true))
                            onSpeak(reply)
                            draft = ""
                        }
                    }) { Text("Enviar") }
                }
                Text(
                    "Respuestas de demostración y voz del sistema. La IA en línea aún no está conectada.",
                    color = Color(0xFFAAA9B8),
                    fontSize = 10.sp
                )
            }
        }
    }
}

private fun demoReply(message: String): String {
    val normalized = message.lowercase(Locale.ROOT)
    return when {
        normalized.contains("hola") || normalized.contains("buenas") ->
            "¡Hola! Qué gusto saludarte. Cuéntame, ¿qué tienes en mente?"
        normalized.contains("cómo estás") || normalized.contains("como estas") ->
            "Estoy lista para conversar. ¿Qué te gustaría hacer hoy?"
        normalized.contains("quién eres") || normalized.contains("quien eres") ->
            "Soy Aiko, una compañera virtual en desarrollo. Mi personaje 3D y la conversación inteligente llegarán en próximas etapas."
        else ->
            "Te leí: $message. En esta versión uso respuestas de demostración. La conexión con una IA real se añadirá después."
    }
}
