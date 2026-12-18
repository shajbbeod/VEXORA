# AIKO 3D — prototipo Godot 4 para Android

Rama: `aiko-godot-android`.

## Incluido en el prototipo
- Proyecto Godot 4 con renderizador Compatibility y orientación horizontal.
- Mundo 3D generado por código con terreno, árboles y rocas.
- Personaje provisional en tercera persona y cámara.
- Joystick virtual, botones táctiles de salto y ataque.
- Cámara de tercera persona orientable arrastrando el dedo por la zona derecha libre de la pantalla; movimiento relativo a la orientación de cámara.
- Puntos de habilidad gastables para mejorar el daño (+5) o la salud máxima (+20); las mejoras se guardan.
- Cuatro arquetipos de enemigo: acechador equilibrado, corredor rápido, coloso resistente y guardián de mazmorra.
- Mazmorra ampliada con tres sectores conectados, muros interiores, cristales luminosos, guardianes secundarios, guardián principal y salida.
- Progresión de experiencia y niveles: derrotar enemigos concede XP; cada nivel aumenta el daño de Aiko, recupera parte de su salud y concede un punto de habilidad.
- Cofres con botín de rareza común, rara, épica o legendaria; la rareza determina las recompensas.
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
- Guardado local periódico de salud, hambre, sed, inventario, posición, nivel, experiencia, daño y progreso de mazmorra mediante ConfigFile.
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
- Añadir un menú para gastar puntos de habilidad, más mazmorras y desafíos de dificultad creciente.
- Reemplazar el modelo provisional por Aiko anime con animaciones y probar la cámara táctil en un dispositivo Android.
- Configurar exportación Android y producir un APK después de validar el proyecto.

## Validación
Los cambios están guardados en GitHub, pero no se ha ejecutado Godot ni se ha compilado o probado en un dispositivo desde este entorno. Este proyecto todavía no es un APK instalable.
