package com.aiko.companion

import org.junit.Assert.assertEquals
import org.junit.Test

class DemoReplyTest {
    @Test
    fun respondsToGreeting() {
        assertEquals(
            "¡Hola! Qué gusto saludarte. Cuéntame, ¿qué tienes en mente?",
            demoReply("Hola, Aiko")
        )
    }

    @Test
    fun respondsToThanks() {
        assertEquals("¡De nada! ¿En qué más puedo ayudarte?", demoReply("gracias"))
    }

    @Test
    fun recognizesAccentedAndUnaccentedIdentityQuestion() {
        val expected = "Soy Aiko, una compañera virtual en desarrollo. Mi personaje 3D y la conversación inteligente llegarán en próximas etapas."
        assertEquals(expected, demoReply("quién eres"))
        assertEquals(expected, demoReply("quien eres"))
    }

    @Test
    fun fallbackKeepsOriginalMessage() {
        assertEquals(
            "Te leí: Quiero hablar de música. En esta versión uso respuestas de demostración. La conexión con una IA real se añadirá después.",
            demoReply("Quiero hablar de música.")
        )
    }

    @Test
    fun fallbackDoesNotDuplicateQuestionMark() {
        assertEquals(
            "Te leí: ¿Qué música recomiendas? En esta versión uso respuestas de demostración. La conexión con una IA real se añadirá después.",
            demoReply("¿Qué música recomiendas?")
        )
    }

    @Test
    fun fallbackDoesNotDuplicateExclamationMark() {
        assertEquals(
            "Te leí: ¡Qué buena idea! En esta versión uso respuestas de demostración. La conexión con una IA real se añadirá después.",
            demoReply("¡Qué buena idea!")
        )
    }

    @Test
    fun fallbackPreservesEllipsis() {
        assertEquals(
            "Te leí: Quiero contarte algo… En esta versión uso respuestas de demostración. La conexión con una IA real se añadirá después.",
            demoReply("Quiero contarte algo…")
        )
    }
}
