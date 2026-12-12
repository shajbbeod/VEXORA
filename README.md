# VEXORA — editor de video para Android

VEXORA es un proyecto de editor de video para Android (Kotlin). El objetivo es ofrecer importación, edición multipista y exportación MP4 en español.

## Estado actual

El repositorio contiene una primera versión Android basada en vistas tradicionales, `VideoView`, `MediaExtractor`, `MediaMuxer` y `MediaStore`. Incluye selección de un video, vista previa, miniaturas, línea de tiempo básica, marcadores de recorte, historial limitado a esos marcadores y exportación básica.

**Importante:** esta base todavía no equivale al editor completo descrito en el plan. La sesión de edición ya permite seleccionar, dividir, eliminar y reordenar segmentos, con deshacer/rehacer para esas operaciones. Esos segmentos aún no están sincronizados con la pista visual ni se unen al exportar. Unir varios videos, texto, música, filtros, control de volumen e historial unificado todavía requieren implementación y pruebas. La migración a Jetpack Compose y Media3 (ExoPlayer/Transformer) está pendiente; no se afirma que ya estén integrados.

Consulta [TODO.md](TODO.md) para el criterio de terminado y el estado detallado.

Al deshacer o rehacer un recorte, la interfaz vuelve a sincronizar los límites visuales, la vista previa y el cabezal de la línea de tiempo. El historial general de todas las herramientas todavía está pendiente.

## Requisitos

- Android 8.0 (API 26) o superior como objetivo mínimo del proyecto.
- Android Studio reciente con JDK 17 para desarrollo.
- Conexión a internet para descargar dependencias Gradle la primera vez.

## Compilar

Actualmente el repositorio no incluye Gradle Wrapper. Desde Android Studio, abre la carpeta del proyecto y ejecuta la tarea **app > Tasks > build > assembleDebug**.

En un entorno que tenga Gradle 8.9 instalado:

```bash
gradle --no-daemon test
gradle --no-daemon assembleDebug
```

El APK debug se genera en:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Instalar en el teléfono

1. Abre el repositorio en GitHub y entra en **Actions**.
2. Abre la ejecución más reciente que terminó correctamente.
3. En **Artifacts**, descarga `VEXORA-debug-apk`.
4. Extrae el ZIP y abre `app-debug.apk` en tu Android.
5. Si Android lo solicita, autoriza la instalación para la aplicación desde la que abriste el archivo.

El APK de depuración es para pruebas; no es una publicación firmada para Play Store.

## Selección de rango desde miniaturas\n\nEn la tira de miniaturas, el primer toque marca el inicio y el segundo marca el final del fragmento. Los límites se resaltan visualmente y la vista previa salta a la posición tocada. Los controles de recorte manual siguen disponibles.\n\n## Permisos y almacenamiento

La importación usa el selector del sistema (`ACTION_OPEN_DOCUMENT`) para que el usuario elija el video sin solicitar acceso general a todos sus archivos. La exportación usa MediaStore. En Android 10 o superior guarda en `Movies/VEXORA`.

## Suposiciones y decisiones técnicas

- Se mantiene el identificador de aplicación `com.vexora.editor`.
- La versión mínima solicitada es Android 8.0 (API 26).
- Se prioriza el selector de documentos del sistema y MediaStore para reducir permisos sensibles.
- La implementación actual se conserva mientras se migra por etapas; no se reemplaza código existente sin comprobar su comportamiento.
- Media3 Transformer es el destino para composición/exportación cuando se complete la migración. La exportación actual es un remultiplexado de pistas y no renderiza todavía overlays, filtros ni mezcla musical.
- Un build correcto demuestra compilación y empaquetado, no que cada flujo funcione en un teléfono real.

## CI

GitHub Actions ejecuta pruebas Gradle y compila el APK debug en cada push a `main` y manualmente. El artefacto se publica como `VEXORA-debug-apk`.
