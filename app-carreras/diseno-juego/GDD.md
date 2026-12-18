# Las dos posadas · Documento de diseño de juego (GDD)

**Versión 3, final** · 17 de diciembre de 2026 · diseñadora principal, revisada tras la crítica 1 (`critica-1.md`, respuesta en la **sección 17**) y la crítica 2 (`critica-2.md`, respuesta en la **sección 18**). Simulación v3 ejecutada con 30 partidas por escenario; el plan para programar la v1 está en la **sección 19**.

Este documento manda sobre el concepto de mundo y mapa de `PRODUCT.md`. Todos los números viven en un único `GameConfig` (sección 4.9) y están comprobados con `simulacion.py` (sección 15). Si un número de este documento no coincide con el del script, **manda el script**: es el que se ha ejecutado. Desde la v3 la simulación da siempre la misma salida con la misma orden.

---

## Resumen ejecutivo

**La fantasía.** Mei y Cristina regentan dos posadas para animalitos viajeros, cada una dentro de una zapatilla de lona (menta la de Mei, lavanda la de Cristina) y unidas por un lazo. Ellas son las posaderas: dos bichitos que cada una crea al empezar. **Cada vez que una sale a correr, un animalito sigue su rastro hasta la puerta con su maleta.** Se queda, pide cosas en un bocadillo y, si su cuarto tiene lo que pidió, se pone contento, echa corazones y deja más propina.

**El bucle.** Sales a correr → llega un huésped y tus cordones avanzan → le eliges cuarto y le cumples deseos → deja monedas → compras muebles, ropa y obras → se encariña hasta ser «de casa» → cuando llega alguien que no cabe, se ofrece a mudarse a una casita del lazo y deja su cuarto al nuevo.

**Las 10 reglas del juego**
1. **Cada salida de 1 km (o 10 minutos) trae a alguien, siempre.** Como mucho 2 al día. Lo que varía es *quién*, nunca *si*.
2. **Correr abre la posada; los huéspedes pagan.** Los km llenan **tus cordones** (tus km más el 25 % de los de la otra). Tu primera salida abre la 2.ª habitación; las demás se abren a los 6, 14, 32 y 70 km. Por el camino: páginas de muebles, ropa y permisos de obra. **Correr no da monedas.**
3. **Techo de 6 habitaciones de huéspedes por posada.** Después, cada habitación se mejora a nivel 2 y 3 (200 y 450 monedas), con el permiso que dan los km (38 y 125).
4. **Deseos en bocadillo.** Cumplirlo: +25 monedas y lluvia de corazones. Si el deseo es «abierto» («algo para leer… si es de bosque, mejor») y le das una pieza de su estilo: +40.
5. **Tres caras y tres tarifas por noche: a gusto 6, contento 8 y encantado 11 monedas.** **Si su cuarto tiene lo que pidió, como mínimo está contento.** Nunca hay caras tristes.
6. **Si no hay cuarto, es huésped de paso:** una noche en el recibidor con un deseo rápido, y se despide con 8, 20 o 30 monedas y una postal. Si la posada de la otra tiene cuarto libre, por la mañana se muda allí («venía hacia aquí»).
7. **Los animalitos se quedan.** Con 5 corazones (unas 3-5 semanas) son «de casa»: pagan 2 al día y piden un capricho cada 10 días (+10). Cuando llega alguien que no cabe, se ofrecen a estrenar casita en el lazo, y siempre se puede decir «todavía no». Nadie se va enfadado ni desaparece.
8. **Una sola moneda y un tarro** que guarda 3 días de propinas. Lo que rebosa, y el 10 % de cada recogida, cae a la hucha común para los proyectos de las dos.
9. **Juntas suma y nunca bloquea:** días de lazo (correr el mismo día), el viajero del domingo, el camino de las dos por temporada, regalos y visitas. Sin rankings ni gráficas enfrentadas.
10. **Cariño sin presión:** nada caduca ni se rompe, no hay rachas que se pierdan ni avisos de culpa. Tras un parón, **Tula** la lirona se despierta en el lazo con tu siguiente salida. Las calorías, apagadas y nunca compartidas.

**¿Y si corren mucho?** El edificio tiene techo; la vida, no. Con las 6 habitaciones abiertas, correr sigue trayendo huéspedes de paso, mejoras de habitación, casitas en el barrio del lazo, catálogo de temporada y páginas del álbum. Nunca hay 400 cuartos ni un muro.

**Cómo se vive** (simulación de una pareja «normal», unos 14 km al mes cada una): a final de enero ya tienen casi 4 habitaciones y la posada entera hacia el día 107 (finales de abril); algo nuevo cada 4 días de mediana y nunca más de 5 semanas sin estrenar nada; unos 45 huéspedes al año que se quedan y 38 de paso; unas 1.300 monedas al mes, que se van casi todas (nunca 800 guardadas); 275 deseos cumplidos al año; los huéspedes encantados pasan del 14 % en enero al 55 % en marzo y al 90 % en junio; y ningún día sin nada útil que hacer. Con una que corre poco y otra mucho, la que corre poco tiene su posada entera a finales de junio.

**Qué llega y cuándo.** **6 de enero (v1):** la posada, las llegadas, los deseos, el tarro, tus cordones hasta las 6 habitaciones, la tienda, la ropa, visitar la posada de la otra y las estadísticas de cada carrera. **1 de febrero (v1.1):** los «de casa» y sus casitas, las obras, el lazo con premios, el viajero, Tula, los ilustres y dos estilos más; lo que se gane en enero se guarda y se entrega ese día. **Primavera, verano y otoño:** temporadas nuevas y, en verano, el barrio.

---

**Qué cambió en la v3 (tras la crítica 2):** sin lista de espera (el de paso se va con su postal y, desde la v1.1, se muda a la posada de la otra si allí hay cuarto); caprichos de casa; azar reproducible (solo la dueña calcula y escribe su posada); `UMBRAL_ENCANTADO = 11` con «se siente en casa» en dos pasos; pista de estilo del de paso desde la v1.1; los recortes de la v1 (sin GPS propio, decorar tocando, sin deseo bloqueado, sin importar carreras, sin Gaspara y sin notita); el inventario de arte real (unas 90 piezas) y el plan de implementación.

---

## 0. Las decisiones de diseño

**La fantasía.** Mei y Cristina regentan dos posadas para animalitos viajeros, cada una dentro de una zapatilla de lona (menta la de Mei, lavanda la de Cristina), unidas por **el lazo**. Ellas son las posaderas: dos bichitos que se personalizan al empezar. Cada vez que una sale a correr, alguien sigue su rastro hasta casa y llama a la puerta con su maleta.

**El bucle en una frase.** *Correr trae huéspedes y abre la posada; los huéspedes piden cosas y dejan propinas; las propinas compran lo que piden; y los huéspedes contentos acaban siendo de casa y, cuando llega alguien nuevo, se ofrecen a estrenar casita en el lazo.*

**Nombres** (se usan así en todo el documento):
- **Tus cordones**: los de tu zapatilla. Son tu progreso, con sus ojales.
- **El lazo**: el hilo que une las dos zapatillas. Ahí se atan los nudos de los días de lazo, cuelgan las casitas de los vecinos y duerme Tula.
- **El camino de las dos**: los km sumados de las dos en la temporada.

**Las decisiones clave:**

| # | Decisión | Por qué |
|---|---|---|
| 1 | **Cada salida de 1 km o más trae a alguien, siempre**, a la puerta de quien corre. Varía *quién*, nunca *si*. **Tu primera salida abre tu segunda habitación**, mida lo que mida. | Salir cuenta más que correr mucho. La primera carrera siempre acaba en «elige su cuarto». |
| 2 | **Tus cordones** (tus km más el 25 % de los de la otra) tienen una lista fija de 27 ojales que abren habitaciones, páginas de catálogo, ropa, permisos de obra, especies y una invitación. Luego, un paquete cada 15 km. | Correr desbloquea, como pidió el usuario. La ayuda del 25 % impide que una se quede atrás. |
| 3 | **Techo de 6 habitaciones de huéspedes por posada** (más la de la posadera), y cada una sube a nivel 2 y 3 con obra. | Ni 400 cuartos ni un muro: lo que crece es el barrio, el álbum y el camino. |
| 4 | **Si llega alguien y no hay cuarto, es huésped de paso**: una noche en el recibidor con un deseo rápido que se cumple con algo del almacén o de la tienda. Desde la v1.1, si la otra posada tiene cuarto, por la mañana se muda allí. | El bucle de Animal Restaurant (llega, pide, si lo tienes paga más), y los «visitantes» que propuso el usuario. |
| 5 | **Los huéspedes se quedan mientras quieran.** Con 5 corazones son «de casa» y siguen pidiendo, más despacio (un capricho cada 10 días). Pasada una semana, **se ofrecen** a estrenar casita en el lazo cuando llega alguien que no cabe. Se puede decir «todavía no». Sin monedas por ello. | «Llegan y se quedan» sin crecimiento infinito. Decir «todavía no» no apaga la posada. |
| 6 | **Felicidad en tres hojitas** («Lo que pidió», «Lo suyo» y «Comodidad») y tres caras (a gusto, contento, encantado). **Si tiene lo que pidió, como mínimo está contento.** Nunca hay cara triste. | La regla del usuario, literal y visible. Un puzle de decoración que no se puede fallar. |
| 7 | **Deseos en bocadillo**, concretos («una lámpara») y abiertos («algo para leer… si es de bosque, mejor»). El abierto obliga a elegir: ¿lo del almacén, gratis, o la pieza de su estilo, que deja más? | El gancho de Animal Restaurant, en hotel, con una decisión dentro. |
| 8 | **Una sola moneda.** Un tarro por posada que guarda 3 días de propinas; **lo que rebosa cae a la hucha común**. El 10 % de cada recogida también va a la hucha. | Sin monedas raras. Nada se pierde y quien entra poco sigue aportando a lo de las dos. |
| 9 | **Huéspedes ilustres con pista** (el búho viene si alguna sale al amanecer o al atardecer y hay una vela). **Tula**, la lirona, duerme en el lazo cuando alguien lleva un parón y **se despierta con su siguiente salida, cada vez**. | La curiosidad de Neko Atsume, ligada a correr. Tula convierte cada vuelta en una fiesta, nunca en culpa. |
| 10 | **Juntas suma y nunca bloquea**: días de lazo y «¿Corremos el jueves?», viajero de la semana, camino de las dos, hucha y proyectos, regalar deseos, visitas y huéspedes que se mudan a la posada que tiene sitio. | Efecto Köhler sin candados ni comparaciones. |
| 11 | **Sellos de «semanas con salida»** que se acumulan y nunca se rompen (una colección del álbum, no una barra). | Premia la constancia, no los km. |
| 12 | Estadísticas tipo Strava **de cada una**, con interruptores de lo que ve ella y de lo que ve la otra. Las calorías, apagadas y nunca compartidas. | Lo pidieron las dos. |
| 13 | **Las fiestas del calendario dejan un regalo envuelto** en la puerta de las dos (15 al año), corran o no. | Ninguna temporada se queda en silencio. |

### 0.1 Por qué es divertido (y no solo completo)
Un juego de hotelito engancha cuando cada visita tiene **una decisión pequeña con consecuencia visible** y **una sorpresa que no depende de ti**.

**Las decisiones (todas en segundos y ninguna se puede fallar):**
1. **¿En qué cuarto la pongo?** Al tocar a quien espera en el banco, cada cuarto libre enseña la cara que pondría. Recolocar es gratis.
2. **¿Quién estrena casa?** Cuando llega alguien que no cabe, la hoja enseña a los de casa que se ofrecen y, junto a cada uno, **la cara que pondría el recién llegado en ese cuarto**. Elegir a quién despides es elegir qué cuarto recibe al nuevo. O «todavía no», y el nuevo pasa la noche de paso.
3. **¿Almacén o tienda?** El deseo abierto se cumple con cualquier pieza de la categoría: la del almacén es gratis; la de su estilo cuesta, pero deja 40 en vez de 25, más amistad y un punto de «Lo suyo». El de paso, igual en pequeño (20 o 30).
4. **¿Cumplo el deseo o ahorro para la obra?** El deseo da corazones ya; la obra sube a todos los que pasen por ese cuarto.
5. **¿Qué pongo en el cuarto?** Al tocar un hueco y luego un mueble, la cara cambia en vivo («pasaría a contento»).
6. **¿Qué página abro?** Algunos ojales dejan elegir estilo; desde la v1.1, si un huésped espera algo de un estilo, ese ojal ya viene reservado para él.

**Las sorpresas (ninguna se compra):**
1. **Quién llega** tras cada salida: especie, pelaje, estilo y nombre.
2. **El gusto oculto**, que el huésped cuenta a los 2 corazones.
3. **Un ilustre** cuya pista se ha cumplido sin buscarla.
4. **Tula despertándose** en el lazo al volver de un parón (v1.1).
5. **El resumen del domingo**: lo que deja el viajero, los sellos y la semana de las dos.
6. **Las cartas y las postales**, también las de los huéspedes de paso.

**El ritmo**: una sesión dura de 2 a 4 minutos. Tras correr hay **como mucho tres momentos** (la llegada, los cordones y el lazo si toca). Sin correr hay siempre algo amable que hacer, pero nada urgente.

---

## 1. Fantasía y bucle principal

### 1.1 La pantalla principal: «La posada»
- **Arriba:** las monedas y **tus cordones**: «3,2 km para abrir otra habitación» (siempre dice qué es lo siguiente, no solo cuánto falta).
- **Centro: tu zapatilla, grande** (en 390 px los cuartos no pueden medir 80 px).
  - Por dentro, de abajo arriba: el **recibidor** (puntera) con el banco, la butaca del huésped de paso, el mostrador y el tarro; la **habitación de la posadera**; y hasta **6 habitaciones de huéspedes** en la caña, **en tres alturas de dos**.
  - Las habitaciones cerradas de **tu** zapatilla se ven en obras: tablones y un cartelito con los km del ojal que las abre. Es tu meta.
  - **La zapatilla de la otra** se ve al lado, pequeña y en silueta, unida por el lazo. Se dibuja **solo con sus habitaciones abiertas**: una zapatilla con 3 cuartos se ve terminada, no a medias (I1). Tocarla es ir de visita.
  - Del lazo cuelgan las casitas-farolillo de los vecinos, los nudos de los días de lazo, los proyectos comunes y, si toca, Tula dormida bajo una hoja.
- **Abajo:** el último aviso, el botón **Salir a correr** y la barra de navegación: **Posada · Tienda · Huéspedes · Carreras**.

### 1.2 El minuto a minuto (una sesión normal, 2-4 minutos)
1. **Llegar.** La cámara entra en tu posada. Si ha pasado algo, sale en orden, uno a uno, con un toque para seguir.
2. **Recoger.** Tocar el tarro: las monedas saltan al contador (vibración corta).
3. **«Buenos días, posada».** Un toque en la posadera: una frase y una animación de todos desperezándose. **No da puntos**: la amistad sale de las caras y los deseos, no de entrar.
4. **Atender.** Los bocadillos se ven desde lejos.
   - Concreto: «Quiere una lámpara · Colocar (60 monedas)» o «Lo tienes en el almacén · Colocar».
   - Abierto: «Algo para leer… si es de bosque, mejor». La hoja enseña lo que vale del almacén y de la tienda, con la cara que pondría con cada opción.
   - Bloqueado (v1.1): el bocadillo enseña el objeto con un **candadito**. Los km solo salen en la hoja, al tocarlo.
5. **Recibir.** Si hay alguien en el banco, tocarlo enseña su ficha y los cuartos libres se iluminan con **la cara que pondría en cada uno**. Si hay alguien de paso en el recibidor, su deseo rápido y, si alguien de casa se ofrece, la hoja «¿Quién estrena casa?».
6. **Decorar** (opcional): huecos marcados con tiza, el catálogo y el almacén abajo. **Se toca un hueco y luego un mueble** (sin arrastrar) y la ficha avisa en vivo: «pasaría a contento». Ese aviso es el corazón del puzle.
7. **Mirar lo de la otra:** su carrera, su posada y dejarle una pegatina (la notita, desde la v1.1).

### 1.3 Abrir la app sin haber corrido
Siempre hay algo, pero nunca algo urgente:
- el tarro (guarda 3 días; lo que rebosa va a la hucha y no se dice nunca);
- deseos nuevos (al día siguiente de cumplir el 1.º y el 2.º; después, cada 5 días; la golosa, cada 3);
- el huésped de paso, si llegó alguien anoche;
- huéspedes que han subido un corazón: carta, postal o «ya es de casa»;
- los caprichos de los de casa, uno cada 10 días por cabeza (v1.1);
- la carrera o la posada de la otra;
- el viajero de la semana en el lazo y la hucha común;
- desde el verano, las casitas del barrio que esperan su pieza;
- comprar, decorar y vestir a la posadera.

**Lo que no hay:** nada que se estropee, se ensucie o se vaya enfadado; ningún huésped triste; ningún contador de días sin correr; ningún «te faltan X km» encima de un huésped.

### 1.4 Abrir la app tras correr: como mucho tres momentos
La carrera llega por Health Connect (el worker, cada 15 min, o al abrir); el grabador GPS propio llega con la v1.1. Al abrir:
0. **Resumen-ritual de la carrera** (3-4 s, saltable): distancia grande con un decimal, tiempo en movimiento y la ruta si la hay. Una frase: «Tus 3,4 km por la tarde».
1. **La llegada.** El rastro punteado llega hasta la puerta y alguien llama. **Antes de que llame, tus cordones ya han avanzado**: si la carrera abre un cuarto, caen los tablones y ese cuarto es para él. Si hay cuarto, se sienta en el banco y eliges dónde se queda. Si no, entra de paso al recibidor (y, si en la posada de la otra hay sitio, avisa de que mañana sigue hasta allí). Si es ilustre, su pista cumplida en el bocadillo.
2. **Tus cordones.** La bolita sube por los ojales; si cruza uno, se abre con su animación. Quien corre ve también «+0,8 km para los cordones de Cristina» (sienta bien darlo).
3. **El lazo, si toca.** Día de lazo (las dos han corrido hoy): se ata un nudo y las posaderas se saludan. O **Tula se despierta**, si venías de un parón.

Todo lo demás (el viajero, los sellos, la ayuda recibida de la otra, las fiestas) se cuenta en el **resumen del domingo**.

### 1.5 El día a día
- **La noche** (calculada al abrir; no hace falta servidor):
  - cada huésped suma su propina del día al tarro y amistad según su cara;
  - si le toca, piensa un deseo nuevo;
  - **por la mañana**, el huésped de paso se despide (si ya se le atendió, o tras su segunda noche) y deja su propina y su postal; si tenía cuarto en la otra posada, cruza el lazo hasta allí.
- Una sesión al día basta, y una cada 2-3 días también.

### 1.6 La semana
- **Lunes:** llega el **viajero de la semana** al lazo («Tomasa lleva 0 km en la mochila»). Su mochila es el tramo de esta semana del camino de las dos.
- **Domingo por la noche: el resumen de la semana**, una sola pantalla bonita:
  - «Esta semana vuestros cordones han crecido 6 km entre las dos» (la ayuda recibida se cuenta aquí, una vez, y no tras cada carrera de la otra);
  - el viajero se despide con su regalo para cada una;
  - el sello de la semana de quien haya salido (las semanas sin salida no se marcan de ninguna forma);
  - los nudos de lazo de la semana y lo que haya traído alguna fiesta.

### 1.7 El mes y la temporada
- El **camino de las dos** (la temporada, unos 3 meses) se llena con los km de las dos. Trae una especie nueva, dos páginas de muebles de temporada, ropa y un ilustre.
- Al empezar cada mes, la **postal del mes** de las dos, sin posiciones ni cuenta atrás.
- Las fiestas del calendario (sección 9) **vuelven cada año**: nada se pierde para siempre.

### 1.8 Los sistemas llegan poco a poco
Lo que se enseña al ritmo de las versiones (sección 13), para que nada se explique antes de hacer falta:
- **Semana 1 (v1):** llegada, cuarto, deseo concreto y abierto, tarro, tus cordones y el huésped de paso.
- **Semana 2 (v1):** ropa y elegir página.
- **Febrero (v1.1):** obras, de casa con sus caprichos y casitas, desbordamiento a la otra posada, deseo bloqueado, lazo con premios, viajero, sellos, Tula, rasgos e ilustres.
- **Primavera (v1.2):** temporadas, proyectos del lazo y los rasgos de vecinos.
- **Verano (v1.3):** el barrio.

---

## 2. Entidades y modelo de datos

### 2.1 Entidades del juego

**Posada** (una por jugadora)
- `ownerUid`, `monedas` (entero), `version` (concurrencia);
- `tarro`: `acumulado` (decimal), `actualizadoEn` (servidor) y `tasaDia` (calculada);
- `kmPropios`, `ojalIdx`, `paquetesAbiertos`, `primeraSalida` (bool) y `paginasPendientes` (ojales alcanzados antes de que exista su contenido);
- `permisoObra` (1, 2 o 3) y `descuentoObra` (bool: lo deja una manitas);
- `banco`: `guestId` de quien tiene **un cuarto libre reservado** (nunca más que cuartos libres);
- `dePaso`: `{guestId, llegada, deseoGusto, deseoEstilo, atendido, resultado (0, 1 o 2), destinoUid}` o vacío (uno como mucho). `destinoUid` (v1.1): la posada de la otra, si allí le espera un cuarto;
- `sillon` (v1.1): el `guestId` de un ilustre que llegó sin cuarto y espera en el sillón de la posadera, o vacío;
- `reservaEstilo` (v1.1): el estilo al que está reservado el próximo ojal de página (deseo bloqueado) o vacío;
- `catalogo`, `coleccion`, `inventario` (mapa `itemId → copias`; la interfaz agrupa las iguales);
- `exterior`: color de los cordones, parches, puntera y veleta;
- `sellos`: `semanas` e `idx` (se cuentan desde el día 1; los premios, desde la v1.1);
- `tula`: `dormida` (bool) y `despertares`;
- `fiesta`: `ultima` y `hasta`.

**Habitación** (de 1 a 6 por posada, más la de la posadera)
- `id` (`h1` a `h6` o `posadera`), `altura` (1, 2 o 3) y `lado` (izquierda o derecha);
- `nivel` (de 1 a 3; la de la posadera no tiene nivel);
- `papel` (itemId o vacío). **La cama viene con el cuarto y toma el estilo del papel, pero no suma por sí misma** (el estilo cuenta una vez, por el papel);
- `muebles` (lista de itemId, como mucho `HUECOS[nivel]`; la de la posadera, hasta 8);
- `huespedId`.
- **Adyacencia (I8):** «pared con pared» es solo la otra habitación de la misma altura (`h1-h2`, `h3-h4`, `h5-h6`). Ni la de arriba ni la de abajo, ni el cuarto de la posadera.

**Diseño** (contenido estático, `assets/contenido/muebles.json`)
- `id`, `nombre`, `estilo` (bosque, huerta, dulce, marinero, noche o ninguno);
- `gusto` (luz, textil, plantas, lectura, golosinas o ninguno);
- `precio`, `pagina`, `set`, `sitio` (solo visual) y `variantes` (**1 teñido** por diseño, en código).

**Huésped**
- `id` (`g_<runId>` si llegó con una carrera), `especie`, `nombre`, `pelaje`;
- `estilo`, `gusto` (oculto hasta los 2 ♥), `rasgo` (sorteado al llegar; se «enciende» con su versión), `ilustre`;
- `estado`: banco, de paso, residente, de casa, vecino o sillón (solo ilustres);
- `posadaUid`, `habitacionId`, `llegada`, `runId`;
- `amistad` (puntos) y `dia5c` (cuándo llegó a 5 ♥);
- `deseo`: `{tipo: concreto, itemId}` o `{tipo: abierto, gusto, estilo}`, más `n` y `esperaHasta`;
- `cumplido`: el objeto del último deseo cumplido (hojita «Lo que pidió»);
- `deseosCumplidos`, `manitasHecho`, `cartasLeidas`.

**Vecino** (en `pairs/main/vecinos/{guestId}`): el huésped congelado, su casita, `piezaPedida` y `encendida` (bool).

**Posadera** (en `users/{uid}`)
- `nombre`, `especie` (gata, ardilla, coneja o ratona), `pelaje` (1 de 5), `marca`;
- `ropaPuesta` (`cabeza`, `cuello` en la v1; `cuerpo` y `mano` en la v1.1), `ropa` y `ropaDisp`.

**Carrera**
- `id`, `uid`, `fuente` (`health_connect`; `gps` desde la v1.1), `hcRecordId`;
- `inicio`, `fin`, `distanciaM`, `tiempoMovS`, `tiempoTotalS`;
- `parciales`, `tramos`, `rutaCodificada`, `desnivelM` y `pulsoMedio` (opcionales);
- `kmContados` (con tope) e `importada` (v1.1; bool: las de antes del 6 de enero, que **cuentan 0 km para los cordones**);
- `crepuscular` (bool: empieza a ± 45 min de la salida o la puesta de sol aproximadas de su ciudad);
- `tranquila` (bool: ritmo medio de más de 8:30 min/km y más de 20 min);
- `llegadaGuestId` y `procesada`.

**Monedas**: un entero en la posada; toda operación que las cambia es una **transacción**.

**Álbum** (compartido): especies, pelajes, ilustres, recuerdos de especie, recuerdos de vecino, rincones con encanto, cartas, postales (también las de los de paso), sellos, nudos de lazo, despertares de Tula y la página «Antes de las posadas» (las carreras importadas).

**Evento** (feed y registro): `tipo` (carrera, llegada, de paso, corazón, deseo, ojal, lazo, Tula, viajero, proyecto, casita, regalo o notita), `uid`, `ts`, `datos`.

**Buzón** (lo que una manda a la otra): `tipo` (pegatina y regalo en la v1; desde la v1.1, llegada desbordada, traslado, notita, deseoRegalado e invitacionLazo), `de`, `para`, `datos`, `creadoEn`, `aplicadoEn`. **Es la única forma de cambiar algo en la posada de la otra.**

### 2.2 Colecciones de Firestore (plan Spark)

> **Para la v1, manda 19.2:** toda la posada va en **un solo documento** `posadas/{uid}` (habitaciones y huéspedes incluidos), y solo el álbum es subcolección. Así cada cambio es una transacción sobre un documento. Este apartado describe el modelo completo, con todo lo de las versiones posteriores; cuando llegue, cada campo nuevo se añade a ese documento mientras quepa (el límite es 1 MB y la posada ocupa unos 40 KB).
```
pairs/main                          ← lo compartido
  miembros: [uidMei, uidCristina]
  kmJuntas, lazos{n, ultimoDia, idx}
  temporadas{invierno:{km, idx}, primavera:{…}, …}
  viajero{semana:"2027-W02", especie, km, salieron:{uid:true}, pendientes:[…]}
  hucha{bote, proyectoIdx, hechos:[{id, fecha}]}
  ilustres: {id: uidPosada}         ← unicidad de los ilustres (v1.1)
  album{…}
pairs/main/vecinos/{guestId}        ← casitas del lazo
users/{uid}                         ← perfil, posadera, preferencias de estadísticas y de avisos
posadas/{uid}                       ← monedas, tarro, cordones, banco, dePaso, catálogo, inventario…
posadas/{uid}/habitaciones/{hId}    ← un documento por habitación (menos conflictos al decorar)
posadas/{uid}/huespedes/{guestId}   ← residentes, banco y de paso
runs/{runId}                        ← como en PLAN.md + kmContados, llegadaGuestId, crepuscular, tranquila
runs/{runId}/reactions/{uid}
buzon/{id}
eventos/{id}                        ← feed (se leen los 50 últimos)
config/game                         ← sobrescribe valores del GameConfig sin publicar un APK nuevo
```
- **Reglas.** Solo los dos UID de `pairs/main.miembros` leen. Cada una escribe **solo** en `posadas/{suUid}/**` y `users/{suUid}`.
  - En `pairs/main` escriben las dos. Los contadores, con incrementos y `arrayUnion`. **Los ilustres y los premios de lazo, temporada y proyecto se tocan siempre en transacción** (dos ilustres el mismo día exigen comprobar el índice). Las reglas no pueden obligar a usar transacción: es una norma del cliente, y la transacción relee y reintenta si hay choque.
  - Lo que afecta a la posada de la otra pasa por `buzon`: la emisora crea el documento y la receptora lo aplica y marca `aplicadoEn`. **El huésped desbordado (v1.1) también va por el buzón**: la emisora solo comprueba, leyendo, que la otra tenga un cuarto libre; la receptora lo sienta en su banco al aplicarlo (y, si para entonces ya no hay cuarto, pasa la noche de paso en su recibidor o, si está ocupado, deja su postal).
- **Consumo.** Dos usuarias, unas 50-200 lecturas y 20-60 escrituras al día cada una: menos del 1 % de la cuota gratuita.

### 2.3 Qué vive en local (Room y DataStore)
- **Room:** caché de `runs` con parciales y ruta; puntos GPS crudos mientras se graba; cola de operaciones sin red; agregados de estadísticas; registro de avisos enviados.
- **Assets (JSON en el APK):** todo el contenido (especies, nombres, muebles, ropa, ojales, cartas, eventos, textos), con `contenidoVersion`.
- **DataStore:** interruptores de estadísticas y de avisos, y la última pestaña.
- **GameConfig:** un `object GameConfig` en Kotlin con los valores por defecto (sección 4.9), fusionado al arrancar con `config/game` si existe.

### 2.4 Cómo se calcula el estado (sin Cloud Functions)
- **Solo la dueña calcula y escribe su posada (N3).** La otra la lee tal como está escrita y **nunca la recalcula**. Así no importa que una tenga la v1.1 y la otra todavía la v1, ni que cada móvil ordene distinto. Además hay un solo camino de escritura.
- **Perezoso.** Al abrir la app, al aplicar una carrera **y en el worker de cada 15 minutos** (que ya corre para Health Connect), el móvil de la dueña recalcula desde `tarro.actualizadoEn` hasta ahora **con la hora del servidor**: propinas con tope (el rebose, a la hucha), amistad por días enteros, deseos nuevos y la despedida del de paso por la mañana. Guarda con una transacción. Gracias al worker, la posada que ve la otra está al día aunque la dueña no abra la app.
- **Azar reproducible.** Todo sorteo usa una semilla estable y **listas ordenadas por `id`** (nunca un `Set` o un `HashMap` recorrido tal cual):
  - semilla = los 8 primeros bytes de SHA-256 de un texto fijo: especie, pelaje, estilo, gusto y rasgo del huésped con `"<runId>|huesped"`; cada deseo con `"<guestId>|deseo|<n>"`; el deseo rápido del de paso con `"<runId>|paso"`; la pieza de un vecino con `"<guestId>|casita"`;
  - con esa semilla, un `kotlin.random.Random(seed)` elige sobre la lista ordenada.
  - **Regalar un deseo** (v1.1) solo vale para deseos ya escritos en la posada de la otra.
- **Las carreras se procesan una vez.** Cada carrera tiene `procesada`, y el huésped que trae es `g_<runId>`: reprocesarla no crea otro.
- **Orden al procesar una carrera:** km → tus cordones (ojales, habitación de la primera salida) → quién llega → dónde se queda (banco, sillón, de paso o, desde la v1.1, de paso camino de la otra posada) → lazo y Tula.

---

## 3. Huéspedes

### 3.1 Cómo llegan
**Cada carrera de 1 km o 10 minutos o más trae a alguien a la puerta de quien corre.** Como mucho 2 carreras al día traen huésped. **Antes de que llame, tus cordones avanzan**: si la carrera abre un cuarto, ese cuarto ya está libre para él.

**¿Quién llega?** En este orden:
1. **Un ilustre** cuya pista cumpla esta carrera y que aún no haya venido (tabla 3.6; desde la v1.1).
2. **Una invitación pendiente** (la del ojal de los 200 km).
3. **Una especie común** al azar entre las desbloqueadas. Las que el álbum aún no tiene pesan ×4. **Pelaje raro garantizado:** 1 de cada 6 llegadas como mucho, y siempre el que llega cuando Tula se despierta.

**¿Dónde se queda?**
1. **Si hay un cuarto libre**, se sienta en el **banco**: «elige su cuarto». Cada cuarto libre enseña la cara que pondría. Al instalarse **paga la primera noche por adelantado, al doble de esa cara** (12, 17 o 22 monedas): el cuarto que le gusta paga más, y tras correr hay un «+monedas» sin pagar por km.
2. **Un ilustre nunca es de paso** (v1.1): si no hay cuarto, espera en el **sillón del cuarto de la posadera** hasta que se libere uno, en su posada o en la de la otra (sección 3.7).
3. **Si no hay cuarto, es huésped de paso** (sección 3.2). Desde la v1.1, si en la posada de la otra hay un cuarto libre, ese cuarto queda prometido para él y por la mañana cruza el lazo hasta allí: **desbordamiento**.
4. Si el recibidor ya tiene a un huésped de paso (dos carreras el mismo día, o un de paso sin atender), el que llega va directo a la posada de la otra si allí hay cuarto (v1.1); si no, **deja su postal en el mostrador y sigue su viaje** (queda en el álbum como visitante).

**Otras visitas que no dependen de correr** (todas sin ocupar habitación): el viajero de la semana en el lazo, los vecinos que bajan de su casita a saludar, los ilustres de la otra posada que pasan una semana de visita (sección 3.6) y los huéspedes que la otra te manda de excursión.

### 3.2 El huésped de paso
Es el «visitante» que propuso el usuario y el bucle corto de Animal Restaurant.
- **Pasa una noche en el recibidor**, en la butaca junto al mostrador, con su maleta. Nunca se impacienta.
- **Primero, ¿alguien de casa se ofrece?** (v1.1) Si hay huéspedes de casa que llevan **7 días o más con 5 ♥**, sale la hoja **«¿Quién estrena casa?»**: «Eusebio y Lola tienen ganas de su propia casita en el lazo». Junto a cada uno, la cara que pondría el recién llegado en su cuarto. Se elige a uno o se dice **«todavía no»**. Si alguien se muda, el de paso se queda en ese cuarto (y paga su primera noche, como en 3.1). Si el de paso ya tiene cuarto prometido en la otra posada, no se pregunta.
- **Si no, su deseo rápido**: siempre **abierto**, una categoría («algo para leer», «algo de luz») y, **desde la v1.1, una pista de estilo** («…de bosque, mejor»; la pegatina de su maleta).
  - Se cumple **prestándole** una pieza de esa categoría del almacén (vuelve por la mañana) o comprando una (que después se queda en el almacén).
  - **Con la categoría:** deja 20 monedas y **una postal** de su especie. **Con la categoría y su estilo:** 30 y la postal. **Sin cumplir:** deja 8 y se despide igual de contento.
- **Se va por la mañana**: a la mañana siguiente de atenderlo, o tras su segunda noche si no abres la app.
- **Adónde va:** si tenía cuarto prometido en la posada de la otra (v1.1), cruza el lazo con su maleta y se sienta en el banco de allí: «venía hacia aquí». Si no, sigue su viaje.
- **Ya no hay lista de espera** (crítica 2, N1): nunca avanzaba, porque con la posada llena solo se libera un cuarto cuando llega otro nuevo. Ninguna promesa de «volverá» que no se cumpla.
- **Nadie se pierde**: todo de paso queda en el álbum con su postal.

### 3.3 Cuánto se quedan: «llegan y se quedan»
1. **Residente** (de 1 a 4 corazones): paga su tarifa cada noche según su cara, pide deseos y sube amistad.
2. **De casa** (5 corazones, desde la v1.1):
   - deja de pagar habitación y deja un regalito de **2 monedas** cada mañana;
   - **pide un capricho cada 10 días** (crítica 2, N2): un deseo como los demás, que deja **10 monedas**, sin amistad (ya tiene sus 5 ♥) y una foto para el álbum. Así, decir «todavía no» a una mudanza no deja la posada en silencio;
   - **cuida de los nuevos**: +1 a quien duerma pared con pared;
   - te enseña un **teñido** de un mueble de su estilo;
   - **se queda mientras quiera.** A los 7 días con 5 ♥ le sale una hojita en la ficha: «tiene ganas de su propia casita». Solo se ofrece cuando llega alguien que no cabe, y siempre se le puede decir «todavía no».
3. **Vecino** (estrena casita):
   - se muda a una **casita-farolillo colgada del lazo**, y sigue en el mundo para siempre: se le ve, se le toca, sale en el álbum y baja de visita;
   - **no hay monedas de despedida**: deja **un recuerdo** para la estantería de la posadera (un objeto pequeño de su especie, con su nombre);
   - **desde la v1.3 (verano), el barrio**: el lazo se recorre en horizontal y se ven **todas** las casitas (una plantilla, el tinte de su estilo y su cabeza asomada). Cada vecino pide **una sola pieza concreta de su estilo** para su casita (un «deseo de vecino», sin propina). Al dársela, enciende su farolillo y hay foto para el álbum. La pieza se queda en la casita.

**Por qué así.**
- **«Se quedan» se cumple literalmente**: nadie se va del mundo, nadie se va enfadado y nadie es echado. La crítica probó que si se mudan solos la posada se vacía; por eso los de casa siguen en su cuarto hasta que **ellos** se ofrecen y **tú** dices sí.
- **El dinero viene de los huéspedes en su historia** (1-4 ♥), que solo llegan corriendo. Una posada llena de veteranos es acogedora pero tranquila (2 monedas por cabeza), y correr la reactiva.
- La historia típica de un huésped dura **3-5 semanas** (90 puntos de amistad).
- En la simulación, una posada normal estrena unas **27 casitas al año** (una cada dos semanas) y una animada, unas 45, si la jugadora acepta 3 de cada 4 ofertas. Es la rotación que mueve el juego; la decide la jugadora y no se cobra (sección 17, G3). **Si se encariña y acepta solo 1 de cada 5**, estrena 9 al año, gana un tercio menos de monedas y sigue cumpliendo 215 deseos al año gracias a los caprichos (sin ellos, 73): decir «todavía no» no apaga la posada (sección 15.4).

### 3.4 Preferencias y deseos
Cada huésped tiene:
- **Un estilo** (bosque, huerta, dulce, marinero o noche), visible por la pegatina de su maleta. En la v1 solo llegan huéspedes de **bosque, huerta y dulce**.
- **Un gusto** (luz, textil, plantas, lectura o golosinas), «???» hasta los 2 corazones.
- **Un rasgo**, que cambia **una sola regla**. Llegan por versiones (decisión 8 de la crítica): **ninguno en la v1**; en la v1.1, los cuatro que no dependen de los vecinos; en la v1.2, los otros cuatro.

| Rasgo | Versión | Qué cambia | Qué decisión crea |
|---|---|---|---|
| **Ventanera** | v1.1 | La ventana (nivel 2) le vale +2 en vez de +1 | A qué cuarto va la obra primero |
| **Presumida** | v1.1 | El papel de su estilo le vale +3 en vez de +1 | Gastar 100 en papel en vez de en dos muebles |
| **Golosa** | v1.1 | Piensa deseos cada 3 días en vez de 5, pero cada deseo deja 15 | Más bocadillos; ideal si entras a diario |
| **Dormilona** | v1.1 | +1 de amistad por noche si está contenta o encantada | Se hace de casa antes |
| **Cotilla** | v1.2 | +1 si el cuarto de su misma altura está ocupado | No dejarla sola en su planta |
| **Musical** | v1.2 | Da +1 a quien duerma en su misma altura | A quién le pones al lado |
| **Coleccionista** | v1.2 | Sus deseos concretos piden algo **que aún no tienes**; deja 40 | Tira del catálogo |
| **Manitas** | v1.2 | A los 3 ♥, la próxima obra cuesta un 30 % menos | Hacer la obra cuando ella esté |

- Los rasgos se reparten al azar entre los comunes; los ilustres tienen uno fijo. Ningún rasgo resta.

**Deseos** (uno a la vez, en bocadillo). Se alternan concretos y abiertos:

| Deseo n.º | Tipo | Qué pide | Ejemplo |
|---|---|---|---|
| 1.º (al llegar) | Concreto | Algo sencillo de su gusto, de 90 o menos, ya desbloqueado (tutorial) | Erizo lector: «una pila de libros» |
| 2.º | **Abierto** | Su gusto, con pista de su estilo | «Algo para leer… si es de bosque, mejor» |
| 3.º | Concreto | Algo de su estilo, ya desbloqueado. Desde la v1.1, con un 30 % de probabilidad, **algo aún bloqueado** (reglas abajo) | «El farolillo de seta» (con candadito, v1.1) |
| 4.º | **Abierto** | Su gusto (50 %) u otra categoría al azar, con pista de su estilo | «Algo de luz… dulce, a ser posible» |
| 5.º | Concreto | La pieza más especial de su estilo que tengas | «La estantería de rama» |
| 6.º y siguientes | Se alternan | Abierto / concreto de su estilo o su gusto | — |

- **Espera:** el 2.º y el 3.º llegan **al día siguiente** de cumplir el anterior (los primeros días no están vacíos); después, **5 días** (la golosa, 3).
- **Un deseo no caduca**: el bocadillo espera lo que haga falta.
- **Cumplir un deseo concreto, o un abierto con cualquier pieza de la categoría:** lluvia de corazones, **+25 monedas**, **+5 de amistad** y la hojita «Lo que pidió» llena (3.5).
- **Cumplir un abierto con una pieza de su estilo:** lo mismo, pero **+40 monedas y +8 de amistad**, y además la pieza suma en «Lo suyo». Es la decisión: ¿lo del almacén, gratis, o la de su estilo?
- **Caprichos de casa** (v1.1): los de casa siguen la misma secuencia, pero con 10 días de espera, 10 monedas y sin amistad. Si en febrero hay demasiados bocadillos, la espera sube a 14 (`CAPRICHO_ESPERA`).
- **Deseo bloqueado (I4, desde la v1.1)**, solo si se cumplen las tres:
  - el próximo ojal de página está **a 2 salidas o menos**;
  - **ese ojal queda reservado** para la página de su estilo («Melchora la está esperando»);
  - no hay otro deseo bloqueado en la posada.

  El bocadillo enseña el objeto con un candadito; los km solo se ven al tocarlo.
- **No cumplirlo:** paga la tarifa de su cara, que será menor. Nada más.

**Antojo de posadera (con 4 corazones, v1.1).** Una vez, pide ver a la posadera con algo concreto («¿Tienes un gorro de lana?»). Si lo lleva, **+5 de amistad** y una foto para el álbum.

### 3.5 Felicidad: tres hojitas y una cara
La ficha del huésped enseña **tres hojitas que se rellenan**. La cara sale de la suma.

| Hojita | Qué la llena | Puntos |
|---|---|---|
| **Lo que pidió** | El objeto de **su último deseo cumplido** sigue en el cuarto (dura mientras siga ahí; un deseo nuevo pendiente no la vacía) | +3, y **como mínimo, contento** |
| **Lo suyo** | Cada mueble o papel de **su estilo** (máx. +3) y cada mueble de **su gusto** (máx. +2) | 0 a +5 |
| **Comodidad** | Una luz (+1), 3 muebles o más (+1), ventana del nivel 2 (+1) y rincón del nivel 3 (+1) | 0 a +4 |

**Sorpresas que suman** (no hay que aprenderlas; aparecen como una chispa en la ficha cuando ocurren):
- **Habitación con encanto**: el set completo de un estilo en el cuarto (+1 para cualquiera);
- **se siente en casa**: tras su primer deseo cumplido (+1) y tras el tercero (+1 más);
- **anfitrión**: un huésped de casa en su misma altura (+1);
- **musical** en su misma altura (+1, v1.2) y el rasgo propio cumplido;
- **recuerdo de su especie** en la estantería de la posadera (+1);
- **la noria** del lazo, para gusto «plantas» (+1);
- **fiesta en la posada** (+2 durante 3 días).

**Caras:**

| Cara | Puntos | Tarifa por noche | Amistad por noche |
|---|---|---|---|
| **A gusto** (sonrisa tranquila) | 0-4 | 6 | +1 |
| **Contento** (ojos de media luna y, de vez en cuando, un corazoncito) | 5-10, o tener lo que pidió | 8,4 → se ve «8» | +2 |
| **Encantado** (corazones flotando) | **11 o más** | 10,8 → se ve «11» | +3 |
| **De casa** (5 ♥) | — | 2 (regalito) | — |

- **La regla del usuario, literal:** si tiene lo que pidió, se ve contento como mínimo, le salen corazones y paga más; si no, a gusto y paga menos.
- **Encantado pide algo más que el deseo** (`UMBRAL_ENCANTADO = 11`, crítica 2): lo que pidió (3) y sentirse en casa (2) dan 5; los otros 6 tienen que salir de su estilo, su gusto y la comodidad. Con «se siente en casa» en dos pasos, **todo huésped puede llegar a encantado ya en la v1** (con un solo paso, los de gusto lectura o plantas se quedaban en 10 como máximo, porque en enero solo hay una pieza de esas categorías).
- En la simulación, la jugadora normal tiene encantados a un 14 % en enero, un 55 % en marzo y un 90 % en junio de los huéspedes en su historia (media de 30 partidas; entre partidas varía ±15-25 puntos, así que son rangos, no datos exactos). Cada recién llegado empieza de cero, así que siempre hay alguien a quien subir de cara.

**Amistad** (puntos acumulados): de 1 a 3 por noche según la cara; +5 por deseo (+8 si es abierto y de su estilo); +5 por el antojo; +1 a todos cuando la otra pasa a saludar (una vez al día). **El «buenos días» propio no da puntos.**

| Corazones | Puntos | Qué pasa |
|---|---|---|
| ♥ | 0 | Llega. Ficha con de qué carrera viene («Vino siguiendo tus 3,4 km del 12 de enero»). |
| ♥♥ | 12 | Te cuenta su **gusto**. Primera **postal**. |
| ♥♥♥ | 30 | **Carta** (3-4 frases). Si es el primero de su especie, el **recuerdo de especie**. |
| ♥♥♥♥ | 55 | **Antojo de posadera** (v1.1). |
| ♥♥♥♥♥ | 90 | **Es de casa** (v1.1). Carta final y un teñido de su estilo. |

En la v1 (hasta el 1 de febrero) la amistad sube igual, pero las escenas de 4 y 5 ♥ llegan con la v1.1: el primer huésped llega a 5 ♥ hacia el 5-10 de febrero.

### 3.6 Habitación con encanto: los sets
Un set por estilo, de 3 piezas. **Necesitan piezas de la página 2**, así que no forman parte del puzle del principio: aparecen hacia la primavera.

| Estilo | Set (las 3 piezas) |
|---|---|
| Bosque | Farolillo de seta, manta de hojas y helecho en tocón |
| Huerta | Mantel de cuadros, limonero en maceta y ristra de ñoras |
| Dulce | Lámpara magdalena, cojín con lazo y tarta de tres pisos |
| Marinero | Farol de barca, maceta caracola y hamaca de red |
| Noche | Vela en palmatoria, edredón de estrellas y atlas del cielo |

### 3.7 Ilustres: huéspedes únicos con pista
Únicos y compartidos. El álbum enseña su **silueta y su pista** desde el principio. Tienen 5 cartas y a los 3 ♥ regalan **su diseño exclusivo**.

| Ilustre | Estilo y gusto | Pista (condición) | Diseño exclusivo |
|---|---|---|---|
| **Melchora**, la camella de Oriente | Dulce · golosinas | Llega el 6 de enero, en el onboarding, a la posada de Mei | Alfombra de Oriente |
| **Bartolo**, el búho | Noche · lectura | «Viene si alguna sale **al amanecer o al atardecer** y hay una luz de estilo noche en su posada» | Reloj de cuco nocturno |
| **Cayetano**, el caracol | Bosque · plantas | «Viene con quien sale con calma: más de 20 minutos a ritmo de paseo, y con una planta de bosque en casa» | Concha-maceta |
| **Nieves**, la nutria | Marinero · golosinas | «Viene si alguien suma **5 km en una semana** y tiene un barreño de baño» | Flotador de rayas |
| **Abu**, la abubilla | Huerta · luz | «Viene un día de lazo si hay un limonero en alguna posada». Va a **la posada con menos ilustres** | Veleta de abubilla |
| **Cándida**, la cigüeña cartera | Marinero · lectura | Invitación del ojal de los 200 km | Buzón de campanario |

- **Gaspara, fuera** (crítica 2, recorte 6). El primer huésped de Cristina es un común, y **el 7 de enero Melchora le deja por el buzón el roscón y una postal**: «Melchora ha pasado por aquí». Gaspara puede volver como ilustre de Reyes en 2028.
- **Visita de cortesía (I1, v1.1):** todo ilustre vive donde llegó, pero **su primera semana pasa también de visita por la otra posada**: se sienta en el sillón del cuarto de la posadera de la otra (no en el recibidor, que es del huésped de paso), se le puede saludar y deja una postal. Así ningún ilustre es «de quien corre más».
- **Un ilustre nunca es de paso** (crítica 2): si llega sin cuarto, espera en el sillón de su posadera (campo `sillon`) y entra en cuanto haya cuarto libre en cualquiera de las dos posadas, o en cuanto alguien de casa se ofrezca a dejarle el suyo. Basta un sillón por posada: los ilustres son 6 y llegan de uno en uno.
- Melchora, en la v1; los demás, en la v1.1. Simulación (6 ilustres contando a Melchora): la pareja normal conoce 5,5 de media; la floja, 1,6, y la animada, los 6. Cuando uno llega con la posada llena, espera en el sillón y casi siempre esa misma visita alguien de casa le cede su cuarto.

### 3.8 Tula, la lirona del lazo
Tula ya no es una huésped de cuarto: **es un personaje del lazo que vuelve siempre** (G6).
- **Se duerme** en el lazo, tapada con una hoja, cuando una lleva **21 días sin salir** (o el doble de su intervalo mediano entre salidas, si eso es más: para quien sale cada 15 días, 30). Se ve si entras en la app; no hay contador, ni aviso, ni texto.
- **Se despierta con la siguiente salida de esa persona, cada vez**: escena de despertar (se estira, bosteza y sale corriendo a la puerta) y **el que llega trae pelaje raro garantizado** y una postal de Tula.
- Su álbum guarda los despertares («Tula se ha despertado contigo 4 veces»), siempre en positivo.
- En agosto, **«La siesta de Tula»** es la misma escena para las dos, sin condición.
- Simulación: la floja la despierta **4,3 veces al año** (la primera, hacia el día 50-55), la normal 3,4 y la animada 1 (en el 70 % de las partidas, casi siempre en verano). En la prueba de un mes sin correr (sección 14), **35 de 40 vueltas** traen la escena.

### 3.9 Historias, cartas, recuerdos y álbum
- **Cartas.** Las comunes tienen 2 por especie (3 ♥ y 5 ♥), con variantes por estilo; los ilustres, 5 que cuentan una historia corta. Todas usan un mismo papel de carta. **Cartas encadenadas** (v1.3): dos huéspedes que se conocen y cuya historia solo avanza si viven en la misma altura.
- **Postales.** Las mandan los huéspedes con 2 ♥, los de paso, los viajeros y Tula.
- **Recuerdos.** Uno por especie al primer 3 ♥ (+1 a esa especie mientras esté en la posada) y uno por cada vecino que estrena casita. En la v1, el recuerdo de especie se apunta en silencio y se entrega con la v1.1 (son 5 dibujos menos para enero).
- **Álbum** (pestaña «Huéspedes»): especies; ilustres; quién vive aquí (residentes, de casa y vecinos de las dos posadas); visitantes de paso; rincones con encanto; cartas y postales; colecciones (sellos, nudos de lazo, despertares de Tula); y la página «Antes de las posadas».

---

## 4. Economía

### 4.1 Una sola moneda: de dónde sale

| Fuente | Cantidad | Ligada a |
|---|---|---|
| Propina de residente (de 1 a 4 ♥) | 6 / 8,4 / 10,8 por noche según la cara | Huéspedes en su historia, que vienen de correr |
| Primera noche por adelantado al instalarse | 12 / 17 / 22 (2 × la cara del cuarto elegido) | Correr y elegir bien el cuarto |
| Regalito de un huésped de casa | 2 por noche | Veteranos |
| Propina de deseo | 25 (40 si es abierto y de su estilo) | Decorar bien |
| Capricho de un huésped de casa (v1.1) | 10, uno cada 10 días | Veteranos que siguen pidiendo |
| Huésped de paso | 30 si se cumple con su categoría y su estilo (v1.1), 20 con su categoría, 8 si no | Correr con la posada llena |
| Regalo de bienvenida | 150 al empezar | Onboarding |

**No hay monedas por km**, ni de cortesía, ni de despedida. Correr da huéspedes, cordones y contenido; las monedas las dejan los huéspedes.

### 4.2 El tarro
- Guarda como mucho **3 días de la tasa actual** (`TARRO_DIAS = 3`).
- **Lo que rebosa cae por el lazo a la hucha común**, con una monedita que vuela. No se pierde nada y la que entra poco sigue aportando a lo de las dos.
- Además, el **10 % de cada recogida** va a la hucha (se puede apagar).
- **No hay aviso de «tarro lleno»**: era el único aviso de miedo a perder algo.
- Simulación: a la floja le rebosa un 22 % de lo que ganan sus huéspedes (unas 1.560 monedas al año, que acaban en proyectos de las dos); a la normal, un 4 %; a la animada, nada.

### 4.3 En qué se gastan (sumideros)

| Sumidero | Precio | Notas |
|---|---|---|
| **Cumplir deseos** | El precio del mueble (25-180) o gratis del almacén | Sumidero principal: 35-39 % del gasto |
| **Decorar** para subir caras | El precio del mueble | Se reutiliza lo del almacén |
| **Huésped de paso** | Lo que se compre para él (25-45), que vuelve al almacén | Casi siempre se cumple con el almacén |
| **Mejoras de habitación** (v1.1) | Nivel 2: **200** · nivel 3: **450** | Necesitan el permiso de obra (ojales de 38 y 125 km) |
| **El barrio** (v1.3) | Una pieza concreta de su estilo por casita (50-160) | El sumidero que crece con las salidas: 5-6 % del gasto |
| **Colección**: un ejemplar de cada diseño para el cuarto de la posadera | El precio del diseño | Los teñidos no cuentan en ningún «te faltan» |
| **Ropa de la posadera** | 60-180 | Sección 7 |
| **Exterior de la zapatilla** | 80-200 | Color de los cordones, parches, puntera y veleta |
| **Hucha del lazo** | 10 % automático + rebose del tarro + lo que se quiera echar | Sección 6.5 |
| **Fiesta en la posada** | 150, como mucho cada 14 días | +2 a todos durante 3 días. Para cuando sobra. |

### 4.4 Precios de los muebles
- **Básicos** (desde el principio, sin estilo), de 25 a 45: lamparita de pinza (30), cojín de retales (25), maceta de barro (30), pila de libros (30), tarro de galletas (30) y alfombra redonda (45).
- **Por estilo, página 1:** 2 muebles de 50-90 y 1 papel pintado de 100.
- **Por estilo, página 2:** 2 muebles de 50-160, entre ellos la pieza especial.

La lista completa, en la sección 12.

### 4.5 Teñidos
- **Un teñido por diseño** que no es básico (la crítica propuso 1 en vez de 2 hasta que se demuestre que hacen falta): el mismo dibujo con otra paleta, en código.
- Mismos efectos y precio. Se desbloquean al hacerse alguien de casa (uno de su estilo), con los sellos 2, 6, 12, 20, 32 y 52 y en los paquetes de los cordones.
- **No cuentan en ningún «te faltan»**, ni en la tienda ni en el álbum, ni en las métricas de la simulación.

### 4.6 Tus cordones: tabla de ojales

```
km de tus cordones = tus km contados + 0,25 × km contados de la otra
```

**Km contados:** cada carrera, como mucho 8 km; cada día, como mucho 10 km y 2 carreras; no cuentan las de menos de 1 km y 10 minutos ni **las importadas de antes del 6 de enero** (van al álbum).

| Ojal | Km de tus cordones | Premio | Versión del contenido |
|---|---|---|---|
| — | **Tu primera salida** (mida lo que mida) | **Habitación 2** | v1 |
| 1 | 0 | **Habitación 1** + página 1 de tu estilo favorito | v1 |
| 2 | 6 | **Habitación 3** | v1 |
| 3 | 10 | Página de catálogo (eliges estilo) | v1 |
| 4 | 14 | **Habitación 4** | v1 |
| 5 | 18 | Ropa: 2 prendas (cabeza y cuello) | v1 |
| 6 | 22 | Página de catálogo | v1 |
| 7 | 27 | Color de los cordones (2 colores; solo paleta) | v1 |
| 8 | 32 | **Habitación 5** | v1 |
| 9 | 38 | **Permiso de obra: nivel 2** | v1.1 (antes, «llega en la próxima versión») |
| 10 | 44 | Ropa: 2 prendas | v1.1 |
| 11 | 50 | Página de catálogo | v1.1 |
| 12 | 56 | **Especie nueva** (la oveja) | v1.1 |
| 13 | 63 | Página de catálogo | |
| 14 | 70 | **Habitación 6** (la última) | v1 (los cuartos son genéricos) |
| 15 | 78 | Página de catálogo | |
| 16 | 86 | Ropa: 2 prendas | |
| 17 | 95 | Página de catálogo | |
| 18 | 105 | Exterior: 2 piezas | |
| 19 | 115 | Página de catálogo | |
| 20 | 125 | **Permiso de obra: nivel 3** | |
| 21 | 136 | **Especie nueva** (el pato) | v1.2 |
| 22 | 148 | Página de catálogo | |
| 23 | 160 | Ropa: 2 prendas | |
| 24 | 173 | Página de catálogo | |
| 25 | 187 | Exterior: 2 piezas | |
| 26 | 200 | **Invitación**: Cándida, la cigüeña cartera | |
| 27 y siguientes | 200 + 15·n | **Paquete de los cordones**: una página de temporada pendiente; si no, una prenda; si no, 2 teñidos; si no, una cuenta de cristal para el lazo (recuerdo) | |

- **Páginas «eliges estilo».** La app recomienda la del estilo que más piden tus huéspedes; desde la v1.1, si hay un deseo bloqueado, ese ojal viene reservado para su estilo. En la v1 solo hay páginas 1 de bosque, huerta y dulce, que son exactamente las tres que da tiempo a abrir antes de la v1.1.
- **Ojales de la v1:** todo lo que hay hasta los 32 km. Lo único que se puede alcanzar antes del 1 de febrero sin contenido es el permiso de obra de los 38 km, y solo la animada (hacia el día 24): enseña «llega en la próxima versión» y guarda el premio.

**La curva** (mediana de 30 partidas, día desde el 6 de enero):

| Perfil | Hab. 2 | Hab. 3 | Hab. 4 | Hab. 5 | Hab. 6 |
|---|---|---|---|---|---|
| Flojo (con pareja floja) | día 10 | día 36 | día 88 | día 228 | — |
| Normal | día 2 | día 8 | día 18 | día 43 | día 107 |
| Animado | día 1 | día 3 | día 8 | día 19 | día 44 |
| Floja con pareja animada | día 9 | día 16 | día 31 | día 72 | día 172 |

- Las tres primeras habitaciones llegan en las tres primeras salidas: la primera semana siempre estrena cuarto.
- La H5 baja de 44 a 32 km (respuesta a G2): acorta el hueco de febrero, cuando aún nadie es de casa.

### 4.7 El camino de las dos (temporadas)
Es el segundo y último medidor de km (G5). Lo llenan los km sumados de las dos.
- **Invierno** (6 ene-19 mar), **primavera** (20 mar-20 jun), **verano** (21 jun-22 sep), **otoño** (23 sep-30 nov) y **Navidad** (1 dic-5 ene).

| Paso | Km juntas en la temporada | Premio (para las dos) |
|---|---|---|
| 1 | 2 | Postal de temporada + 1 prenda de temporada |
| 2 | 6 | **Especie de temporada** (petirrojo, abeja, cangrejo, tejón, reno) |
| 3 | 12 | Página de temporada 1 (2 muebles) |
| 4 | 25 | 1 prenda de temporada |
| 5 | 45 | Página de temporada 2 (2 muebles) |
| 6 | 75 | **Ilustre de temporada** |

- **El viajero de la semana** usa el tramo de esta semana del mismo camino («Tomasa lleva 6 km en la mochila»).
- **Nada se pierde.** Cuando el camino actual está completo, los km sobrantes llenan los caminos pasados a medias, **también los que se quedaron a cero** (S7). Los premios vuelven el año siguiente.
- El camino de invierno de la v1 se cuenta desde el día 1; sus premios, desde la v1.1.

### 4.8 Lo que se gana mientras no se juega
- Propinas hasta 3 días; lo demás, a la hucha.
- La amistad sigue sumando cada noche: un mes fuera es un mes de cariño.
- Los deseos se piensan, pero no caducan. El de paso se despide solo y deja su postal.
- Al volver tras más de 7 días sin abrir: una **carta de bienvenida** de la posadera («Mientras estabas fuera, Eusebio se ha hecho de casa»), nunca un parte de lo perdido.

### 4.9 GameConfig (todos los números, en un solo sitio)

| Clave | Valor | Clave | Valor |
|---|---|---|---|
| `DIA_V11` / `DIA_V12` / `DIA_V13` | 1-feb / 20-mar / 21-jun | `ESTILOS_V1` | bosque, huerta, dulce |
| `KM_MAX_CARRERA` | 8,0 | `TARIFA_BASE` | 6 |
| `KM_MAX_DIA` | 10,0 | `MULT` (a gusto, contento, encantado) | 1,0 / 1,4 / 1,8 |
| `CARRERAS_MAX_DIA` | 2 | `UMBRAL_CONTENTO` / `UMBRAL_ENCANTADO` | 5 / **11** |
| `KM_MIN_CARRERA` | 1,0 km o 10 min | `PTS_LO_QUE_PIDIO` / `SUELO_LO_QUE_PIDIO` | 3 / contento |
| `AYUDA_PAREJA` | 0,25 | `TARRO_DIAS` / `REBOSE_A_HUCHA` | 3 / sí |
| `HAB_PRIMERA_SALIDA` | sí | `PROPINA_INSTALARSE` | 2 × tarifa |
| `HABITACIONES_MAX` | 6 | `PROPINA_DESEO` / `_ESTILO` | 25 / 40 |
| `HUECOS` (nivel 1, 2 y 3) | 3 / 4 / 5 | `PROPINA_DE_PASO_ESTILO` / `_OK` / `PROPINA_DE_PASO` | **30** (desde la v1.1) / 20 / 8 |
| `HUECOS_POSADERA` | 8 | `DE_PASO_MAX` / `DESBORDE_DIRECTO` | 1 / sí, desde la v1.1 (la lista de espera ya no existe) |
| `COSTE_MEJORA` (nivel 2, nivel 3) | **200 / 450** | `TARIFA_DE_CASA` | 2 |
| `PAREJAS_PARED` | h1-h2, h3-h4, h5-h6 | `BONUS_ANFITRION` | 1 |
| `CORAZONES` | 0 / 12 / 30 / 55 / 90 | `REGALO_5_CORAZONES` | **0** (un recuerdo) |
| `ESPERA_DESEO` / `ESPERA_DESEO_RAPIDA` | 5 d / 1 d (tras el 1.º y el 2.º) | `DIAS_PARA_OFRECERSE` | 7 |
| `PTS_DIA` (a gusto, contento, encantado) | 1 / 2 / 3 | `PTS_DESEO` / `PTS_DESEO_ESTILO` / `PTS_SALUDO` | 5 / 8 / **0** |
| `SE_SIENTE_EN_CASA` (deseos cumplidos para +1 y +2) | **1 y 3** | `HUCHA_PORCENTAJE` | 0,10 |
| `CAPRICHO_ESPERA` / `CAPRICHO_PROPINA` / `CAPRICHO_DESDE` | **10 d / 10 / v1.1** | `BLOQUEADO_DESDE` / `DE_PASO_PISTA_DESDE` | **v1.1 / v1.1** |
| `FIESTA_COSTE` / `ENFRIAMIENTO` / `PUNTOS` / `DURACION` | 150 / 14 d / 2 / 3 d | `VIAJERO_UMBRALES` (km de las dos a la semana) | 0 / 3 / 8 / 15 |
| `LAZO_UMBRALES` | **1, 2, 4, 6, 9, 12, 16** | `TEMPORADA_UMBRALES` | 2, 6, 12, 25, 45, 75 |
| `SELLOS_UMBRALES` | 1, 2, 4, 6, 9, 12, 16, 20, 26, 32, 40, 52 | `PAQUETE_CADA_KM` | 15 |
| `VARIANTES_POR_DISENO` | **1** | `VARIANTES_POR_CASA` / `POR_PAQUETE` | 1 / 2 |
| `DIAS_CALMA_TULA` / `TULA_FACTOR_INTERVALO` | **21** / 2 × intervalo mediano | `RAREZA_PELAJE_CADA` | 6 llegadas |
| `RASGOS_V11` | ventanera, presumida, golosa, dormilona | `RASGO_*` | como en la v1 (tabla 3.4) |
| `EVENTOS` | 15 fechas, sección 9 | `UMBRAL_SOBRA` (solo métrica) | 800 |
| `OJALES` | tabla 4.6 | `PROYECTOS` (monedas, vecinos) | tabla 6.5 |

---

## 5. Progresión y techo: la solución a las habitaciones infinitas

**El problema.** Si correr abre habitaciones sin fin, quien corre mucho acaba con 400 cuartos vacíos y quien corre poco, con una posada que no crece. Si hay techo y nada más, al llegar al techo correr deja de importar.

**La solución: «el edificio tiene techo; la vida de dentro y de fuera, no».** Seis capas, cada una con su propio límite:

1. **Techo duro de plazas: 6 habitaciones por posada**, 12 entre las dos, en tres alturas de dos. Es lo que hacen Pocket Camp (8 vecinos) y New Horizons (10 casas): pocas plazas y una colección grande.
2. **Profundidad en vez de anchura:** cada habitación sube a **nivel 2** (ventana, +1 hueco, +1 comodidad) y **nivel 3** (rincón, +1 hueco, +1 comodidad). Correr da el permiso (38 y 125 km) y los huéspedes pagan la obra (200 y 450): la idea del usuario de «correr desbloquea diseños que luego compras».
3. **Visitantes cuando está lleno:** cada salida con la posada llena trae un **huésped de paso**, con su deseo rápido, su propina y su postal; y, si la posada de la otra tiene sitio, se muda allí. Correr nunca «no trae nada».
4. **Rotación con sentido:** los de casa se ofrecen a estrenar casita y **el barrio crece sin techo**, pero es compartido y visual: no ocupa plazas ni produce monedas. Desde el verano, cada casita pide su pieza: es el sumidero que crece con las salidas.
5. **Un catálogo finito que se abre por km**, más teñidos y temporadas: 10 páginas de estilo en los ojales, 2 de temporada por estación, 3 muebles de lazo y 4 diseños de viajero.
6. **Cuando ya está todo abierto, correr sigue dando cosas que se ven:** cada carrera trae a alguien (residente o de paso); cada 15 km, un paquete; los km llenan el camino de las dos; Tula, los nudos y los sellos llenan el álbum.

**Por qué funciona** (simulación v3, sección 15):
- **Normal:** la posada entera hacia el día 107 (finales de abril), algo nuevo cada 4 días de mediana y como mucho 25 días seguidos sin estrenar nada (35 en la peor partida); ningún día sin nada útil que hacer y nunca 800 monedas guardadas.
- **Animada:** la posada entera a mediados de febrero y todas las obras a nivel 3 en noviembre. Con las actualizaciones de temporada y el barrio, **5,9 días al año sin nada útil** (de octubre a diciembre) y ninguno con monedas ociosas. Sin las actualizaciones (sección 15.2), 22 días y 9 con monedas ociosas: por eso las actualizaciones son parte del diseño.
- **Floja:** 5 habitaciones a final de año, algo nuevo cada 7 días de mediana, 36 días como mucho sin estrenar nada (gracias a los regalos de las fiestas y a Tula), y **2 días al año sin nada útil** (eran 9,5 en la v2: los caprichos de sus huéspedes de casa le dan algo que hacer).

**No hay reinicio ni prestigio**: el mundo recuerda.

**Compromiso de mantenimiento (I3), dicho en voz alta:** el diseño cuenta con **4 actualizaciones de contenido en 2027** (v1.1 el 1 de febrero, primavera, verano con el barrio, otoño-Navidad). Sin ellas, la animada se queda sin catálogo en otoño. El barrio es el sumidero que no necesita contenido nuevo; las temporadas son el extra.

---

## 6. Lo cooperativo

Principio: **juntas suma y nunca bloquea**. Nada que una necesite depende de que la otra corra, y no hay rankings ni gráficas lado a lado.

### 6.1 La ayuda de los cordones
- El 25 % de los km de la otra suma a tus cordones.
- **Quien corre** ve, tras su carrera, «+0,8 km para los cordones de Cristina». **Quien recibe** lo ve **una vez a la semana**, en el resumen del domingo: «Esta semana vuestros cordones han crecido 6 km entre las dos» (I1). Nunca «te ha echado una mano» tras cada carrera.
- En la simulación, la que corre poco con una pareja animada tiene la posada entera hacia el día 172 (finales de junio).

### 6.2 Días de lazo y «¿Corremos el jueves?»
**Día de lazo:** las dos corren el mismo día natural (hora de España). El lazo se ilumina, las posaderas se saludan de zapatilla a zapatilla y se ata un **nudo** (huella permanente).

**«¿Corremos el jueves?»** (I6): desde la ficha de la otra, una invitación de un toque por el buzón. La otra la acepta con un corazón. Si las dos salen ese día, **escena especial**: las dos posaderas corren juntas por el lazo. Si no, no pasa nada: ni recordatorio, ni registro. Convierte el lazo, que es azar, en un plan entre amigas.

**Semana de lazo:** las dos han salido al menos una vez en la semana. Sube un escalón el regalo del viajero.

**Colección de nudos** (compartida, en el álbum; el contador corre desde el día 1 y los premios llegan con la v1.1):

| Nudos | Premio |
|---|---|
| 1 | **Botijo** (mueble de huerta) |
| 2 | **Bufandas gemelas** (una para cada posadera) y se activa la pista de Abu |
| 4 | **Azulejo de la Fuensanta** |
| 6 | Paparajote gigante para el lazo |
| 9 | **Columpio de dos** (mueble) |
| 12 | Farolillo doble del lazo |
| 16 | Lámina «Las dos en la noria», para el cuarto de la posadera |

Simulación (sin contar las invitaciones): una pareja floja hace 0,4 lazos al año, una normal 5,4 y una animada 18. Con los umbrales nuevos, la normal llega al 4.º premio y la animada los tiene todos. **Ningún premio de lazo hace falta para nada.**

### 6.3 El viajero de la semana
- Cada lunes llega un viajero al lazo (Tomasa, la tortuga mochilera, y Gala, la golondrina, que se turnan). Su mochila es el tramo de la semana del camino de las dos.
- El domingo, en el resumen, se despide con un regalo para **cada una**:

| Km de las dos en la semana | Regalo |
|---|---|
| 0 | **Una postal** (nunca se va con las manos vacías) |
| 3 o más | Un mueble del catálogo ya abierto (nunca un teñido) |
| 8 o más | **Un diseño del viajero** (maleta-mesilla, globo terráqueo, farolillo de papel y planta colgante) |
| 15 o más | Un mueble de regalo + el diseño |

- **Semana de lazo:** el regalo sube un escalón.
- El viajero llega con la v1.1; los regalos de las semanas de enero se guardan y se entregan ese día.

### 6.4 Qué comparten y cómo se ayudan
- **Visitar la posada de la otra** (tocar su zapatilla): se ve todo, sin cambiar nada. «Pasar a saludar» da +1 de amistad a sus huéspedes una vez al día, y ella ve una huellita en la puerta. Se puede dejar una **pegatina** (4 en la v1) y, desde la v1.1, una **notita**.
- **Regalar un deseo:** si a un huésped de la otra le falta algo que tienes en el almacén o puedes comprar, «Llevárselo» lo envía por el buzón. Al aplicarlo, el deseo se cumple en su posada y la propina cae **en su tarro**; tú recibes una postal de agradecimiento.
- **Traslados:** una vez por semana se puede mandar a un huésped con 3 ♥ o más a la otra posada, si allí hay un cuarto libre. Conserva sus corazones.
- **Regalos:** muebles del almacén y prendas, envueltos, a la puerta. **Las monedas no se regalan**: sin contabilidad entre amigas.
- **Desbordamiento (v1.1):** si llega alguien a una posada llena y la de la otra tiene un cuarto libre, pasa la noche de paso en la primera y por la mañana cruza el lazo hasta la segunda: «venía hacia aquí». La que corre le atiende el deseo rápido y se queda su propina y su postal; la otra estrena huésped. Va por el buzón (2.2).

### 6.5 Proyectos del lazo (la hucha común)
- La hucha se llena con el 10 % de cada tarro, **el rebose de los tarros** y lo que cada una quiera echar.
- **Solo se ve el total**, nunca quién ha puesto cuánto.
- **Ya no piden km** (G5): solo monedas y vecinos (la ilusión es que los vecinos ayudan a construirlo).

| Proyecto | Monedas | Vecinos | Qué cambia |
|---|---|---|---|
| Farolillos del lazo | 300 | 0 | El lazo se ilumina de noche y las casitas encienden su farolillo |
| Columpio doble | 700 | 2 | Escena de día de lazo: las dos posaderas se columpian |
| La noria de la huerta (Murcia) | 1.400 | 5 | Riega: +1 a huéspedes de gusto «plantas» en las dos posadas |
| Mirador del lazo | 2.400 | 10 | Postal mensual especial desde el mirador |
| Huerto colgante | 3.600 | 16 | Cada lunes, un mueble de huerta de regalo para cada una |

Simulación: **3 proyectos al año en todas las parejas**, también la floja (antes, 1), porque el rebose de su tarro ya no se pierde. El cuarto y el quinto quedan para el segundo año.

### 6.6 Cómo se evita que una se quede atrás
1. **La ayuda del 25 %** en los cordones, contada una vez a la semana.
2. **El desbordamiento**, que manda a los de paso de la que corre mucho a los cuartos libres de la otra (2,5-2,8 huéspedes al año para la floja de la pareja asimétrica).
3. **El viajero, el camino de las dos y la hucha** usan sumas: tus 2 km cuentan en lo común igual que sus 6.
4. **Los sellos** premian semanas con al menos una salida, no km.

   | Sellos | Premio |
   |---|---|
   | 1, 4, 9, 16, 26, 40 | Prenda exclusiva de sello |
   | 2, 6, 12, 20, 32, 52 | 2 teñidos |
5. **Tula** celebra cada vuelta.
6. **Sin comparación visible:** cifras compartidas siempre totales; las estadísticas, en la tarjeta de cada una; **las obras y los cuartos cerrados solo se ven en tu zapatilla**; la de la otra se dibuja con sus cuartos abiertos y nada más.
7. **Ilustres de visita** en la otra posada su primera semana, y Abu a la posada con menos ilustres.

---

## 7. Personalización: posaderas, ropa y armario

### 7.1 La posadera (se crea en el onboarding y se cambia gratis cuando se quiera)
- **Especie:** gata y ardilla en la v1 (Mei es gatita y Cristina ardillita, preseleccionadas); coneja y ratona en la v1.2. Todas comparten el **cuerpo de judía**: cambian orejas, cola, hocico y marcas, y la ropa vale para todas.
- **Pelaje:** 5 paletas por especie (en código). **Marca:** antifaz, pecas, calcetines o ninguna.
- **Nombre** (ya puesto y editable), **estilo favorito** de la posada (bosque, huerta o dulce en la v1) y **frase de bienvenida** (6 a elegir).

### 7.2 La ropa
- **Huecos:** cabeza y cuello en la v1; cuerpo y mano/espalda en la v1.1.
- Se ve en la posada, en la tarjeta de cada carrera (con un «conjunto de carrera» aparte) y en las escenas de lazo.
- **Efecto en el juego:** solo el antojo de los 4 ♥. La ropa es para gustarse, no para ganar.

| Origen | Prendas | Precio | Versión |
|---|---|---|---|
| Inicio | Bufanda de cordón (la tienes); diadema de flor y gorro de lana (a la venta) | 0-80 | v1 |
| Reyes | Corona de Reyes (la trae Melchora) | 100 | v1 |
| Ojal de 18 km | Sombrero de paja y pañuelo de lunares | 70-90 | v1 |
| Inicio (cuerpo) | Delantal (lo tienes), chubasquero y zapatillas mini | 0-120 | v1.1 |
| Ojales de 44, 86 y 160 km | Jersey de ochos, peto de huerta, capa de noche, mochila-seta, rebeca y gorra de correr | 80-180 | v1.1 |
| Invierno, lazo y sellos | Orejeras, bufandas gemelas, chapa, calcetines de rayas, cinta del pelo, chaleco reflectante, gorro de pompón y capa de lluvia | 60-130 | v1.1 |

### 7.3 El armario
En el cuarto de la posadera. Una pestaña por hueco, un espejo con vista previa y **3 conjuntos** con nombre.

### 7.4 La zapatilla por fuera
- **Color de los cordones** (2 colores en la v1, solo paleta), 3 parches, puntera y veleta (v1.1).
- Se ve desde la posada de la otra: es su «fachada».

---

## 8. Estadísticas (pestaña «Carreras»)

### 8.1 Datos

| Dato | Por defecto | Fuente | Cómo se enseña |
|---|---|---|---|
| Distancia | Encendido | Health Connect (y GPS desde la v1.1) | Grande, con un decimal |
| Tiempo en movimiento | Encendido | Health Connect (duración menos pausas, si las hay) | «32 min» |
| Parciales por km | Encendido | Health Connect solo si Samsung escribe vueltas o segmentos; con el GPS propio, siempre (v1.1) | Barritas horizontales de un color, con el km final en proporción. Etiquetas amables: «el más tranquilo» y «el más ágil». Sin rojo ni verde. |
| Tramos de correr y andar | Encendido (si hay GPS, v1.1) | GPS: andar por debajo de 6,5 km/h durante 30 s o más | Una cinta con dos texturas. Andar es parte del plan. |
| Ritmo medio | Apagado | Las dos | min/km, sin colores |
| Desnivel | Apagado | GPS | Solo si es de más de 30 m: «hoy había cuesta» |
| Pulso | Apagado | Health Connect (si Samsung lo da) | Medio y máximo |
| Calorías | **Apagado y nunca compartido** | Health Connect | — |
| Ruta | Encendido (si la hay) | `ExerciseRoute` de Health Connect si Samsung la escribe; GPS propio desde la v1.1 | Trazo estilizado sobre papel, sin mapa |

**Lo que hay que decirle a Cristina** (crítica 2, recorte 1): en la v1, la pestaña Carreras es **distancia, tiempo, ritmo e histórico**; los parciales y la ruta salen solo si Samsung los pasa a Health Connect, que lo normal es que no. Con el grabador GPS propio (v1.1, 1 de febrero) llegan parciales, tramos y ruta en todas las carreras grabadas con la app.

### 8.2 Interruptores
Dos columnas por dato en Ajustes → Mis datos: **«Lo veo yo»** y **«Lo ve la otra»** (esta solo se puede encender si la primera lo está). Las calorías no tienen columna de compartir.

### 8.3 Histórico
- **Semana, mes y año:** km totales, salidas y tiempo.
- El **calendario de sellos**: semanas con salida, en positivo.
- «**Tu salida más larga desde octubre**» y otras frases de récord, siempre contra una misma y en positivo. Nunca «más lenta que la última vez».
- **Totales de las dos** (sin desglose lado a lado): «Juntas este año: 342 km».
- **«Antes de las posadas»** (v1.1): las carreras importadas de diciembre, con sus km, en su propia página.

### 8.4 Cómo se conecta con el juego sin presionar
- La tarjeta de cada carrera dice **a quién trajo** («Trajo a Eusebio, erizo de bosque»; «Lola pasó la noche de paso») y cuánto avanzaron tus cordones.
- La ficha de cada huésped enlaza a su carrera.
- **Nada en el juego depende del ritmo**, salvo la pista de Cayetano, que premia ir **despacio**.
- No hay premios por días seguidos ni por superar marcas.

---

## 9. Eventos y estaciones (año 2027)
Cada evento dura 1-2 semanas, trae escena, mueble o ropa y **vuelve cada año**. Si se pierde, su contenido queda en el baúl de temporadas.

**El regalo envuelto.** El primer día de cada evento aparece un paquete con lazo en la puerta de **las dos** posadas, corran o no. Dentro hay un mueble de lo ya desbloqueado (uno que aún no tenga colocado; nunca un teñido) y, si el evento la trae, la prenda o la escena. Son 15 al año. Sirven para que la floja nunca pase más de unas 5 semanas sin estrenar nada, y no rompen la regla de «correr abre catálogo».

| Fecha | Evento | Qué trae |
|---|---|---|
| 6 de enero | **Reyes · la entrega** | Melchora (en la posada de Mei; a la de Cristina le manda el roscón y una postal el día 7), roscón de Reyes y corona de Reyes. Dedicatoria. |
| 6 ene - 19 mar | **Temporada de invierno** | Petirrojo, mesa camilla con brasero, farolillo de nieve, belén de barro y orejeras (v1.1) |
| 1 de febrero | **Llega la v1.1** | «Mientras construíamos, los cordones han ido guardando esto para vosotras»: los premios de lazo, sellos, viajero y camino de enero, de golpe |
| 13-14 de febrero | **Día de las amigas** | Una notita especial con sobre de lacre que se escriben las posaderas |
| 20 mar - 20 jun | **Primavera** | Abeja, ramo de azahar, cometa, banquito de flores y farolillo de feria |
| 30 de marzo | **Bando de la Huerta** (Murcia) | Vestido de huertana, ristra de ñoras de gala y escena en el lazo con paparajotes |
| 3 de abril | **Entierro de la Sardina** | Sardina de papel para el lazo |
| 3 de mayo | **Cruces de Mayo** (Granada, Cristina) | Cruz de flores para la zapatilla de Cristina; ella puede regalársela a Mei |
| 15 de mayo | **San Isidro** (Madrid, Mei) | Clavel y parpusa para la posadera; rosquillas tontas y listas |
| 23-24 de junio | **San Juan** | Hoguera pequeñita en el lazo: cada una «quema» una notita de deseo |
| 21 jun - 22 sep | **Verano** (Mar Menor) y **el barrio** (v1.3) | Cangrejo, sombrilla de rayas, granizado de limón, red con estrellas de mar, nevera de playa, gafas de sol y bañador. El lazo se abre como barrio. |
| Agosto | **La siesta de Tula** | Tula duerme en el lazo para las dos, sin condición, y cualquier salida «la despierta» con su escena. Es el mes de calor y nadie exige nada. |
| Septiembre | **Feria de Murcia** | Farolillos de feria y la barraca en el lazo |
| 23 sep - 30 nov | **Otoño** | Tejón, castañas, farol de calabaza, mecedora de mimbre, boina y chal |
| 31 oct - 1 nov | **Todos los Santos** | Huesos de santo y buñuelos |
| 1 dic - 5 ene | **Navidad** | Reno, arbolito, calcetines, turrón, belén de Salzillo en miniatura, gorro de reno y jersey de Navidad. El 24 de diciembre, regalos bajo el árbol del lazo. |
| 6 de enero de 2028 | **Un año de posadas** | Resumen anual ilustrado (km juntas, huéspedes, casitas, nudos, cartas) y una carta de cada posadera a la otra. Baltasar llega a las dos. |
| Cumpleaños (a confirmar) | **Cumpleaños de Mei y de Cristina** | Tarta en la posada, todos con gorrito y un mensaje de la otra |

---

## 10. Onboarding: los primeros 10 minutos del 6 de enero

| Minuto | Paso | Qué ve y qué hace |
|---|---|---|
| 0:00 | **Dedicatoria** | Una carta sobre papel que se abre sola: el texto de David. Botón «Abrir la posada». |
| 0:45 | **Entrar** | Inicio de sesión con Google (el equipo ya está creado: un toque). |
| 1:15 | **Tu posadera** | Gatita (Mei) o ardillita (Cristina), preseleccionada y cambiable. Pelaje, marca, nombre y frase de bienvenida. **Estilo favorito**, con 3 tarjetas dibujadas (bosque, huerta y dulce). |
| 3:00 | **La zapatilla** | La cámara se aleja: tu zapatilla grande y la de la otra pequeña, al otro lado del lazo. «Esta es tu posada. Al principio tiene tu cuarto y una habitación de huéspedes». |
| 3:30 | **Llega Melchora** (a Mei) o **su primer huésped** (a Cristina: un común con una postal de Melchora en la maleta) | Llama a la puerta: «Vengo de Oriente, me han dicho que aquí se está bien». Tutorial: tocarla, ver su ficha y elegir la habitación (solo hay una, que se ilumina con su cara). Paga su primera noche por adelantado. |
| 4:30 | **Su primer deseo** | Bocadillo: tarro de galletas. «Colocar (30 monedas)». Tienes 150 de bienvenida. Se coloca: lluvia de corazones, +25, y la hojita «Lo que pidió» se llena: **la cara pasa a contento**. Es la regla del juego enseñada en un gesto. |
| 5:30 | **El tarro** | Melchora deja su primera propina; tutorial de recoger. |
| 6:00 | **Tus cordones** | «**Tu primera salida abrirá otra habitación**, y alguien la estará esperando». La bolita en el ojal 1. |
| 6:30 | **Permisos** | Health Connect (paso guiado: Samsung Health → Ajustes → Health Connect), avisos y batería («Apps que nunca se suspenden»), explicando para qué es cada uno. |
| 8:30 | **Tu primera salida** | «Cuando salgas a correr, Samsung Health se lo cuenta a la posada: no hace falta abrir nada». Las carreras de diciembre no se importan en la v1 (llegan con la v1.1 a la página «Antes de las posadas»). |
| 9:30 | **La otra** | «Cristina ya tiene su posada» (o «aún no ha entrado: le guardamos el sitio»). Botón de pegatina para saludar. |
| 10:00 | Fin | En la posada, con el botón Salir a correr a la vista. |

---

## 11. Avisos (notificaciones locales)
Los lanza el worker de cada 15 min o la propia app. **Nunca dicen** «te echamos de menos», «tu posada te necesita», «llevas X días sin correr» ni «tu tarro está lleno».

| Aviso | Cuándo | Tope |
|---|---|---|
| «Cristina ha corrido 4,2 km · alguien ha llegado a su puerta» | Al detectar su carrera | 1 por carrera, máximo 2 al día |
| «Te ha dejado una pegatina» / «Tienes una notita» / «¿Corremos el jueves?» | Al llegar | Se agrupan: 1 cada 3 h |
| «Tu carrera ya está en la posada: alguien llama a la puerta» | Cuando Health Connect importa una carrera tuya con la app cerrada | 1 por carrera |
| «El resumen de la semana está listo» | Domingo, 19:00 | 1 a la semana |
| «Empieza la primavera en las posadas» | Inicio de temporada o evento | Unos 12 al año |

Reglas generales:
- **Como mucho 1 aviso de juego al día** (resumen o temporada). Los sociales van aparte, con sus topes.
- **Horas de silencio:** de 22:00 a 9:00.
- **Si no se abre la app en 7 días, los avisos de juego se callan.** Los sociales pasan a un resumen semanal, el domingo a las 12:00.
- Cada tipo se puede apagar en Ajustes.

---

## 12. Contenido (lo que hay que dibujar)

### 12.1 Contenido de la v1 (6 de enero): unas 90 piezas
El recuento de la v2 (60) se quedaba corto: faltaban el papel de carta, la alfombra de Oriente, las pegatinas, los iconos de categoría y las marcas de estilo (crítica 2, N5). **La lista exacta, pieza a pieza, está en 19.7.** En resumen:

| Grupo | Piezas |
|---|---|
| Posaderas (cuerpo de judía en 3 poses, gata y ardilla, colas y marcas) | 10 |
| Huéspedes comunes (erizo, liebre, ratón y rana en 2 poses, caras, maleta y pegatinas de estilo) | 18 |
| Melchora (2 poses y corona) | 3 |
| Muebles (6 básicos, 3 páginas de estilo con su papel, roscón, alfombra de Oriente y la cama) | 18 |
| Ropa de la posadera | 6 |
| Habitación (suelo, pared, ventana, tablones y estantería de la posadera) | 5 |
| Escenario (la zapatilla en corte, la silueta de la otra, el lazo, mostrador, banco, butaca y tarro) | 9 |
| Interfaz (bocadillo, iconos, hojitas, corazón, moneda, pestañas, postal, papel de carta y pegatinas) | 21 |
| **Total** | **~90** |

**No se puede empezar ninguna pieza hasta elegir el estilo** (uno de los 4 mockups de `mockups/estetica/`). Es el primer bloqueo de verdad.

Nombres (6 por especie), por ejemplo: erizo: Eusebio, Elvira, Emeterio, Encarna, Elías y Esperanza; liebre: Lola, Leandro, Luz, Lorenzo, Lidia y León.

### 12.2 Lo que llega después

| Versión | Personajes | Muebles y escenario | Ropa e interfaz |
|---|---|---|---|
| **v1.1** (1 feb) | Topo, oveja, petirrojo; Bartolo, Cayetano, Nieves, Abu y Cándida; **Tula** (dormida y despierta); Tomasa y Gala; posaderas durmiendo | Marinero 1 y noche 1; las 5 páginas 2; invierno 1 y 2; botijo, azulejo y columpio de dos; 4 diseños del viajero; 5 exclusivos de ilustre; 5 recuerdos de especie; ventana de nivel 2 (3 vistas) y rincón de nivel 3; la casita-farolillo (plantilla) | Huecos de cuerpo y mano; el resto de la ropa de ojal, invierno, lazo y sellos; exterior (parches, puntera y veleta); iconos de los 4 rasgos; sellos; 8 pegatinas más; 3 marcos de postal más; candadito |
| **v1.2** (20 mar) | Coneja y ratona (posaderas), pato, abeja | Primavera 1 y 2; proyectos 2 y 3 (columpio y noria) | Iconos de los otros 4 rasgos; ropa de primavera |
| **v1.3** (21 jun) | Cangrejo | Verano 1 y 2; **el barrio** (vista horizontal del lazo, las casitas encendidas y apagadas) | Cartas encadenadas; ropa de verano |
| **v1.4** (23 sep) | Tejón, reno | Otoño y Navidad; proyectos 4 y 5 | Ropa de otoño y Navidad |

### 12.3 Lista completa de muebles

| Página | Contenido |
|---|---|
| Básicos (6) | Lamparita de pinza 30, cojín de retales 25, maceta de barro 30, pila de libros 30, tarro de galletas 30 y alfombra redonda 45 |
| Bosque 1 | Farolillo de seta 70 (luz), manta de hojas 80 (textil) y papel de helechos 100 |
| Bosque 2 | Helecho en tocón 90 (plantas) y estantería de rama 140 (lectura) |
| Huerta 1 | Candil de aceite 70 (luz), mantel de cuadros 60 (textil) y papel de limones 100 |
| Huerta 2 | Limonero en maceta 120 (plantas) y ristra de ñoras 50 (golosinas) |
| Dulce 1 | Lámpara magdalena 90 (luz), cojín con lazo 70 (textil) y papel de fresas 100 |
| Dulce 2 | Tarta de tres pisos 80 (golosinas) y estantería de caramelo 150 (lectura) |
| Marinero 1 | Farol de barca 90 (luz), maceta caracola 60 (plantas) y papel de rayas 100 |
| Marinero 2 | Hamaca de red 140 (textil) y barreño de baño 160 |
| Noche 1 | Vela en palmatoria 50 (luz), leche con miel 60 (golosinas) y papel de estrellas 100 |
| Noche 2 | Edredón de estrellas 130 (textil) y atlas del cielo 110 (lectura) |
| Invierno 1 / 2 | Roscón de Reyes 70 y mesa camilla 150 / farolillo de nieve 90 y belén de barro 180 |
| Lazo | Botijo 80, azulejo de la Fuensanta 80 y columpio de dos 160 |
| Viajero | Maleta-mesilla 90, globo terráqueo 120, farolillo de papel 70 y planta colgante 80 |

Además: la cama de cada habitación (una plantilla que toma el estilo del papel), 8 recuerdos de especie y 6 diseños exclusivos de ilustre (la alfombra de Oriente de Melchora, en la v1). Las temporadas de la v1.2 en adelante, en `simulacion.py` (`MUEBLES_ACTUALIZACIONES`).

---

## 13. Alcance: v1 frente a lo que viene después

**Plazo real** (crítica 2, 5.1): hoy, 17 de diciembre, no hay proyecto Android y el estilo aún no está elegido. Quedan **19 días útiles** hasta el 5 de enero, con el Wrapped en paralelo del 22 al 2 y con Nochebuena, Navidad y Nochevieja dentro. La v2 pedía unos 28 días de trabajo. **Con los recortes de la crítica 2, que acepto todos, se queda en unos 17-18**: justo, con 1-2 días de margen. Por eso **la v1 son las tres primeras semanas, perfectas**, y no el año entero a medias. El calendario día a día está en 19.6.

**Regla de oro:** todo contador que dé premios **se guarda desde el día 1** en Firestore (nudos de lazo, semanas con salida, km del camino de las dos, regalos del viajero, rebose de la hucha y recuerdos de especie), aunque su pantalla llegue en la v1.1. Al instalar la v1.1 se entrega todo de golpe con una escena: «Mientras construíamos, los cordones han ido guardando esto para vosotras». Es un efecto de nuevo comienzo gratis y no se pierde nada.

### 13.1 v1 · 6 de enero (imprescindible)
**Sistemas** (las reglas exactas, en «La v1 en una página», 19.1):
- carreras por **Health Connect**, con duplicados y topes;
- llegada tras correr, con la habitación de la primera salida, el banco («elige su cuarto») y **el huésped de paso** con su deseo rápido (se va con su postal);
- **habitaciones 1 a 6** (los cuartos son genéricos: lo que cuesta es el arte del interior, no el número), papel y 3 huecos; **decorar tocando** (un hueco, un mueble) con la cara en vivo;
- felicidad con tres hojitas, caras y tarifa (sin rasgos ni vecinos de pared);
- deseos concretos y abiertos, **sin candadito** (el 3.º deseo es siempre algo desbloqueado de su estilo);
- tarro con rebose a la hucha (en la v1 la hucha se ve como un número; el primer proyecto, los farolillos, llega con la v1.1);
- amistad, postales de 2 ♥ y cartas de 3 ♥;
- tus cordones hasta los 70 km (las 6 habitaciones), con la ayuda del 25 % y el «+0,8 km para Cristina»; lo que hay después de los 32 km sin contenido aún dice «llega en la próxima versión»;
- tienda y almacén agrupado;
- armario con 2 huecos (cabeza y cuello);
- ver la posada de la otra y dejarle **pegatinas** (4);
- Carreras: **distancia, tiempo, ritmo e histórico**, con interruptores (parciales y ruta solo si Samsung los escribe);
- onboarding con la dedicatoria;
- los 2 avisos sociales y el de «alguien llama a la puerta».

**Contenido:** unas 90 piezas (19.7). Tres estilos: los huéspedes de la v1 solo son de bosque, huerta o dulce.

**Contadores en silencio:** nudos de lazo, semanas con salida, camino de invierno, viajero (por semanas), días sin salir (para Tula, que se calcula de las carreras) y recuerdos de especie.

### 13.2 v1.1 · 1 de febrero (APK por App Distribution)
- **De casa (4-5 ♥) con sus caprichos, «¿Quién estrena casa?» y las casitas en el lazo** (el primer huésped llega a 5 ♥ hacia el 5-10 de febrero).
- **Desbordamiento** a la posada de la otra, **pista de estilo** del de paso, **deseo bloqueado** con candadito y ojal reservado, y el **sillón** de los ilustres.
- **Obras** (la animada llega al permiso de los 38 km hacia el día 24; mientras, «llega en la próxima versión»).
- **Tula**, el viajero de la semana, sellos, nudos de lazo con premios y el resumen del domingo, con todo lo guardado desde enero.
- Rasgos: los 4 primeros.
- Ilustres de pista: Bartolo, Cayetano, Nieves, Abu y Cándida, con su visita de cortesía. Recuerdos de especie.
- Marinero y noche (página 1 de los dos y todas las páginas 2), invierno 1 y 2, topo, oveja y petirrojo.
- Ropa de cuerpo y mano, exterior, antojo de posadera.
- **El grabador GPS propio** (parciales, tramos y ruta), **importar las carreras de diciembre** («Antes de las posadas»), la **notita**, regalar deseos, traslados, «¿Corremos el jueves?» y el proyecto de los farolillos.

### 13.3 v1.2 · 20 de marzo (primavera)
- Temporada de primavera y el camino de las dos con sus 6 premios.
- Los otros 4 rasgos (cotilla, musical, coleccionista y manitas), con la adyacencia ya probada.
- Coneja y ratona como posaderas, pato.
- Proyectos 2 y 3. Fiestas en la posada. Postal del mes. Eventos de Murcia, Granada y Madrid.

### 13.4 v1.3 · 21 de junio (verano): el barrio
- **El barrio**: el lazo se recorre en horizontal con todas las casitas, y cada vecino pide su pieza (los vecinos de antes también, con efecto retroactivo). **No puede pasar del verano**: es el colchón de la animada si se retrasa una temporada (crítica 2, P3.9).
- Cartas encadenadas. Temporada de verano.

### 13.5 v1.4 · 23 de septiembre (otoño y Navidad)
- Otoño, Navidad, proyectos 4 y 5. «Un año de posadas» para el 6 de enero de 2028.

### 13.6 Si aprieta el tiempo
Los recortes de la crítica 2 ya están aplicados: GPS propio, decorar arrastrando, lista de espera, deseo bloqueado, importar carreras, Gaspara y la notita. Si aun así no da tiempo, se recorta en este orden (de primero a último):
1. La silueta animada de la otra zapatilla (queda estática).
2. El color de los cordones (el ojal de 27 km enseña «llega en la próxima versión»).
3. El armario (la ropa se pone desde la tienda).
4. Las cartas de 3 ♥ (quedan las postales de 2 ♥).
5. La hoja «elige página» (las páginas de los ojales se abren solas, por demanda).

**No se recorta nunca:** la llegada tras correr con «elige su cuarto»; el huésped de paso; los deseos con corazones y la regla de «si lo tiene, está contento»; el tarro; las caras; las estadísticas con interruptores; el onboarding con la dedicatoria.

**Si sobra un día**, lo primero que entra es el **viajero en versión mínima** (Tomasa pasa el domingo y deja una postal y un mueble del catálogo ya abierto), porque es lo único que da algo cada semana a quien no corre en enero (crítica 2, P3.8).

---

## 14. Casos límite

| Caso | Qué pasa |
|---|---|
| **Un mes sin correr (las dos)** | Probado con la pareja normal sin salir del 5 de febrero al 7 de marzo (`respuesta-1-pruebas.py mes_cero`). Los ingresos de febrero bajan de 1.045 a 734, la H5 llega el día 76 en vez del 43 y la H6 el 130 en vez del 107. Nada se rompe: los huéspedes se hacen de casa, el tarro rebosa a la hucha y la racha más larga sin estrenar nada es de 27 días. **Tula se duerme en el lazo y despierta con la vuelta en 35 de las 40 vueltas.** Sin sellos vacíos marcados ni avisos de culpa. |
| **Una corre mucho y la otra nada** | Probado con una que corre unos 40 km al mes y otra unos 3 (`respuesta-1-pruebas.py asimetrica`). La de 3 km tiene la posada entera el día 138 y un nivel medio de 1,8 en diciembre, gana 410-820 monedas al mes, recibe 2,8 huéspedes al año por el desbordamiento y despierta a Tula 4,5 veces. **La de 40 nunca ve obras ni cuartos cerrados en la zapatilla de la otra**, ni «Cristina: 0 km»; la de 3 ve la ayuda una vez a la semana en el resumen. |
| **Carreras duplicadas** | Clave única: `hcRecordId` para Health Connect y `runId` para GPS. Se ignoran los registros de Health Connect cuyo `dataOrigin` sea la propia app. Si una carrera de Samsung se solapa más de un 80 % en el tiempo con una GPS propia, se queda la GPS. El huésped es `g_<runId>`, así que una carrera nunca trae dos. Si una carrera se borra en Samsung tras procesarse, se queda: el huésped no se va. |
| **Carreras importadas** (v1.1) | Las anteriores al 6 de enero van a «Antes de las posadas» con sus km, y **cuentan 0 km para los cordones** (si no, abrirían de golpe la H2, la H3, ropa y una página antes de correr). En la v1, el worker solo lee carreras desde el 6 de enero. |
| **Carreras falsas** (coche, bici) | Se descartan los tramos de más de 20 km/h sostenidos 1 minuto o más (GPS) y las carreras con ritmo medio inferior a 3:00 min/km (Health Connect). Son amigas: no hace falta más. |
| **Dos móviles a la vez** (la misma usuaria) | Monedas, tarro, banco, de paso y deseos van en transacción sobre el documento de la posada. La habitación es un documento con `version` (si choca, se reintenta y gana la última decoración). El buzón se aplica con `aplicadoEn` (idempotente). Firestore offline encola; si una transacción falla al sincronizar, se rehace con datos frescos. |
| **Las dos a la vez sobre lo común** | Ilustres y premios de lazo, temporada y proyecto se tocan **en transacción** sobre `pairs/main`: el primero que llega lo marca y el segundo ve que ya está. Si las dos carreras de un día de lazo cumplen la pista del mismo ilustre, la transacción solo deja a una; la otra recibe a un común. |
| **Llegan dos ilustres el mismo día** | Cada uno va a su posada; si no hay cuarto, espera en el sillón de su posadera hasta que se libere uno en cualquiera de las dos. Hay un sillón por posada y los ilustres llegan de uno en uno: en la simulación, nunca queda ninguno en el sillón a final de año. |
| **Desbordado que ya no cabe** (v1.1) | La que corre vio un cuarto libre en la posada de la otra, pero cuando el buzón se aplica ya está ocupado (la otra corrió también). Pasa la noche de paso en el recibidor de la otra; si también está ocupado, deja su postal y sigue viaje. Nunca se pierde nada que se haya prometido en pantalla: la frase de la llegada es «mañana sigue hacia la posada de Cristina», no «tiene cuarto». |
| **Cada móvil con una versión distinta** | El 1 de febrero, una puede tener la v1.1 y la otra la v1 durante días. Como **solo la dueña calcula y escribe su posada** y la otra la lee sin recalcular (2.4), no hay dos versiones de la misma verdad. Lo que una versión no sabe dibujar (un rasgo, un mueble nuevo) sale con un dibujo genérico y el texto «actualiza la app para verlo». |
| **Reloj del móvil manipulado** | El tarro y la amistad usan la hora del servidor al guardar. Sin red, `elapsedRealtime` desde la última sincronización, con tope de 3 días. Si el reloj va hacia atrás, no se suma nada. Los días de lazo, las semanas y los días sin salir de Tula usan la fecha de **la carrera**. Adelantar el reloj no da más que el tope de 3 días: no compensa. |
| **Cambio de hora o de zona** | Fechas en UTC con `zoneOffset`. El «día» de lazo es el día natural de Europe/Madrid. |
| **Health Connect sin permisos o Samsung sin sincronizar** | Banner amable en Carreras: «No vemos tus carreras de Samsung. ¿Lo miramos?» y el paso guiado. |
| **Pérdida del móvil** | Todo vive en Firestore: se entra con Google y se recupera. |
| **Contenido que aún no existe** | El ojal enseña «Llega en la próxima versión» y guarda el premio; se entrega al actualizar. Nunca hay ojales vacíos. |
| **Llega alguien con el recibidor ocupado** | Si la otra posada tiene cuarto (v1.1), va directo allí; si no, deja su postal en el mostrador y sigue su viaje, y queda en el álbum como visitante. No hay cola ni promesa de vuelta. |

---

## 15. Simulación

`app-carreras/diseno-juego/simulacion.py` (Python 3 estándar), versión 3:
- simula a **las dos jugadoras a la vez**, día a día, 365 días desde el 6 de enero de 2027, con 30 semillas por escenario;
- incluye **las versiones**: hasta el 1 de febrero solo existen la v1 y sus tres estilos; lo demás se cuenta en silencio y se entrega ese día; los rasgos se encienden en febrero y marzo; el barrio, el 21 de junio;
- la jugadora simulada abre la app con una probabilidad por perfil (floja 0,30; normal 0,55; animada 0,85), siempre el día que corre y siempre el 6 de enero;
- en cada visita recoge, atiende al de paso (o acepta que alguien estrene casita, 3 de cada 4 veces), coloca a quien espera, cumple deseos y caprichos (en los abiertos, la pieza de su estilo si le sobran 40 monedas; si no, lo del almacén), hace obras, decora buscando caras, atiende el barrio y, con la política normal, se da caprichos (ropa, colección, exterior y hucha);
- **es reproducible** (crítica 2, S12): todo sorteo y todo desempate se hace sobre listas ordenadas. `respuesta-2-pruebas.py azar` lo comprueba: la salida es idéntica con `PYTHONHASHSEED` 0, 1 y 2.

**Uso:**
```
python simulacion.py                     # los 4 escenarios, 30 semillas, y el bloque de sensibilidad
python simulacion.py --solo-v1           # v1 + v1.1, sin las actualizaciones de temporada
python simulacion.py --politica austera  # solo gasta en deseos, decoración, obras y barrio
python simulacion.py --estres            # las dos corren 60-70 km al mes (fuera del brief)
python simulacion.py --encariñada        # la jugadora acepta solo 1 de cada 5 mudanzas
python simulacion.py --detalle normal --semilla 3   # cronología de una partida
python simulacion.py --traza normal --semilla 1 --dias 26 > traza.json   # para los tests del motor (19.3)
python respuesta-1-pruebas.py primer_dia | mes_cero | asimetrica
python respuesta-2-pruebas.py azar | v1 | caprichos
```

Salidas guardadas: `simulacion-salida.txt`, `simulacion-salida-solo-v1.txt` y `simulacion-cronologia-normal.txt`.

Columnas de la tabla mensual:

| Columna | Qué es |
|---|---|
| km cord | Km de tus cordones acumulados |
| hab, niv | Habitaciones abiertas y su nivel medio |
| resid | Huéspedes en habitación |
| paso | Huéspedes de paso acumulados |
| vecin | Casitas estrenadas desde esta posada (acumulado) |
| ganado, gastado | Monedas del mes |
| saldo | Monedas a final de mes |
| encant | % de huéspedes en su historia (menos de 5 ♥) que están encantados |
| útil | **Cosas útiles pendientes**: deseos y caprichos, obras permitidas, ropa o exterior sin estrenar, casitas sin su pieza y huéspedes cuya cara subiría con un mueble del catálogo. **No cuenta teñidos ni ejemplares de colección.** |
| vacíos | Días acumulados en que, al abrir, no había nada útil, ni nadie en el banco ni de paso |
| ociosos | Días acumulados con 1.000 monedas o más y nada útil |

### 15.1 Resultados (30 partidas por escenario, con las actualizaciones de temporada)

Km propios al mes de media: floja 3,1 · normal 13,9 · animada 32.

| | Floja (pareja floja) | Normal | Animada | Floja con pareja animada |
|---|---|---|---|---|
| Habitación 2 / 3 / 4 / 5 / 6 (día, mediana) | 10 / 36 / 88 / 228 / — | 2 / 8 / 18 / 43 / 107 | 1 / 3 / 8 / 19 / 44 | 9 / 16 / 31 / 72 / 172 |
| Nivel medio de las habitaciones en diciembre | 1,6 | 2,4 | 3,0 | 1,7 |
| Monedas ganadas al mes | 380-545 | 870-1.730 | 1.200-2.390 | 370-690 |
| Saldo a final de mes | 115-210 | 75-240 | 60-275 | 100-150 |
| **Llegadas al año / con cuarto en el acto (primeros 60 días · después)** | 14 / 57 % · 21 % | 45 / 41 % · 3 % | 81 / 31 % · 0 % | 14 / 60 % · 7 % |
| **Huéspedes de paso al año** (deseo cumplido · con pieza de su estilo) | 9,6 (92 % · 0,6) | 37,9 (92 % · 5,8) | 73,4 (93 % · 18,1) | 10,5 (96 % · 1,5) |
| **Llegan desde la otra posada** (desbordamiento) | 0,1 | 0,2 | 0,1 | **2,5** |
| **Casitas estrenadas al año** (por posada) | 6,2 | 26,6 | 45,4 | 7,6 |
| Aperturas con alguien de paso (primeros 60 días · después) | 6 % · 9 % | 13 % · 18 % | 19 % · 23 % | 5 % · 9 % |
| **Deseos cumplidos al año** (caprichos de casa · con algo del almacén · abiertos con pieza de su estilo) | 101 (60 · 76 · 7) | 275 (101 · 199 · 35) | 375 (76 · 283 · 66) | 167 (109 · 118 · 20) |
| Rebose del tarro a la hucha | 22 % | 4 % | 0 % | 20 % |
| **Tula se despierta** (veces al año · partidas en que ocurre) | 4,3 · 100 % | 3,4 · 100 % | 1,0 · 70 % | 4,3 · 100 % |
| Se estrena algo cada… (mediana) | 7 días | 4 días | 3 días | 4 días |
| Racha más larga sin estrenar nada (mediana / peor) | 36 / 39 días | 25 / 35 | 25 / 31 | 26 / 34 |
| Días desde el permiso (o la v1.1) hasta pagar una obra | 22 | 72 | 95 | 123 |
| Días abiertos con 800 monedas o más | 0 % | 0 % | 0 % | 0 % |
| Días sin nada útil / con monedas ociosas (en el año) | 2,1 / 0 | 0 / 0 | 5,9 / 0 (de octubre a diciembre) | 0 / 0 |
| **Encantados** en enero · marzo · junio · diciembre (media; entre partidas varía ±15-25 puntos) | 3 · 13 · 13 · 23 % | 14 · 55 · 92 · 80 % | 18 · 89 · 92 · 90 % | 19 · 27 · 42 · 23 % |
| En qué se gasta (los tres primero) | deseos 35 %, ropa 23 %, decoración 12 % | deseos 46 %, ropa 18 %, obras 14 % | deseos 40 %, obras 15 %, ropa 13 % | deseos 58 %, decoración 13 %, obras 11 % |
| **Compartido**: lazos / proyectos / ilustres / especies | 0,4 / 3 / 1,6 de 6 / 8,6 de 12 | 5,4 / 3 / 5,5 de 6 / 11,9 de 12 | 18,2 / 3 / 6 de 6 / 11,9 de 12 | 3,1 / 3 / 5,6 de 6 / 11,6 de 12 |
| Casitas en el lazo (las dos posadas) / de paso que se van con su postal (las dos) | 13 / 6 | 54 / 27 | 93 / 60 | 54 / 31 |
| Ilustres que esperan en el sillón (días de espera, mediana) | 0,5 (0 días) | 4,9 (0 días) | 5,9 (0 días) | 4,4 (0 días) |

**La pareja normal, mes a mes** (posada de Mei; la de Cristina sale igual):
```
mes  | km mes | km cord | hab | niv | resid | paso | vecin | ganado | gastado |  saldo | encant | útil | vacíos | ociosos
ene  |   17.5 |    21.2 | 3.8 | 1.0 |   3.8 |  1.9 |   0.0 |    869 |     944 |     75 |    14% | 11.0 |    0.0 |     0.0
feb  |   12.3 |    37.2 | 4.7 | 1.0 |   4.6 |  4.3 |   0.9 |   1045 |    1001 |    119 |    39% | 15.8 |    0.0 |     0.0
mar  |   15.4 |    57.0 | 5.2 | 1.2 |   5.1 |  7.8 |   3.3 |   1248 |    1261 |    106 |    55% | 19.1 |    0.0 |     0.0
abr  |   15.8 |    76.4 | 5.5 | 1.5 |   5.5 | 11.3 |   6.1 |   1455 |    1422 |    139 |    74% | 19.0 |    0.0 |     0.0
may  |   17.5 |    98.2 | 5.9 | 1.8 |   5.9 | 15.4 |   9.3 |   1730 |    1743 |    126 |    82% | 16.0 |    0.0 |     0.0
jun  |   15.3 |   116.5 | 6.0 | 1.9 |   6.0 | 19.3 |  12.6 |   1508 |    1495 |    138 |    92% | 23.0 |    0.0 |     0.0
jul  |   10.2 |   129.7 | 6.0 | 2.0 |   6.0 | 22.0 |  14.6 |   1233 |    1237 |    135 |    76% | 15.2 |    0.0 |     0.0
ago  |    8.7 |   140.7 | 6.0 | 2.0 |   6.0 | 24.3 |  16.4 |   1081 |    1065 |    150 |    70% | 13.3 |    0.0 |     0.0
sep  |   12.4 |   156.7 | 6.0 | 2.1 |   6.0 | 27.4 |  19.0 |   1304 |    1261 |    194 |    77% | 12.1 |    0.0 |     0.0
oct  |   14.5 |   175.0 | 6.0 | 2.1 |   6.0 | 31.2 |  21.7 |   1304 |    1304 |    194 |    90% | 11.9 |    0.0 |     0.0
nov  |   12.5 |   190.6 | 6.0 | 2.3 |   6.0 | 34.2 |  24.2 |   1366 |    1355 |    204 |    73% | 10.0 |    0.0 |     0.0
dic  |   11.6 |   205.5 | 6.0 | 2.4 |   6.0 | 37.2 |  26.6 |   1307 |    1272 |    240 |    80% |  9.8 |    0.0 |     0.0
```

**La primera semana** (`respuesta-1-pruebas.py primer_dia`, pareja normal, 30 partidas): el 6 de enero las dos cumplen el primer deseo en el onboarding (S13). Tras 7 días, Mei tiene 2,2 habitaciones y 2,2 huéspedes, ha cumplido 2,5 deseos y le quedan unas 75 monedas; solo en 1 de 30 partidas hay alguien en el banco o de paso. Tras 14 días: 2,9 habitaciones, 5 deseos y 0,7 huéspedes de paso de media.

**Una partida concreta** (pareja normal, semilla 3, `simulacion-cronologia-normal.txt`): Mei sale el mismo 6 de enero y abre la habitación 2 ese día, la 3 el 9, la 4 el 15 y la 5 el 29 de enero; el permiso de obra llega el 10 de febrero (ya con la v1.1) y la 6 el 1 de abril. Cristina despierta a Tula 5 veces (21 de marzo, 28 de abril, 21 de junio, 2 de agosto y 20 de noviembre). Bartolo (6 de abril), Cayetano (12 de julio) y Nieves (17 de agosto) llegan a su posada llena, se sientan en el sillón y ese mismo día alguien de casa les cede su cuarto. Los farolillos del lazo se encienden el 11 de febrero, el columpio doble el 26 de mayo y la noria el 8 de noviembre.

### 15.2 La v1 sola: del 6 al 31 de enero
`respuesta-2-pruebas.py v1`, 30 partidas por perfil, posada de Mei:

| | Floja | Normal | Animada |
|---|---|---|---|
| Salidas (partidas sin ninguna) | 1,6 (11 de 30) | 4,6 (1 de 30) | 7,5 (0) |
| Habitaciones a 31 de enero | 2,1 | 3,8 | 4,9 |
| Huéspedes de paso | 0,6 | 1,9 | 3,6 |
| Deseos cumplidos | 3,2 | 9,7 | 13,7 |
| Prendas de ropa | 2,9 | 2,2 | 2,0 |
| Días con algo que estrenar | 2,0 | 6,1 | 8,8 |
| Monedas a 31 de enero | 120 | 58 | 50 |

**Lectura.** La normal y la animada tienen un enero muy vivo: una habitación nueva cada semana, un deseo cada 2-3 días y alguien de paso de vez en cuando. **La floja que no sale en enero** (11 de 30 partidas) vive un huésped, sus primeros deseos, el tarro y la ropa: amable, pero corto. Es lo que arreglaría el viajero mínimo de los domingos si sobra un día (13.6).

### 15.3 Solo con la v1 y la v1.1, sin actualizaciones de temporada

| | Floja | Normal | Animada |
|---|---|---|---|
| Racha más larga sin estrenar nada (mediana / peor) | 74 / 120 días | 40 / 61 | 61 / 81 |
| Cosas útiles pendientes en diciembre | 5,6 | 5,9 | **0,5** |
| Saldo en diciembre | 180 | 273 | **752** |
| Días sin nada útil / con monedas ociosas | 1,3 / 0 | 1,3 / 0 | **21,9 / 8,9** |

**Lectura.** Sin las temporadas, la normal sigue teniendo cosas útiles todo el año, pero con rachas de hasta 6-8 semanas sin estrenar. La animada se queda sin catálogo en otoño (el barrio lo retrasa, pero no lo evita). Las actualizaciones de temporada son parte del diseño, no un extra.

### 15.4 Sensibilidad: la jugadora que se encariña (crítica 2, N2 y S14)
La variable que más mueve la economía es **cuántas mudanzas acepta la jugadora**. La simulada acepta 3 de cada 4; una que quiere a sus huéspedes dirá más «todavía no». Bloque final de `simulacion.py`, 30 partidas, posada de Mei:

| Pareja | Acepta | Caprichos de casa | Monedas al año | Deseos al año (caprichos) | Encantados marzo / junio | Casitas al año |
|---|---|---|---|---|---|---|
| Normal | 75 % | sí | 15.450 | 275 (101) | 55 / 92 % | 27 |
| Normal | **20 %** | **sí** | 10.524 (−32 %) | **215 (140)** | 54 / 55 % | 9 |
| Normal | 20 % | no | 8.992 (−42 %) | 73 (2) | 50 / 37 % | 8 |
| Animada | 75 % | sí | 22.903 | 375 (76) | 89 / 92 % | 46 |
| Animada | **20 %** | **sí** | 14.450 (−37 %) | **267 (144)** | 57 / 60 % | 16 |
| Animada | 20 % | no | 12.926 (−44 %) | 123 (2) | 57 / 53 % | 16 |

**Lectura.** Sin caprichos, la que se encariña se quedaba con una posada en silencio (73 deseos al año). Con ellos, **los bocadillos no desaparecen** (215) y los ingresos suben un 17 %. Sigue ganando un tercio menos que la que muda a menudo, pero ese dinero solo compra caprichos (ropa, colección, exterior): lo importante de la posada (deseos, decorar, obras) le llega igual. El ajuste fino (`CAPRICHO_ESPERA` 10 o 14) se decide en febrero con ellas (`respuesta-2-pruebas.py caprichos`: con 14 días, 30 deseos menos al año y un 3-7 % menos de monedas).

### 15.5 Pruebas de estrés y de política de gasto

| Prueba | Resultado |
|---|---|
| **Política austera** (solo deseos, decoración, obras y barrio): saldo en diciembre | Floja 1.597 · normal 1.179 · animada 5.430 · floja con animada 289 |
| **Las dos corren 60-70 km al mes** (`--estres`, 15 partidas), política normal | Saldo en diciembre 872; 45 días sin nada útil al año (de septiembre a diciembre) y 7,4 con monedas ociosas (en diciembre); 4 % de días con 800 o más. |
| **Un mes sin correr** (`respuesta-1-pruebas.py mes_cero`) | Sección 14 |
| **Una corre unos 40 km al mes y la otra unos 3** (`respuesta-1-pruebas.py asimetrica`) | La de 3 tiene la posada entera el día 138, nivel medio 1,8 en diciembre, gana 410-820 monedas al mes, recibe **2,8 huéspedes al año por el desbordamiento** y despierta a Tula 4,5 veces |

**Lectura.**
- El núcleo del juego (deseos, decorar, obras y barrio) se lleva **más o menos la mitad** de lo que se gana; la otra mitad son caprichos (sobre todo ropa, que es lo que pidió Cristina). Quien solo gasta en lo imprescindible acaba el año con 1.200-5.400 monedas: no se pierde nada (nada caduca) y siempre tiene 30 o más cosas útiles a la vista.
- Con perfiles fuera del brief, el techo de habitaciones aguanta; el dinero sube algo con los caprichos de casa (de 671 a 872 en diciembre), sin llegar a dispararse.

### 15.6 Qué dice la curva
1. **La primera semana ya funciona**: tres habitaciones en las tres primeras salidas, deseos al día siguiente y ningún banco atascado.
2. **Siempre algo cerca, sin muros.** Novedad cada 3-7 días de mediana; nunca más de 5-6 semanas sin estrenar nada.
3. **Cuando la posada está llena, correr sigue trayendo a alguien**: un huésped de paso con su deseo rápido, un vecino que estrena casita y deja sitio al nuevo, o alguien que cruza el lazo a la posada de la otra.
4. **Sin sobreabundancia con los perfiles del brief**, y controlada fuera de él.
5. **La que corre poco no se queda atrás en lo que se ve**: con una compañera animada tiene la posada entera a finales de junio, recibe huéspedes por el desbordamiento y no ve nunca las obras de la otra.
6. **Decir «todavía no» no apaga nada**: con los caprichos de casa, los bocadillos siguen.

### 15.7 Lo que la simulación no mide
- Las acciones sociales (regalar deseos, saludos, notitas, «¿Corremos el jueves?»). Solo hacen el juego más generoso.
- El antojo de posadera, los pelajes, las cartas y la noria. El recuerdo de especie (+1) tampoco: los encantados reales serán algo más.
- Las especies de la v1 (en la simulación el topo está desde el día 1). No mueve la economía.
- El viaje del desbordado por el buzón (en la simulación el cuarto queda prometido al instante; en la app, si choca, pasa la noche de paso en la otra posada).
- La jugadora simulada decora de forma codiciosa. Una persona decorará más bonito y peor.

---

## 16. Decisiones abiertas (para el usuario y para febrero)

Del diseño no queda nada que bloquee programar. Queda esto, de más a menos urgente:

1. **Elegir el estilo** (uno de los 4 mockups de `mockups/estetica/`). **Bloquea todo el arte** (19.7) y la pantalla principal. Es lo primero, hoy o mañana.
2. **El viajero mínimo en la v1**, si sobra un día (13.6): es lo que más le daría a una floja que no sale en enero (11 de 30 partidas).
3. **Probar Health Connect en un Samsung real** cuanto antes: no es una decisión de diseño, pero es el mayor riesgo técnico de la v1 (si Samsung no escribe las carreras, no hay juego).
4. **Medir con ellas en febrero** (los valores viven en `config/game` y se cambian sin APK):
   - la rotación (`DIAS_PARA_OFRECERSE`, sin tope): ¿se vive bien una casita cada dos semanas?;
   - los caprichos (`CAPRICHO_ESPERA` 10 o 14): ¿demasiados bocadillos?;
   - si la que se encariña echa de menos monedas, subir `TARIFA_DE_CASA` de 2 a 3.
5. **Las fechas de cumpleaños** de Mei y Cristina, para el evento de la sección 9.
6. **El barrio no puede pasar del verano** (v1.3): es el colchón de la animada si se retrasa una temporada.

---

## 17. Respuesta a la crítica 1

> **Nota de la v3.** Esta sección se deja como estaba en la v2, como registro. Tres cosas que aquí se dan por buenas han cambiado después (sección 18): la lista de espera ya no existe (la sustituye el desbordamiento directo), Gaspara sale de la v1 y `UMBRAL_ENCANTADO` es 11.

La crítica (`critica-1.md`) tenía razón en lo principal: el juego estaba completo, pero no era divertido todavía. He aceptado casi todo. Donde no, o solo en parte, digo por qué. Las cifras «antes» son las de la crítica o las de la v1 del GDD; las «después», de la simulación v2 (sección 15) y de `respuesta-1-pruebas.py`.

**Resumen:** 6 de 6 problemas graves aceptados (G1 y G2 con matices); 8 de 8 importantes aceptados (I1 e I5, en parte); los 6 menores; los 11 fallos de la simulación corregidos (S10, en parte); 11 de las 12 respuestas a las decisiones aceptadas y 1 en parte; los 15 cambios de `GameConfig` aplicados, más uno mío (la H5 a 32 km).

### 17.1 Problemas graves

**G1 · El alcance de la v1 no cabe en el plazo. Aceptado en lo esencial, con dos matices.**
- *Qué cambié:* la v1 es el bucle mínimo y pulido, con unas 60 piezas (tabla 12.1) y 3 estilos. La regla de oro (todos los contadores se guardan desde el día 1 y se entregan con efecto retroactivo el 1 de febrero) está en la sección 13 y en la simulación (`DIA_V11`). Las obras, los 4-5 ♥ con las casitas, el viajero, los sellos, los premios de lazo, Tula, los rasgos y los ilustres de pista pasan a la v1.1. El ojal de exterior de 18 km ahora es de ropa, y el de 27 km es el color de los cordones (solo paleta). Se añade una v1.3 para el barrio y una v1.4.
- *Matiz 1, no aceptado: las habitaciones 1 a 4.* La v1 tiene **las 6**. Un cuarto es genérico: lo que cuesta es el interior y eso ya está. La zapatilla tiene que dibujarse con sus 6 huecos de todos modos (en obras), y la animada abre la H5 el día 19, antes de la v1.1. Un «llega en la próxima versión» en una habitación es el peor mensaje posible sobre correr.
- *Matiz 2:* las prendas de la v1 son 6 y no 5, porque el ojal de 18 km da 2 y las 4 de inicio y Reyes ya cubren cabeza y cuello. Es una pieza más.

**G2 · La puerta se atasca al principio. Aceptado, y con una pieza más.**
- *Qué cambié:*
  - La habitación 2 la abre **tu primera salida**, mida lo que mida; la H3 está a 6 km y la H4 a 14 km; la página de 14 km baja a 10.
  - **Huésped de paso** (3.2), con deseo rápido abierto, 20 o 8 de propina, postal, salida a la mañana siguiente y lista de espera con prioridad, que vuelve con cualquier salida a la posada que tenga cuarto.
  - **El banco ya no es una sala de espera**: solo se sienta quien tiene un cuarto libre reservado.
  - La propina de cortesía desaparece.
- *Además, mío:*
  - **La H5 baja de 44 a 32 km**: en la prueba, sube del 38 al 44 % las llegadas con cuarto de los primeros 60 días y adelanta la H5 de la normal del día 65 al 43.
  - **Tus cordones avanzan antes de que llamen a la puerta.** En la v1 de la simulación, la carrera que abría un cuarto dejaba sin él a su propio huésped.
  - **La hoja «¿Quién estrena casa?» enseña la cara del recién llegado en cada cuarto**, así que elegir quién se muda es también elegir el cuarto del nuevo.
- *Resultado:* las aperturas con alguien esperando sin hacer nada en los primeros 60 días pasan del 62 % (normal), 76 % (animada) y 37 % (floja) a **0 %**. Lo que queda es un huésped de paso con algo que hacer, en un 13 %, 18 % y 6 % de las aperturas. La primera carrera de cada una acaba siempre en «elige su cuarto». En la primera semana, 1 de 30 partidas tiene a alguien de paso.
- *Lo que no queda resuelto del todo:* después de llenar la posada, casi todas las llegadas son de paso (y 2 de cada 3 acaban quedándose porque alguien estrena casita). Lo dejo como pregunta para la crítica 2 (16.1 y 16.4).
- *Un ajuste a la propuesta:* la crítica proponía que la visita de los ilustres a la otra posada fuera en el recibidor. Ahora el recibidor es del huésped de paso, así que **la visita es en el sillón del cuarto de la posadera** (I1).

**G3 · «Se quedan» se convierte en desahucios pagados. Aceptado.**
- *Qué cambié:*
  - `REGALO_5_CORAZONES = 0`: al estrenar casita, el vecino deja un recuerdo.
  - **Se ofrecen ellos**: solo los de casa con 7 días o más con 5 ♥, solo cuando llega alguien que no cabe, y con «todavía no» siempre a mano.
  - **El barrio es un sitio** (v1.3): todas las casitas a la vista y un deseo de vecino (una pieza concreta de su estilo, sin propina, que se consume).
  - Las obras bajan a 200 y 450.
  - Nombres: **tus cordones** y **el lazo**.
- *Resultado:* las mudanzas pasan de unas 40 al año por posada, pagadas a 60, a **26 voluntarias y sin monedas** en la normal. Con las dos corriendo 60-70 km al mes, el saldo de diciembre baja de 3.431 a 671. La normal tarda 69 días en pagar una obra (antes, 58, o 110 sin las 60 monedas y sin la rebaja).
- *Lo que defiendo:* **la rotación en sí se queda**. Es el motor del dinero («correr reactiva la posada») y la única forma de que un recién llegado se quede cuando la posada está llena. Lo que cambia es quién decide y que nadie cobra por ello. La frecuencia (una casita cada dos semanas en la normal) la pongo como pregunta 16.1.

**G4 · El deseo es pagar y la regla del usuario no se ve. Aceptado, con un número distinto.**
- *Qué cambié:*
  - **Suelo de cara**: si el objeto de su último deseo sigue en el cuarto, como mínimo está contento (hojita «Lo que pidió», +3).
  - **Deseos abiertos** a partir del 2.º, alternando con los concretos (tabla 3.4). El abierto con pieza de su estilo deja 40 en vez de 25.
  - El 2.º y el 3.º deseo llegan **al día siguiente**.
  - El onboarding enseña la regla con Melchora: tarro de galletas → contento.
- *El número distinto:* la crítica proponía «un corazón extra» por cumplir el abierto con su estilo. Un corazón son entre 12 y 35 puntos de amistad: con 1-2 deseos así, el huésped se haría de casa en 2 semanas y rotaría todavía más. Lo he dejado en **+8 de amistad en vez de +5**, con una lluvia de corazones más grande, que se ve igual.
- *Resultado:* encantados de la normal en marzo, del 22 al 65 %. La decisión existe: en la normal, 109 de 168 deseos al año se cumplen con algo del almacén y 18 con la pieza de su estilo pagando.
- *Efecto secundario:* el puzle se resuelve antes (más del 90 % de encantados en mayo y junio): pregunta 16.2.

**G5 · Demasiados contadores. Aceptado.**
- *Qué cambié:*
  - **Dos medidores**: tus cordones y el camino de las dos. El viajero usa el tramo semanal del camino. Los proyectos ya no piden km. Sellos, nudos y despertares de Tula son colecciones del álbum.
  - **Como mucho tres momentos tras correr** (1.4) y **el resumen del domingo** (1.6).
  - **Tres hojitas** en la ficha, y lo demás son sorpresas (3.5).
  - **Los sistemas se presentan por versiones** (1.8).
- *Un cambio de nombre:* la crítica proponía «Su estilo» para la segunda hojita. La he llamado **«Lo suyo»** porque el gusto también necesita un sitio visible: estilo y gusto son lo que el huésped trae de casa.

**G6 · Tula no funciona con estos ritmos. Aceptado.**
- *Qué cambié:* Tula es un personaje del lazo (3.8). Se duerme tras 21 días sin salir (o el doble del intervalo mediano) y se despierta con la siguiente salida, cada vez. El que llega trae pelaje raro y hay postal. En agosto, la misma escena para las dos. El cuarto de ilustre que deja libre lo ocupa Gaspara.
- *Resultado:* antes llegaba una vez, hacia el día 33. Ahora: floja 4,3 veces al año, normal 3,4, animada 1 (en el 70 % de las partidas). Tras un mes sin correr, la escena aparece en **35 de 40 vueltas** (antes, en más de la mitad de las partidas ya había venido).

### 17.2 Problemas importantes

| # | Veredicto | Qué cambié o por qué no |
|---|---|---|
| **I1** · Comparación visible | **Aceptado, una parte con ajuste** | Las obras y los cuartos cerrados solo se ven en tu zapatilla; la de la otra, pequeña y con sus cuartos abiertos. «+0,8 km para Cristina» lo ve quien corre; quien recibe, una vez a la semana en el resumen. Los ilustres pasan su primera semana de visita en la otra posada (en el sillón de la posadera, no en el recibidor: ver G2) y Abu va a la posada con menos ilustres. |
| **I2** · Fugas de presión | **Aceptado** | El rebose del tarro va a la hucha y desaparece el aviso de «tarro lleno». «Buenos días, posada» sin puntos (`PTS_SALUDO = 0`). El deseo bloqueado lleva candadito, y los km solo salen en la hoja. Bartolo pide salir al amanecer o al atardecer. |
| **I3** · Las cifras no demuestran el equilibrio | **Aceptado** | Nueva política austera en la simulación (15.3): el núcleo se lleva la mitad de lo ganado y el resto son caprichos, y así se dice. El compromiso de 4 actualizaciones en 2027 está dicho en voz alta en la sección 5. Obras a 200 y 450. El barrio, como sumidero. |
| **I4** · Deseo bloqueado frente a «eliges estilo» | **Aceptado** | Las tres reglas: como mucho a 2 salidas, el ojal reservado para su estilo («Melchora la está esperando») y uno por posada. Programado en la simulación (`bloqueado_posible`, `reserva_estilo`). |
| **I5** · La importación se come la primera salida | **Aceptado en parte** | Las carreras de diciembre van a «Antes de las posadas» y suman 0 km. **No traen un huésped de bienvenida aparte**: el 6 de enero solo hay un cuarto, ocupado por Melchora, así que ese huésped pasaría su primera noche de paso, justo lo contrario de lo que queremos. En su lugar, el huésped de la primera salida «viene siguiendo tus carreras de diciembre». |
| **I6** · Lazos raros | **Aceptado** | Umbrales 1, 2, 4, 6, 9, 12 y 16. «¿Corremos el jueves?» por el buzón, sin recordatorio ni registro si no sale. La semana de lazo sigue en el viajero. La invitación no está simulada (solo puede subir el número de lazos). |
| **I7** · No hay segunda capa | **Aceptado** | El barrio en la v1.3, simulado como sumidero (se lleva un 5-6 % del gasto y deja a la animada con 3,7 días sin nada útil al año; sin el barrio, la v2 daba 21). Cartas encadenadas en la v1.3, sin simular. |
| **I8** · Huecos técnicos | **Aceptado** | (1) Azar determinista sembrado con `runId` y `guestId` (2.4). (2) Adyacencia: solo la otra habitación de la misma altura; la posadera no cuenta (2.1, simulada con `PAREJAS_PARED`). (3) Lista de espera e ilustres en transacción sobre `pairs/main` (2.2 y 14). (4) La cama toma el estilo del papel y no suma por sí misma. (5) En 390 px, tu zapatilla grande y la de la otra pequeña. |

### 17.3 Problemas menores (todos aceptados)
- **Sets:** se dice que llegan hacia la primavera y no se venden como puzle del principio (3.6).
- **«Un deseo cada 5 días»** corregido: el 2.º y el 3.º al día siguiente, luego 5, y la golosa 3 (1.3).
- **Propina de cortesía:** eliminada.
- **Nieves:** «5 km en una semana».
- **Almacén:** se agrupan las piezas iguales y se usa con los de paso, los deseos abiertos y el barrio. En la normal, 109 deseos al año se cumplen con él.
- **Teñidos:** 1 por diseño y fuera de todo «te faltan».

### 17.4 Fallos de la simulación

| # | Estado | Cómo |
|---|---|---|
| S1 · El +3 desaparece al cumplir | Corregido | `g.cumplido` guarda el objeto del último deseo, y la hojita «Lo que pidió» cuenta mientras siga en el cuarto, con el suelo de contento (`valor`) |
| S2 · «Días sin nada que hacer» ciego | Corregido | Nueva métrica `utiles()`: sin teñidos ni ejemplares de colección, y con «un mueble que cambiaría la cara de alguien». Ya detecta días vacíos (floja 9,5; animada 3,7; estrés 45) |
| S3 · El saldo lo fija el bot | Corregido | `--politica austera` y la lectura de 15.3 |
| S4 · El banco pasaba de 3 | Corregido | El banco nunca supera los cuartos libres; el desborde es de paso o lista |
| S5 · Abu siempre a Mei | Corregido | Va a la posada con menos ilustres |
| S6 · 60 monedas por mudanza | Corregido | `REGALO_5_CORAZONES = 0` |
| S7 · Temporada pasada a cero | Corregido | `sumar_temporada` rellena todas las pasadas |
| S8 · La cuenta de cristal cuenta como novedad | Corregido | `abrir_paquete` devuelve si hubo novedad |
| S9 · El viajero regala teñidos | Corregido | Se excluyen |
| S10 · Lo no simulado | En parte | La importación ya no suma km (no hay nada que simular); el desbordamiento es la lista de espera y está simulado; la adyacencia real, también. Siguen sin simular los regalos de deseo, la noria y el recuerdo de especie (todos suman a favor del jugador) |
| S11 · Ritmo de Tula | Corregido | 21 días o 2 × el intervalo mediano, cada vez |

### 17.5 Las doce decisiones abiertas

| # | Respuesta de la crítica | Veredicto |
|---|---|---|
| 1 | Mantener la permanencia, quitar el pago, que se ofrezcan y que el barrio se vea entero | **Aceptado** (G3) |
| 2 | Propina al instalarse: la primera noche por adelantado, al doble de la cara | **Aceptado**: 12, 17 o 22 |
| 3 | Mantener 3 días; el rebose, a la hucha; sin aviso de tarro lleno | **Aceptado** |
| 4 | 6 habitaciones | **Aceptado** |
| 5 | Desbordamiento preferente como «venía hacia aquí», obras a 200 y 450, ayuda en el resumen del domingo, nada de pagar obras a escondidas | **Aceptado**. El desbordamiento es la lista de espera común (2,7-2,9 huéspedes al año para la floja de la pareja asimétrica) |
| 6 | Dos niveles de lazo, umbrales nuevos y «¿Corremos el jueves?» | **Aceptado** |
| 7 | Deseo bloqueado con sus tres reglas y sin km en el bocadillo | **Aceptado** |
| 8 | Ningún rasgo en la v1; 4 en la v1.1; los de vecinos cuando la adyacencia esté probada | **Aceptado**: los otros 4, en la v1.2 |
| 9 | Gaspara para Cristina, o Melchora de visita | **Aceptado**, con las dos opciones por orden |
| 10 | Separar «lo que piden» de «lo nuevo», teñidos fuera, 1 teñido por diseño | **Aceptado** |
| 11 | Zapatilla, con los nombres separados | **Aceptado** |
| 12 | La v1 como bucle mínimo y pulido; si sobra tiempo, el viajero mínimo | **Aceptado en parte** (G1: las 6 habitaciones y 6 prendas) |

### 17.6 Cambios de `GameConfig`

| Clave | Propuesta de la crítica | Aplicado |
|---|---|---|
| Ojal de la H2 / H3 / H4 | 1.ª salida / 6 / 14 | **Sí** (`HAB_PRIMERA_SALIDA`) |
| Página de los 14 km | 10 | **Sí** |
| `BANCO_MAX` | 1 + huésped de paso | **Sí, generalizado**: el banco tiene tantos sitios como cuartos libres, más `DE_PASO_MAX = 1` y `LISTA_ESPERA_MAX = 3` |
| `REGALO_5_CORAZONES` | 0 | **Sí** |
| `COSTE_MEJORA` | 200 / 450 | **Sí** |
| Suelo de cara | contento | **Sí** (`SUELO_LO_QUE_PIDIO`) |
| `ESPERA_DESEO` | 1 para los dos primeros, 5 después | **Sí** (`ESPERA_DESEO_RAPIDA = 1`) |
| Propina al instalarse | 2 × tarifa | **Sí** |
| Rebose del tarro | a la hucha | **Sí** (`REBOSE_A_HUCHA`) |
| `PTS_SALUDO` | 0 | **Sí** |
| `DIAS_CALMA_TULA` | 21 o 2 × intervalo, cada vez | **Sí** |
| `LAZO_UMBRALES` | 1, 2, 4, 6, 9, 12, 16 | **Sí** |
| Proyectos | monedas + vecinos | **Sí** |
| Km importados | 0 | **Sí** |
| `VARIANTES_POR_DISENO` | 1 | **Sí** |
| *(mío)* Ojal de la H5 | — | **De 44 a 32 km**, y la ropa de 32 pasa a 44 |
| *(mío)* `PTS_DESEO_ESTILO` | «un corazón extra» | **8** (en vez de 5), por el ritmo de rotación (G4) |

### 17.7 Lo que la crítica pidió no tocar
Se mantiene todo:
- cada salida trae a alguien;
- correr no da monedas;
- techo de 6 y obras;
- 25 % de ayuda;
- nunca caras tristes y la cara en vivo al arrastrar;
- sellos que no se rompen y regalos de fiesta;
- nada caduca;
- las monedas no se regalan;
- las fiestas personales;
- las estadísticas con sus interruptores;
- el buzón y el huésped `g_<runId>`.

Lo único tocado es la curva de habitaciones de la normal, que la crítica consideraba buena (días 3, 13, 27, 64 y 107). La he adelantado (2, 8, 18, 43 y 107) precisamente por G2.

---

## 18. Respuesta a la crítica 2

La crítica 2 (`critica-2.md`) daba por resueltos cinco de los seis problemas graves y encontraba tres nuevos, más el de siempre: el alcance. **Lo acepto todo**, con un añadido mío para que el umbral de encantado no deje a nadie fuera en enero. Las cifras «antes» son las de la crítica; las «después», de la simulación v3 (sección 15) y de `respuesta-2-pruebas.py`.

**Resumen:** N1-N5 aceptados; los 8 recortes de alcance aceptados; los 4 puntos P1 cerrados en este documento (el estilo lo elige el usuario); P2 aplicado entero; P3 en las decisiones abiertas; S12-S14 corregidos; las 6 respuestas a las decisiones abiertas, aceptadas.

### 18.1 Problemas nuevos

| # | Veredicto | Qué cambié | Resultado |
|---|---|---|---|
| **N1** · La lista de espera no funciona | **Aceptado** | **Se quita la lista.** El de paso se va con su postal. **Desbordamiento directo desde la v1.1:** sin cuarto aquí y con cuarto en la otra posada, pasa la noche de paso en la tuya (tú te quedas su propina y su postal) y por la mañana cruza el lazo: «venía hacia aquí». Va por el buzón. Los ilustres no son nunca de paso: esperan en el **sillón de la posadera** (uno por posada). | La floja de la pareja asimétrica recibe **2,5 huéspedes al año** por el desbordamiento (2,8 con la de 40 km al mes), igual que prometía la lista, sin cola ni «2 viajeros quieren volver» durante 11 meses. Los ilustres esperan en el sillón **0 días de mediana**: alguien de casa les cede su cuarto en la misma visita. Una estructura menos en `pairs/main` y ninguna transacción de lista. |
| **N2** · La economía depende de decir «sí» a las mudanzas | **Aceptado** | **Caprichos de casa** (v1.1): los de casa piden un deseo cada 10 días, con propina 10 y sin amistad. `CAPRICHO_ESPERA = 10`, `CAPRICHO_PROPINA = 10`. Y la simulación enseña siempre la sensibilidad (S14). | Con una jugadora que acepta 1 de cada 5 mudanzas, los deseos pasan de 73 a **215 al año** y los ingresos suben un 17 %. Con la jugadora simulada (3 de cada 4), un 9 % más de ingresos que en la v2 y el saldo igual: los sumideros lo absorben. La floja, que tiene muchos de casa, pasa de 40 a 101 deseos al año y de 9,5 a 2 días sin nada útil. |
| **N3** · El azar no es determinista | **Aceptado, en la simulación y en la app** | **Simulación:** todo recorrido de un conjunto se ordena antes de sortear o desempatar (`cat_ord`, claves con `id` en los `sorted`). **App:** solo la dueña calcula y escribe su posada; la otra la lee y no recalcula; semillas con SHA-256 y sorteos sobre listas ordenadas por `id`; regalar un deseo solo vale para deseos ya escritos (2.4). El worker de 15 minutos aplica también la noche, para que la posada que ve la otra esté al día. | `respuesta-2-pruebas.py azar`: la salida es **idéntica** con `PYTHONHASHSEED` 0, 1 y 2. Los encantados se publican como media de 30 partidas con su dispersión (±15-25 puntos entre partidas), no como un dato exacto. |
| **N4** · «Elige su cuarto» casi desaparece | **Aceptado** | La **pista de estilo del de paso desde la v1.1** (no desde abril): 20 con la categoría, 30 si además es de su estilo. Una sola regla. | En la normal, 5,8 de los 38 de paso al año se van con la pieza de su estilo; en la animada, 18 de 73. Hay una pequeña decisión: ¿lo del almacén o la pieza de su estilo? |
| **N5** · El inventario de arte no cuadra | **Aceptado** | Tabla nueva, pieza a pieza (19.7): unas 90. Entran el papel de carta, la alfombra de Oriente, 4 pegatinas, 5 iconos de categoría y 3 pegatinas de estilo. Salen Gaspara, la pose de dormir y el candadito (el deseo bloqueado pasa a la v1.1). El recuerdo de especie se apunta en silencio y se entrega en la v1.1. | — |

### 18.2 Mi añadido: «se siente en casa» en dos pasos
- **El problema.** Con `UMBRAL_ENCANTADO = 11` y un solo +1 por «se siente en casa», un huésped de gusto **lectura o plantas** no puede llegar a encantado en la v1: en enero solo hay una pieza de esas categorías, y su máximo es 10. Son 2 de cada 5 huéspedes, y la animada solo tenía encantados al 1 % en enero.
- **El cambio.** «Se siente en casa» da +1 tras su primer deseo cumplido y **+1 más tras el tercero** (`SE_SIENTE_EN_CASA = [1, 3]`). Premia el cariño (cumplirle deseos), no solo decorar.
- **El resultado** (normal): encantados en enero, del 3 al 14 %; en marzo, 55 % (la v2 daba un 65 %, y con umbral 10 serían más del 70 %); en junio, 92 %. Encantado sigue pidiendo su estilo y la comodidad: lo que pidió (3) y sentirse en casa (2) suman 5, y faltan 6.
- **Lo que no consigue:** en verano la normal vuelve a tener encantados a casi todos. Lo acepto: a esas alturas el reto ya no es la cara, sino las obras, el barrio y cada recién llegado, que empieza de cero.

### 18.3 Alcance de la v1

| Recorte (crítica 2, 5.4) | Veredicto | Dónde queda |
|---|---|---|
| 1 · El GPS propio, a la v1.1 | **Aceptado** | Carreras de la v1: distancia, tiempo, ritmo e histórico. Lo que hay que decirle a Cristina, en 8.1 |
| 2 · Decorar tocando en vez de arrastrando | **Aceptado** | 1.2 y pantalla 11 |
| 3 · Fuera la lista de espera | **Aceptado** | N1 |
| 4 · El deseo bloqueado y la reserva de ojal, a la v1.1 | **Aceptado** | 3.4 (`BLOQUEADO_DESDE`) |
| 5 · Importar carreras de diciembre, a la v1.1 | **Aceptado** | Onboarding (10) y 13.2 |
| 6 · Gaspara, fuera | **Aceptado, sin la coronita de papel** | El primer huésped de Cristina es un común; Melchora le manda el roscón y una postal el día 7. Sin la coronita: sería una pieza anclada a 4 cabezas distintas |
| 7 · La notita, a la v1.1 | **Aceptado** | En la v1, las 4 pegatinas |
| 8 · 3 poses de posadera y 2 de huésped, animación en código | **Aceptado** | 19.7 |

**«La v1 en una página»** está en 19.1, y el calendario día a día, en 19.6.

### 18.4 Lo pendiente (sección 6 de la crítica)

| Punto | Estado |
|---|---|
| P1.1 · Elegir el estilo | **Del usuario.** Es la decisión abierta 1 (sección 16). El inventario de 19.7 vale para cualquiera de los 4 |
| P1.2 · Recortes y «La v1 en una página» | Hecho (18.3 y 19.1) |
| P1.3 · Quitar la lista de espera | Hecho (N1) |
| P1.4 · Determinismo | Hecho (N3), con las salidas guardadas regeneradas |
| P2.5 · Caprichos de casa | Hecho (N2) |
| P2.6 · `UMBRAL_ENCANTADO = 11` | Hecho, con «se siente en casa» en dos pasos (18.2) |
| P2.7 · Pista de estilo del de paso desde la v1.1 | Hecho (N4) |
| P3.8 · La floja en enero | Abierto: el viajero mínimo, si sobra un día (13.6 y 16.2). Confirmado: 11 de 30 partidas sin salir antes del 1 de febrero |
| P3.9 · El barrio no pasa del verano | Aceptado como compromiso (13.4 y 16.6) |

### 18.5 Fallos de la simulación

| # | Estado | Cómo |
|---|---|---|
| S12 · Recorridos de `set` | Corregido | `cat_ord()` (el catálogo ordenado, en caché) en `nuevo_deseo`, `comprar`, `utiles`, el viajero y los eventos; claves `(precio, id)` en todos los `sorted` por precio; el almacén, ordenado. Comprobado con tres `PYTHONHASHSEED` |
| S13 · El primer deseo de Melchora | Corregido | El 6 de enero las dos abren siempre la app (es el onboarding): el primer deseo se cumple en el 100 % de las partidas |
| S14 · `PROB_ACEPTAR_MUDANZA` | Corregido | `--encariñada` (acepta el 20 %) y el bloque de sensibilidad al final de la salida estándar (15.4) |
| *(mío)* · El de paso se despedía por la noche | Corregido | Ahora se despide **por la mañana**, antes de las carreras del día, como dice el GDD. Antes, una salida al día siguiente encontraba el recibidor ocupado |
| *(mío)* · Tests del motor | Nuevo | `--traza`: un JSON con las entradas, las decisiones y el estado de cada día, para comparar el motor en Kotlin con la simulación (19.3) |

Las pruebas de la crítica en `critica-2-pruebas.py` siguen funcionando salvo `caprichos`, que parcheaba la línea que ya no existe (su propuesta ya está dentro).

### 18.6 Las decisiones abiertas de la v2

| # | Respuesta de la crítica | Veredicto |
|---|---|---|
| 1 | Rotación sin tope: el tope es el «todavía no», que con los caprichos ya no sale caro | **Aceptado** |
| 2 | Umbral 11 | **Aceptado**, con 18.2 |
| 3 | El de paso es un trámite amable; con la pista de estilo, una pequeña decisión | **Aceptado** (N4) |
| 4 | El 40 % con cuarto en el acto los primeros 60 días basta | **Aceptado** (41 % en la v3) |
| 5 | Lista de 5: no; la lista, fuera | **Aceptado** (N1) |
| 6 | El barrio llega a tiempo, si no pasa del verano | **Aceptado** |

---

## 19. Plan de implementación v1

Todo lo de esta sección es **solo para el 6 de enero**. Lo demás del documento llega después (sección 13) y no hace falta leerlo para programar la v1.

### 19.1 La v1 en una página (las reglas que se programan)

**Carreras**
- Health Connect: `ExerciseSessionRecord` de correr (y su `DistanceRecord`) desde el 6 de enero de 2027, hora de España. No se importa nada anterior.
- Cuenta si mide 1 km o más, o dura 10 minutos o más. Se descarta si el ritmo medio es de menos de 3:00 min/km.
- Km contados: como mucho 8 por carrera y 10 por día. Solo las 2 primeras carreras del día traen huésped.
- Sin duplicados: clave `hcRecordId`, se ignora lo que tenga `dataOrigin` de la propia app, y cada carrera se marca `procesada`.

**Tus cordones** = tus km contados + 0,25 × los de la otra.

| Km | Premio | Km | Premio |
|---|---|---|---|
| 0 | Habitación 1 + página 1 de tu estilo favorito | 22 | Página (eliges estilo) |
| 1.ª salida | Habitación 2 | 27 | Color de los cordones (2) |
| 6 | Habitación 3 | 32 | Habitación 5 |
| 10 | Página (eliges estilo) | 38, 44, 50, 56 y 63 | «Llega en la próxima versión» (se guarda el premio) |
| 14 | Habitación 4 | 70 | Habitación 6 |
| 18 | Sombrero de paja y pañuelo de lunares (a la venta) | | |

**Llega alguien** (al procesar cada carrera, en este orden)
1. Avanzan tus cordones (puede abrir un cuarto, que ya es para él).
2. Quién: una especie común (erizo, liebre, ratón o rana; las que aún no están en el álbum pesan ×4), un estilo (bosque, huerta o dulce), un gusto (luz, textil, plantas, lectura o golosinas), un pelaje (1 de 3) y un nombre. Semilla `"<runId>|huesped"`.
3. Dónde: si hay un cuarto libre que no esté reservado → **banco** («elige su cuarto»). Si no, y el recibidor está libre → **de paso**. Si no → deja su postal en el mostrador y sigue su viaje.

**Instalarse.** La jugadora toca un cuarto libre (cada uno enseña la cara que pondría). Paga la primera noche al doble de esa cara: 12, 17 o 22. Su primer deseo sale en el acto.

**El huésped de paso.** Deseo rápido: una categoría (su gusto). Se cumple prestándole una pieza de esa categoría del almacén (vuelve al almacén) o comprando una (se queda en el almacén). A la mañana siguiente de atenderlo, o tras su segunda noche, se va: **20 monedas si se cumplió, 8 si no**, y una postal.

**Deseos** (uno a la vez; no caducan; nunca algo que ya está en su cuarto)
1. Concreto: algo de su gusto, de 90 o menos, ya desbloqueado.
2. Abierto: su gusto, con la pista de su estilo.
3. Concreto: algo de su estilo, ya desbloqueado.
4. Abierto: su gusto (50 %) u otra categoría, con la pista de su estilo.
5. Concreto: una de las 2 piezas más caras de su estilo.
6. Y siguientes: se alternan abierto y concreto (de su estilo o su gusto).
- El 2.º y el 3.º llegan **al día siguiente** de cumplir el anterior; los demás, **5 días** después.
- Cumplir: **+25 monedas y +5 de amistad**; un abierto con una pieza de su estilo: **+40 y +8**. Se apunta el objeto como «lo que pidió».

**Felicidad** (puntos del cuarto para ese huésped)
- **Lo que pidió:** +3 si el objeto de su último deseo cumplido sigue en el cuarto, y entonces la cara es **como mínimo contento**.
- **Lo suyo:** +1 por pieza o papel de su estilo (máx. +3) y +1 por pieza de su gusto (máx. +2).
- **Comodidad:** +1 si hay una luz y +1 con 3 muebles.
- **Se siente en casa:** +1 con 1 deseo cumplido y +2 con 3.
- **Caras:** 0-4 a gusto (6 monedas por noche y +1 de amistad), 5-10 contento (8,4 y +2) y 11 o más encantado (10,8 y +3). En pantalla, «6», «8» y «11».

**La noche** (se calcula al abrir, al procesar una carrera y en el worker de 15 minutos, por cada día natural que haya pasado)
- Cada huésped suma su tarifa al tarro y su amistad según su cara; si le toca, piensa un deseo.
- El tarro guarda como mucho **3 días** del ingreso diario; lo que rebosa va a la hucha común (`pairs/main.hucha`).
- **Recoger** el tarro: el 90 % a tus monedas y el 10 % a la hucha.
- Corazones: 12 puntos (2 ♥: postal y te cuenta su gusto) y 30 (3 ♥: carta). Los de 55 y 90 se guardan y sus escenas llegan en la v1.1.

**Tienda y ropa.** Comprar lleva el mueble al almacén; decorar es tocar un hueco y luego un mueble. Ropa: bufanda de cordón (ya la tienes), diadema de flor 60, gorro de lana 80, corona de Reyes 100, y desde el ojal de 18 km, sombrero de paja 90 y pañuelo de lunares 70.

**Onboarding.** 150 monedas de bienvenida. A Mei le llega Melchora (dulce, golosinas), que pide el tarro de galletas (30); a Cristina, un común. El 7 de enero, Melchora le manda a Cristina el roscón y una postal por el buzón.

**La otra.** Su posada en solo lectura, sus carreras (con lo que ella comparta), aviso de sus carreras y 4 pegatinas para dejarle por el buzón.

**Contadores en silencio** (se escriben desde el día 1 y se entregan el 1 de febrero): días de lazo, semanas con salida, km de las dos por temporada y por semana (viajero), recuerdos de especie (el primer 3 ♥ de cada especie) y fechas de salida (para Tula).

### 19.2 Firestore (v1)
Una sola regla de oro: **cada una escribe solo su posada; la de la otra se toca por el buzón.** Toda la posada es **un único documento**, así que cada cambio es una transacción sobre un documento (unos 20-40 KB, muy lejos del límite de 1 MB). Esto sustituye, para la v1, el reparto en subcolecciones de 2.2.

```
pairs/main
  miembros: [uidMei, uidCristina]
  hucha: {bote: double}                                 ← FieldValue.increment
  silencio: {lazos: int, ultimoLazo: "2027-01-12",
             kmTemporada: {invierno: double},
             viajero: {"2027-W02": {km: double, salieron: {uid: true}}}}
  contenidoMinimo: int                                  ← para «actualiza la app para verlo»

users/{uid}
  nombre: string
  posadera: {especie: "gata"|"ardilla", pelaje: 0-4, marca: "antifaz"|"pecas"|"calcetines"|null,
             nombre: string, frase: 0-5, estiloFavorito: "bosque"|"huerta"|"dulce"}
  ropa: {tiene: [ropaId], puesta: {cabeza: ropaId|null, cuello: ropaId|null}}
  comparte: {distancia: bool, tiempo: bool, ritmo: bool, parciales: bool, ruta: bool}   ← «lo ve la otra»

posadas/{uid}                                           ← un documento; solo lo escribe su dueña
  v: int                                                ← versión: +1 en cada transacción
  contenido: int                                        ← contenidoVersion de la app que escribió
  monedasC: long                                        ← en céntimos de moneda; se ve la parte entera
  tarro: {acumuladoC: long, ultimaNoche: "2027-01-12"}
  cordones: {kmPropios: double, kmOtra: double, ojal: int, primeraSalida: bool, guardados: [premioId]}
  catalogo: [itemId]  almacen: {itemId: int}  coleccion: [itemId]
  habitaciones: [{id: "h1".."h6", nivel: 1, papel: itemId|null, muebles: [itemId], huesped: guestId|null}]
  huespedes: {guestId: {especie, nombre, pelaje, estilo, gusto, rasgo, estado: "banco"|"residente",
                        llegada: timestamp, runId, amistad: int, n: int,
                        deseo: {tipo: "concreto", item} | {tipo: "abierto", gusto, estilo} | null,
                        esperaHasta: "2027-01-13", cumplido: itemId|null, deseosCumplidos: int}}
  dePaso: {guestId, ficha: {...}, llegada: "2027-01-12", gusto, atendido: bool,
           resultado: 0|1, prestado: itemId|null} | null
  silencio: {semanas: ["2027-W02"], recuerdos: [especie], salidas: ["2027-01-12"]}
posadas/{uid}/album/{id}                                ← solo se añade: especies vistas, visitantes de paso,
                                                          postales y cartas
runs/{runId}                                            ← lo que puede ver la otra
  uid, fuente: "health_connect", hcRecordId, inicio, fin, distanciaM, tiempoMovS, kmContados,
  procesada: bool, llegada: {guestId, especie, destino: "banco"|"paso"|"sigue"}
  + solo los campos que `comparte` permite (ritmo, parciales, ruta). Las calorías nunca se suben.
buzon/{id}: {tipo: "pegatina"|"regalo", de, para, datos, creadoEn, aplicadoEn: timestamp|null}
eventos/{id}: {tipo, uid, ts, datos}                    ← el feed; se leen los 50 últimos
config/game: {CLAVE: valor}                             ← sobrescribe GameConfig sin publicar un APK
```

**Reglas** (resumen): `esMiembro()` = el UID está en `pairs/main.miembros`. Leer, cualquier miembro. Escribir `posadas/{uid}/**` y `users/{uid}`, solo `uid`. `runs`: crear y actualizar solo si `uid` es el tuyo. `buzon`: crear si `de` eres tú; actualizar solo `aplicadoEn` y solo si `para` eres tú. `pairs/main`: miembros, con incrementos.

### 19.3 Local (Room, DataStore y assets) y el motor

**Room**
| Tabla | Para qué |
|---|---|
| `carrera` | Caché de las carreras de las dos, con lo privado (parciales, ruta, pulso, calorías) que no sube |
| `hc_sync` | El token de cambios de Health Connect y la última lectura |
| `accion_pendiente` | Lo que la jugadora hace sin red (colocar, comprar, cumplir, atender, recoger), con un id: se aplica en la siguiente transacción. Las transacciones de Firestore necesitan red; la cola, no |
| `aviso_enviado` | Para los topes de avisos |
| `semana_stats` | Agregados por semana para el histórico |

**DataStore:** «lo veo yo» de cada dato, avisos por tipo, horas de silencio, última pestaña y última apertura.

**Assets** (`assets/contenido/*.json`, con `contenidoVersion = 1`): muebles, ropa, especies y nombres, ojales, textos de deseos, postales y cartas, frases de bienvenida.

**El motor** (módulo `:juego`, Kotlin puro, sin Android):
- `GameConfig` con los mismos valores que `simulacion.py`, fusionado al arrancar con `config/game`.
- `EstadoPosada` (data classes inmutables, el espejo de `posadas/{uid}`) y funciones puras:
  - `procesarCarrera(estado, carrera, kmOtra, azar)`;
  - `pasarNoches(estado, hastaDia, azar)`;
  - `aplicar(estado, accion)` para Recoger, Instalar, Colocar, Comprar, CumplirDeseo, AtenderDePaso y Vestir;
  - `caraSi(estado, huesped, cambio)` para el «pasaría a contento» en vivo.
  - Cada función devuelve el estado nuevo y una lista de **eventos** (llegada, corazones, ojal…), que la interfaz anima.
- `Azar` es una interfaz: `AzarSha256` en la app y `AzarGuion` en los tests.
- **Una sola puerta de escritura:** `PosadaRepo.avanzar(acciones)` = transacción que lee `posadas/{uid}`, llama al motor (noches, carreras nuevas, acciones pendientes) y escribe. La usan la pantalla, el worker y la cola sin red.
- **Tests de paridad:** `python simulacion.py --traza normal --semilla N --dias 26 > traza-N.json` para N de 1 a 5 (y una floja y una animada), en `src/test/resources`. El test reproduce cada traza: las carreras y llegadas, los deseos sorteados (por `AzarGuion`) y las decisiones de la jugadora (recoger, instalar, colocar, pagar, atender), en el mismo orden del día que la simulación (mañana, carreras, cordones, noche, abrir la app). En cada `estado` compara monedas y tarro (±0,01), km de cordones, ojal, habitaciones, almacén y, por huésped, puntos, corazones, cara y deseo. Si un cuarto está lleno, el mueble que sale es el que falta en el `estado` siguiente.

### 19.4 Pantallas de la v1 (22)

| # | Pantalla u hoja | Contenido |
|---|---|---|
| 1 | Dedicatoria | Carta que se abre y «Abrir la posada» |
| 2 | Entrar | Google, un toque (la pareja ya está creada) |
| 3 | Tu posadera | Especie (2), pelaje (5), marca (3), nombre, frase y estilo favorito (3 tarjetas, con el papel de cada estilo) |
| 4 | Permisos | Health Connect guiado, avisos y batería: 3 pasos |
| 5 | **La posada** | Monedas; tus cordones («3,2 km para abrir otra habitación»); tu zapatilla grande; la silueta de la otra con el lazo; recibidor con banco, butaca, mostrador y tarro; bocadillos; último aviso; «Salir a correr» (abre Samsung Health); barra de 4 pestañas |
| 6 | Hoja: ficha del huésped | Cara, corazones, 3 hojitas, gusto («???» hasta los 2 ♥), de qué carrera viene y su deseo |
| 7 | Hoja: elige su cuarto | Los cuartos libres se iluminan con la cara que pondría en cada uno |
| 8 | Hoja: deseo concreto | «Colocar» (del almacén o comprando) |
| 9 | Hoja: deseo abierto | Lo del almacén y lo de la tienda, con la cara de cada opción |
| 10 | Hoja: huésped de paso | Deseo rápido: prestar del almacén o comprar; despedida con postal |
| 11 | El cuarto ampliado (decorar) | 3 huecos con tiza y el papel; catálogo y almacén abajo; tocar un hueco y luego un mueble, con «pasaría a contento» en vivo |
| 12 | Tus cordones | Los ojales con el siguiente premio destacado; hoja «elige página» (3 estilos) |
| 13 | Tras correr | Ritual (3-4 s) → la llegada (rastro y llamada; caen los tablones si se abre un cuarto) → los cordones |
| 14 | Tienda | Muebles por páginas y ropa; el almacén como pestaña de la misma pantalla |
| 15 | Armario | Cabeza y cuello, con vista previa |
| 16 | La posada de la otra | El mismo dibujo en solo lectura, con «dejar pegatina» (4) |
| 17 | Huéspedes (álbum) | Quién vive aquí (las dos posadas), especies (4 y los ilustres en silueta), visitantes de paso con su postal y cartas |
| 18 | Carta o postal | Visor a pantalla completa |
| 19 | Carreras | Lista y totales de semana, mes y año; «Juntas este año» |
| 20 | Detalle de carrera | Distancia, tiempo, ritmo (apagado por defecto) y «trajo a…»; parciales y ruta solo si Health Connect los tiene |
| 21 | Ajustes | Mis datos («lo veo yo» y «lo ve la otra»), avisos y cuenta |
| 22 | Carta de bienvenida | Tras 7 días sin abrir: una hoja |

### 19.5 Orden de construcción
Cada paso deja algo que se puede probar; el arte entra en cuanto haya estilo, sobre pantallas que ya funcionan con cajas grises.
1. **Esqueleto**: proyecto `:app` + `:juego`, Navigation, Auth con Google, la pareja creada, reglas de Firestore probadas en el emulador.
2. **Health Connect** en un Samsung real: permisos, lectura, worker de 15 minutos, duplicados y topes. **Es el mayor riesgo: va el segundo día.**
3. **Motor** (`:juego`) con los tests de paridad. Sin pantallas.
4. **Repositorio**: `avanzar()` en transacción, la cola sin red, el buzón y la lectura de la posada de la otra.
5. **La posada con cajas grises**: jugable de punta a punta (llega alguien, elige cuarto, deseo, tarro).
6. **Hojas** 6-10 y **decorar** (11).
7. **Tras correr** (13), **cordones** (12), **tienda, almacén y armario** (14-15).
8. **La posada de la otra** (16), **álbum** (17-18), **Carreras** (19-20) y **Ajustes** (21).
9. **Onboarding** (1-4) y **avisos**.
10. **Arte** encima (19.7), en este orden: zapatilla y cuarto, posaderas, las 4 especies, muebles, interfaz, ropa y Melchora.
11. **Prueba con dos móviles**, carreras reales y APK.

### 19.6 Calendario (19 días útiles, con el Wrapped en paralelo)

| Días | Qué | Bloquea |
|---|---|---|
| 17-18 dic | **Elegir el estilo.** Crear el proyecto, Firebase y Auth | Todo el arte |
| 18-20 dic | Health Connect probado en un Samsung; worker y duplicados | El juego entero |
| 19-23 dic | Motor y tests de paridad (5 trazas de 26 días) | Pantallas jugables |
| 21-23 dic | Repositorio: transacción, buzón y cola sin red | — |
| 21-30 dic | Pantallas 5-16 con cajas grises y, en paralelo, el arte (primero la zapatilla, las posaderas y las 4 especies) | — |
| 29 dic-2 ene | Tras correr, onboarding, Carreras, álbum y avisos | — |
| 3-5 ene | Dos móviles, carreras reales, APK y entrega | — |

**Margen: 1-2 días.** Si se gasta, se recorta en el orden de 13.6. Si sobra, entra el viajero mínimo.

### 19.7 Lista de arte de la v1 (unas 90 piezas)
Todo vectorial y a mano. Los pelajes, los teñidos y las animaciones (balanceo, saltito, parpadeo, lluvia de corazones) van en código.

| Grupo | Piezas | N.º |
|---|---|---|
| **Posaderas** | Cuerpo de judía en 3 poses (de pie; brazos arriba, para saludar y celebrar; agachada, para recoger) · 2 cabezas (gata y ardilla) · 2 colas · 3 marcas en capa (antifaz, pecas, calcetines) | 10 |
| **Huéspedes comunes** | Erizo, liebre, ratón y rana en 2 poses (sentado, que vale para banco, butaca y cama; de pie con maleta) = 8 · 3 caras en capa (a gusto, contento, encantado) para los tres mamíferos + 3 para la rana = 6 · maleta (1, teñida por estilo) · 3 pegatinas de estilo para la maleta | 18 |
| **Melchora** | 2 poses y su corona | 3 |
| **Muebles** | 6 básicos (lamparita de pinza, cojín de retales, maceta de barro, pila de libros, tarro de galletas, alfombra redonda) · bosque 1 (farolillo de seta, manta de hojas, papel de helechos) · huerta 1 (candil de aceite, mantel de cuadros, papel de limones) · dulce 1 (lámpara magdalena, cojín con lazo, papel de fresas) · roscón de Reyes · alfombra de Oriente · la cama (plantilla que toma el color del papel) | 18 |
| **Ropa de la posadera** | Bufanda de cordón, diadema de flor, gorro de lana, corona de Reyes, sombrero de paja y pañuelo de lunares (ancladas a la cabeza o al cuello: un dibujo por prenda) | 6 |
| **Habitación** | Suelo, pared, ventana de nivel 1, tablones de obra y estantería del cuarto de la posadera | 5 |
| **Escenario** | Zapatilla en corte con sus 6 huecos de cuarto, recibidor y cuarto de la posadera (**la pieza más cara: 1 día**) · silueta pequeña de la otra (derivada) · lazo · mostrador · banco · butaca · tarro en 3 estados | 9 |
| **Interfaz** | Bocadillo · 5 iconos de categoría (luz, textil, plantas, lectura, golosinas) · hojita en 3 estados · corazón · moneda · 4 iconos de pestaña · zapatilla del botón «Salir a correr» · marco de postal · papel de carta · sobre de la dedicatoria · 4 pegatinas | 23 |
| **Total** | | **92** |

- **Fuera de la v1:** Gaspara, la pose de dormir, el candadito, los recuerdos de especie (se entregan en la v1.1) y todo lo de 12.2.
- **Si aprieta:** las 3 caras de la rana pueden ser las de los mamíferos con otra boca (−3), y la estantería de la posadera puede ser la del catálogo de bosque 2 adelantada (−1).

### 19.8 Antes de entregar (definición de terminado)
- `./gradlew test`: los tests de paridad pasan con las trazas de la simulación.
- Reglas de Firestore en el emulador: un UID ajeno no lee nada; una no puede escribir la posada de la otra.
- Una carrera real de Samsung de cada una llega a la posada en menos de 15 minutos con la app cerrada, sin duplicados, y la otra recibe el aviso.
- Dos móviles a la vez con la misma cuenta: decorar en los dos no pierde monedas.
- Sin red: decorar y cumplir un deseo, volver a tener red y que se guarde.
- El onboarding completo de las dos, con la dedicatoria, en un móvil limpio.
