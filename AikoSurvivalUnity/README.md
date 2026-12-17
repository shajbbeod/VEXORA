# AIKO 3D — Survival (Unity)

Proyecto separado del companion Android existente. Esta carpeta inicia el videojuego 3D de supervivencia para Android.

## Decisiones
- Unity 6 LTS (URP), C#.
- Android, orientación horizontal.
- Un jugador, cámara en tercera persona.
- Protagonista anime 3D original y detallada (modelo/rig se integrarán cuando estén disponibles).
- Mundo abierto por sectores, con carga progresiva para móviles.
- Construcción libre por piezas, con validación de recursos y superficies.

## Etapa 1 — Base jugable
Incluye un controlador de personaje con CharacterController y una cámara de seguimiento/orbita. Para probarlo en el Editor, asigna el CharacterController al objeto jugador y el script ThirdPersonController; crea una cámara con ThirdPersonCameraFollow y asigna el jugador como target. La entrada de teclado/ratón sirve para pruebas de escritorio. Los controles táctiles se implementarán en la siguiente iteración de la etapa.

## Escena inicial sugerida
1. Crear proyecto Unity 6 LTS con plantilla Universal 3D (URP).
2. Crear escena Assets/Scenes/SurvivalPrototype.unity.
3. Añadir suelo con collider, luz direccional y un objeto cápsula como placeholder del jugador.
4. Añadir los scripts de Assets/Scripts/Player.
5. Configurar Android en Landscape y activar ARM64.

## Importante
Este repositorio contiene el código fuente y la documentación. Todavía no es un APK ni incluye el modelo final, animaciones, mundo abierto terminado o construcción. Cada función se marcará como completada solo después de compilarse y probarse.
