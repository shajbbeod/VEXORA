# Aiko 3D — Hoja de ruta

## Etapa 1 — Base Android
- [x] Aplicación Android Kotlin + Compose.
- [x] Interfaz inicial de conversación.
- [x] Lectura de respuestas mediante Android TextToSpeech.
- [x] Verificar compilación y generación del APK en GitHub Actions (run #184, 2026-12-16).
- [x] Añadir pruebas unitarias a las respuestas locales de demostración y ejecutarlas en CI.
- [x] Corregir el fallback para conservar la puntuación final y cubrir punto, interrogación, exclamación y puntos suspensivos con pruebas.
- [ ] Instalar y probar el APK en un dispositivo Android real.

## Etapa 2 — Personaje 3D
- [ ] Integrar el modelo de Aiko y validar formato/licencia.
- [ ] Preparar materiales, iluminación y cámara.
- [ ] Integrar rig y animaciones de reposo y habla.
- [ ] Sincronizar animación facial con audio.

## Etapa 3 — Conversación inteligente
- [ ] Crear backend seguro para el proveedor de IA.
- [ ] Implementar contexto de conversación y manejo de errores.
- [ ] No guardar claves privadas en la aplicación.

## Etapa 4 — Voz
- [ ] Seleccionar voz femenina natural en español.
- [ ] Integrar reproducción y controles.
- [ ] Probar latencia y compatibilidad.

## Etapa 5 — Entrega
- [ ] Probar en dispositivo Android real.
- [ ] Corregir errores y optimizar rendimiento.
- [ ] Generar y verificar APK instalable.
