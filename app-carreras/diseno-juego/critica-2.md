# Crítica 2 · «Las dos posadas»

Revisión del `GDD.md` (versión 2, 17 de diciembre) y de `simulacion.py` v2. La escribe la crítica de juego; el GDD no se ha tocado.

## Veredicto

**El diseño ya es divertido sobre el papel, y lo grave de la crítica 1 está resuelto en cinco de seis puntos.** La puerta ya no se atasca, el deseo es una decisión, la regla del usuario se ve en la cara, Tula funciona y los contadores caben en 3 minutos. Las defensas de la diseñadora convencen, todas.

Quedan dos problemas nuevos que han salido con los cambios, y el de siempre:
1. **La lista de espera no funciona.** Promete «vuelve para quedarse» y en la pareja normal cumple 0,1 veces al año.
2. **La economía depende de que la jugadora diga «sí» a las mudanzas.** Si se encariña con sus huéspedes, que es justo lo que pidió el usuario, la posada se queda callada.
3. **El alcance de la v1 sigue sin caber.** Hoy, 17 de diciembre, no hay ni una línea de Kotlin, el estilo aún no está elegido y la v1 pide unas 22 pantallas y hojas y unas 90 piezas de arte.

**Listo para programar el motor y el esqueleto desde ya. Las pantallas y el arte, cuando se cierren los 4 puntos P1 (sección 5)**, que son de horas, no de días.

---

## 1. Cómo lo he probado

He ejecutado la simulación de nuevo: la estándar, `--solo-v1`, `--politica austera` y `--estres`. También `respuesta-1-pruebas.py primer_dia`. Las cifras cuadran con el GDD dentro del ruido, salvo lo que digo en S12. Las pruebas nuevas están en `critica-2-pruebas.py`: 20 semillas y `PYTHONHASHSEED=0`, sin modificar la simulación.

| Prueba | Modo | Resultado clave |
|---|---|---|
| ¿Da lo mismo dos veces? | `azar` | **No.** Con la misma orden y otra `PYTHONHASHSEED`, los encantados de junio de la normal salen 94 %, 80 % y 71 %. El GDD publica 65 % en marzo y más del 90 % en junio: son una tirada, no un dato (S12). |
| Lista de espera de 3 y de 5 | `lista` | Vuelven de la lista **0,1 al año** en la normal y **0,0 en la animada**, con 3 puestos o con 5. Solo funciona para la floja con pareja animada (2,8). Se van con postal 24 (normal) y 57 (animada). Con 5 puestos, 2 menos al año. |
| Desbordamiento directo (sin lista) | `lista` | Cuando alguien llega sin cuarto, la otra posada tiene uno libre 0,5 veces al año (normal) y 2,4 (asimétrica). Para la floja de la asimétrica, el mismo beneficio que la lista, sin cola. |
| `UMBRAL_ENCANTADO` 10, 11 y 12 | `umbral` | Con 11: encantados de la normal en marzo y junio, del 82 y 97 % al 32 y 82 %. La animada, del 88 y 95 % al 67 y 92 %. **Los ingresos, iguales** (±0,5 %). La floja casi no lo nota: ya rondaba el 10-25 %. |
| Jugadora que se encariña (acepta la mudanza con p = 0,4 o 0,15; la simulación usa 0,75) | `humana` | Normal con p = 0,15: **ingresos −44 %** (de 13.959 a 7.844 al año), **deseos de 166 a 53** y encantados de junio del 97 al 20 %. Se van con postal 65 al año: casi cada salida acaba en «gracias, adiós». |
| Los de casa siguen pidiendo (caprichos cada 10 días, propina 10, sin amistad) | `caprichos` | Con p = 0,15 los deseos vuelven a 202 al año y los ingresos suben un 18 %. Con p = 0,75, +7 % de ingresos y el mismo saldo: los sumideros lo absorben. |
| La v1 sola (6 a 31 de enero) | `v1` | **Floja: en 11 de 30 partidas no sale ni una vez**: 2 días con estreno y 3,3 deseos en 26 días. Normal: 4,6 salidas, 3,8 habitaciones, 9,7 deseos y 6 días con estreno: muy bien. Animada: 6,3 huéspedes de paso que no caben y no pueden volver (en la v1 no hay mudanzas). |

---

## 2. ¿Resolvió bien lo grave?

| | Estado | Comentario |
|---|---|---|
| **G1** · Alcance | **A medias** | Los sistemas han bajado mucho, pero el recuento real es de ~90 piezas, no 60 (sección 4), y no existe código. Lo que queda está en la sección 4. |
| **G2** · Puerta atascada | **Resuelto** | La primera salida siempre acaba en «elige su cuarto». Ya no hay esperas muertas. Pero la lista de espera es un nuevo estado muerto, más escondido (N1). |
| **G3** · Desahucios pagados | **Resuelto en la forma** | Sin monedas, se ofrecen ellos y el barrio es un sitio. **El fondo sigue ahí**: el motor del dinero y de los deseos es mudar a alguien (N2). |
| **G4** · El deseo es pagar | **Resuelto** | La decisión existe: en la normal, 110 deseos al año se cumplen con algo del almacén y 19 pagando la pieza de su estilo. El suelo de «contento» hace literal la regla del usuario. |
| **G5** · Contadores | **Resuelto** | Dos medidores, tres hojitas, tres momentos y el resumen del domingo. Es lo mejor de la v2. |
| **G6** · Tula | **Resuelto** | Aparece en 35 de 40 vueltas, cada vez, y en agosto para las dos. |

## 3. ¿Convencen sus defensas?

Todas convencen:
- **Las 6 habitaciones en la v1.** Los cuartos son genéricos y la zapatilla se dibuja con sus 6 huecos de todos modos. Nadie llega a la H6 antes de febrero (70 km), así que no cuesta nada. **Sí.**
- **6 prendas.** Sí.
- **+8 de amistad en vez de un corazón.** Bien razonado: un corazón aceleraría la rotación. **Sí.**
- **Que la rotación se quede.** Sí, porque sin ella la posada se vacía (crítica 1). La condición es que la economía no dependa de que se acepte (N2).
- **Sin huésped de bienvenida por la importación.** Sí. Pero entonces importar ya solo deja una página del álbum: sale de la v1 (sección 4).
- **La visita del ilustre en el sillón de la posadera.** Sí.
- **La H5 a 32 km.** Sí. Además ayuda a la v1: la normal tiene 3,8 cuartos a final de enero.

---

## 4. Problemas nuevos

### N1. La lista de espera es una promesa que no se cumple (grave)
- **Qué pasa.** Con la posada llena, un cuarto solo se libera cuando alguien estrena casita, y eso solo ocurre cuando llega un nuevo de paso, que se queda ese cuarto. La lista no avanza nunca. Se llena con los 3 primeros de paso de enero y se queda así todo el año.
  - La pareja normal recupera 0,1 huéspedes al año de la lista; la animada, 0. Con 5 puestos, igual.
  - Mientras tanto, el álbum dice «2 viajeros quieren volver» durante 11 meses.
- **Encima cuesta código:** es la única estructura de la v1 que exige transacción sobre `pairs/main` y la vuelta por el buzón.
- **Propuesta:**
  - **Se quita la lista.** El de paso se va a la mañana siguiente con su postal y queda en el álbum como visitante (eso ya existe).
  - **Desbordamiento directo, desde la v1.1:** si al llegar no hay cuarto en tu posada pero sí en la de la otra, pasa la noche de paso en la tuya y por la mañana se muda a la suya («venía hacia aquí»). Da 2,4 huéspedes al año a la floja de la pareja asimétrica, casi lo mismo que la lista, sin cola ni promesas.
  - Los dos ilustres del mismo día: basta con **un hueco de «ilustre pendiente»** por pareja.

### N2. La economía da por hecho que la jugadora dirá «sí» a las mudanzas (importante)
- **Qué pasa.** La simulación acepta 3 de cada 4 ofertas de casita. Una persona que quiere a sus huéspedes, que es la fantasía del usuario («los animalitos se quedan»), dirá «todavía no» mucho más.
  - Con p = 0,15, la posada se llena de veteranos que **ya no piden nada** y pagan 2 al día.
  - Los deseos bajan de 166 a 53 al año y los ingresos, un 44 %.
  - El verbo principal del juego desaparece justo para quien más se encariña.
  - No es un castigo, pero es un **incentivo escondido para mudar**, y eso es lo contrario de lo que pide G3.
- **Propuesta (v1.1, que es cuando llegan los de casa): caprichos de casa.**
  - Los de casa siguen pidiendo, más despacio: **un deseo cada 10 días**, sin amistad, con **propina 10** y su foto en el álbum.
  - Probado: con p = 0,15, los deseos suben a 202 al año y los ingresos, un 18 %. Con p = 0,75, +7 % de ingresos y el mismo saldo.
  - Así, decir «todavía no» sale casi gratis y la posada nunca se queda en silencio.
  - Claves: `CAPRICHO_ESPERA = 10` y `CAPRICHO_PROPINA = 10`. Si en febrero se ve que hay demasiados bocadillos, `CAPRICHO_ESPERA = 14`.

### N3. El azar no es determinista, ni en la simulación ni (si no se dice) en la app (importante)
- **S12, simulación.** `nuevo_deseo`, `cumplir_abierto` y otros recorren `set` de cadenas (`self.catalogo`), cuyo orden cambia con `PYTHONHASHSEED`. Por eso dos ejecuciones iguales dan resultados distintos, y las salidas guardadas no se pueden reproducir.
  - **Arreglo:** `sorted(...)` en cada recorrido de `set` que acabe en `rng.choice`, o fijar `PYTHONHASHSEED` en el script.
  - Además, publicar los encantados como rango, no como cifra: el ruido entre tiradas es de ±10-15 puntos.
- **El mismo fallo amenaza a la app.** El GDD (2.4) quiere que Cristina calcule los deseos de Mei con `hash(guestId, n)`. Eso solo da lo mismo si:
  - las dos ordenan el catálogo igual (por `id`);
  - las dos tienen **la misma versión de contenido**. El 1 de febrero, una tendrá la v1.1 y la otra no, durante horas o días.
- **Propuesta:**
  - **Solo la dueña calcula y escribe su posada.** La otra lee lo escrito y nunca recalcula.
  - «Regalar un deseo» (v1.1) solo vale para deseos ya escritos.
  - Todo sorteo, sobre listas ordenadas por `id`.
  - Simplifica también el código: un solo camino de escritura.

### N4. Pasado el segundo mes, «elige su cuarto» casi desaparece (aceptable, con un ajuste)
Pasado el día 60, el 97 % de las llegadas de la normal son de paso. De cada 3:
- 2 acaban en «¿Quién estrena casa?», que enseña la cara del nuevo en cada cuarto. Es una decisión igual de buena: está bien.
- 1 acaba en el deseo rápido, que el 92 % de las veces se resuelve con un toque en el almacén. Es un trámite, pero amable y de un toque: vale.

**Ajuste:** la pista de estilo del de paso («algo para leer, de bosque»: 20 con la categoría y 30 si además es de su estilo) **desde la v1.1**, no desde abril. Así hay una sola regla y no una regla con fecha.

### N5. El inventario de arte de la v1 no cuadra con los sistemas de la v1 (menor, pero bloquea el recuento)
Los sistemas de la v1 piden arte que la tabla 12.1 deja fuera o pone en la v1.1:
- **Papel de carta**: las cartas de 3 ♥ están en la v1.
- **Recuerdo de especie**: sale con el primer 3 ♥ de cada especie, y la normal llega en enero.
- **Alfombra de Oriente**: Melchora llega a 3 ♥ hacia el día 10-15.
- **Pegatinas**: «dejar pegatinas» está en la v1, pero las 12 están en la v1.1.
- **5 iconos de categoría** para los bocadillos abiertos y **3 pegatinas de estilo** para las maletas.
- **Carta de la dedicatoria.**

Hay que dibujarlo o mover el sistema; la tabla de la sección 4 ya lo resuelve.

---

## 5. El alcance de la v1, a fondo

### 5.1 La situación real
- Hoy, 17 de diciembre:
  - no hay proyecto Android;
  - la fase 1 de `PLAN.md` (esqueleto, del 15 al 21) no ha empezado;
  - las 4 estéticas (`mockups/estetica/`) siguen sin elegir.
- **Días útiles hasta el 5 de enero: 19**, con el Wrapped en paralelo del 22 al 2 y con Nochebuena, Navidad y Nochevieja dentro.
- La estimación de la v1 tal como está en el GDD, en días de trabajo efectivo:

| Bloque | Días |
|---|---|
| Esqueleto, Auth con Google, reglas de Firestore y pareja ya creada | 1 |
| Health Connect: lectura, worker de 15 min, duplicados, topes y aviso de la otra (**el mayor riesgo: probar en un Samsung real cuanto antes**) | 2 |
| Motor del juego en Kotlin puro: noche perezosa, llegadas, de paso, deseos, hojitas, cordones, tienda, almacén y ropa, con tests de paridad contra `simulacion.py` | 3 |
| Sincronización: transacciones, buzón y lectura de la posada de la otra | 1,5 |
| Pantalla de la posada (Canvas, zapatilla, cuartos, bocadillos y animaciones) | 3 |
| Decorar arrastrando con la cara en vivo | 2 |
| Hojas (ficha, elegir cuarto, deseos, de paso y página) | 1,5 |
| Tienda, almacén y armario | 1,5 |
| Secuencia tras correr | 1 |
| Álbum | 1 |
| Carreras: lista, detalle, histórico e interruptores | 2 |
| Onboarding y avisos | 1,5 |
| Arte: ~90 piezas, más la zapatilla y las posaderas, que son las caras | 5-6 |
| Prueba real con dos móviles y el APK | 1,5 |
| **Total** | **~28 días** frente a 19 |

**No es realista tal cual.** Con los recortes de 5.4 se queda en unos 17-18 días, justo, con 1-2 de margen.

### 5.2 Pantallas de la v1 (lista exacta, después de los recortes)

| # | Pantalla u hoja | Contenido |
|---|---|---|
| 1 | Dedicatoria | Carta que se abre y «Abrir la posada» |
| 2 | Entrar | Google, un toque |
| 3 | Tu posadera | Especie (2), pelaje (5), marca (3), nombre, frase y estilo favorito (3 tarjetas, con el papel de cada estilo) |
| 4 | Permisos | Health Connect guiado, avisos y batería: 3 pasos en una pantalla con pasos |
| 5 | **La posada** | Monedas, tus cordones («3,2 km para abrir otra habitación»), tu zapatilla grande, la silueta de la otra con el lazo, recibidor con banco, butaca y tarro, bocadillos, último aviso, Salir a correr (abre Samsung Health o explica) y barra de 4 pestañas |
| 6 | Hoja: ficha del huésped | Cara, corazones, 3 hojitas, gusto («???» hasta los 2 ♥), de qué carrera viene y su deseo |
| 7 | Hoja: elige su cuarto | Los cuartos libres se iluminan con la cara que pondría en cada uno |
| 8 | Hoja: deseo concreto | «Colocar» (del almacén o comprando) |
| 9 | Hoja: deseo abierto | Lo del almacén y lo de la tienda, con la cara de cada opción |
| 10 | Hoja: huésped de paso | Deseo rápido: prestar del almacén o comprar; despedida con postal |
| 11 | El cuarto ampliado (decorar) | 3 huecos con tiza, papel, catálogo y almacén abajo; **tocar un hueco y tocar un mueble** (sin arrastrar) con «pasaría a contento» en vivo |
| 12 | Tus cordones | Lista de ojales con el siguiente premio destacado; hoja «elige página» (3 estilos) |
| 13 | Tras correr | Ritual (3-4 s) → la llegada (rastro y llamada; cae la tabla si se abre un cuarto) → los cordones |
| 14 | Tienda | Muebles por páginas y ropa; el almacén como pestaña de la misma pantalla |
| 15 | Armario | Cabeza y cuello, con vista previa (si aprieta, se viste desde la tienda) |
| 16 | La posada de la otra | El mismo dibujo en solo lectura, con «dejar pegatina» (4) |
| 17 | Huéspedes (álbum) | Quién vive aquí (las dos posadas), especies (4 más los ilustres en silueta), visitantes de paso con su postal, cartas |
| 18 | Carta o postal | Visor a pantalla completa |
| 19 | Carreras | Lista y totales de semana, mes y año; «Juntas este año» |
| 20 | Detalle de carrera | Distancia, tiempo, ritmo (apagado por defecto) y «trajo a…». **Parciales, tramos y ruta, solo si Samsung los escribe en Health Connect** (sin GPS propio, lo normal es que no) |
| 21 | Ajustes | Mis datos («lo veo yo» y «lo ve la otra»), avisos y cuenta |
| 22 | Carta de bienvenida | Tras 7 días sin abrir: una hoja |

### 5.3 Arte de la v1 (lista exacta)

| Grupo | Piezas | N.º |
|---|---|---|
| Posaderas | Cuerpo de judía en 3 poses (de pie, brazos arriba para saludar y celebrar, agachada para recoger); 2 cabezas (gata y ardilla); 2 colas; 3 marcas en capa. Pelajes en código | 10 |
| Comunes | Erizo, liebre, ratón y rana en 2 poses (sentado, que vale para banco, butaca y cama, y de pie con maleta); 3 caras en capa (la rana, con las suyas: +3); maleta (1, teñida por estilo) y 3 pegatinas de estilo | 18 |
| Melchora | 2 poses y corona | 3 |
| Muebles | 6 básicos, 3 × (2 muebles + papel), roscón, alfombra de Oriente y la cama (plantilla teñida) | 18 |
| Ropa | Bufanda de cordón, diadema de flor, gorro de lana, corona de Reyes, sombrero de paja y pañuelo de lunares (ancladas a la cabeza: un dibujo por prenda) | 6 |
| Habitación | Suelo, pared, ventana de nivel 1, tablones de obra y estantería de la posadera | 5 |
| Escenario | Zapatilla en corte (la pieza más cara), silueta pequeña (derivada), lazo, mostrador, banco, butaca y tarro (3 estados) | 9 |
| Interfaz | Bocadillo, 5 iconos de categoría, candadito, hojita (3 estados), corazón, moneda, 4 iconos de pestaña, zapatilla del botón, marco de postal, papel de carta y 4 pegatinas | 21 |
| **Total** | | **~90** |

- Salen de aquí, frente a la tabla 12.1, Gaspara y la pose de dormir.
- Entran el papel de carta, la alfombra de Oriente, las pegatinas, los iconos de categoría y las marcas de estilo.
- **Recuerdo de especie:** en la v1 se apunta en silencio y se entrega en la v1.1. Si no, son 5 dibujos más.
- **No se puede empezar ninguna pieza hasta elegir el estilo.** Es el primer bloqueo de verdad.

### 5.4 Recortes que propongo (de mayor a menor ahorro)
1. **El GPS propio, a la v1.1** (ya estaba primero en la lista). Hay que asumir que la pestaña Carreras de la v1 será «distancia, tiempo, ritmo e histórico», y decírselo a Cristina.
2. **Decorar tocando en vez de arrastrando.** Es la misma decisión, con la misma cara en vivo, y ahorra un día y medio de gestos y estados raros.
3. **La lista de espera, fuera** (N1). Ahorra transacciones y casos límite.
4. **El deseo bloqueado y la reserva de ojal, a la v1.1.** En la v1, el 3.º deseo es siempre algo desbloqueado de su estilo. Son tres reglas y un estado (`reservaEstilo`) para un caso que en enero casi no sale.
5. **Importar carreras de diciembre, a la v1.1.** Ya no da km ni huésped: solo una página del álbum.
6. **Gaspara, fuera.** El primer huésped de Cristina es un común con una **coronita de papel** (una pieza de ropa de huésped), y Melchora le deja el roscón por el buzón el día 7: «Melchora ha pasado por aquí».
7. **La notita, a la v1.1.** En la v1, solo las pegatinas.
8. **Poses:** 3 en las posaderas y 2 en los comunes, y la animación en código (balanceo, saltito y parpadeo).

**No se recorta nunca** (como dice el GDD): la llegada con «elige su cuarto», el de paso, los deseos con la regla «si lo tiene, está contento», el tarro, las caras, los interruptores y la dedicatoria.

### 5.5 Calendario que sí cabe
| Días | Qué |
|---|---|
| 17-18 dic | Elegir estilo. GDD v3 con los P1. Escribir **«La v1 en una página»** (las reglas solo de la v1, sin lo de versiones futuras). |
| 18-20 dic | Esqueleto, Auth, Firestore y **Health Connect probado en un Samsung**. |
| 19-23 dic | Motor en Kotlin puro y tests de paridad: mismas semillas y mismas cifras que `simulacion.py` en los 26 primeros días. |
| 21-30 dic | Pantallas 5 a 16 y arte en paralelo (primero la zapatilla, las posaderas y las 4 especies). |
| 29 dic-2 ene | Tras correr, onboarding, Carreras, álbum y avisos. |
| 3-5 ene | Dos móviles, carreras reales, APK y entrega. |

---

## 6. Lo que queda pendiente (corto y priorizado)

**P1 · Antes de dibujar o maquetar (bloquea; son horas):**
1. **Elegir el estilo** (uno de los 4 mockups) y fijar el inventario de arte de 5.3.
2. **Aplicar los recortes de 5.4** y escribir «La v1 en una página»: el GDD tiene 1.250 líneas y mezcla 5 versiones, y quien programe necesita solo las reglas del 6 de enero.
3. **Quitar la lista de espera** (N1): el de paso se va con su postal. El desbordamiento directo, en la v1.1.
4. **Determinismo** (N3): solo la dueña calcula y escribe su posada; sorteos sobre listas ordenadas por `id`; arreglar S12 en la simulación y volver a guardar las salidas.

**P2 · Antes de la v1.1 (1 de febrero):**

5. **Caprichos de casa** (N2): un deseo cada 10 días, propina 10 y sin amistad.
6. **`UMBRAL_ENCANTADO = 11`**: el puzle dura hasta la primavera y los ingresos no cambian.
7. **La pista de estilo del de paso** (20 o 30) desde la v1.1 (N4).

**P3 · Vigilar con ellas:**

8. **La floja en enero.** En 11 de 30 partidas no sale ni una vez antes del 1 de febrero, y su enero son un huésped, el tarro y la ropa. Si sobra un día, el **viajero mínimo** de los domingos (postal y un mueble) es lo que más le da.
9. **El barrio en la v1.3** llega a tiempo para la animada (con temporadas, 3,7 días al año sin nada útil). Pero es el colchón si se retrasa una actualización de temporada, así que el barrio no puede pasar del verano.

## 7. Respuestas a las decisiones abiertas (sección 16)
1. **Rotación:** dejarla sin tope. El tope es el «todavía no» de la jugadora, que con los caprichos de casa ya no sale caro. Un tope de 14 días solo convertiría más llegadas en «se va con postal».
2. **Umbral 11:** sí (probado arriba).
3. **De paso, ¿decisión o trámite?** Es un trámite amable, y está bien así. Con la pista de estilo desde la v1.1, hay una pequeña decisión.
4. **40 % con cuarto en el acto los primeros 60 días:** basta. No hay que acelerar la amistad: la normal estrena 3,8 cuartos en enero.
5. **¿Lista de 5?** No: la lista, fuera (N1).
6. **¿El barrio llega a tiempo?** Sí, con la condición de P3.9.

## 8. Fallos de la simulación (nuevos)
| # | Dónde | Fallo | Efecto |
|---|---|---|---|
| S12 | `nuevo_deseo`, `cumplir_abierto`, `atender_de_paso` y `comprar` | Recorren `set` de cadenas antes de `rng.choice` o de elegir: el resultado depende de `PYTHONHASHSEED` | Las salidas guardadas no se reproducen; los encantados varían ±10-15 puntos entre ejecuciones |
| S13 | Día 0 | El primer deseo de Melchora se cumple en el 60 % de las partidas, cuando en el onboarding se cumple siempre | Menor: el primer día sale algo más pobre de lo que será |
| S14 | `PROB_ACEPTAR_MUDANZA = 0,75` | Es la variable que más mueve la economía (−44 % con 0,15) y está fijada en el comportamiento más favorable | Añadir `--encariñada` (p = 0,2) a la salida estándar |
