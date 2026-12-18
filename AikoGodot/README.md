# AIKO 3D — prototipo Godot 4 para Android

Rama: `aiko-godot-android`.

## Incluido en el prototipo
- Proyecto Godot 4 con renderizador Compatibility y orientación horizontal.
- Mundo 3D generado por código con terreno, árboles y rocas.
- Personaje provisional en tercera persona y cámara.
- Joystick virtual, botones táctiles de salto y ataque.
- Cuatro arquetipos de enemigo: acechador equilibrado, corredor rápido, coloso resistente y guardián de mazmorra.
- Primera mazmorra: portal de entrada, sala cerrada, salida, guardián de 450 puntos de salud y cofre bloqueado hasta derrotarlo.
- Recompensas del guardián y reliquia coleccionable persistente en el inventario.
- Hacha y pico aumentan la recolección de madera y piedra, con 20 usos de durabilidad por herramienta fabricada.
- Recolección de madera, piedra, bayas y agua.
- Inventario de cantidades en la interfaz.
- Hambre y sed disminuyen con el tiempo; al agotarse, la salud empieza a bajar.
- Botones para consumir bayas y agua.
- Fabricación de un refugio sencillo por 4 maderas y 3 piedras.
- Construcción modular: cimientos, paredes, puertas abiertas, ventanas y techos.
- Selector de piezas, rotación en pasos de 90 grados, colocación alineada a una cuadrícula y demolición cercana con devolución parcial de materiales.
- Guardado y restauración local de las piezas modulares construidas.
- Guardado local periódico de salud, hambre, sed, inventario y posición del jugador mediante ConfigFile.
- Recetas iniciales para fabricar hachas, picos y botiquines; los botiquines restauran salud.

## Archivos
- `Scenes/Main.tscn`: escena inicial.
- `Scripts/World.gd`: mundo, recursos, HUD e instalación de refugio.
- `Scripts/Player.gd`: movimiento, combate, supervivencia y guardado.
- `Scripts/Enemy.gd`: enemigo de prueba.
- `Scripts/VirtualJoystick.gd`: joystick táctil.

## Próximas tareas
- Añadir efectos visuales, animaciones y recompensas de enemigos; probar y equilibrar los arquetipos.
- Añadir cámara táctil, recetas, herramientas y piezas de construcción modulares.
- Mejorar IA, variedad de enemigos y jefes.
- Ampliar la mazmorra con varias salas, trampas no gráficas, más tipos de botín y progreso persistente del jefe/cofre.
- Reemplazar el modelo provisional por Aiko anime con animaciones.
- Configurar exportación Android y producir un APK después de validar el proyecto.

## Validación
Los cambios están guardados en GitHub, pero no se ha ejecutado Godot ni se ha compilado o probado en un dispositivo desde este entorno. Este proyecto todavía no es un APK instalable.
