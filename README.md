# Aiko 3D Android

Aplicación Android para una compañera virtual estilo anime llamada Aiko.

## Etapa 1 — Prototipo conversacional
- Interfaz Android con Kotlin y Jetpack Compose.
- Chat local de demostración.
- Respuestas locales cubiertas por pruebas unitarias JUnit y ejecutadas antes de compilar el APK en GitHub Actions.
- El mensaje de respaldo conserva punto, interrogación, exclamación y puntos suspensivos sin duplicarlos; hay pruebas unitarias para esos casos.
- Lectura de respuestas con Android TextToSpeech. La voz depende de los motores instalados en el teléfono.
- Base preparada para integrar un servicio de IA mediante un backend seguro.

## Compilar
Abrir el repositorio en Android Studio y ejecutar `assembleDebug`, o iniciar el workflow de GitHub Actions.

## Estado
Validación: el workflow #184 compiló correctamente y generó el artefacto `Aiko-debug-apk` (9,063,721 bytes; disponible hasta el 30 de diciembre de 2026). La instalación y prueba en un teléfono físico aún están pendientes.

Esta etapa todavía no contiene el modelo 3D, rigging, animaciones ni una IA en línea. No se incluyen claves privadas dentro de la APK; la conexión inteligente se implementará mediante un backend en una etapa posterior.
