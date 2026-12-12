# VEXORA — definición de terminado y plan de trabajo

## Criterio de app terminada

VEXORA se considera terminada cuando se cumplen todos estos puntos:

- [ ] Android 8.0 (API 26) o superior; permisos y acceso a contenido mediante Storage Access Framework/MediaStore, sin permisos de almacenamiento amplios innecesarios.
- [ ] Interfaz completa en español, usable con una mano, con estados vacíos, carga, progreso y errores claros.
- [ ] Importar uno o varios videos desde galería/archivos; conservar permisos URI cuando el proveedor lo permita.
- [ ] Reproductor de vista previa estable, sincronizado con una línea de tiempo real y selección de clip.
- [x] Seleccionar miniaturas de la línea de tiempo para marcar principio y final del recorte por toques consecutivos; mostrar límites visuales y actualizar la posición de vista previa.\n- [ ] Cortar por rango y exportar montaje completo. El panel de clips ya permite seleccionar, dividir, eliminar y reordenar segmentos en la sesión; falta sincronizar la línea de tiempo visual y renderizar el montaje en la exportación.
- [ ] Composición de varios clips con continuidad y gestión de pistas.
- [ ] Agregar y editar texto superpuesto con posición y duración (modelo de datos y validación implementados; UI y render pendientes).
- [ ] Agregar pista musical, recortar audio y controlar volumen de video/audio (modelo y validación implementados; reproducción/mezcla pendiente).
- [ ] Filtros básicos: brillo, contraste y blanco/negro, visibles en la previsualización y aplicados al archivo exportado (modelo de ajustes implementado; procesamiento pendiente).
- [ ] Historial unificado para todas las operaciones editables. El panel de clips ya tiene deshacer/rehacer para split, delete y reorder; el historial de recorte sigue separado.
- [ ] Exportar MP4, mostrar progreso, gestionar cancelación/errores y guardar correctamente en Movies/VEXORA mediante MediaStore.
- [ ] Validar archivos dañados/no compatibles y espacio insuficiente sin bloquear la interfaz ni dejar archivos incompletos.
- [ ] Pruebas unitarias para línea de tiempo, operaciones de edición, historial y validaciones; pruebas de integración para importación/exportación cuando el entorno lo permita.
- [ ] GitHub Actions ejecuta pruebas y compila APK debug en cada push a main y en ejecución manual; APK publicado como artefacto descargable.
- [ ] README explica instalación, límites conocidos y cómo descargar el APK.
- [ ] Flujo completo probado en emulador o dispositivo real. Lo no probado debe quedar identificado expresamente.

## Estado verificado al iniciar este plan

- [x] Repositorio y rama main inspeccionados.
- [x] Pantalla de inicio existente.
- [x] Importación de un video con ACTION_OPEN_DOCUMENT.
- [x] Vista previa básica con VideoView.
- [x] Miniaturas y línea de tiempo de un único video.
- [x] Marcadores de inicio/final y exportación básica por MediaExtractor/MediaMuxer.
- [x] Guardado en MediaStore.
- [x] Controles de deshacer/rehacer para los marcadores de recorte (no para el resto del editor).
- [x] GitHub Actions compila y publica el APK debug como artefacto (estado histórico comprobado).
- [x] Suite JVM inicial añadida para recorte, división y eliminación de rangos (resultado CI pendiente de confirmar).
- [ ] No existe Gradle Wrapper en el repositorio; CI usa Gradle 8.9 instalado por setup-gradle.
- [ ] El código actual usa Android Views/VideoView; no está migrado a Jetpack Compose/Media3.
- [ ] La selección/división/eliminación/reordenamiento ya tienen controles conectados al modelo de proyecto en la sesión; aún no se reflejan en la pista visual de miniaturas ni en el archivo exportado. Composición multipista, texto, música, filtros y volumen siguen pendientes.
- [ ] No se ha verificado el flujo completo en un dispositivo real.

## Plan incremental

1. **Base reproducible:** documentación, CI con tests y assembleDebug, minSdk API 26 y primeras pruebas de lógica temporal añadidos; falta confirmar el resultado del workflow.
2. **Arquitectura multimedia:** migrar progresivamente a Jetpack Compose y Media3 (ExoPlayer para preview y Transformer para exportación). Mantener la app compilable en cada paso.
3. **Modelo de proyecto:** modelo de clips, orden, overlays, audio, filtros e historial implementado en `EditorProject.kt`; pruebas JVM añadidas. Falta conectarlo a UI y motor multimedia.
4. **Edición principal:** selección, trim, split, delete, reorder, varios clips y sincronización timeline/reproductor.
5. **Capas creativas:** texto, música, volumen y filtros aplicados tanto en preview como en exportación.
6. **Historial completo:** comandos/estados reversibles para operaciones principales, límites de memoria y limpieza de recursos.
7. **Exportación robusta:** MP4, progreso/cancelación, MediaStore, falta de espacio, codecs/formats no compatibles y limpieza ante errores.
8. **Validación final:** tests, build, revisión del workflow, APK y prueba real; actualizar este archivo con resultados verificables.

## Registro de trabajo

### 2026-12-12 — auditoría inicial
- Inspeccionados estructura, configuración Gradle, manifiesto, workflow y MainActivity.
- Detectado que el proyecto actual es una implementación inicial basada en Android Views, no Compose/Media3.
- Detectados controles de herramientas que solo muestran avisos, ausencia de pruebas y ausencia de Gradle Wrapper.
- README y TODO actualizados; CI ahora ejecuta `test` antes de `assembleDebug`.
- minSdk actualizado de API 23 a API 26.
- Añadido `TimelineMath` con validación de rangos, división y eliminación, más seis pruebas JVM.
- GitHub Actions para la base (commit `8237ddc`) pasó `test` y `assembleDebug`. Las nuevas pruebas del modelo de proyecto están en ejecución al actualizar este registro.
- No se pudo ejecutar Gradle localmente porque el entorno de trabajo no pudo resolver `github.com` y no tiene checkout local del repositorio.
- Añadido `EditorProject.kt`: modelo de clips, split/remove/move, overlays de texto, pista de audio, volumen, ajustes de imagen e historial undo/redo limitado.
- Añadidas pruebas para el modelo, orden de clips, división, historial y validaciones. Resultado CI pendiente.

### 2026-12-12 — primera integración de clips en el editor
- Añadido un panel de clips de proyecto con selección visual, división en la posición actual, eliminación con protección del último clip y reordenamiento anterior/siguiente.
- Las operaciones actualizan el modelo de proyecto y su historial interno; todavía no se conectan al render/exportación ni sustituyen la pista visual de miniaturas original.
- Los accesos rápidos Dividir y Eliminar ya no anuncian que la función está en desarrollo y remiten al panel funcional.
- Pendiente: validar compilación CI y probar interacción en un Android real; no marcar la edición multipista como terminada hasta completar sincronización y exportación.


### 2026-12-12 — historial visible para edición de clips
- Añadidos controles independientes de deshacer/rehacer en el panel de clips, conectados al historial del proyecto.
- Al restaurar un estado, se actualiza la selección si el clip seleccionado ya no existe.
- El historial de recorte y el historial de clips todavía son independientes; falta unificarlos y sincronizarlos con la línea de tiempo y la exportación.
- Validación CI de este cambio pendiente.

### 2026-12-12 — sincronización del historial de recorte
- Corregido el refresco visual al deshacer y rehacer el recorte: ahora se actualizan los marcadores de miniaturas, el rango, la posición del reproductor y el cabezal de la línea de tiempo.
- El historial de clips y el historial de recorte siguen siendo independientes; no se declara terminado el historial unificado.
- Validación de compilación y pruebas automatizadas pendiente para este cambio.
