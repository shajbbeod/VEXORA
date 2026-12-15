# VEXORA — Academia de edición móvil

VEXORA es una aplicación Android educativa para aprender edición de video desde el celular, desde nivel principiante hasta avanzado.

## Funciones actuales
- Inicio renovado con bienvenida, progreso visual, accesos rápidos por objetivo, siguiente lección recomendada, reto práctico y acceso al catálogo. El acceso «Audio y música» abre la lección de voz y volumen.
- Catálogo de 14 lecciones agrupadas por nivel, con filtros combinables por aplicación, nivel y duración.
- Resumen de filtros y botón «Ver tutoriales» para aplicar la búsqueda.
- Resultados agrupados por nivel y alternativas del catálogo cuando no hay coincidencias; no se inventan lecciones.
- Búsqueda por título, aplicación, nivel, conceptos, pasos y ejercicios.
- Guías paso a paso con consejos y prácticas.
- Guías prácticas dentro de cada lección con acciones para tocar en editores móviles: importar, seleccionar clips, dividir, añadir audio/texto, ajustar velocidad, keyframes, capas y exportar. Los nombres y la ubicación de herramientas pueden variar por versión.
- Demostraciones visuales ilustrativas por técnica (cortes, pistas de audio, texto, velocidad, keyframes, color, transiciones y capas).
- Pregunta de comprobación por lección con corrección inmediata, explicación y posibilidad de reintentar.
- Retos prácticos guiados y específicos para cada lección, con cuatro tareas concretas, avance guardado automáticamente y desbloqueo de finalización al completar el reto.
- Sección independiente de proyectos guiados con tres recorridos completos: reel dinámico (principiante), tutorial con voz y subtítulos (intermedio) y montaje cinematográfico (avanzado).
- Cada proyecto incluye objetivo, duración estimada, etapas prácticas marcables, barra de progreso, guardado automático local y opción de reiniciar al terminar.
- Favoritos y progreso guardados localmente.
- Los retos prácticos y el avance de cada proyecto se guardan automáticamente en el dispositivo y pueden retomarse después.
- Interfaz oscura con acento verde menta, diseñada para pantallas móviles.

## Contenido incluido
Fundamentos de línea de tiempo, cortes y divisiones, música y volumen, textos y subtítulos, velocidad, keyframes, composición, transiciones, corrección de color, limpieza de voz, capas, exportación, ritmo narrativo y animación con curvas.

## Aplicaciones
Las lecciones incluyen ejemplos para CapCut, Alight Motion, VN Video Editor, KineMaster y PowerDirector. La disponibilidad y el nombre de cada herramienta pueden variar según la versión y la aplicación.

## Limitaciones conocidas
- Se retiró el reproductor externo de YouTube que en algunos teléfonos aparecía negro. Esta versión ofrece instrucciones prácticas dentro de la app, pero todavía no incluye grabaciones de pantalla originales ni videos reproducibles propios.
- El catálogo todavía necesita videos específicos adicionales y grabaciones originales de cada técnica y de otros editores móviles.
- Aún faltan capturas anotadas reales de las interfaces.
- Aún faltan videos demostrativos reales, cuestionarios de varias preguntas y rutas completas independientes para cada aplicación.
- El progreso se guarda localmente en el dispositivo.

## Enfoque didáctico\nLas lecciones priorizan la práctica en el teléfono: explicación breve, guía de acciones, demostración esquemática y reto verificable. Las demostraciones visuales son ilustrativas y no deben confundirse con capturas reales de una aplicación.\n\n## Tecnología
Kotlin, Jetpack Compose, Material 3, Android SDK 35 y Java 17.

## Compilar
Con Android SDK 35 y Gradle 8.9 instalado: `gradle assembleDebug`.

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Estado
La academia inicial está en desarrollo. La compilación y las pruebas de esta actualización deben confirmarse en GitHub Actions antes de distribuir un APK nuevo.


## Dificultad identificada por colores

Las lecciones y los proyectos muestran una etiqueta de dificultad con color: verde para Principiante/Básico, amarillo para Intermedio y rojo para Avanzado. La leyenda aparece en Cursos y los colores también se muestran en las tarjetas y pantallas de detalle.
