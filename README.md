# VEXORA

VEXORA es un editor de vídeo Android en desarrollo, construido desde cero con una identidad visual propia.

## Estado actual

La primera base funcional incluye:
- Importar vídeos desde el almacenamiento del dispositivo mediante el selector del sistema.
- Vista previa con controles de reproducción.
- Ajuste de inicio y final del fragmento.
- Exportación del fragmento como MP4 y guardado en la galería.

## Compilar

El proyecto utiliza Android Gradle Plugin 8.7.3, Kotlin 2.0.21, JDK 17 y Android SDK 35.

En un entorno con Android SDK y Gradle 8.9:

```bash
gradle assembleDebug
```

El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Próximas funciones

La hoja de ruta está en [TODO.md](TODO.md). Las funciones se marcarán como terminadas únicamente cuando estén implementadas y verificadas.
