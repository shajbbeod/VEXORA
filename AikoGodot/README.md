# AIKO 3D — prototipo Godot 4 para Android

Rama independiente: `aiko-godot-android`.

## Base técnica
- Godot 4.x, renderizador Compatibility para dispositivos móviles.
- Orientación horizontal y escena 3D en tercera persona.
- Terreno procedural sencillo, árboles y rocas con colisiones.
- Personaje provisional Aiko con movimiento, salto y cámara.
- Joystick virtual en pantalla.
- Botones táctiles de ataque y salto.
- Recolección por proximidad de madera y bayas.
- Enemigo básico que persigue al jugador y ataca a corta distancia.
- Ataque cuerpo a cuerpo mediante consulta física frontal.

## Archivos principales
- `Scenes/Main.tscn`: escena principal.
- `Scripts/World.gd`: mundo, HUD, recursos y aparición del enemigo.
- `Scripts/Player.gd`: jugador, movimiento y ataque.
- `Scripts/Enemy.gd`: enemigo de prueba.
- `Scripts/VirtualJoystick.gd`: joystick táctil.

## Pendiente
- Probar y corregir scripts en el editor Godot.
- Añadir controles de cámara táctil, inventario y guardado.
- Incorporar supervivencia, fabricación, construcción, enemigos avanzados, jefes y mazmorras.
- Sustituir la figura provisional por el modelo anime final de Aiko y animaciones.
- Configurar exportación Android, probar en dispositivo y generar APK.

## Abrir
Importar la carpeta `AikoGodot` en Godot 4.x. Esta es una base de desarrollo, no un APK listo para instalar.

## Estado de validación
Los archivos están guardados en GitHub. No se ha ejecutado Godot ni se ha compilado o probado en un teléfono desde este entorno. Los controles y scripts deben validarse en el editor antes de distribuir una versión.
