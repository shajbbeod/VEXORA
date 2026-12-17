# AIKO 3D — Survival (Unity)

Proyecto separado de la aplicación Android VEXORA. Es un prototipo de supervivencia 3D para Android, escrito en C# para Unity 6 con URP.

## Estado honesto del proyecto
- Hay código fuente para movimiento, cámara, controles táctiles, recolección, inventario, fabricación, construcción, supervivencia, enemigos y combate.
- Se añadieron recetas de espada y espada de cristal, selección de arma y daño diferenciado.
- El jugador y los enemigos siguen siendo primitivas/prototipos; no son modelos anime finales.
- El repositorio todavía no contiene una escena Unity guardada ni todos los archivos de configuración que Unity genera al crear el proyecto.
- No se ha ejecutado Unity, Play Mode ni una compilación Android en este entorno. No hay APK verificado.

## Abrirlo en Unity
1. Instala Unity Hub y Unity 6 (versión indicada en ProjectSettings/ProjectVersion.txt).
2. En Unity Hub selecciona **Add > Add project from disk** y elige esta carpeta `AikoSurvivalUnity`.
3. Si Unity detecta que faltan ajustes de proyecto, deja que el Editor los regenere y confirma que se instala Universal Render Pipeline 17.0.3.
4. Espera a que termine la importación y revisa la ventana **Console**. Los errores rojos deben resolverse antes de probar.
5. En el menú **AIKO 3D > Diagnostico del proyecto**, ejecuta las comprobaciones básicas de archivos, plataforma, orientación, escena y shader. El diagnóstico es una ayuda estática, no sustituye la compilación.
6. Crea una escena en `Assets/Scenes/SurvivalPrototype.unity`, añade un suelo con collider, luz direccional, cámara y el objeto jugador con CharacterController. Añade los componentes de arranque de supervivencia y los scripts correspondientes.
7. En **File > Build Profiles**, selecciona Android. Configura orientación horizontal, ARM64 y API mínima 26.
8. Prueba primero con **Play** en Editor; después genera un APK de desarrollo y pruébalo en un dispositivo Android.

## Controles previstos
- Joystick izquierdo: movimiento.
- Área táctil derecha: cámara.
- CORRER, SALTAR, RECOGER, ATACAR y ARMA.
- CONSTRUIR, PIEZA, GIRAR y DEMOLER.
- INVENTARIO, RECETA, FABRICAR, COMER y BEBER.

## Versiones y paquetes
- Unity 6, versión registrada en `ProjectSettings/ProjectVersion.txt`.
- Universal Render Pipeline 17.0.3.
- Módulos Unity de física, UI e input.

## Importante
Las funciones descritas están implementadas en código, pero permanecen pendientes de validación real en Unity. No se debe considerar una función terminada hasta que compile, funcione en Play Mode y se compruebe en Android.
