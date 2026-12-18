# AIKO 3D — Progreso del videojuego

## Base de prototipo añadida al repositorio
- [x] Rama separada sin alterar la app Android existente.
- [x] Esqueleto Unity 6 LTS + URP y configuración Android propuesta.
- [x] Controlador CharacterController y cámara de tercera persona.
- [x] Joystick táctil y botones dinámicos (código añadido; pendiente validación en Unity).
- [x] Generador de escena de demostración con terreno, jugador placeholder, árboles y rocas.
- [x] Sistema Inventory con contadores de madera, piedra y fibra; añadir, gastar y restaurar cantidades.
- [x] Interacción PlayerInteractor para recoger recursos cercanos o apuntados.
- [x] HUD con contadores visibles de madera, piedra y fibra (código añadido; pendiente validación en dispositivo).
- [x] Construcción básica de pared con coste de madera y modo de colocación (prototipo).
- [x] Guardado/carga de paredes colocadas y ajuste de posición a rejilla (código añadido; pendiente de prueba en Unity).
- [x] HUD básico de recursos.
- [x] Indicadores visuales de salud y resistencia (código añadido; pendiente de validación en Unity).
- [x] Actualizar la fuente integrada de la interfaz a `LegacyRuntime.ttf` para Unity moderno; pendiente confirmar en Editor que el recurso esté disponible.

## Pendiente para considerar Etapa 1 terminada
- [ ] Abrir el proyecto en Unity 6, ejecutar AIKO 3D > Crear escena de supervivencia y resolver cualquier error real de compilación; el compilador aún no se ha ejecutado.
- [ ] Verificar en Unity que la fuente `LegacyRuntime.ttf` y el módulo `StandaloneInputModule` se resuelvan correctamente.
- [x] Añadir herramienta de Editor para generar SurvivalPrototype.unity con cámara, luz y SurvivalBootstrap, y registrarla en Build Settings (pendiente ejecutar en Unity y validar).
- [ ] Probar joystick, botones, cámara, recolección y colocación en Editor.
- [ ] Probar en Android físico y corregir controles/UI.
- [x] Añadir menú de Editor para compilar APK Android ARM64 de desarrollo con validaciones previas (pendiente ejecutarlo en Unity).
- [ ] Generar y verificar APK instalable en un dispositivo Android.

## Etapa 2 — Aiko anime 3D
- [ ] Incorporar el modelo final 3D (no sustituir por la cápsula placeholder).
- [ ] Rig humanoide, Animator Controller y animaciones idle/caminar/correr/saltar/recoger.
- [ ] Materiales, cabello, ropa, expresiones e iluminación optimizada.

## Etapa 3 — Mundo abierto
- [x] Añadir color de terreno y copas de follaje al bosque de demostración (prototipo geométrico; pendiente de prueba visual).
- [x] Añadir ciclo dinámico de día/noche, intensidad y color solar, luz ambiental y niebla (código añadido; pendiente de calibrar en Unity).
- [x] Añadir montañas perimetrales, una laguna decorativa y una cabaña de exploración (prototipo geométrico; pendiente de revisar escala, materiales y colisiones en Unity).
- [x] Evitar que los recursos aleatorios aparezcan dentro de la cabaña o sobre la laguna (filtro de zonas reservadas; pendiente de prueba visual en Unity).
- [x] Añadir una entrada de cueva provisional con rocas y fondo oscuro (decorativa; falta convertirla en interior explorable real).
- [x] Añadir hierro y cristal azul como recursos recolectables y mostrarlos en inventario/HUD.
- [x] Incluir hierro y cristal en el guardado de partida.
- [x] Añadir recetas de hacha y pico de hierro con costes de minerales.
- [x] Guardar y mostrar las herramientas de hierro fabricadas.
- [x] Mejorar el rendimiento de recolección con herramientas de hierro (multiplicador provisional; pendiente de balance).
- [ ] Terreno artístico, rocas naturales y puntos de interés con arte final.
- [ ] Sectores/streaming, límites y optimización de memoria.

## Etapa 4 — Supervivencia
- [x] Añadir barras de hambre y sed con descenso gradual y daño si llegan a cero (código añadido; falta probar equilibrio).
- [x] Guardar/cargar salud, resistencia, hambre y sed en la partida (código añadido; falta probar persistencia real).
- [x] Guardar nodos recolectados mediante identificadores estables en PlayerPrefs para que permanezcan agotados al reiniciar (código añadido; falta probar reinicio real en Unity/Android).
- [x] Añadir nodos de fibra al mundo demo junto con madera y piedra (geometría provisional).
- [x] Añadir recetas de fabricación de hacha, pico y fogata con costes de materiales (código añadido; falta prueba en Unity).
- [x] Hacer que el hacha duplique la madera recolectada y el pico duplique la piedra recolectada (código añadido; falta probar balance y funcionamiento en Unity).
- [x] Añadir bayas y agua como recursos recolectables en el mundo de demostración (geometría provisional; falta prueba).
- [x] Añadir botones COMER y BEBER: las bayas recuperan hambre y un poco de salud; el agua recupera sed.
- [x] Guardar y mostrar bayas y agua en el inventario.
- [ ] Añadir animaciones de uso de herramientas y tiempos de recolección.
- [x] Añadir panel táctil INVENTARIO que muestra madera, piedra y fibra (código añadido; falta validación visual en Unity/Android).
- [x] Guardar en PlayerPrefs las cantidades de herramientas y fogatas fabricadas.
- [x] Guardar inmediatamente recursos recogidos, comida/agua consumidas y materiales gastados al construir; ordenar la inicialización para que los sistemas reciban las referencias de guardado correctas (pendiente de prueba en Unity).
- [ ] Añadir capacidad máxima, ranuras para objetos y persistencia completa del inventario.

## Etapa 5 — Construcción libre
- [x] Prototipos de cimiento, pared y techo; marco de puerta compuesto por dos pilares y dintel con hueco central.
- [x] Añadir botones táctiles PIEZA y GIRAR para seleccionar el siguiente tipo de pieza y rotarla; código añadido, pendiente de validación en Unity/Android.
- [x] Añadir comprobación preliminar para impedir colocar piezas sobre otras piezas ya construidas (pendiente de pruebas de colisión en Unity).
- [x] Construir el marco de puerta con dos pilares y un dintel separados, dejando un hueco central (pendiente de comprobar paso y escala en Unity).
- [x] Añadir pieza de ventana con hueco central (geometría provisional; pendiente de prueba visual y de colisiones).
- [x] Añadir demolición de la pieza apuntada y botón táctil DEMOLER (código añadido; pendiente de probar selección y guardado en Unity).
- [ ] Validar encaje real, tamaños y colisiones de todas las piezas.
- [ ] Costes configurables y guardado/carga de refugios.

## Etapa 6 — Juego completo
- [x] Añadir facción de depredadores que patrullan y persiguen al jugador (prototipo geométrico; pendiente de prueba).
- [x] Añadir guerreros corrompidos resistentes y coloso jefe con segunda fase al bajar de la mitad de vida (prototipo geométrico; pendiente de balance).
- [x] Añadir botón táctil ATACAR y combate por alcance/ángulo con enfriamiento (pendiente de probar controles).
- [x] Añadir invasión nocturna con depredadores y entidad de la oscuridad; una oleada por noche (pendiente de probar ciclo y rendimiento).
- [x] Escalar las oleadas según el número de día: más enemigos y atributos progresivamente mayores; desde el segundo día aparece un acechador alfa como enemigo de élite (código añadido, pendiente de validar balance y rendimiento en Unity).
- [x] Limitar el escalado de atributos a un máximo de 2,5x y reservar el jefe reforzado para cada tercera noche desde el día 3; las demás noches mantienen un élite (código añadido; pendiente balance en Unity).
- [x] Diferenciar enemigos nocturnos en tres arquetipos: depredador equilibrado, acechador rápido con aviso de ataque corto y bruto lento con mayor alcance y golpe fuerte (modelos geométricos provisionales; pendiente de balancear en Unity).
- [x] Añadir marcas visuales propias para élites y jefe: aro luminoso y corona de fragmentos para identificar al jefe a distancia (primitivas provisionales; pendiente revisar escala y rendimiento en Unity/Android).
- [x] Entregar cristal como recompensa al derrotar enemigos (recurso provisional; pendiente de probar recolección).
- [x] Añadir barras de vida flotantes para enemigos y jefe (UI provisional; pendiente de revisar escala en Unity/Android).
- [x] Añadir aviso visual breve antes del golpe enemigo para dar oportunidad de esquivar (pendiente de calibrar).
- [x] Añadir al jefe un ataque de área en fase 2: círculo de peligro visible, aviso de 1,05 s y daño aumentado si el jugador permanece dentro del radio (código añadido; pendiente validar shader, escala y esquiva en Unity/Android).
- [x] Variar los patrones del jefe en fase 2: alterna golpe de área anunciado y golpe pesado de mayor alcance con aviso diferenciado (código añadido; pendiente ajustar tiempos y alcance en Unity).
- [x] Dar al jefe una recompensa superior: 5 cristales al derrotarlo, frente a 1 cristal de enemigos normales; el recurso permite avanzar hacia la espada de cristal (código añadido; pendiente probar recogida y guardado en Unity).
- [x] Añadir recetas de espada y espada de cristal con costes de materiales.
- [x] Conectar las armas fabricadas al daño de combate y añadir selección desde el botón ARMA.
- [x] Añadir representación provisional del arma equipada y mostrar armas en inventario.
- [x] Añadir costes de resistencia al combate: golpes sin arma, espada y espada de cristal consumen cantidades crecientes; el ataque no se ejecuta si falta resistencia (código añadido, pendiente de balancear en Unity).
- [x] Hacer que correr vuelva a velocidad normal cuando la resistencia se agota (código añadido, pendiente de prueba con controles táctiles).
- [x] Añadir esquiva direccional con botón táctil, consumo de 25 puntos de resistencia y enfriamiento para evitar usos continuos (código añadido; pendiente de probar movimiento y balance en Unity/Android).
- [ ] Añadir modelos artísticos de armas, animaciones de ataque, efectos de impacto y sonidos.
- [x] Añadir desvío lateral básico cuando los enemigos detectan obstáculos delante (código añadido; falta probar colisiones y rutas en Unity).
- [x] Limitar enemigos nocturnos activos a 22 para reducir acumulación y proteger rendimiento Android (código añadido; falta medir FPS en dispositivo).
- [ ] Diseñar IA avanzada, navegación alrededor de obstáculos y equilibrio de dificultad.
- [x] Añadir objetivos iniciales persistentes: recolectar madera/piedra, fabricar una herramienta y derrotar un enemigo; mostrar progreso y entregar pequeñas recompensas (código añadido; pendiente probar guardado y UI en Unity/Android).
- [x] Ampliar la cadena de objetivos con exploración de la cueva y recolección de 3 cristales; el progreso de cristales también se guarda entre sesiones (código añadido; pendiente validar acceso físico a la cueva y persistencia en Unity/Android).
- [x] Añadir tres alijos antiguos en puntos separados del mundo; cada uno entrega 2 cristales y su recogida queda guardada con un ID persistente (prototipo visual; pendiente probar accesibilidad, colisiones y guardado en Unity/Android).
- [x] Añadir eventos diarios rotativos: anomalía cristalina con cristales raros y manantial silvestre con bayas; cada evento aparece en una zona marcada y sus recursos usan IDs persistentes por día (código añadido; pendiente validar ciclo, HUD, accesibilidad y guardado en Unity/Android).
- [x] Añadir progresión persistente de supervivencia: experiencia por recolectar, fabricar y derrotar enemigos; niveles hasta 50, barra de EXP y recompensas por nivel (madera, piedra, curación y cristal adicional cada cinco niveles; código añadido, pendiente de probar balance y guardado en Unity/Android).
- [x] Añadir árbol de habilidades con puntos por nivel: combate (+8% daño por rango), recolección (+1 unidad de recurso cada dos rangos) y resistencia (+10 de energía máxima por rango); rangos y puntos guardados localmente (código añadido, pendiente probar interfaz, persistencia y balance en Unity/Android).\n- [x] Añadir el Santuario de las Sombras como mazmorra subterránea accesible mediante portales de entrada y regreso; incluye sala cerrada, iluminación y guardián jefe (geometría provisional; pendiente probar teletransporte, colisiones y combate en Unity/Android).\n- [x] Añadir cofre del santuario con 8 cristales y persistencia por ID estable para que no vuelva a entregar el tesoro tras recogerlo (pendiente validar guardado real).\n- [ ] Crear arte final, pasillos/ salas conectadas y efectos de exploración para la mazmorra.\n- [ ] Misiones y eventos dinámicos adicionales.
- [ ] Audio, opciones gráficas, tutorial y pausa.
- [ ] Guardado robusto y optimización para distintos Android.

## Etapa 7 — Entrega
- [x] Añadir menú de compilación Unity Android ARM64 y entrada para automatización en nube.
- [x] Añadir workflow manual GitHub Actions con Unity 6 para generar y publicar el APK como artefacto (requiere secreto UNITY_LICENSE; pendiente ejecutar).
- [ ] Configurar el secreto UNITY_LICENSE en GitHub y ejecutar Actions > Build AIKO 3D Android APK.
- [ ] Ejecutar compilación Unity Android ARM64 y corregir errores reales reportados por el runner.
- [ ] Pruebas de instalación, rendimiento y errores.
- [ ] APK final verificado.
