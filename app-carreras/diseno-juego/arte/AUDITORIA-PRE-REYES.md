# Las dos posadas · Auditoría de diseño y jugabilidad

**Astra · Revisión previa al regalo del 6 de enero de 2027**  
**Versión observada en el emulador** 0.1-jugable · Android · Kotlin y Jetpack Compose

> La promesa del juego es sencilla. Sales a correr, alguien llama a tu puerta y algo cambia también en la posada de tu amiga. La prioridad de Reyes es que esa promesa se cumpla incluso cuando el teléfono tarda en entregar una carrera o las dos salen sin conexión.

Esta es la memoria de la revisión original. Claude tiene asignadas las siete correcciones de la sección 3. El estado de cada una corresponde al momento del análisis. Para cerrar una incidencia, repetir su prueba en la compilación candidata. El [seguimiento del proyecto](../../PENDIENTES.md) y la [guía de los dos Samsung](lote-42/PRUEBA.md) sirven para registrar lo que cambie después.

## Índice

- [1–2. Diagnóstico y referencias visuales](#diagnostico)
- [3. Incidencias y pruebas de regresión](#incidencias)
- [4–5. Rotación, economía y simulaciones](#economia)
- [6–9. Dirección de arte, tienda, decoración y huéspedes](#diseno)
- [10–11. Álbum y cooperación](#amistad)
- [12–14. Carreras, estadísticas y privacidad](#carreras)
- [15–18. Jardín, residencia, ritmos diferentes y descanso](#mundo)
- [19–22. Accesibilidad, sonido, Reyes y calendario](#experiencia)
- [23–27. Pruebas, entregas y prioridades](#entrega)

<a id="diagnostico"></a>

## 1. Diagnóstico general

La bota en corte, el hilo entre las casas y el costurero dan al juego una identidad que merece conservarse. La mayor oportunidad está en que cada jugadora encuentre huellas de la otra y pueda recordar de dónde salió cada huésped. El mayor riesgo a medio plazo es llenar las seis habitaciones y perder la ilusión de recibir a alguien nuevo.

### Qué se revisó

- Navegación en el emulador por Posada, Tienda, Huéspedes, Carreras, jardín y residencia. Comparación con las [capturas del proyecto](referencia/) y el [documento de diseño](../GDD.md).
- Lectura del motor, la interfaz, el guardado local, la importación de Health Connect y la sincronización. Se distinguió la versión instalada de cambios más recientes en el código.
- Ejecución de las tareas de pruebas de juego y aplicación. Se ejecutaron además escenarios aislados del motor con datos ficticios y cuatro variantes de la simulación anual en memoria.
- Queda pendiente la prueba de extremo a extremo con dos Samsung y dos cuentas, incluidos los reintentos reales de Firebase, la batería, los permisos, TalkBack y la instalación firmada.

**Cómo leer la evidencia.** «Reproducido» significa que se observó el resultado en el motor. «Observado» indica una pantalla o un comportamiento visible. «Riesgo» señala un recorrido identificado en el código que exige confirmación. «Propuesta» expresa una decisión de diseño por ensayar. Las notas y los precios experimentales son orientativos.

### Valoración editorial

| Área | Sobre 10 | Diagnóstico |
|---|---:|---|
| Identidad visual | 9,2 | La silueta de la bota y la lectura en dos escalas son memorables. |
| Ilustración | 9 | Mucho contenido y una mano reconocible. |
| Concepto | 9,5 | Las carreras tienen una consecuencia afectiva concreta. |
| Personalización | 8 | Hay muchas combinaciones y cuesta descubrir algunas. |
| Personajes | 8,5 | Se reconocen por su aspecto. Falta ver más de su carácter en acción. |
| Interfaz | 6,5 | La tienda y los historiales aún se parecen demasiado entre sí. |
| Primeros diez minutos | 6,5 | La primera visita puede dar sentido a los permisos y a la primera llave. |
| Jugabilidad diaria | 6,5 | Hay sistemas suficientes, pero se repiten decisiones. |
| Progresión anual | 5,5 | Falta una salida voluntaria para residentes comunes. |
| Cooperación | 6 | Hay recursos compartidos y pocas maneras de preparar algo para la otra. |
| Economía | 5,5 | Algunos deseos permanecen pendientes demasiado tiempo. |
| Carreras y estadísticas | 7,5 | Buena profundidad. Recuperar la última salida y los ajustes debería costar menos. |
| Accesibilidad | 6 | Revisar tamaño táctil, fuente ampliada y selección de casillas. |
| Fiabilidad | 6 | Las pruebas unitarias son una buena base. La restauración y la sincronización requieren más cobertura. |
| Potencial emocional | 10 | Una amistad concreta permite contar historias que solo tienen sentido para ellas. |

### Orden de prioridades

1. Proteger la partida, las carreras, la privacidad y el saldo común.
2. Mantener el valor de una nueva visita con seis cuartos ocupados.
3. Hacer que la vuelta de correr cuente con precisión qué ha ocurrido.
4. Dar a las dos amigas maneras de dejarse una sorpresa.
5. Evitar compras accidentales y hacer visible el almacén.
6. Recuperar cualquier recuerdo del año.
7. Dar vida cotidiana a los huéspedes.
8. Medir la economía con distintas formas de jugar.
9. Ofrecer un motivo agradable para abrir la app también en un día de descanso.
10. Preparar una primera sesión de Reyes con una pequeña historia completa.

## 2. Referencias visuales

Las imágenes documentan distintas fases del desarrollo. Por ejemplo, el verde nocturno del jardín de la primera captura ya tiene un tratamiento de color en el [lote 41](lote-41/NOCHE.md), incorporado al código revisado.

| El mundo | El interior | La residencia | La posadera |
|---|---|---|---|
| [![Dos botas de noche](referencia/c7-lejos-noche.png)](referencia/c7-lejos-noche.png) | [![Bota en corte](referencia/c5-cerca-interior.png)](referencia/c5-cerca-interior.png) | [![Costurero de los ilustres](referencia/c8-residencia.png)](referencia/c8-residencia.png) | [![Elección de personaje](referencia/c6-tocador.png)](referencia/c6-tocador.png) |

**Conservar** la bota, el zoom, la paleta, las cuatro pestañas y el costurero tal como lo aprobó David. La residencia es la mejor referencia para el resto de pantallas. Su forma explica para qué sirve y convierte una colección en un objeto del mundo.

<a id="incidencias"></a>

## 3. Incidencias y pruebas de regresión

Las siete correcciones corresponden a Claude. Cada apartado incluye un resultado comprobable para repetir el ensayo después de la integración.

### 3.1. Tula despierta dos veces el mismo día

**Reproducido en el motor.** Tras 25 días de juego sin salir, se registraron dos carreras válidas el mismo día. El primer registro produjo una postal de Tula y el segundo elevó la cuenta a dos. La consulta de sueño seguía devolviendo verdadero después de ambas salidas.

El cálculo miraba las fechas anteriores al día consultado. Esa condición sirve para decidir si dormía antes de la carrera, pero también se utilizaba para dibujarla después.

**Comprobación de cierre.** Dos salidas distintas el día de vuelta deben producir un solo despertar, una postal y una recompensa. Volver a abrir la app ese día debe mostrarla despierta. Repetir el caso en la primera salida de agosto y tras importar una carrera atrasada.

[Reglas de Tula](../../juego/src/main/kotlin/posadas/juego/Tula.kt) · [Aplicación de la carrera](../../juego/src/main/kotlin/posadas/juego/Motor.kt)

### 3.2. Una carrera recibida tarde puede superar el límite diario

**Reproducido en el motor.** Cuatro registros diferentes de 2,5 km, con hora válida y recibidos en este orden. La regla de referencia admite dos salidas al día, hasta 8 km por salida y 10 km computables diarios.

| Registro recibido | Acumulado esperado | Acumulado observado |
|---|---:|---:|
| Día 1, primera salida | 2,5 km | 2,5 km |
| Día 1, segunda salida | 5 km | 5 km |
| Día 2, primera salida | 7,5 km | 7,5 km |
| Día 1, tercera salida recibida tarde | 7,5 km | **10 km** |

El cuarto registro abrió un ojal, concedió una página de catálogo y produjo una llegada con postal. El origen del problema es que el recuento del día activo resulta insuficiente para reconstruir las salidas ya contabilizadas de una fecha anterior.

**Comprobación de cierre.** Repetir el ensayo con diferentes órdenes de recepción. Mantener las cuatro fichas, respetar el tope de cada fecha y evitar premios duplicados. Añadir un caso que alcance 10 km con dos salidas y otro en torno a medianoche. Definir qué hacer si la fuente corrige una actividad ya importada.

[Motor](../../juego/src/main/kotlin/posadas/juego/Motor.kt) · [Importación](../../app/src/main/java/posadas/app/datos/Sincronizar.kt)

### 3.3. Un ilustre puede llegar a las dos posadas sin conexión

**Reproducida la decisión local.** Se crearon dos partidas, una con Melchora y otra con una visita común. A las dos se les dio una carrera por la tarde sin información actualizada de la amiga. Ambos motores eligieron a Félix y lo enviaron al banco. Queda por probar cómo terminan dos partidas reales al sincronizar.

**Resultado de diseño.** Si ambas han cumplido la pista, ambas conservan la insignia. Resolver una estancia y una futura mudanza por identidad de ilustre. Entregar una postal compartida que reconozca el hallazgo de las dos. Si alguna ya ha dado una llave o comprado un objeto, conservar el progreso y explicar dónde ha quedado el personaje.

**Comprobación de cierre.** Reconectar primero M y después C, repetir al revés y volver a abrir. Una entrada de residencia, dos insignias, una luz tras la mudanza y una copia de la postal por destinataria. Verificar que ningún cuarto queda bloqueado y que se conservan cartas y objetos. Probar también si un móvil ya lo había instalado y el otro lo tenía en el sillón.

[Ilustres](../../juego/src/main/kotlin/posadas/juego/Ilustres.kt) · [Contexto de la pareja](../../app/src/main/java/posadas/app/datos/Pasos.kt) · [Nube](../../app/src/main/java/posadas/app/datos/Nube.kt)

### 3.4. Recuperación de partidas

**Riesgo detectado en código.** En la versión revisada, un fallo al leer el archivo local podía devolver una partida nula. Un error al recuperar la copia remota durante el acceso también podía producir un resultado nulo. Así se confunden una primera instalación y una recuperación fallida. No se observó una pérdida real de datos.

**Recomendación.** Distinguir instalación nueva, copia encontrada, lectura fallida y recuperación pendiente. Guardar la última versión local válida. Ofrecer reintento antes de iniciar una partida distinta. Impedir que una partida vacía sustituya automáticamente a otra cuya existencia todavía se desconoce.

**Comprobación de cierre.** Con una partida de ensayo, registrar apariencia, cuartos, cartas, saldo y número de carreras. Interrumpir la recuperación y volver a entrar. Probar también una actualización de APK que conserve la partida. No usar una partida personal para esta prueba.

[Repositorio](../../app/src/main/java/posadas/app/datos/Repositorio.kt) · [Inicio y recuperación](../../app/src/main/java/posadas/app/ui/PosadaViewModel.kt)

### 3.5. Una aportación a la hucha podría contabilizarse dos veces

**Riesgo detectado en código.** La compra del jardín ya comprueba saldo y sitio en una transacción. El punto delicado está en el envío de la diferencia entre el saldo local y el último saldo sincronizado. Si el servidor confirma la suma y la app se interrumpe antes de guardar la confirmación, un reintento podría repetirla.

**Comprobación de cierre.** Partir de un saldo conocido, recoger una vez y cortar la conexión después de confirmar el cambio remoto, antes de actualizar la copia local. Reiniciar y sincronizar dos veces. El saldo de ambas debe ser el inicial más una única aportación. Repetir mientras la otra compra una pieza. Cada operación necesita una identidad estable o una garantía equivalente frente a reintentos.

[Sincronización y compras](../../app/src/main/java/posadas/app/datos/Nube.kt)

### 3.6. Celebraciones mezcladas al importar varias carreras

**Riesgo detectado en código.** El ritual seleccionaba la última carrera contabilizada y podía tomar la primera llegada del conjunto de eventos. Los kilómetros de una salida podían quedar asociados al huésped de otra.

**Propuesta.** Una carrera conserva el ritual habitual. Si hay varias, abrir una página «Mientras estabas fuera» con una fila por salida y un resumen de lo que cambió. Separar las noticias de la otra posada. Mantener la relación entre registro, visita, ojal y habitación incluso si se abre la página otro día.

> Mientras estabas fuera  
> Has salido dos veces. Tu cordón ha crecido 6,4 km.  
> Han llegado Ulises y Nicasio.  
> Cristina te ha dejado una pegatina.

**Comprobación de cierre.** Importar de golpe dos carreras con distancias y huéspedes distintos, una descartada y una pegatina. Revisar la asociación en el resumen y en cada ficha. Reabrir sin repetir premios. Si faltan cifras, contar las visitas sin inventar un total.

[Celebraciones](../../app/src/main/java/posadas/app/ui/Celebracion.kt) · [Ficha de carrera](../../app/src/main/java/posadas/app/ui/Carreras.kt)

### 3.7. Herramientas de pruebas en la experiencia de entrega

**Observado en el emulador.** Carreras mostraba controles para simular salidas, avanzar días y etapas, añadir monedas, consultar muebles y reiniciar la partida. La hoja «Salir a correr» ofrecía también distancias simuladas. Son útiles durante el desarrollo.

**Comprobación de cierre.** Instalar la versión firmada desde cero y como actualización. Confirmar que no aparece ninguna acción de simulación, reinicio o alteración del progreso ni en Carreras ni en la posada. Verificar que la explicación para registrar una salida real sigue disponible.

[Panel de pruebas](../../app/src/main/java/posadas/app/ui/Pestanas.kt) · [Hoja de salida](../../app/src/main/java/posadas/app/ui/posada/PantallaPosada.kt)

<a id="economia"></a>

## 4. Qué ocurre cuando se ocupan las seis habitaciones

| Hito actual | Resultado |
|---|---|
| Apertura | Primera habitación y primera página del estilo elegido |
| Primera carrera válida | Segunda habitación |
| 6 km de cordón | Tercera habitación |
| 14 km | Cuarta habitación |
| 32 km | Quinta habitación |
| 70 km | Sexta habitación |

Los ilustres pueden mudarse al costurero tres días después del quinto corazón si la casa está construida. Los comunes pueden quedarse indefinidamente. Una posada llena de residentes comunes puede pasar meses recibiendo visitas que se marchan, mientras un ilustre espera en el sillón y las carreras dejan de cambiar quién vive en la bota.

### Propuesta de enero · El vecindario

Al alcanzar cinco corazones, un huésped común puede expresar un deseo de futuro. La jugadora decide si quiere explorar esa posibilidad. **Nadie se va solo.** Cerrar la escena o elegir quedarse conserva exactamente el estado anterior.

> **Nicasio tiene una idea**  
> «Me han ofrecido una casita junto al limonero. Está tan cerca que podría venir a desayunar todos los días.»  
>  
> **Quedarnos como estamos** · **Vamos a ver la casita**

La segunda opción abre la vista previa. La mudanza requiere una confirmación aparte que identifique el cuarto que quedará libre, la casita de destino y lo que se conserva. Mantener el personaje, corazones, cartas, regalos y recuerdos. Dejar los muebles en la habitación salvo que la jugadora elija otra cosa. Ofrecer un camino claro para volver a invitarlo si hay sitio.

| Posibilidad | Qué aporta |
|---|---|
| Seguir en la habitación | Respeta el apego a un vecino favorito. |
| Mudarse al jardín | Abre una plaza y da vida al espacio compartido. |
| Viajar por una temporada | Genera correspondencia y una escena de regreso. |
| Visitar a la amiga | Da a la otra posada una sorpresa vinculada a alguien conocido. |
| Ayudar en el jardín | Hace visible el carácter del personaje fuera de la bota. |

Probar primero con un erizo y una liebre, aprovechando las [escenas de regreso del lote 24](lote-24/). Separar las casitas de las casillas comprables del jardín. La decisión personal de alojar a alguien no debería consumir espacio ni saldo de la amiga sin su intervención.

[Hitos del cordón](../../juego/src/main/kotlin/posadas/juego/Contenido.kt) · [Mudanzas y noches](../../juego/src/main/kotlin/posadas/juego/Reglas.kt)

## 5. Economía y progresión

### 5.1. Pruebas ejecutadas

| Módulo | Pruebas | Fallos | Omitidas |
|---|---:|---:|---:|
| Motor del juego | 108 | 0 | 0 |
| Aplicación | 13 | 0 | 0 |
| **Total** | **121** | **0** | **0** |

Tareas ejecutadas desde la carpeta de la aplicación con Gradle en modo sin conexión, `:juego:test` y `:app:testDebugUnitTest`. La prueba anual incluida compara reglas anteriores con una configuración de cuatro especies y parte de la progresión desactivada. Se repitió el cálculo con la configuración predeterminada de la revisión y con tres variantes en memoria, sin cambiar el proyecto.

**Método.** 365 días, 16 semillas de pareja, unas cuatro salidas al mes por persona de entre 2,5 y 5 km. El simulador gestiona la posada de Mei. Modela la contribución de kilómetros de la amiga, recoge a diario, atiende deseos, aprovecha primero el almacén y reserva 220 monedas al decorar por iniciativa propia. No representa de forma completa dos jugadoras tomando decisiones independientes, sus compras de jardín y fachada, la construcción del costurero o la rotación posterior. Es un ensayo comparativo, no una previsión individual.

| Indicador con los valores predeterminados de la revisión | Resultado |
|---|---:|
| Deseos cumplidos al año, media por partida | 163 |
| Deseos resueltos con inventario | 41 % |
| Encantados en enero, entre residentes de 1 a 4 corazones | 131 de 920 días-huésped, 14 % |
| Encantados en marzo | 36 de 346, 10 % |
| Encantados en junio | 29 de 69, 42 % |
| Encantados en diciembre | Sin observaciones elegibles |
| Encanto medio de los cuartos ocupados en junio | 82 |
| Saldo medio en los cierres de mes simulados | 154 monedas |
| Días con al menos 800 monedas | 0 % redondeado por el simulador |

Un día-huésped equivale a un huésped observado durante un día. En junio, las 16 partidas suman solo 69 observaciones elegibles. En diciembre todos los residentes observados quedan fuera de ese cálculo. **La ausencia de muestra no equivale a un 0 % de satisfacción.** Hay que medir también cuántas personas llegan, cuántas se quedan y cuánto tiempo pasa el juego sin nuevas relaciones.

### 5.2. Reformas y libertad para experimentar

En la configuración revisada, el cambio de suelo lleva 60 monedas de obra y el cambio de vista 120. La primera instalación tiene sus propias exenciones. Como referencia, el saldo inicial es 150 y la media de cierre de mes del ensayo es 154. Una obra de ventana puede absorber casi todo el ahorro antes de adquirir la pieza.

El ensayo registró de media 219 días-huésped con deseos de vista pendientes clasificados como caros, 149 de objetos concretos y 64 de conjunto. La etiqueta del simulador indica que había alguna opción y el deseo seguía pendiente al final del día. No demuestra por sí sola que el precio fuese la única causa. En deseos de varios pasos, «sin opción» también puede significar que falta preparar otra parte del cuarto.

**Primera alternativa que probaría.** Recuperar gratis una decoración instalada anteriormente. Antes de confirmar, mostrar qué piezas volverán al almacén, si alguna está ahora en otro cuarto y si se altera algo que el huésped aprecia. Conservar una vista previa del conjunto. Si falta un objeto, ofrecer restauración parcial o volver atrás. Evitar duplicar inventario o quitar piezas a la amiga.

Otras alternativas para comparar serían una licencia periódica de reforma, una licencia al instalar a alguien y una reducción del coste de obra. Probarlas por separado para poder atribuir los resultados.

### 5.3. La estrella que falta

| Etapa | Km base de cordón | Estrellas | Precio de obra observado |
|---|---:|---:|---:|
| 1 | 0 | 1 | 0 |
| 2 | 20 | 2 | 250 |
| 3 | 60 | 3 | 500 |
| 4 | 100 | 4 | 900 |
| 5 | 160 | 5 | 1.500 |

Hay mecanismos de alivio de kilómetros y se conserva el permiso de estrellas ya obtenido. La pantalla debería distinguir requisitos cumplidos, requisito pendiente y saldo que quedará después de la obra.

La puntuación observada combina un 70 % del encanto medio de los cuartos y un 30 % de las mejoras exteriores, recibidor y jardín, con topes y redondeo. La ganancia real de un objeto depende del estado de la posada. **La ayuda debe comparar el antes y el después con las reglas del motor.**

1. Comprobar si la mejor valoración histórica ya permite construir.
2. Si falta puntuación, buscar primero cambios gratuitos con objetos del almacén.
3. Evaluar las alternativas disponibles sumando compra y obra. Excluir las que ya se poseen, no estén disponibles o no aumenten la puntuación aplicable.
4. Si una opción basta, mostrar la de menor coste total. Si ninguna basta en un paso, mostrar el progreso parcial con honestidad y evaluar combinaciones viables antes de prometer «la más barata».
5. Distinguir qué se pagaría con monedas propias y qué requiere dinero común. Pedir confirmación antes de cualquier compra.

Ejemplo ficticio de lectura en pantalla, sujeto a cálculo real:

> Te faltan 3 puntos para la siguiente estrella.  
> Puedes ganar 2 con el papel de bosque que ya tienes.  
> Con el toldo de rayas ganarías 4.  
> **Probar el cambio**

[Puntuación de la posada](../../juego/src/main/kotlin/posadas/juego/Recibidor.kt) · [Pantalla de progreso](../../app/src/main/java/posadas/app/ui/posada/Progreso.kt)

### 5.4. Sensibilidad del balance

| Obra de vista | Umbral de encantado | Enero | Marzo | Junio | Muestra de junio |
|---:|---:|---:|---:|---:|---:|
| 120 | 11 | 14 % | 10 % | 42 % | 29 / 69 |
| 60 | 11 | 14 % | 10 % | 32 % | 28 / 87 |
| 120 | 10 | 20 % | 14 % | 26 % | 22 / 83 |
| 60 | 10 | 20 % | 14 % | 52 % | 36 / 68 |

La cuarta variante se acerca al objetivo provisional del proyecto del 55–65 % en junio. Una regla más generosa también cambia quién llega antes a cinco corazones y deja de contar. Comparar solo el porcentaje resultaría engañoso. No fijaría precios con este ensayo. Claude debe cuadrarlos en la simulación completa.

[Configuración](../../juego/src/main/kotlin/posadas/juego/GameConfig.kt) · [Simulación anual](../../juego/src/test/kotlin/posadas/juego/BalanceTest.kt) · [Propuestas anteriores de economía](lote-34/NUMEROS.md)

### 5.5. Perfiles para la siguiente simulación

| Perfil | Conducta a ensayar | Qué observar |
|---|---|---|
| Decoradora | Prioriza objetos bonitos. | Si puede seguir atendiendo a los huéspedes. |
| Ahorradora | Acumula para las ampliaciones. | Tiempo de espera hasta la primera obra. |
| Cuidadora | Intenta resolver todos los deseos. | Duración de bloqueos y variedad de decisiones. |
| Ocasional | Abre una o dos veces por semana. | Propinas, rebose y cantidad de avisos al volver. |
| Corredora | Registra más salidas de las que dedica a decorar. | Visitas que se marchan sin poder conocerlas. |
| Coleccionista | Persigue ilustres y regalos raros. | Pistas que compiten y duración de las esperas. |
| Irregular | Alterna meses activos y de descanso. | Si retomar resulta agradable. |
| Pareja desigual | Una corre cuatro veces más. | Qué puede hacer cada una en el mundo común. |
| Vacaciones | Ambas descansan un mes. | Qué se conserva y cómo se resume el regreso. |
| Conectividad intermitente | Las sesiones llegan por tandas. | Límites por fecha, llegadas, duplicados y recuerdos. |

Medir días hasta la primera ampliación y el costurero, tiempo en el sillón, proporción de llegadas que encuentran habitación, días con seis cuartos ocupados, frecuencia de deseos sin solución, semanas con una acción significativa para la amiga y días con una decisión atractiva al abrir.

<a id="diseno"></a>

## 6. Dirección visual

### 6.1. La bota y la vida cotidiana

Conservar la silueta, las dos lonas, la lectura en corte y el zoom. La actividad ambiental debería permitir descubrir que hay alguien dentro sin competir con el huésped, su deseo o la habitación que se acaba de abrir.

Probar primero una cortina que se levanta, una página que pasa junto a la cama y una mariposa que cruza el jardín. Ampliar después con la posadera recolocando un cojín, un huésped que riega o un caracol que atraviesa el camino. Hacer que ocurra una sola cosa por zona. Con movimiento reducido, elegir un fotograma tranquilo que mantenga toda la información.

### 6.2. Un lenguaje propio para cada pantalla

| Pantalla | Objeto de referencia | Qué debe poder hacerse enseguida |
|---|---|---|
| Tienda | Catálogo de mercería | Encontrar una pieza, probarla y conocer su coste. |
| Huéspedes | Libro de registro | Encontrar a alguien y saber dónde está. |
| Carreras | Cuaderno de campo | Ver la última salida y qué ocurrió al volver. |
| Almacén | Cajones de madera | Saber qué queda libre y dónde está lo colocado. |
| Armario | Espejo y perchero | Comparar conjuntos antes de elegir. |
| Jardín | Cuaderno de jardinera | Ver lo que cabe, lo que cuesta y dónde quedará. |
| Ajustes | Archivador de la posadera | Consultar permisos, copia y última conexión. |
| Recuerdos | Álbum de papel | Abrir una postal por fecha o personaje. |

Mantener la barra inferior de la app. Aplicar primero el cambio a las cuatro primeras pantallas en maquetas de 1080 px de ancho. Conservar la ilustración como guía de uso. Reutilizar el trabajo del [lote 15](lote-15/DISENO.md) y evitar duplicar el recibidor del lote 35.

### 6.3. Cuatro niveles de jerarquía

La repetición de fondos claros, bordes gruesos y alturas parecidas hace que algunas fichas parezcan botones. La acción principal debería reconocerse también al mirar la pantalla brevemente después de correr.

| Nivel | Tratamiento propuesto | Regla de uso |
|---|---|---|
| Acción principal | Melocotón `#FFB574`, tinta `#4A2832` y base plana | Una por decisión. Verbo y coste total si implica gasto. |
| Acción secundaria | Papel `#FFF5E3`, tinta y menor relieve | Volver, comparar, probar o cancelar. |
| Información | Papel o bandeja `#F6E3C3`, sin borde fuerte | Sin apariencia de botón ni respuesta táctil falsa. |
| Acción desactivada | Fondo apagado, forma reconocible y motivo legible | Explicar qué falta al lado. El color por sí solo resulta insuficiente. |

Reservar el rosa corazón para afecto, amistad y cartas. En la hoja de componentes especificar altura, margen, cuerpo de letra, contornos, estados pulsados y foco accesible. Probar etiquetas en dos líneas y un área táctil de al menos 48 dp.

### 6.4. La hora cambia la escena

| Momento | Señal que se puede descubrir |
|---|---|
| Amanecer | Se abre un visillo y aparece una taza en el mostrador. |
| Mañana | Se asoman más huéspedes y alguien cuida el jardín. |
| Mediodía | Entra luz corta y se abre un libro. |
| Tarde | Luz de miel, aves y una merienda junto al banco. |
| Noche | Lámparas, farolillos y ventanas del costurero. |
| Madrugada | Menos actividad, habitaciones en silencio. |

Respetar las ventanas que informan de una mudanza. Los cambios ambientales no deben ocultar el progreso ni obligar a entrar de madrugada para conseguir una recompensa.

## 7. Tienda y almacén

### 7.1. Evitar compras accidentales

En la [tienda revisada](../../app/src/main/java/posadas/app/ui/Pestanas.kt), tocar una fila habilitada ejecuta la compra. La intención de ampliar el dibujo puede acabar costando monedas. El recorrido recomendado es tocar, ampliar, probar en un cuarto, revisar el coste final y confirmar. Mostrar después dónde quedó la pieza y ofrecer deshacer cuando la operación sea reversible.

### 7.2. Encontrar algo que sirva

Priorizar «Cosas que les harían ilusión». Mostrar a qué huésped ayuda cada pieza y si basta para resolver el deseo o solo cubre una parte. Añadir filtros por saldo, propiedad, habitación, estilo, lugar, precio, novedades y favoritos. Conservar los filtros y el desplazamiento al volver de una prueba.

### 7.3. Un almacén independiente

Abrirlo sin elegir primero un cuarto. En cada ficha distinguir unidades libres y colocadas, habitaciones, afinidades, procedencia, colección y posibilidad de conseguir otra copia. Poder localizar un objeto y volver al cajón en el que se estaba. Si está prestado o reservado, explicarlo antes de moverlo.

### 7.4. Favoritos

Guardar una pieza aunque falten monedas. Cuando se pueda pagar, indicarlo discretamente en el catálogo. Compartir la lista con la amiga solo por elección de su propietaria. No enviar notificaciones de compra por defecto.

## 8. Decorar

La vista previa, las capas y la reacción del huésped son una buena base. El segundo gran placer del juego debería ser preparar la habitación de alguien.

| Prioridad | Mejora | Condición de aceptación |
|---|---|---|
| Muy alta | Deshacer el último cambio | Se recuperan objeto, coste y estado anterior sin duplicar unidades. |
| Muy alta | Probar varias piezas | Solo se cobra el conjunto confirmado. |
| Muy alta | Coste completo | Separar piezas, obras y saldo restante. |
| Alta | Advertencia sobre un deseo | Explicar qué perdería el huésped antes de retirar una pieza importante. |
| Alta | Antes y después | Comparar el mismo cuarto y la misma cámara. |
| Alta | Recuperar una decoración | Reponer una combinación ya adquirida sin segunda obra, según la propuesta de enero. |
| Alta | Mover entre cuartos | Ver el efecto en origen y destino antes de aceptar. |
| Alta | Ver el cuarto sin controles | Poder salir fácilmente y conservar la prueba. |
| Alta | Fotografía del cuarto | Guardarla como recuerdo o enviarla a la amiga con permiso. |
| Media | Varias composiciones y paletas | Reutilizar colores con independencia de las piezas disponibles. |

**La foto de la habitación.** La posadera y el huésped posarían juntos. El marco incluiría fecha, nombre del cuarto y una frase opcional. Conservar la composición de ese día aunque se redecore después. El envío debería enseñar exactamente qué se comparte y excluir estadísticas de salud.

Aprovechar los flujos ya dibujados en [Decorar con una mano](lote-22/) y el cálculo de [opciones para un deseo](../../juego/src/main/kotlin/posadas/juego/Consultas.kt).

## 9. Huéspedes con vida propia

### 9.1. Rasgos que se ven

| Rasgo | Rutina |
|---|---|
| Dormilón | Se queda dormido sentado. |
| Lector | Cambia de libro y deja un marcapáginas. |
| Cotilla | Mira por la ventana cuando llega alguien. |
| Goloso | Se acerca a la merienda. |
| Coleccionista | Guarda pequeñas cosas en la mesilla. |
| Musical | Se mueve al ritmo de una melodía. |
| Manitas | Arregla un objeto que ya existe en la escena. |
| Presumido | Se mira en el espejo. |
| Ventanero | Se asoma con mayor frecuencia durante el día. |

### 9.2. Conversaciones breves

Variar una frase al tocar al personaje según hora, decoración, amistad, deseo y visitas reales. Por ejemplo, «He dejado un huequito en la estantería por si encuentras otro libro». Una frase como «Hoy ha venido Cristina» solo puede salir si hay un evento que lo confirme. Coordinar las futuras ampliaciones con el repaso editorial existente.

### 9.3. Relaciones entre vecinos

El erizo y la liebre desayunan juntos. La rana ayuda al caracol a regar. El búho recomienda libros a quien acaba de instalarse. Una oveja teje una bufanda para otro personaje. Las escenas pueden dejar una carta o una fotografía sin crear una estadística adicional que cuidar.

### 9.4. Saber dónde está cada persona

La lista principal observada recorre residentes y banco. La posada también tiene butaca, segunda butaca, banco largo y sillón. Añadir esas ubicaciones al registro y distinguir destino de llegada y lugar actual. Una ficha de carrera debería explicar también las llegadas al banco largo y al sillón. Al tocar un nombre, abrir el lugar donde se encuentra o su recuerdo si ya se fue.

<a id="amistad"></a>

## 10. El álbum y la memoria del año

En [Pestanas.kt](../../app/src/main/java/posadas/app/ui/Pestanas.kt), la lista general reúne cartas y postales pero presenta solo los ocho recuerdos más recientes mediante `recuerdos.take(8)`. El motor conserva más. Las cartas de los ilustres tienen un acceso particular en la residencia. La primera mejora sería ofrecer «Ver todos» con paginación y volver a la posición leída.

| Sección del álbum | Contenido |
|---|---|
| Nuestro año | Calendario ilustrado, días de salida, lazos y momentos importantes. |
| Quienes pasaron por aquí | Retrato, personalidad, fecha, carrera de llegada, habitación, regalos y lugar actual. |
| Correspondencia | Todas las cartas y postales, filtrables por personaje, fecha y tipo. |
| La posada a través del tiempo | Foto al abrir un cuarto, terminar una obra, recibir a un ilustre o guardar una decoración. |
| Las dos | Primer lazo, primera compra común, primera visita, primera pegatina, primera mudanza y primer mes con salidas de ambas. |

**Prueba de valor.** Con cien recuerdos, localizar el primero de Reyes, abrir su carta y regresar al mismo punto. La ilustración del recuerdo debe seguir representando aquel momento aunque el huésped se haya mudado.

## 11. Cooperación

La aplicación tiene una ventaja poco común. Conoce a las dos personas para las que se ha hecho. El progreso compartido se vuelve más valioso cuando una puede reconocer algo que la otra preparó con intención.

### 11.1. Buzón

Empezar con notas cortas predeterminadas. «Hoy me acordé de ti», «¿Salimos el jueves?» o «Me encanta cómo te ha quedado el cuarto». Más adelante, permitir una frase propia. Mostrar si la nota está guardada en el móvil, pendiente de enviar o entregada. Una confirmación de entrega no equivale a que la amiga la haya leído.

### 11.2. Regalos

Envolver una pieza libre del almacén y acompañarla de una nota. Mostrar quién la envía y a quién va dirigida. Reservar la pieza hasta confirmar el envío y resolver los reintentos sin perder ni duplicar unidades. Empezar por muebles comunes repetidos. Definir aparte el tratamiento de los regalos exclusivos.

### 11.3. Pequeñas sorpresas

Al visitar la otra posada, dejar flores, preparar una taza de chocolate, regar el limonero o doblar una manta. Mantener intacta la decoración permanente de la propietaria. Al volver, debe poder descubrir quién hizo el gesto y conservar un recuerdo si le apetece.

### 11.4. Correr juntas desde dos ciudades

Cuando las dos salen el mismo día, encender los farolillos, reunir a las posaderas junto al banco y guardar una fotografía. Un solo encuentro por día de lazo, aunque registren varias sesiones o se conecten en momentos distintos. Sin exigir coincidencia de hora, distancia o ritmo.

### 11.5. El domingo de las dos

Recuperar el [lote 23](lote-23/). La cometa baja al jardín y las posaderas abren el cuaderno semanal. La página puede leerse más tarde. Mostrar solo hechos confirmados, incluso una semana sin carreras.

> Esta semana han llegado tres visitas.  
> El limonero ha dado sus primeros frutos.  
> Habéis coincidido el jueves.  
> Y alguien ha dejado una carta en el buzón.

### 11.6. Proyectos de varias semanas

Después del costurero, aprovechar el [lote 17](lote-17/) para ensayar un estanque o un huerto. Otras posibilidades son un invernadero, merendero, biblioteca de jardín, puente de madera, observatorio o casita para viajeros. Construir por fases visibles y reservar una decisión de aspecto para cada amiga. No condicionar la obra a que ambas aporten lo mismo.

<a id="carreras"></a>

## 12. La carrera como acontecimiento principal

### Antes de salir

El botón «Salir a correr» es muy visible y puede interpretarse como el comienzo del registro. La hoja observada explica el flujo con Samsung Health. Probar una hoja que muestre si está conectado, el hito próximo y un acceso a Samsung Health cuando esté disponible. Si falta permiso, llevar a la revisión correspondiente. No prometer que una carrera ya está grabándose.

### Al volver

Propuesta de ritual de cinco a diez segundos, saltable y con versión quieta. La bota aparece, el cordón avanza, se oye o se ve la llamada, entra el huésped con su maleta y la posadera lo recibe. Terminar con una decisión útil, como conocerlo o darle la llave. Integrar la apertura de habitación en la misma secuencia cuando corresponda.

Si una tarea en segundo plano ya procesó la carrera, conservar su historia hasta que la jugadora pueda verla. Una sola recompensa y una celebración que se pueda recuperar. Para varias carreras, aplicar la sección 3.6.

### Cuando una salida tarda en llegar

En la lectura revisada, una excepción y una consulta sin sesiones nuevas podían terminar en una lista vacía. Distinguir la lectura local de Health Connect, la escritura de Samsung Health y el envío a la amiga.

| Señal comprobada | Mensaje orientativo | Acción |
|---|---|---|
| Consulta en curso | Buscando tus salidas… | Conservar el historial. |
| Consulta correcta sin novedades | Última consulta a las 18:42. Sin salidas nuevas. | Mostrar la hora real del último éxito. |
| Sesión detectada sin distancia | Nos falta la distancia de tu última salida. | Volver a consultar cuando la fuente la publique. |
| Permiso retirado | Necesitamos volver a conectar Health Connect. | Revisar permisos. |
| Fallo de lectura | No hemos podido consultar tus salidas. | Volver a intentar. |
| Salida procesada sin red | Tu salida está guardada en este móvil. | Mantener el progreso local. |
| Falta confirmación de envío | Falta sincronizarla con la otra posada. | Reintentar y retirar el aviso solo tras confirmar. |
| Límite diario confirmado | Esta salida se guarda en tu historial. Hoy ya han contado dos. | Explicar la regla junto a la ficha. |

Usar los [estados ya preparados](lote-40/ESTADOS.md) y el [flujo sin conexión](lote-21/). Una actividad ausente no demuestra que la persona no haya salido. Comprobar también registros incompletos, dos fuentes para la misma actividad y sesiones recibidas con retraso.

## 13. Carreras y estadísticas

**Conservar** los resúmenes de semana, mes y año, el tiempo en movimiento, parciales, pulso, mejores marcas propias y evolución semanal. Mantener la comparación personal y el total conjunto solo cuando corresponda.

1. **Primera vista.** Última salida, huésped que llegó, avance del cordón, gráfica pequeña y acceso al historial. Los detalles técnicos pueden abrirse al tocar la ficha.
2. **Calendario mensual.** Día tranquilo, salida de Mei, salida de Cristina o día de las dos. Diferenciar también con formas. Añadir sellos para récord propio, ilustre, mudanza, obra y regalo.
3. **Historia de cada salida.** Enlazar la carrera con la visita, la página abierta, la habitación y la ayuda a la amiga. Conservar lo que ocurrió entonces y enlazar con el estado actual del personaje.
4. **Mis datos.** En la versión consultada, los interruptores aparecen después del historial. Dar acceso permanente desde la cabecera para que revisar la privacidad cueste lo mismo con dos salidas que con cien.

Ejemplo ficticio de una ficha propia:

> **Jueves, 14 de enero**  
> 3,42 km · 26 minutos  
> Llegó Jacinta. Se abrió una página de estilo huerta.  
> El cordón de Cristina avanzó 855 metros.

En la ficha que ve la otra persona, omitir cualquier cifra que permita reconstruir un dato oculto. Calcular la ayuda sobre los kilómetros que realmente contaron.

## 14. Privacidad y control

El código revisado filtra las carreras antes del envío. El ritmo exige valores positivos de distancia y duración. El total anual de las dos depende de que ambas compartan distancia. Deben conservarse estas mejoras.

### 14.1. Información indirecta

Las vueltas pueden contener tiempos, longitudes y velocidades aunque se oculten totales. La hora de inicio y los acumulados de juego también merecen una explicación clara. Revisar la ficha, las gráficas, el resumen semanal, el total anual, los kilómetros de cordón de una salida y el contenido de notificaciones. Definir qué información se puede deducir cuando permanece un único registro.

### 14.2. Vista previa de lo compartido

Añadir «Ver mi ficha como la ve Cristina» o la opción equivalente para Mei. Generarla con la misma versión filtrada que se envía. Diferenciar las preferencias elegidas de las ya confirmadas en la nube. Si una combinación no permite calcular el ritmo, omitirlo y explicar qué dato falta, sin activar otras casillas automáticamente.

### 14.3. Restauración y datos ausentes

La copia compartida puede carecer de datos que sí estaban en el teléfono original. Al cambiar de móvil, comprobar si Health Connect permite recuperar esos detalles. Evitar convertir mediciones ausentes en cero, récords falsos o duraciones imposibles. No prometer una recuperación completa de lo que nunca se envió.

### 14.4. Ruta y calorías

La lectura examinada deja vacía la ruta. El manifiesto observado no solicita acceso a la ruta ni a las calorías. Permanece un camino de presentación capaz de dibujar una ruta si recibe datos anteriores. Revisar migraciones y retirar la contradicción de la [guía del lote 33](lote-33/guia.md) antes de imprimir. Verificar los permisos del APK definitivo y los accesos recientes, además de lo que se ve en pantalla.

### 14.5. Ajustes y copia

Reunir cuenta vinculada, última sincronización correcta, visibilidad, permisos, estado de copia, notificaciones, movimiento reducido, sonido, vibración, versión y ayuda. Dejar las operaciones delicadas separadas de las acciones habituales.

[Lectura de salud](../../app/src/main/java/posadas/app/datos/Salud.kt) · [Manifiesto](../../app/src/main/AndroidManifest.xml) · [Sincronización](../../app/src/main/java/posadas/app/datos/Nube.kt) · [Prueba de privacidad](lote-42/PRUEBA.md)

<a id="mundo"></a>

## 15. El jardín

El jardín puede convertirse en el lugar donde las dos reconocen lo que han hecho juntas.

### 15.1. Crecimiento visible

Ensayar el limonero como primer ejemplo. Una secuencia ilustrativa sería plantón el primer día, hojas el tercero, flores el séptimo, limones verdes el decimocuarto y frutos maduros el vigésimo primero. Los plazos son propuestas para simular. Una salida puede acelerar el crecimiento. El descanso conserva las plantas.

### 15.2. Colocación

La cuadrícula de doce columnas se divide en dos mitades. Mantener una miniatura del conjunto, indicar qué mitad se está editando y distinguir pieza actual, posición de prueba y casillas ocupadas. Mostrar saldo final antes de confirmar. Ofrecer controles alternativos para mover la selección por filas y columnas. Si la amiga ocupó antes la casilla, actualizar el tablero y conservar la pieza seleccionada.

[Referencia de colocación](referencia/c3-colocar.png) · [Interfaz del jardín](../../app/src/main/java/posadas/app/ui/posada/Jardin.kt)

### 15.3. Procedencia de cada pieza

Al tocar el limonero podría leerse «Lo plantó Cristina el 12 de febrero. Dio su primer limón el 3 de marzo». El banco inicial podría recordar «Fue lo primero que hubo en vuestro jardín». Guardar hitos confirmados sin publicar una clasificación de aportaciones.

### 15.4. Pequeños habitantes

Aves en la caseta, abejas en la lavanda, una rana junto al agua, una mariquita en una hoja y alguien leyendo en el banco. Dar prioridad visual al lugar que se puede tocar. Los animales ambientales nunca deben confundirse con una visita a la que haya que dar habitación.

## 16. La residencia

**Conservar la estantería, la tapa de tela, las siluetas y las insignias.** La residencia ya tiene una identidad clara y David ha aprobado su aspecto.

1. Diferenciar haber descubierto una pista, conseguido una insignia, recibido al ilustre, leído sus cartas y presenciado su mudanza. Una sola luz representa una mudanza aunque ambas tengan insignia.
2. Permitir seguir una pista elegida. Mostrar requisitos comprobables y marcar las partes ya cumplidas. Para Cayetano, por ejemplo, separar la planta de bosque de la condición de la salida tranquila.
3. Explicar las ventanas estacionales. Estudiar una invitación alternativa si una jugadora llega tarde a la temporada y tendría que esperar casi un año.
4. Más adelante, abrir una viñeta al tocar una ventana. Bartolo podría leer, Melchora preparar roscón, Cayetano cuidar una planta y Félix dormir boca abajo. Veinte pequeñas escenas de recuerdo bastarían.

La ficha de cada hueco debe conservar acceso directo a las cartas ya abiertas por cualquiera. Con letra grande, reducir columnas manteniendo la forma del costurero. Confirmar el recuento de vecinos únicos cuando se incorporan datos de ambas.

[Diseño de residencia](lote-30/NOTAS.md) · [Pantalla integrada](../../app/src/main/java/posadas/app/ui/posada/Residencia.kt) · [Arte nocturno y postal](lote-41/hoja.png)

## 17. Dos ritmos de carrera distintos

El cordón individual suma kilómetros propios computables y una cuarta parte de los de la amiga. Esta estimación supone un ritmo regular y que todas las distancias entran dentro de los topes.

| Km mensuales de cada una | Cordón mensual individual | Hasta 70 km | Hasta 160 km |
|---|---:|---:|---:|
| 4 y 4 | 5 km | 14 meses | 32 meses |
| 8 y 8 | 10 km | 7 meses | 16 meses |
| 12 y 12 | 15 km | 4,7 meses | 10,7 meses |
| 16 y 16 | 20 km | 3,5 meses | 8 meses |
| 20 y 20 | 25 km | 2,8 meses | 6,4 meses |

Los tiempos corresponden solo a distancia. Las obras exigen además estrellas y monedas, y determinados requisitos de km pueden aliviarse. Con 16 km de una y 4 de la otra, sus cordones avanzarían 17 y 8 km al mes. En un año serían aproximadamente 204 y 96 km.

Mantener tres vías de progreso. La personal reúne cuartos, amistades, decoración y aspecto de la bota. La compartida comprende jardín, costurero, proyectos y álbum. La estacional ofrece fiestas, visitas y accesorios. Así siguen teniendo algo que hacer juntas aunque una complete antes sus ampliaciones.

## 18. Volver después de un descanso

- **Tres días.** Mostrar las propinas y explicar con calma qué pasa al llenarse el tarro.
- **Dos semanas.** Resumir las novedades del mundo en una página, con acceso a los detalles.
- **Un mes.** Recibir a la jugadora con una escena y una frase como «Te hemos guardado tu sitio junto a la ventana». Usar el estado real de Tula y las cartas recibidas.
- **Descanso voluntario.** Ofrecer «Estamos de vacaciones». Mantener decoración, visitas, correspondencia y colecciones. Permitir silenciar recordatorios sin exigir fecha de vuelta.

La primera acción al regresar debe resultar agradable. Agrupar las noticias evita una sucesión de avisos y permite elegir qué mirar primero.

<a id="experiencia"></a>

## 19. Accesibilidad y comodidad de uso

### 19.1. Uso con una mano

Después de correr, la jugadora puede llevar el móvil en una mano, con luz exterior y los dedos húmedos. Priorizar acciones en la mitad inferior, botones con área táctil de al menos 48 dp, cierre sencillo de hojas y alternativa a arrastrar piezas. Conservar la selección y la prueba de decoración al volver atrás.

En la personalización hay controles dibujados a 44 dp. En el cuarto algunos huecos son todavía menores. Medir el área que realmente recibe el toque, incluida la ampliación que pueda aplicar Compose. Comprobar que los toques cerca del alféizar no seleccionen la ventana por error.

### 19.2. Letra grande

Probar al 130 %, 150 % y 200 %. La residencia revisada usa cuatro columnas y varios nombres a 13 sp en una sola línea. Al ampliar la fuente, reducir a tres o dos columnas, permitir más líneas, apilar acciones y conservar la estantería. Probar también el precio total de obra, los nombres largos y las cifras de las fichas de carrera.

### 19.3. TalkBack

Completar sin ayuda visual la creación de la posadera, la asignación de llave, un deseo, la compra y colocación de una pieza, la consulta de una gráfica, la lectura de cartas y la visita a la otra bota. El jardín debe anunciar fila, columna, ocupación y resultado de mover la pieza. En las gráficas, ofrecer el periodo y los valores en orden cronológico. Describir las insignias por forma y propietaria.

### 19.4. Rendimiento

Las pantallas de lista revisadas componen contenido dentro de columnas desplazables. Medir el coste antes de modificar la implementación. Probar catálogo completo, un año de historial, álbum con cientos de recuerdos, zoom con seis habitaciones llenas, jardín ocupado, regreso tras un mes y cambios entre pestañas. Registrar tiempo hasta poder tocar, tirones visibles, memoria y consumo. Si la lista crece demasiado, componer solo los elementos visibles y conservar la posición.

## 20. Sonido y sensaciones

Propuesta de dirección sonora sin validación en altavoz físico. Usar sonidos breves, volumen discreto y vibración opcional. Conservar indicaciones visuales equivalentes y respetar los ajustes del móvil.

| Acción | Sonido propuesto |
|---|---|
| Abrir la posada | Campanilla de madera. |
| Llegar un huésped | Dos golpes suaves en la puerta. |
| Recibir una carta | Papel que se desliza. |
| Abrir una habitación | Una llave girando. |
| Colocar un mueble | Golpe pequeño y acolchado. |
| Recoger monedas | Dos monedas contra la cerámica del tarro. |
| Ganar un corazón | Una nota de cajita de música. |
| Regar | Agua sobre tierra. |
| Abrir el costurero | Tapa de mimbre. |
| Visita de la amiga | Una segunda campanilla reconocible. |

Mantener la música continua desactivada de inicio. Al recuperar varias noticias, reproducir una sola señal de entrada y permitir avanzar en silencio.

## 21. El primer día de Reyes

La versión revisada conserva un hueco provisional para la dedicatoria. La carta personal la escribe David. La primera sesión debería dejar una habitación habitada, un cambio que la jugadora haya elegido y una razón para volver mañana.

| Minuto orientativo | Escena propuesta | Decisión o resultado |
|---|---|---|
| 0 | Sobre y carta de David | Leer con calma y abrir la posada. |
| 1 | La primera bota | Presentar la llegada de Melchora a Mei y la bienvenida propia de Cristina. |
| 2 | Elegir posadera | Especie, pelaje, detalle y rincón favorito. Una reacción al terminar. |
| 3 | Dar la llave | Identificar al huésped del banco y la habitación disponible. |
| 4 | Primer deseo | Elegir una pieza asequible y ver su efecto. |
| 5 | Primer recuerdo | Guardar una nota de bienvenida si se incorpora esta escena. |
| 6 | Descubrir la otra posada | Alejar la cámara hasta ver las dos botas, el lazo y la cometa. |
| 7 | Primer saludo | Dejar una pegatina. Si la otra aún no ha entrado, explicar cuándo podrá verla. |
| 8 | Preparar la primera carrera | Explicar cómo llega desde Samsung Health y para qué se pidió permiso. |
| 10 | Juego libre | Dejar una invitación a explorar sin obligar a recorrer todos los menús. |

Esta tabla propone un ritmo narrativo. El flujo técnico observado en [Onboarding.kt](../../app/src/main/java/posadas/app/ui/Onboarding.kt) pasa por carta, acceso, identidad, posadera y permisos. La guía de instalación debe seguir la compilación definitiva. Reservar un camino amable para quien entra antes que su amiga o prefiere conectar las carreras más tarde.

## 22. Un año de contenido

Propuesta editorial. Preparar pocos hitos con escenas propias y dejar margen a lo que ocurra realmente en las dos posadas.

| Mes | Motivo |
|---|---|
| Enero | Reyes, Melchora, roscón y jardín de invierno. |
| Febrero | Correspondencia, amistad y pequeños regalos. |
| Marzo | Semillas, primeras flores y mariposas. |
| Abril | Huerta murciana y fiestas de primavera. |
| Mayo | Patios, macetas y meriendas. |
| Junio | Noches largas, luciérnagas y comienzo del verano. |
| Julio | Sombrillas, limonada, ventanas abiertas y viajeros. |
| Agosto | Siesta, descanso y postales de vacaciones. |
| Septiembre | Vuelta a casa, nuevos libros y recogida de frutos. |
| Octubre | Castañas, setas, hojas y farolillos. |
| Noviembre | Lluvia, mantas y tardes de lectura. |
| Diciembre | Navidad, decoración compartida y álbum del año. |

Añadir únicamente las fechas personales que David quiera incorporar. La huerta murciana ofrece una referencia común para el arte, los objetos y las conversaciones. Reutilizar el material del [lote 16](lote-16/).

<a id="entrega"></a>

## 23. Pruebas que faltan antes de cerrar la entrega

Las pruebas unitarias no sustituyen el ensayo de instalación, dispositivos y sincronización. Utilizar la [lista de dos horas](lote-42/PRUEBA.md), el [registro de fallos](lote-42/FALLOS.md) y las [pruebas prolongadas](lote-42/NOTAS.md). La siguiente tabla añade casos específicos de la auditoría.

| Prioridad | Ensayo | Condición de aceptación |
|---|---|---|
| Bloqueante | APK firmado, enlace y ambos QR | Misma versión, sin herramientas de prueba ni carta provisional. |
| Bloqueante | Acceso B3 con dos cuentas | Cada una conserva identidad, bota y rol. Las visitas cruzadas funcionan. |
| Bloqueante | Reinstalación y actualización | Se conservan las partidas y se distinguen los datos privados ausentes. |
| Bloqueante | Interrupción al recuperar | Se puede reintentar sin escribir una partida vacía. |
| Bloqueante | Dos carreras juntas | Cada ficha conserva su huésped y sus recompensas. |
| Bloqueante | Registro de una fecha anterior | Se respetan los topes de esa fecha. |
| Bloqueante | Salida sin red y reconexión | Se procesa una sola vez y llega a la amiga cuando se confirma el envío. |
| Bloqueante | Misma pista en dos móviles aislados | Un ilustre, dos insignias y una única mudanza. |
| Bloqueante | Misma compra o casilla simultánea | Si solo cabe una pieza, se coloca y se cobra una vez. |
| Bloqueante | Corte durante una aportación | Ambos saldos convergen sin repetir el ingreso. |
| Bloqueante | Privacidad y restauración | La otra deja de ver lo oculto, incluidos totales derivados y fichas anteriores. |
| Alta | Dos salidas al despertar Tula | Una celebración y una postal. |
| Alta | Medianoche y cambio de hora | Fecha, semana, día de lazo y topes coherentes. |
| Alta | Paso del 31 de enero al 1 de febrero | Cada recompensa reservada se concede una vez o explica cuándo se podrá usar. |
| Alta | Dos cuartos libres y varias esperas | Se respeta el orden de las plazas prometidas. |
| Alta | Seis residentes comunes a cinco corazones | Se entiende dónde queda cada nueva visita y cómo conseguir sitio. |
| Alta | Ilustre en sillón y mudanza | Se ofrece el cuarto disponible y se conserva la historia de ambos. |
| Alta | Ausencia de 30 días | Se recupera la partida, se explican novedades y el tarro cuadra. |
| Alta | Avisos y consumo de batería | Sin avisos duplicados ni consumo anómalo atribuible a la app. |
| Alta | Fuente grande, una mano y TalkBack | Se completan las tareas esenciales sin controles inaccesibles. |
| Media | Cien carreras y trescientos objetos de prueba | Apertura, búsqueda y navegación siguen fluidas y conservan la posición. |

**Premios de febrero.** En la revisión se localizó el almacenamiento de premios de ojales aplazados y el consumo de la invitación de Cándida. Queda por confirmar que exista una entrega general de los otros premios pendientes al cambiar la fecha. Preparar una partida con recompensas guardadas antes del día 26 de juego y contrastar el inventario antes y después.

## 24. Qué evitar

- Rachas que castiguen el descanso, avisos de culpa y huéspedes que reprochen una ausencia.
- Clasificaciones entre amigas, objetivos de peso, calorías y competición por aportaciones.
- Plantas que mueren, regalos que exigen conectarse a una hora concreta o colecciones definitivamente perdidas.
- Monedas premium, cofres con temporizador y recursos adicionales sin una decisión clara asociada.
- Avisos continuos, indicadores de urgencia en todas las pestañas y ventanas obligatorias al regresar.

La aplicación debe seguir siendo un regalo durante un mes en el que ninguna salga a correr.

## 25. Propuestas de trabajo para Astra

El siguiente inventario conserva la numeración de la auditoría original para poder localizar las ideas comentadas. **Es una propuesta histórica.** La selección posterior de David, recogida debajo, tiene prioridad. Consultar [ESPERANDO.md](ESPERANDO.md) para las entregas y [COLA.md](COLA.md) para los estados oficiales.

| Ref. original | Trabajo propuesto | Prioridad editorial original |
|---|---|---|
| 43 | Primer día de Reyes, escenas y estados de bienvenida | Muy alta |
| 44 | Álbum, calendario, correspondencia y archivo de huéspedes | Muy alta |
| 45 | Tienda, almacén, favoritos y prueba antes de comprar | Muy alta |
| 46 | Vecindario de los comunes de cinco corazones | Muy alta |
| 47 | Regreso con una o varias carreras | Muy alta |
| 48 | Ajustes, permisos, sincronización y recuperación | Muy alta |
| 49 | Rutinas y pequeñas animaciones de personajes | Alta |
| 50 | Buzón, notas, regalos y paquetes | Alta |
| 51 | Fotografías de habitaciones y postales compartidas | Alta |
| 52 | Veinte escenas de la vida en el costurero | Alta |
| 53 | Plantas, animales y visitantes del jardín | Alta |
| 54 | Calendario de las dos y días de lazo | Alta |
| 55 | Un año en la huerta | Alta |
| 56 | Fiestas murcianas y celebraciones personales | Media |
| 57 | Sonido y vibraciones | Media |
| 58 | Accesibilidad y uso con una mano | Alta |
| 59 | Revisión visual final de los flujos integrados | Muy alta |
| 60 | Primer aniversario y recuerdo del año | Media |

### Selección posterior para el primer mes

**Antes de Reyes.** La selección de arte prevista incluye «Mientras estabas fuera» (3.6), postal especial por coincidencia sin conexión (3.3), explicación de la estrella y la opción asequible (5.3) y hoja de componentes con medidas y paleta (6.3).

**Para enero.** Vecindario voluntario (4), recuperación gratuita de una decoración anterior (5.2), cuatro pantallas con lenguaje propio a 1080 px de ancho y barra inferior intacta (6.2) y vida según la hora con pequeñas escenas ambientales (6.1 y 6.4). Reutilizar los trabajos previos. Los lotes 35 y 37 conservan su propio proceso de integración. Esta selección no implica que los nuevos lotes estén entregados.

## 26. Reparto de trabajo

| Responsable | Frente | Resultado que debería quedar |
|---|---|---|
| Claude | Incidencias de la sección 3 | Correcciones verificadas con casos repetibles. |
| Claude | Economía y progresión | Simulación con perfiles distintos, decisiones de pareja y rotación. |
| Claude | Integración y distribución | APK firmado, acceso real, versión de entrega, copia recuperable y rendimiento medido. |
| Astra | Arte y diseño | Escenas, postales, componentes y maquetas con medidas, estados y lectura a distancia. |
| Astra | Experiencia y seguimiento | Revisar el resultado integrado y explicar cómo cada pieza afecta al juego. |
| David | Validación del regalo | Dedicatoria, prueba en dos Samsung, registro de incidencias y decisiones personales. |

## 27. Recomendación final

### Para el 6 de enero

Entregar una instalación fiable, dos cuentas bien vinculadas, una carta definitiva y una partida protegida. Asegurar la llegada de carreras reales, la privacidad, la explicación de errores y una primera visita memorable. Permitir decorar con confianza, saludar a la amiga y compartir un jardín cuyo saldo cuadre. Retirar los controles de prueba. Asegurar que los recuerdos queden guardados y sean recuperables.

### Para enero y febrero

Priorizar la rotación voluntaria, el almacén, el álbum completo y las sorpresas entre amigas. Recuperar el domingo de las dos y preparar las primeras rutinas. Integrar novedades conforme se confirme que las dos pueden disfrutarlas con ritmos de carrera diferentes.

### Para el resto del año

Desarrollar proyectos comunes como el estanque y el huerto, relaciones entre vecinos, fiestas, fotografías históricas y aniversario. Elegir cada incorporación con cuatro preguntas.

1. ¿Hace que apetezca salir a correr?
2. ¿Hace que apetezca volver a la posada?
3. ¿Hace que una se acuerde de la otra?
4. ¿Crea un recuerdo que les gustará encontrar dentro de un año?

### La escena que mejor resume el objetivo

Mei lleva unos días sin abrir la aplicación. Entra por la noche. Hay una luz encendida, un huésped dormido en la butaca y un pequeño paquete sobre el mostrador. Cristina ha dejado una maceta para la ventana, acompañada de una nota.

> «La he visto en la tienda y me he acordado de ti.»

Ese gesto reúne la decoración, el mundo compartido y la amistad que da sentido a Las dos posadas.
