# AIKO 3D — Survival (Unity)

Proyecto separado de la aplicación Android VEXORA. Es un prototipo de supervivencia 3D para Android, escrito en C# para Unity 6 con URP.

## Estado honesto del proyecto
- Hay código fuente para movimiento, cámara, controles táctiles, recolección, inventario, fabricación, construcción, supervivencia, enemigos y combate.
- Se añadieron recetas de espada y espada de cristal, selección de arma y daño diferenciado.
- El jugador y los enemigos siguen siendo primitivas/prototipos; no son modelos anime finales.
- Se añadió una herramienta de Editor que genera `Assets/Scenes/SurvivalPrototype.unity` con cámara, luz y `SurvivalBootstrap`, y la registra en Build Settings. La escena se crea al ejecutar el menú; todavía no se ha ejecutado Unity para verificarla.
- No se ha ejecutado Unity, Play Mode ni una compilación Android en este entorno. No hay APK verificado. Se añadió una ruta de compilación en GitHub Actions, pendiente de configurar con UNITY_LICENSE y ejecutar.

## Compilar desde GitHub Actions (sin Unity en el teléfono)
Se añadió el workflow manual `.github/workflows/aiko-android.yml`. GitHub puede compilar el APK en la nube, pero primero necesita una licencia válida de Unity:
1. En GitHub abre **Settings > Secrets and variables > Actions > New repository secret**.
2. Crea el secreto `UNITY_LICENSE` y pega el contenido de tu archivo de licencia Unity Personal (.ulf). No publiques ese contenido ni lo compartas en el chat.
3. Abre **Actions > Build AIKO 3D Android APK > Run workflow** y selecciona la rama `aiko-survival-unity` en el selector de rama. El workflow está registrado en `main` para que GitHub lo muestre, pero el código del juego se toma de la rama seleccionada.
4. Si el trabajo termina en verde, abre la ejecución y descarga el artefacto `AIKO3D-Android-APK`. Dentro estará `AIKO3D-development.apk`.
5. Pasa el APK a tu teléfono e instálalo. Si GitHub marca error, abre el registro del paso fallido; el APK no estará disponible.

Primera ejecución registrada: [GitHub Actions run #1](https://github.com/shajbbeod/VEXORA/actions/runs/50173843325). El runner descargó el repositorio y arrancó el paso de Unity, pero se detuvo antes de abrir/compilar el proyecto porque no encontró la licencia: `Missing Unity License File and no Serial was found`. El secreto `UNITY_LICENSE` está vacío o no configurado. Después de añadir una licencia Unity Personal válida como secreto, el siguiente push a `aiko-survival-unity` iniciará otra compilación automáticamente. La compilación en la nube no equivale a probar el juego en un teléfono real.

## Abrirlo en Unity
1. Instala Unity Hub y Unity 6 (versión indicada en ProjectSettings/ProjectVersion.txt).
2. En Unity Hub selecciona **Add > Add project from disk** y elige esta carpeta `AikoSurvivalUnity`.
3. Si Unity detecta que faltan ajustes de proyecto, deja que el Editor los regenere y confirma que se instala Universal Render Pipeline 17.0.3.
4. Espera a que termine la importación y revisa la ventana **Console**. Los errores rojos deben resolverse antes de probar.
5. Ejecuta **AIKO 3D > Crear escena de supervivencia**. Esto crea la escena inicial con cámara, luz y `SurvivalBootstrap`, y la añade a Build Settings.
6. Ejecuta **AIKO 3D > Diagnostico del proyecto** y revisa todos los avisos. Es una comprobación estática, no sustituye la compilación.
7. En **File > Build Profiles**, selecciona Android. Configura orientación horizontal, ARM64 y API mínima 26.
8. Pulsa **Play** en Editor y revisa la Console. Si funciona, ejecuta **AIKO 3D > Compilar APK Android (desarrollo)**. El menú genera `Build/AIKO3D-development.apk` si Android está seleccionado y el SDK está instalado.
9. Instala el APK en un dispositivo Android y comprueba controles, rendimiento y guardado. La herramienta de compilación no garantiza que el juego esté libre de errores de ejecución.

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
