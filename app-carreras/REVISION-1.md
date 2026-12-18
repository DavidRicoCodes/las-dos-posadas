# Revisión 1 · Feedback de David y plan (17 dic 2026)

Este documento recoge el feedback de David tras jugar la primera versión, mi evaluación de cada punto y un **plan preciso** para seguir: cifras, fases con fechas y la lista de pendientes. Manda sobre `PLAN-DESARROLLO.md` en lo que choquen; el GDD se actualizará con lo que aquí se decida.

---

## 0. En una página

**Lo que se queda.** El concepto, la estructura del juego, la interfaz («muy cuca, muy bonita»), el armario y vestir a la posadera.

**Lo que cambia (por orden de impacto):**
1. **El mundo se ve entero y se navega.** Tres pantallas en fila: **bota de Mei · jardín del lazo · bota de Cristina**. Se entra con la vista alejada (las dos botas y el jardín); al tocar una bota se acerca a ella y al tocar un cuarto se acerca a ese cuarto. Deslizar lleva a la pantalla de al lado.
2. **Carreras pasa a ser la app de carreras de las dos.** Samsung Health solo graba; todo lo que pase a Health Connect se ve en la ficha de cada carrera.
3. **Cuartos con personalidad:** pared, suelo, ventana, lámpara de techo y cama, además de huecos de distintos tipos. Así decorar deja de ser «4 cosas en 3 cuadraditos».
4. **Arreglar el bucle de decorar.** Hoy, cuando tienes almacén, casi todo deseo se cumple solo. Las cifras están en el apartado 3.
5. **Progresión «de juego»:** mejorar el tarro, el recibidor y el mostrador, y construir en el jardín (laguito, huerto…).
6. **Mucho más contenido y arte más rico:** de 43 muebles a unos 110 para el 6 de enero y unos 300 a final de año. Las cifras están en el apartado 7.

**Decidido en esta revisión:** se graba con Samsung Health y se ve todo en nuestra app. El grabador GPS propio deja de ser necesario para el 6 de enero (sigue como opción para la v1.1 si Samsung no pasa la ruta).

**Lo que no da tiempo para el 6 de enero** (20 días): construir edificios en el jardín y la pesca. Llegan en la v1.1 (1 de febrero). El 6 de enero el jardín ya existe, se ve y se decora entre las dos.

---

## 1. El feedback, punto por punto (lo que dijo David)

| # | Feedback | Cita o resumen |
|---|---|---|
| F1 | Interfaz | Le gusta: «muy cuca, muy bonita». |
| F2 | Carreras | Al tocar una carrera tienen que verse **todos los datos** que haya (tiempos y demás). «Que no utilicen Samsung para eso, Samsung solo para grabar.» |
| F3 | Pantalla principal | No le gusta una bota grande y la otra «volando». Prefiere las dos botas una al lado de la otra, como en el primer diseño. |
| F4 | Navegación | Deslizar a izquierda y derecha entre botas. Entrar con la vista alejada (las dos botas y un jardincito); tocar una bota acerca la vista y volver la aleja; tocar un cuarto acerca a ese cuarto. |
| F5 | Estructura del mundo | **Bota · jardín · bota.** Desde la bota izquierda, deslizar lleva al jardín y otra vez a la bota de la compañera. |
| F6 | El jardín | Cada una decora su posada; el jardín de fuera **lo decoran entre las dos**. |
| F7 | Decorar | Más complejo: pared de fondo, tipo de suelo, más personalidad. «Hay que trabajar mucho más la entrada.» |
| F8 | Bucle de juego | Si compran todas las decoraciones, siempre tendrán lo que pida la gente. ¿Decoraciones que no se puedan cambiar? Lo deja abierto. |
| F9 | Su cuarto y su cuerpo | Le gusta que decoren su cuarto a su gusto y que vistan a su posadera: «bien hecho». |
| F10 | Progresión | Decorar la entrada; con muchas monedas, mejorar el tarro para ganar más. «Una especie de progresión gaming.» |
| F11 | Más cosas que construir | Cuando no queden habitaciones: un laguito donde van a pescar, edificios nuevos… |
| F12 | Contenido y arte | «Necesitamos mucho más contenido.» Gráficos más complejos y bonitos; las habitaciones son muy simples. |
| F13 | La estructura | «La estructura ya está súper bien.» |

---

## 2. Mi evaluación

| # | ¿De acuerdo? | Matices de experto |
|---|---|---|
| F2 | **Sí, del todo.** | Es lo que más uso diario tendrá. Límite técnico: solo vemos lo que Samsung pase a Health Connect. Según Samsung, pasa las sesiones de ejercicio, la distancia, el pulso, la velocidad y la potencia, pero **no consta que pase la ruta** ([Samsung](https://developer.samsung.com/health/blog/en/accessing-samsung-health-data-through-health-connect)). Hay que probarlo en su móvil. Si no hay ruta, se puede leer con el SDK de datos de Samsung (pide el modo desarrollador en el móvil) o con nuestro grabador en la v1.1. |
| F3-F5 | **Sí.** | Es mejor que el diseño actual: las dos posadas son iguales de importantes y el jardín, en medio, es «lo de las dos». **Propongo una geografía fija: Mei a la izquierda y Cristina a la derecha en los dos móviles.** Si cada una se viera a la izquierda, el jardín compartido no coincidiría entre los dos móviles y no podrían decir «el lago está al lado de mi bota». Se entra centrado en tu bota, con la vista alejada. |
| F6 | **Sí, con regla.** | El jardín se paga con **la hucha común**, que ya existe: el rebose del tarro y el 10 % de cada recogida. Así el jardín es literalmente de las dos y la que corre poco también aporta. Necesita Firebase y una regla para cuando las dos tocan a la vez: gana el último cambio en cada casilla y se avisa con «Cristina ha puesto una fuente». |
| F7 | **Sí, es lo más importante del juego.** | Hoy un cuarto es una caja con 3 cuadrados. Los cozy que funcionan (Animal Crossing, Cats & Soup) se basan en **capas que cambian el ambiente**: pared, suelo, luz y ventana. Propuesta en el apartado 4. |
| F8 | **Sí: el problema es real y está medido.** | La simulación del GDD lo confirma (apartado 3). **No recomiendo bloquear decoraciones:** castiga, y el diseño promete que «nada se rompe ni se pierde». La solución es que **cada pieza sea física y ocupe un sitio concreto**, que los deseos pidan cosas que no se resuelven con una sola pieza, y que el encanto del cuarto dependa de su coherencia. |
| F9 | Sí. | Se amplía: el cuarto de la posadera tiene capas y huecos como los demás, sin deseos que cumplir. Es su rincón. |
| F10 | **Sí, con cuidado.** | Una mejora que solo multiplica las monedas rompe la economía en dos meses: todo se compra y no quedan metas. Propongo mejoras que **dan más opciones o capacidad** (más sitio en el recibidor, más días de tarro) y solo un multiplicador pequeño y caro. Tabla en el apartado 5. |
| F11 | **Sí, como sumidero a largo plazo.** | Encaja con los «proyectos del lazo» del GDD (6.5). El laguito con pesca es una gran idea: da algo que hacer cada día sin correr y una colección (peces) para el álbum. Para la v1.1. |
| F12 | **Sí.** | Cifras en el apartado 7. Ojo: más arte es lo que más tiempo cuesta. Hay que priorizar los cuartos (se miran a diario) frente a la cantidad de muebles. |

---

## 3. El problema del bucle de decorar, con cifras

**Qué dice la simulación del GDD** (15.1, la pareja «normal», unos 14 km al mes cada una):
- **199 de los 275 deseos al año (72 %) se cumplen con algo del almacén**, gratis.
- Los huéspedes **encantados** pasan del 14 % en enero al 55 % en marzo, al **92 % en junio** y al 80 % en diciembre. En junio el puzle está resuelto.
- El de paso se cumple en el 92 % de los casos, casi siempre con lo del almacén.

**Por qué pasa:** hay 5 categorías de deseo (luz, textil, plantas, lectura y golosinas) y en cuanto tienes una pieza de cada una, el almacén lo resuelve casi todo. Ya hoy cada pieza es una unidad (el almacén cuenta copias), pero como los deseos son tan genéricos, una sola copia basta.

**La solución, en cinco piezas que se refuerzan entre sí:**

1. **Huecos con tipo.** Un cuarto tiene sitios distintos: suelo (grande), pared (cuadros y estantes), mesa (cosas pequeñas), techo (lámparas) y ventana (cortinas y macetas). Cada mueble cabe en un tipo, así que una lámpara de pie no va en la mesa. Tener «algo de luz» en el almacén ya no basta: tiene que caber en el sitio libre de ese cuarto.
2. **Deseos más ricos, que crecen con el tiempo.**

   | Tipo de deseo | Ejemplo | Desde |
   |---|---|---|
   | Concreto | «Una lamparita de pinza» | Día 1 |
   | Abierto (categoría y estilo) | «Algo para leer… de bosque, mejor» | Día 1 |
   | **De cuarto** | «Un suelo de madera», «la pared de rayas» | Semana 2 |
   | **De ambiente** (2-3 cosas) | «Un rincón de lectura: luz, algo para leer y algo blandito» | Semana 3 |
   | **De estilo completo** | «Un cuarto todo de huerta» (papel, suelo y 3 piezas) | Mes 2 |
   | Capricho de casa (GDD) | Uno cada 10 días | v1.1 |

   Los deseos de ambiente y de estilo completo **no se resuelven con una pieza del almacén**: piden combinar, y a veces comprar.
3. **El encanto del cuarto** (de 0 a 100), que sustituye a la hojita «Comodidad». Suma por las capas que tenga (pared, suelo, ventana, lámpara), por los huecos llenos y por la **coherencia de estilo** (un cuarto con 2 estilos vale menos que uno con 1). Para estar *encantado* hacen falta su deseo y un encanto de 60 o más. A partir del mes 3, los huéspedes ilustres piden 80. El umbral sube despacio, así que nunca se baja de cara a quien ya está.
4. **Cada pieza es física y está en un solo sitio.** Ya es así en el motor; ahora se nota más, porque con 6 cuartos de 6 a 8 huecos hacen falta 40-50 piezas en uso.
5. **Rotación de huéspedes** (GDD, v1.1): los de casa se mudan a casitas, llegan otros con gustos nuevos y lo que ya estaba montado deja de valer igual.

**Sobre «decoraciones que no se puedan cambiar» (F8):** recomiendo **no** hacerlo así. Mi alternativa:
- **Las capas fijas cuestan obra:** cambiar el suelo o la ventana cuesta 60-120 monedas y un día de obra. La pared se cambia gratis si tienes el papel. Así cambiar el suelo es una decisión, no un clic.
- **Los regalos de huésped se quedan:** cuando un huésped se va (v1.1), deja un recuerdo en su cuarto que no se vende ni se mueve a otro cuarto, aunque se puede guardar en el álbum. Da historia a cada cuarto sin castigar.

**Objetivos que tiene que cumplir la simulación** (se reajusta `simulacion.py` antes de tocar el motor):

| Métrica (pareja normal) | Hoy | Objetivo |
|---|---|---|
| Deseos cumplidos con el almacén | 72 % | **40-50 %** |
| Encantados en junio | 92 % | **55-65 %** |
| Encantados en diciembre | 80 % | **70-80 %** |
| Algo nuevo que estrenar, cada… | 4 días | ≤ 4 días |
| Días con 800 monedas o más guardadas | 0 % | < 5 % |
| Días sin nada útil que hacer | 0 | 0 |

---

## 4. Rediseño: el mundo, el zoom y los cuartos

### 4.1 El mundo: bota · jardín · bota

```
 ┌──────────────┬──────────────────────┬──────────────┐
 │  Bota de Mei │   Jardín del lazo    │ Bota de      │
 │  (menta)     │  (de las dos)        │ Cristina     │
 │              │  el lazo cruza arriba│ (lavanda)    │
 └──────────────┴──────────────────────┴──────────────┘
```

**Tres niveles de zoom:**

| Nivel | Qué se ve | Cómo se entra | Cómo se sale |
|---|---|---|---|
| **Mundo** (vista alejada) | Las dos botas y el jardín, enteros. Cielo, nubes y lazo | Al abrir la app; atrás o pellizcar desde una bota | — |
| **Posada** | Una bota a pantalla completa con sus cuartos, el recibidor y el tarro | Tocar una bota; deslizar desde el jardín | Atrás o pellizcar, para volver al mundo |
| **Cuarto** | Un cuarto a pantalla completa, para decorar | Tocar un cuarto | Atrás, para volver a la posada |

- **Deslizar** en el nivel Posada pasa a la pantalla vecina: bota → jardín → la otra bota.
- **Animaciones:**
  - acercar o alejar la vista: 350-450 ms, con un muelle suave;
  - deslizar: sigue al dedo y, al soltar, se coloca en la pantalla con un muelle;
  - si el móvil tiene «reducir movimiento», todo pasa a un fundido de 150 ms.
- **La bota de la otra es suya:** se mira, se dejan pegatinas y se ven sus huéspedes, pero no se toca su decoración (como ahora).
- **La pestaña Posada** guarda dónde estabas. Las otras pestañas (Tienda, Huéspedes, Carreras) no cambian.
- **Rendimiento:** el mundo se pinta con un solo Canvas por pantalla y el zoom con `graphicsLayer`. Objetivo: 60 fps en un Samsung de gama media.

### 4.2 Los cuartos con personalidad

Hoy un cuarto tiene un papel y 3 huecos. Propuesta:

| Capa o hueco | Nivel 1 | Nivel 2 (obra) | Nivel 3 (obra) | Cómo se cambia |
|---|---|---|---|---|
| Pared (papel pintado) | 1 | 1 | 1 + friso | Gratis si tienes el papel |
| Suelo (madera, baldosa, moqueta, hierba…) | 1 | 1 | 1 | Obra: 60 monedas y 1 día |
| Ventana con vista (amanecer, huerta, mar, bosque, estrellas) | — | 1 | 1 | Obra: 120 monedas |
| Lámpara de techo | 1 | 1 | 1 | Libre |
| Cama del huésped (5 estilos) | 1 | 1 | 1 | Libre |
| Huecos de suelo | 1 | 2 | 2 | Libre |
| Huecos de pared | 1 | 1 | 2 | Libre |
| Huecos de mesa | 1 | 1 | 2 | Libre |
| Hueco de ventana (cortina o maceta) | — | 1 | 1 | Libre |
| **Total de cosas que decidir** | **6** | **9** | **12** | |

(Hoy son 4: el papel y 3 huecos.)

- **El cuarto ampliado** se ve como un pequeño diorama: pared al fondo, suelo en perspectiva suave, la cama a un lado y la ventana con su vista.
- Se toca **el sitio** (la pared, el suelo, un hueco) y abajo salen solo las piezas que caben ahí, con la cara y el encanto que tendría el cuarto.
- **El cuarto de la posadera** tiene las mismas capas, más el armario. No hay deseos: es su rincón y cuenta para la colección.

### 4.3 La entrada (recibidor) con más vida

- **Se decora:** suelo, pared, el banco, la butaca del de paso y el mostrador. Hay 3 huecos libres para plantas, un perchero, un cuadro…
- **Se mejora:** tabla del apartado 5. Es la «progresión gaming» que pide F10.

---

## 5. Progresión y sumideros nuevos

Referencia: la pareja normal gana **870-1.730 monedas al mes** (unas 43 al día) y gasta casi todo. Los precios están pensados para que cada mejora sea una meta de 1 a 4 semanas.

| Mejora | Precio | Qué da | Requisito |
|---|---|---|---|
| **Tarro 2** (tinaja) | 250 | Guarda 4 días en vez de 3 | — |
| **Tarro 3** (tinaja con lazo) | 600 | Guarda 5 días, y +5 % en las propinas de la noche | Tarro 2 |
| **Butaca 2** (recibidor) | 400 | Caben 2 huéspedes de paso (más ingresos con la posada llena) | 4 habitaciones abiertas |
| **Mostrador** | 350 | La primera noche paga ×2,5 en lugar de ×2 | — |
| **Banco largo** | 200 | 4 sitios en el banco | — |
| Obras de cuarto (GDD) | 200 / 450 | Nivel 2 y 3 (apartado 4.2) | Permisos de los km 38 y 125 |
| Suelo o ventana | 60 / 120 | Cambiar la capa | — |

**Regla:** el multiplicador total de ingresos por mejoras no pasa del **+10 %**. Lo demás amplía lo que se puede hacer.

### 5.1 El jardín del lazo (de las dos)

**v1 (6 de enero): decorar.**
- Una cuadrícula de 12 × 5 casillas entre las dos botas, con el lazo cruzando por arriba.
- Hay 25 piezas de jardín (caminos, flores, setos, farolillos, un banco, una fuente pequeña, un espantapájaros, un buzón…) de 20-150 monedas.
- **Se pagan con la hucha común.** Cualquiera de las dos coloca; el móvil de la otra lo ve aparecer y recibe un aviso cariñoso («Mei ha plantado lavanda junto al camino»).

**v1.1 en adelante: construir.** Son los proyectos del lazo, a varios plazos, con monedas de la hucha y aportes:

| Proyecto | Precio | Qué da | Versión |
|---|---|---|---|
| Farolillos del lazo (GDD) | 600 | Escena de noche y aviso de día de lazo | v1.1 |
| **Laguito** | 1.200 | Cada día un huésped va a pescar y trae un pez: hay 24 especies para el álbum, por temporadas. Alguno es raro (la carpa dorada), por sorpresa | v1.1 |
| **Huerto** | 900 | Se planta y a los 3 días se cosecha. La cosecha cumple los deseos de golosinas (tarta de limón, mermelada) | v1.2 |
| Invernadero | 1.500 | Plantas raras para los deseos de plantas | v1.2 |
| Kiosco de música | 1.000 | Fiesta en el jardín una vez por semana: +1 corazón a todos | v1.3 |
| El barrio de casitas (GDD) | 50-160 cada una | Los de casa viven aquí | v1.3 |
| Mirador | 2.000 | Vista de las dos posadas por la noche; la foto se guarda | v1.4 |

---

## 6. Carreras: la app donde ven sus carreras

**Decisión:** Samsung Health graba y nuestra app enseña todo. El usuario lo pidió así.

### 6.1 Qué podemos leer (Health Connect) y qué pasa Samsung

| Dato | Tipo en Health Connect | ¿Lo pasa Samsung? | Cómo se enseña en la ficha |
|---|---|---|---|
| Fecha, inicio y fin, título | `ExerciseSessionRecord` | Sí | Cabecera: «Martes 12, 19:04 · Carrera» |
| Distancia | `DistanceRecord` | Sí | Grande, con un decimal |
| Tiempo total y en movimiento | Sesión (con segmentos y pausas) | Sí; las pausas, por verificar | «32:10 (29:45 en movimiento)» |
| Ritmo medio y por km | Calculado con distancia y velocidad | La velocidad sí | Ritmo medio y barras por km, con «el más tranquilo» y «el más ágil» |
| Velocidad a lo largo de la carrera | `SpeedRecord` | Sí | Gráfica suave, de un solo color |
| Pulso medio y máximo, gráfica y zonas | `HeartRateRecord` | Sí (con reloj; el del reloj puede llegar con retraso) | Gráfica y tiempo en cada zona, con colores pastel |
| Vueltas o parciales | `ExerciseLap` | Por verificar | Tabla de parciales |
| Ruta | `ExerciseRoute` (permiso aparte) | **No consta** | Trazo sobre papel, sin mapa, si la hay |
| Desnivel | `ElevationGainedRecord` | Por verificar | «Hoy había cuesta: +42 m» |
| Pasos y cadencia | `StepsRecord`, `StepsCadenceRecord` | Los pasos sí (de la actividad); en la sesión, por verificar | Pasos y pasos por minuto |
| Potencia | `PowerRecord` | Sí (si el reloj la da) | Media, solo si existe |
| Calorías | `ActiveCaloriesBurnedRecord` | Sí | **No se enseñan** (decisión del GDD: fuera las calorías). Si se quiere cambiar, se decide aparte |
| Dispositivo y app de origen | Metadatos | Sí | «Galaxy Watch · Samsung Health» |

**Regla de la ficha:** se enseña lo que exista y lo que falte no deja huecos.

### 6.2 Pantallas de Carreras

1. **Lista:** las carreras por semanas, cada una con su distancia, tiempo, ritmo y una minigráfica de pulso, y el animalito que trajo.
2. **Ficha:** todo lo de 6.1, por bloques (resumen, ritmo, pulso, parciales, ruta y «Trajo a…»).
3. **Resumen:**
   - totales de semana, mes y año;
   - gráfica de km por semana (12 semanas);
   - récords en positivo: el más largo, el más rápido en 1 km, 5 km y 10 km, y la semana con más salidas.
4. **De la otra:** lo mismo, con lo que ella comparta («Mis datos», que ya existe). El pulso se añade a los interruptores y por defecto no se comparte.

**Permisos nuevos:** pulso, velocidad, pasos, cadencia, desnivel, potencia y ruta. Cada uno se explica en la pantalla de permisos (que ya existe).

**Por verificar en el Samsung:** ruta, parciales, pausas y desnivel. **Si falta la ruta,** hay dos opciones:
- el SDK de datos de Samsung, que necesita el modo desarrollador en sus móviles;
- el grabador GPS propio en la v1.1.

---

## 7. Contenido y arte en cifras

**Cómo calculo cuántos muebles hacen falta.** Con los huecos del apartado 4.2, una posada llena son **6 cuartos × 9-12 cosas, unas 60 piezas en uso**, más el recibidor y el cuarto de la posadera. Para que haya **elección** en cada hueco hacen falta al menos **3 opciones por tipo de hueco y estilo**. Con 5 estilos y 5 tipos de hueco, eso son unas **75 piezas de estilo**, más las básicas, las capas y el jardín.

| Contenido | Hoy | 6 de enero (v1) | 1 de febrero (v1.1) | Fin de 2027 |
|---|---|---|---|---|
| Muebles | 43 | **110** | 150 | 300 |
| Papeles pintados | 5 | 10 | 15 | 30 |
| Suelos | 0 | **8** | 12 | 24 |
| Ventanas con vista | 0 | 5 | 8 | 16 |
| Camas | 0 | 5 | 8 | 15 |
| Piezas de jardín | 0 | **25** | 50 | 120 |
| Edificios del jardín | 0 | 0 | 2 (farolillos y lago) | 7 |
| Ropa dibujada | 9 (6 de la v1) | 9 | 20 | 60 |
| Especies de huésped (dibujadas) | 4 y Melchora | 6 | 9 | 16 |
| Peces | — | — | 24 | 48 |

**Arte más rico (F12).** Lo que cambia en cada pieza:
- **Cuartos:**
  - fondo con perspectiva suave;
  - zócalo y marco de puerta;
  - sombra plana bajo cada mueble;
  - luz de la lámpara (un halo cálido de noche);
  - vista de la ventana según la hora del día (mañana, tarde, noche).
- **Muebles:**
  - 2 tonos de relleno (color y sombra plana) en vez de 1;
  - un detalle de textura (veta, cuadros, puntadas);
  - un tamaño grande para el cuarto ampliado y otro de sello para las listas.
- **El mundo:**
  - cielo según la hora;
  - el lazo con nudos;
  - la hierba y el jardín con bordes dibujados.
- **Coste aproximado** (dibujo en código):
  - un mueble nuevo con 2 tonos: unos 10-15 min;
  - un cuarto con todas sus capas: 1 día;
  - el mundo con el zoom: 2-3 días.
  - Con esto, **110 muebles para el 6 de enero son factibles** si se reparten en 4-5 tandas.

**Dibujos que ya existen y hay que retocar:** el botijo (parece una tetera), la caracola (parece una ensaimada), las postales del álbum (hoy son una lista) y la postal de Melchora.

---

## 8. Plan por fases

Hay **20 días** hasta el 6 de enero. Cada fase se cierra como hasta ahora: build, prueba en el emulador y crítica apuntada en `PLAN-DESARROLLO.md`.

### Fase A · 17-21 dic: lo que más cambia la experiencia
| # | Tarea | Días |
|---|---|---|
| A1 | Simulación: huecos con tipo, deseos nuevos y encanto; ajustar los números al apartado 3 | 1 |
| A2 | Motor: huecos con tipo, capas (pared, suelo, ventana, techo, cama), encanto y deseos de cuarto y de ambiente, con sus tests | 1,5 |
| A3 | **El mundo:** bota · jardín · bota, los 3 niveles de zoom y deslizar | 2 |
| A4 | El cuarto ampliado con capas (rehacer la pantalla de decorar) | 1 |

**Estado de la fase A (17 dic, noche):** A1-A4 hechas y probadas en el emulador. Lo que se construyó, donde cambia este documento:
- **Huecos:** a nivel 1 son 6 (techo, pared, ventana, mesa, cama y suelo) más 3 capas (papel, suelo, vista). La ventana va desde el nivel 1. A partir del nivel 2, 2 huecos de suelo y 2 de pared; a partir del nivel 3, 2 de mesa y 2 de ventana.
- **Encantado** pide un encanto de **50** (no 60). El encanto suma 10 por cada capa, +10 de lámpara, +10 de cama, hasta 30 por huecos llenos y hasta 20 por coherencia de estilo.
- **La obra** solo se paga al *cambiar* un suelo (60) o una vista (120); la primera es gratis. La pared sigue siendo gratis.
- **Vista básica:** «Ventana a los tejados», 60 monedas.
- **Números medidos** (BalanceTest, 16 parejas): 162 deseos al año, 46 % con el almacén ✅, 2 % de días con 800 monedas o más ✅, encanto medio de junio 74, **encantados en junio 15 % ❌**. Se ajusta en la fase E, al final.

### Fase B · 22-28 dic: carreras y las dos juntas
| # | Tarea | Días |
|---|---|---|
| B1 | **Carreras:** permisos nuevos, ficha completa, resumen con gráficas y récords | 2 |
| B2 | **Firebase:** Auth, la posada de la otra real, pegatinas, jardín compartido y avisos. **Necesita que crees el proyecto antes del 22** | 3 |
| B3 | Prueba en un Samsung real (Health Connect y ficha de carrera) | 0,5 |

### Fase C · 29 dic - 3 ene: contenido y arte
| # | Tarea | Días |
|---|---|---|
| C1 | Arte de los cuartos: perspectiva, capas, luz y ventana con hora | 1,5 |
| C2 | De 43 a 110 muebles (en tandas), 8 suelos, 10 papeles, 5 ventanas y 5 camas | 2,5 |
| C3 | El jardín: 25 piezas y la decoración compartida. **Estudiar piezas que den dinero poco a poco** (decisión de David, 17 dic) | 1 |
| C4 | Mejoras de tarro, butaca, mostrador y banco; el recibidor decorable | 1 |
| C5 | **La posada evoluciona** (decisión de David, 17 dic): la bota cambia de aspecto por etapas y cada etapa puede subir lo que se gana. La estética manda: cada etapa tiene que verse | 1 |

### Fase E · antes de la entrega: el balance, con todo ya hecho
**Decisión de David (17 dic):** el balance se hace al final, cuando existan todas las piezas que dan o gastan dinero: el jardín, las mejoras y la evolución de la posada. Hacerlo antes obliga a repetirlo.

| # | Tarea | Días |
|---|---|---|
| E0 | **Estudio de otros juegos** de decoración y evolución: cómo reparten el dinero pasivo, las mejoras, los multiplicadores y el ritmo. Va en `diseno-juego/estudio-economia.md`, y se encarga ya para que sirva también a C3-C5 | (en paralelo) |
| E1 | Balance con todo: simulación y `BalanceTest` con el jardín, las mejoras y la evolución. Objetivos del apartado 3 (encantados en junio 55-65 %; hoy, 15 %, frenados por el dinero) | 1 |

### Fase D · 4-6 ene: entrega
| # | Tarea | Días |
|---|---|---|
| D1 | Pulido con impeccable, auditoría de accesibilidad y textos | 1 |
| D2 | La carta de David, el APK firmado, los dos móviles pareados y la instalación | 1 |

**Si aprieta el tiempo, se recorta en este orden:** C4 (mejoras) → ventanas y camas de C2 → bajar a 90 muebles → el recibidor decorable. **No se recorta:** el mundo con zoom, la ficha de carrera, Firebase y los cuartos con capas.

### v1.1 · 1 de febrero
- Edificios del jardín (farolillos y laguito con pesca).
- 150 muebles.
- Lo del GDD que ya estaba previsto: los de casa y sus casitas, obras, Tula, el viajero y el resumen del domingo.
- El grabador GPS solo si Samsung no pasa la ruta.

---

## 9. Pendientes (to-do)

### Lo que necesito de David
- [ ] **Firebase** (antes del 22 de diciembre):
  1. crear el proyecto en console.firebase.google.com, en el plan gratuito Spark;
  2. añadir una app Android con el paquete `es.rmagos.dosposadas`;
  3. activar el inicio de sesión con Google y Firestore;
  4. dejar `google-services.json` en `app-carreras/app/`.
- [ ] **Probar en un Samsung real:** instalar el APK, dar permisos, correr 1 km con Samsung Health y abrir la app. Comprobar en Samsung Health → Ajustes → Health Connect que la sincronización está activa.
- [ ] **La carta de bienvenida:** ¿una para las dos o una para cada una? El texto va en `ui/Onboarding.kt` (`DEDICATORIA_PROVISIONAL`).
- [ ] **Los cumpleaños** de Mei y Cristina (GDD 16.5).
- [ ] **Decidir** las preguntas del apartado 10.

### Técnico y de diseño (mío)
- [ ] Simulación y motor con el nuevo bucle (A1-A2).
- [ ] El mundo con zoom y deslizar (A3).
- [ ] Cuartos con capas y huecos con tipo (A4, C1).
- [ ] Ficha de carrera completa, resumen, récords y permisos nuevos (B1).
- [ ] Firebase: Auth, posadas, pegatinas, jardín y avisos sociales (B2).
- [ ] Jardín v1 con 25 piezas (C3).
- [ ] Mejoras de tarro, butaca, mostrador y banco, y el recibidor decorable (C4).
- [ ] 110 muebles, 8 suelos, 10 papeles, 5 ventanas y 5 camas (C2).
- [ ] Retocar el botijo y la caracola; dibujar las postales y la de Melchora.
- [ ] La ruta en el resumen de la carrera (si hay ruta).
- [ ] La ropa en la tarjeta de cada carrera y en las escenas de lazo (con Firebase).
- [ ] Decidir `GameConfig.SOLO_ARTE_V1` (propuesta: sí).
- [ ] Actualizar el GDD con lo que se decida aquí.
- [ ] Pulido final, accesibilidad, APK firmado y entrega (D1-D2).
- [ ] Quitar el panel de pruebas y el muestrario de la versión de entrega.

### Para la v1.1 (1 de febrero)
- [ ] Laguito con pesca (24 peces) y farolillos del lazo.
- [ ] Los de casa, sus casitas, Tula, el viajero y el resumen del domingo (GDD).
- [ ] Los 3 conjuntos con nombre del armario, y la ropa de cuerpo y espalda.
- [ ] El grabador GPS, si Samsung no pasa la ruta.

---

## 10. Preguntas para David (con mi recomendación)

| # | Pregunta | Mi recomendación |
|---|---|---|
| P1 | ¿Geografía fija (Mei siempre a la izquierda) o cada una se ve a la izquierda? | **Fija.** El jardín compartido es el mismo en los dos móviles. |
| P2 | ¿El jardín se paga solo con la hucha común, o cada una puede poner monedas suyas? | **Hucha más aportes voluntarios.** La hucha se llena sola y aportar es un gesto bonito («Cristina ha echado 50 a la hucha»). |
| P3 | ¿Cambiar el suelo o la ventana cuesta obra (monedas y 1 día)? | **Sí.** Es tu idea de «no se puede cambiar» en versión amable. |
| P4 | ¿Las calorías siguen ocultas en la ficha de carrera? | **Sí** (fue petición de Cristina). Si alguna las quiere, un interruptor apagado por defecto. |
| P5 | ¿El pulso se comparte con la otra por defecto? | **No.** Interruptor apagado por defecto. |
| P6 | ¿Laguito y pesca en la v1.1 o hay que intentar el 6 de enero? | **v1.1.** El 6 de enero mejor un jardín bonito y estable. El lago es la gran novedad de febrero, un segundo regalo. |
| P7 | Si Samsung no pasa la ruta: ¿SDK de Samsung (modo desarrollador en sus móviles) o grabador propio? | **Grabador propio en la v1.1.** El modo desarrollador en el móvil de un regalo es frágil. |

---

Fuentes de los datos de Samsung y Health Connect:
- [Accessing Samsung Health Data through Health Connect (Samsung Developers)](https://developer.samsung.com/health/blog/en/accessing-samsung-health-data-through-health-connect)
- [Health Connect FAQ to Access Samsung Health Data](https://developer.samsung.com/health/health-connect-faq.html)
- [Health Connect data types (Android Developers)](https://developer.android.com/health-and-fitness/health-connect/data-types)
