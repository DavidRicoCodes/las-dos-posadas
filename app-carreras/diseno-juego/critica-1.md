# Crítica 1 · «Las dos posadas»

Revisión del `GDD.md` (versión 1, 16 de diciembre) y de `simulacion.py`. La escribe la crítica de juego; el GDD no se ha tocado.

## Veredicto en un párrafo

La base es buena y en lo grande está bien resuelta: cada salida trae siempre a alguien, correr no da monedas, el techo de 6 habitaciones es razonable, nada caduca y lo común suma sin bloquear. El problema de Walkr está resuelto de verdad: un mes sin correr baja los ingresos un 25 % y no rompe nada. Pero hoy el juego **está completo, no es divertido todavía**, por cuatro motivos:

1. El corazón del bucle, el deseo, es una sola acción: pagar lo que pide el huésped. No hay ninguna decisión detrás.
2. En los dos primeros meses la puerta se atasca: llegan más huéspedes de los que caben y el momento estrella acaba muchas veces en «espera en el banco».
3. «Se quedan» se convierte, a partir de verano, en elegir cada semana a quién se manda fuera, y encima te pagan por ello.
4. Hay demasiados contadores para dos jugadoras ocasionales que juegan 2-4 minutos.

Además, el alcance de la v1 no cabe en lo que queda hasta el 6 de enero. Todo tiene arreglo sin cambiar el concepto. Las propuestas van abajo, con números.

---

## 1. Cómo lo he probado

He ejecutado `simulacion.py` tal cual y luego con parches en memoria (no lo he modificado). Las pruebas se pueden repetir con `critica-1-pruebas.py`, que está en esta carpeta, con los modos que se indican en cada fila.

| Prueba | Modo | Resultado clave |
|---|---|---|
| Primer día y primera semana (pareja normal) | `primer_dia` | Tras el día 1: 1 habitación, unas 100 monedas y nada nuevo hasta que corra (la primera salida llega el día 4 de mediana). Tras 7 días, en 10 de 30 partidas hay alguien esperando sin cuarto. **El 20 % de las primeras salidas normales y el 65 % de las flojas miden menos de 3 km y no abren la H2**: el primer huésped de la primera carrera se queda sin cuarto. |
| Atasco de la puerta | `banco` | Aperturas de la app con alguien esperando sin cuarto en los primeros 60 días: **normal 62 %, animada 76 %, floja 37 %** (en el resto del año: 6 %, 23 % y 3 %). |
| Lo mismo, con habitaciones antes | `banco_var` (H2 con la 1.ª salida, H3 a 6 km, H4 a 14) | Baja a 41 %, 71 % y 12 %. Ayuda, pero no basta: hace falta otra pieza (G2). |
| Un mes sin correr (las dos normales, del 5 de febrero al 7 de marzo) | `mes_cero` | Ingresos de febrero: 940 frente a 1.271. H4 el día 44 en vez del 27 y H6 el 130 en vez del 107. Nada se rompe y la racha más larga sin estrenar nada es de 28 días. **Pero Tula ya había llegado en enero en 11 de 20 partidas**, así que cuando llega el parón de verdad no hay fiesta de vuelta. |
| Huecos de 10 días o más sin salir | `huecos` | Normal: **13 al año**, y el primero hacia el día 33. Floja: 7 (el primero, día 59). Animada: 8. Con estas corredoras, 10 días sin salir es su ritmo normal, no un parón. |
| Días de lazo | `huecos` | Floja 0, normal 6 y animada 19 al año. |
| Una corre unos 40 km al mes y la otra unos 3 | `asimetrica` | La de 40 tiene la H6 el día 47, todas las obras en agosto y el 100 % de encantados en diciembre. La de 3 tiene la H6 el día 138, un nivel medio de 1,9 y un 42 % de encantados. Ingresos de 2.100-3.200 frente a 500-1.200 al mes. **El 77 % del cordón de la floja viene de la ayuda del 25 %** (153 km de cordón con 35 km propios). |
| Las dos corren mucho (60-70 km al mes cada una, fuera del brief, como prueba de estrés) | `mucho` | El techo de habitaciones aguanta, **el dinero no**: saldo de 3.431 en diciembre, 44 días con monedas ociosas y un 23 % de días con 800 o más. Solo con la v1: 9.035 monedas y 101 días ociosos. 103 vecinos por posada. |
| Lo mismo sin las 60 monedas de despedida al echar raíces | `sin_regalo` | Saldo de diciembre: 361, y 0 días ociosos. La normal pierde entre un 5 y un 14 % de ingresos y tarda más en pagar las obras (110 días frente a 58). |
| La regla del GDD del +3 «mientras el objeto siga en el cuarto» | `deseo3` | La simulación no la aplica (ver S1). Con ella, los encantados de la normal pasan de 4 a 17 % en enero y de 22 a 58 % en marzo, con ingresos casi iguales. |
| Alternativa descartada: el huésped de casa se muda solo al barrio | `graduacion` | **La posada se vacía**: la normal tiene 6 habitaciones y 2,3-3,5 residentes de junio a septiembre; la floja, 0,9 residentes en 3,5-4,5 habitaciones. Confirma que los de casa tienen que quedarse en su cuarto (ver G3). |
| Almacén | — | La normal acaba el año con **101 piezas sin colocar** (regalos del viajero, de las fiestas y lo que se va retirando). |

---

## 2. Una semana real de cada una

### Mei, perfil normal, primera semana (6-12 de enero). Sale el jueves 3,4 km y el domingo 2,6 km
- **Miércoles 6 (Reyes).** Onboarding de 10 minutos: precioso. Melchora entra en la H1, pide el tarro de galletas, lo coloca, lluvia de corazones, 145 monedas.
  - Si importa sus carreras de diciembre (por ejemplo, 12 km), se abren de golpe la H2, la ropa del ojal de 6 km y la H3, y llega un huésped de bienvenida. **Su primera salida de verdad ya no abrirá nada** hasta los 14 km. Es el momento mágico, regalado antes de tiempo.
- **Jueves 7.** Corre a las 19:00 y abre la app: ritual, rastro, Eusebio llama a la puerta. El cordón cruza los 3 km, caen los tablones, la H2 se ilumina con la cara de Eusebio y lo coloca. Pide una pila de libros (30): la compra. **Es un momento redondo.**
- **Viernes 8.** Abre: el tarro tiene unas 14 monedas. Nadie pide nada (el siguiente deseo es a los 5 días). Puede comprar la lamparita para Melchora y ver cómo cambia la cara. Un minuto, flojo.
- **Sábado 9.** No abre.
- **Domingo 10.** Corre 2,6 km y llega Lola, la liebre. **No hay cuarto**: la H3 se abre a los 10 km y ella lleva 6. Lola espera en el banco. A la vez se abren las 2 prendas del ojal de 6 km, Tomasa se va con un regalo y cae el primer sello. **Cuatro cosas el mismo día y la principal acaba en espera.**
- **Lunes 11.** Melchora piensa su 2.º deseo, de su estilo (dulce). Si el estilo favorito de Mei es huerta, el bocadillo pide algo bloqueado: «se abre en el ojal de los 14 km». Pero ese ojal es de «eliges estilo», así que la promesa no está garantizada (ver I4). Llega el viajero nuevo.
- **Martes 12.** Tarro. Lola sigue en el banco.

**Lectura.** De los 7 días, 2 son de verdad buenos (el 6 y el 7). Entre carreras apenas hay nada. La segunda carrera, que es la que confirma el hábito, termina en «no cabe».

### Cristina, perfil flojo, una semana de finales de febrero. No corre; Mei sale una vez
Estado de partida: 3 habitaciones, una huésped de casa (2 al día), un topo con 3 ♥ y unas 170 monedas.
- **Lunes.** Abre, porque lleva 3 días sin entrar. El tarro está rebosando: unas 27 monedas. El topo pide la estantería de rama (140) y la compra: se queda con 57. Si en vez de eso el deseo está bloqueado, el bocadillo dice «te faltan 4,1 km» y **se queda así semanas sobre la cabeza del topo**.
- **Martes y miércoles.** No abre.
- **Jueves.** Aviso: «Mei ha corrido 4,2 km». Al abrir ve «Mei te ha echado una mano: +1,05 km». Saluda al recién llegado de Mei. Su propia posada no ha cambiado.
- **Viernes y sábado.** No abre.
- **Domingo.** Tomasa se va con un mueble común (4,2 km en la semana, sin lazo). A Cristina no le cae sello. Sin drama, pero tampoco hay nada.

**Lectura.** Es amable y no culpa, que es lo importante, pero es muy fina: dos visitas, recoger y un deseo que se resuelve pagando. Lo que más se mueve en su semana es lo de Mei. Si Mei corre de 6 a 8 veces al mes, Cristina recibe de 6 a 8 avisos de «Mei ha corrido» y de 6 a 8 «te ha echado una mano». Con eso se siente acompañada o se siente llevada a cuestas, según el día.

---

## 3. Problemas graves (por orden)

### G1. El alcance de la v1 no cabe en el plazo
**Qué pasa.**
- Hoy es 16 de diciembre. Según `PLAN.md`, la fase de juego va del 21 al 28 de diciembre (8 días), con el Wrapped en paralelo y el pulido del 29 al 5.
- La v1 del GDD tiene unos 20 sistemas: Health Connect y GPS con servicio en primer plano, transacciones, buzón, felicidad, 8 rasgos, decorar arrastrando con vista previa, tienda, almacén, armario de 4 huecos, viajero, sellos, lazo, hucha, proyecto, álbum, estadísticas con parciales, onboarding y avisos.
- En arte son unas 140 piezas vectoriales: posaderas en 5 poses con ropa que se adapta a cada pose, 5 especies × 3 poses + caras, 3 ilustres, 23 muebles + camas, 11 prendas, zapatillas en corte con obras, ventanas, cielos, tarro, iconos, pegatinas y sellos.
- No sale con calidad. Lo que salga, saldrá sin pulir, y el pulido es lo que vende un juego cozy.

**Propuesta: la v1 son las tres primeras semanas, perfectas. El resto se registra en silencio y se entrega después.**
- **Regla de oro:** todo contador que dé premios **se guarda desde el día 1** en Firestore (lazos, semanas con salida, km de las dos por temporada, km juntas y lo que va a la hucha), aunque su pantalla y sus premios lleguen en la v1.1. Al instalar la v1.1, hacia el 1 de febrero, se entregan de golpe con una escena: «Mientras construíamos, el cordón ha ido guardando esto para vosotras». Es un efecto de nuevo comienzo gratis y no se pierde nada.
- **Sistemas de la v1:**
  - Health Connect (el GPS propio, en beta o en la v1.1);
  - llegada con un solo sitio en el banco y huésped de paso (G2);
  - habitaciones 1-4;
  - felicidad simplificada (luz, 3 muebles, estilo, gusto y deseo, con suelo de «contento»: G6);
  - deseos;
  - tarro;
  - amistad hasta 3 ♥ con carta (el primer huésped llega a 5 ♥ hacia el 5-10 de febrero, cuando ya estará la v1.1);
  - cordón hasta 32 km;
  - tienda;
  - armario con 2 huecos (cabeza y cuello);
  - ver la posada de la otra y dejar pegatinas;
  - estadísticas con interruptores;
  - onboarding;
  - los 2 avisos sociales.
- **Contenido de la v1:**
  - 3 estilos en lugar de 5 (bosque, huerta y dulce: los huéspedes de la v1 solo salen con esos tres);
  - básicos + 3 páginas 1 + roscón = unos 16 muebles;
  - 4 especies comunes, Melchora (y Gaspara si da tiempo, decisión 9);
  - 5 prendas;
  - 4 caras de habitación: suelo, pared, cama y una ventana.
  - En total, unas 60 piezas.
- **Lo que va a la v1.1 (1 de febrero):**
  - obras (la animada llega al permiso de los 38 km hacia el día 25; el GDD ya prevé «llega en la próxima versión»);
  - 5 ♥ y echar raíces;
  - viajero, sellos, lazo con premios, hucha y proyecto;
  - rasgos;
  - Tula y Bartolo;
  - marinero y noche.
- Mover el ojal de exterior (18 km) más tarde, o cambiarlo por ropa: la animada llega en unos 10 días y no conviene un «próxima versión» tan pronto.

### G2. La puerta se atasca al principio y la primera carrera puede acabar sin cuarto
**Qué pasa.**
- La H2 está a 3 km: el 20 % de las primeras salidas de la normal y el 65 % de las de la floja no llegan.
- Después llegan más huéspedes de los que caben, porque nadie se hace de casa antes de unas 4 semanas. En los primeros 60 días, el **62 % de las aperturas de la normal (76 % de la animada) tienen a alguien esperando sin cuarto**.
- Quien espera no paga, no pide y no se le puede elegir cuarto. Es decir, el momento estrella («elige dónde lo pones, mira su cara») no ocurre.
- En la cronología de ejemplo, Tula llega a Mei, no cabe y cruza a la posada de Cristina. El ilustre más importante del tono se le escapa a quien lo despertó.

**Propuesta (dos piezas que se complementan):**
1. **La H2 se abre con la primera salida, mida lo que mida.** La H3, a 6 km y la H4, a 14 km; la página de los 14 baja a 10 y el resto se queda igual. Garantiza que la primera carrera de cada una termina en «elige su cuarto». Probado: el atasco baja a 41 % (normal) y 12 % (floja).
2. **Huésped de paso** (lo que el usuario llamó «visitantes»): si alguien llega y no hay cuarto libre, se queda **una noche en el recibidor**.
   - Trae un **deseo rápido abierto** («algo para leer») que se cumple con cualquier pieza del almacén (gratis) o comprando.
   - Si se cumple, deja una propina de 20 y una postal; si no, deja 8 de propina.
   - Al día siguiente se va y **se apunta a la lista de espera con prioridad**: vuelve para quedarse con la siguiente salida de cualquiera de las dos en cuanto haya cuarto.
   - Ventajas:
     - es el bucle de Animal Restaurant (llega, pide, si lo tienes paga más y se va);
     - le da uso a las 101 piezas del almacén;
     - quita el estado muerto del banco;
     - sigue cumpliendo «cada salida trae a alguien».
   - El banco baja a 1 sitio (el de «elige su cuarto»).

### G3. «Los animalitos se quedan» se convierte en desahucios semanales, y pagados
**Qué pasa.**
- Una pareja normal manda unos 40 huéspedes por posada al cordón cada año. Desde junio, eso es **casi una vez por semana eligiendo a quién se echa**, y cada mudanza da **60 monedas**: el juego te paga por mandar fuera a un amigo.
- Del cordón solo se dibujan los 12 más recientes y el resto «vive en el álbum», o sea, se ha ido.
- He probado la alternativa de que se muden solos al llegar a 5 ♥ y **la posada se vacía** (la floja tendría 0,9 residentes en 4 habitaciones). La permanencia de los de casa es necesaria: no se puede quitar.

**Propuesta: mantener que los de casa se quedan en su cuarto, y cambiar el cómo y el adónde de la mudanza.**
1. **Quitar las 60 monedas de despedida** (`REGALO_5_CORAZONES = 0`). En su lugar, un recuerdo del vecino para la estantería. Probado: arregla también el exceso de monedas de quien corre mucho. Para compensar a la normal, **las obras bajan a 200 y 450**.
2. **Se ofrecen, no se les echa.** Cuando alguien espera, la hoja no dice «elige quién echa raíces». Dice «Eusebio y Lola tienen ganas de su propia casita en el lazo: ¿quién estrena casa?». Solo aparecen los de casa que llevan 7 días o más con 5 ♥, y se puede decir «todavía no».
3. **El barrio es un sitio, no una lista.**
   - El lazo entre las dos zapatillas se recorre en horizontal y se ven **todas** las casitas (una plantilla de casita-farolillo, el tinte de su estilo y la cabeza asomada, que ya está dibujada).
   - Cada vecino pide **una sola pieza** para su casita (un deseo de vecino, sin propina): enciende su farolillo y hace una foto para el álbum.
   - Esto es la **segunda capa del juego para la segunda mitad del año** y un **sumidero que crece con las salidas**, que es justo lo que falta cuando se corre mucho. Va en la v1.2 o la v1.3, no en la v1.
4. **Nombres.** Hoy «el cordón» es dos cosas: la barra de progreso de cada una (28 ojales) y el hilo común entre las dos (calle, proyectos, nudos). Propongo:
   - **los cordones**: los de tu zapatilla, que son tu progreso;
   - **el lazo**: el hilo que une las dos, donde se atan los nudos de los días de lazo y cuelgan las casitas.

### G4. El deseo es pagar, y la regla del usuario no se ve
**Qué pasa.**
- El bocadillo pide un objeto concreto y la única respuesta posible es «comprarlo», si llega el dinero. No hay decisión: el bot de la simulación los cumple todos (156 al año) y nadie haría otra cosa.
- El usuario pidió algo muy legible: «si lo tiene, paga más; si no, menos». Pero en el GDD el deseo suma +3 puntos, que **muchas veces no cambia la cara** (de 1 a 4 puntos sigue siendo «a gusto»). La consecuencia de cumplirlo es la propina de 25 y la lluvia de corazones, no lo que paga cada noche.
- Además, la simulación ni siquiera mantiene el +3 después de cumplir el deseo (ver S1).

**Propuesta:**
1. **Suelo de cara.** Si en su cuarto está lo que pidió, **como mínimo está contento** (8 por noche en vez de 6). Así la regla del usuario es literal y se ve en la cara.
2. **Deseos abiertos a partir del 2.º.** El 1.º sigue siendo concreto (tutorial). A partir del 2.º se alternan concreto y abierto. El abierto es **una categoría y una pista de estilo**: «Algo para leer… si es de bosque, mejor».
   - Cualquier pieza de lectura lo cumple: +3, suelo de contento y propina de 25.
   - Si además es de su estilo: un corazón extra y una propina de 40.
   - Esto crea la decisión que falta: ¿le doy ya la pila de libros del almacén (gratis) o compro la estantería de rama (140) para que esté encantado y cerrar el set? También da uso al almacén.
3. **Los dos primeros deseos de cada huésped, con 1 día de espera; los siguientes, con 5.** Así los primeros días no están vacíos (G1 y la semana de Mei) sin recurrir a premios por entrar.

### G5. Demasiados contadores para jugar 2-4 minutos
**Qué pasa.**
- Los km alimentan **siete cosas**:
  1. tu cordón;
  2. el 25 % del de la otra;
  3. el camino de temporada;
  4. el viajero de la semana;
  5. los proyectos (que además piden monedas y vecinos);
  6. los sellos (semanas);
  7. los lazos (días).
- La felicidad tiene **13 fuentes**, más 8 rasgos y una adyacencia que no está definida.
- Para dos corredoras ocasionales, la pantalla de después de correr no puede enseñar todo eso, y si no lo enseña, no se entiende por qué pasan las cosas.

**Propuesta:**
1. **Dos medidores, no siete:**
   - **«Tus cordones»**: lo propio más el 25 %.
   - **«El camino de las dos»**: la suma.
     - La temporada es ese camino.
     - El viajero usa el tramo de esta semana del mismo camino («Tomasa lleva 6 km en la mochila»).
     - Los proyectos **dejan de pedir km**: solo monedas de la hucha y vecinos.
   - Los sellos y los lazos son **colecciones del álbum**, no barras.
2. **Después de correr, como mucho tres momentos:** la llegada, los cordones y el lazo si toca. Todo lo demás (el viajero, los sellos, la ayuda de la otra, las fiestas) se cuenta en el **resumen del domingo**, una sola pantalla bonita. Ahora mismo el domingo 10 de Mei junta 4 cosas sin orden.
3. **La felicidad en la ficha, en tres hojitas que se rellenan:**
   - «Lo que pidió»;
   - «Su estilo»;
   - «Comodidad» (luz, 3 muebles, ventana y rincón).

   La cara sale de las hojitas. Los extras (vecinos, músico, anfitrión, recuerdos o la noria) son **sorpresas que suman, no reglas que haya que aprender**.
4. **Presentar los sistemas poco a poco**, al ritmo de las versiones:
   - semana 1: llegada, cuarto, deseo, tarro y cordones;
   - semana 2: ropa y elegir página;
   - febrero: obras, lazo, viajero y rasgos;
   - primavera: proyectos y barrio.

   Encaja con G1.

### G6. Tula y la «vuelta tras un parón» no funcionan con estos ritmos
**Qué pasa.**
- Con 4 salidas al mes, 10 días sin salir pasa 13 veces al año: es su ritmo, no un parón.
- Tula llega hacia el día 33, una sola vez. Cuando llega el parón de verdad (un mes sin correr), ya no está para despertarse en más de la mitad de las partidas.
- Hay una contradicción: si Tula es una huésped que vive en un cuarto, no puede ser también «La siesta de Tula» de agosto, durmiendo en el cordón.
- El GDD dice que Tula es «la pieza clave del tono», y hoy esa pieza funciona una vez y casi siempre a destiempo.

**Propuesta: Tula deja de ser una ilustre de cuarto y pasa a ser un personaje del lazo, que vuelve siempre.**
- **Duerme en el lazo** cuando una lleva **21 días sin salir** (`DIAS_CALMA_TULA = 21`), o el doble de su intervalo mediano si eso es más.
- **Se despierta con la siguiente salida de esa persona, cada vez.** Hay escena de despertar y un regalo de vuelta: el huésped que llega trae pelaje raro garantizado y una postal de Tula.
- No hay contador visible ni aviso. Lo único es que, si una entra en la app, ve a Tula dormida en el lazo, tapada con una hoja.
- En agosto, «La siesta de Tula» es la misma escena, para las dos. El ilustre de cuarto que deja libre lo puede ocupar otro (un lirón careto común o un ilustre de la v1.1).

---

## 4. Problemas importantes

### I1. «Juntas, nunca contra»: hay comparación visible
- **Las dos zapatillas una al lado de la otra.** En el caso de 40 km frente a 3, una tiene 6 habitaciones a nivel 3 y la otra está «en obras» durante 4 meses. «Es honesto», pero es exactamente un marcador.
  - **Propuesta:** las obras solo se ven en **tu** zapatilla, como meta tuya. Desde tu pantalla, la de la otra se dibuja con sus habitaciones abiertas y nada más: una zapatilla con 3 cuartos se ve terminada, no a medias.
- **«Te ha echado una mano: +X km» tras cada carrera de la otra.** Con 8 salidas al mes son 8 recordatorios de que te llevan.
  - **Propuesta:** quien corre ve «+0,8 km para Cristina» (eso sienta bien). Quien recibe, lo ve una vez, en el resumen del domingo: «Esta semana vuestros cordones han crecido 6 km entre las dos».
- **Ilustres únicos que se lleva quien corre más** (los de pista de carrera: noche, calma y 5 km). Abu llega a «quien haya corrido antes», que es una carrera literal.
  - **Propuesta:** el ilustre vive donde llegó, pero **pasa una semana de visita** en la otra posada (en el recibidor, sin cuarto). Abu va a la posada con menos ilustres.

### I2. «Cariño sin presión»: tres fugas pequeñas
- **El tarro.** La floja deja de ingresar un 24 % porque entra poco, y el aviso de «tarro lleno» es el único aviso del juego que es miedo a perder algo.
  - **Propuesta:** el tarro sigue guardando 3 días, pero **lo que rebosa cae por el lazo a la hucha común**. No se pierde nada, la ausente sigue aportando a lo de las dos y el aviso de «tarro lleno» se borra.
- **El saludo diario da +1 de amistad por huésped.** Es un premio por entrar cada día y obliga a tocar a 6 huéspedes.
  - **Propuesta:** un toque, «buenos días, posada», que da una frase y una animación. La amistad sale de la cara y los deseos, no de entrar.
- **El deseo bloqueado con «te faltan 2,6 km» sobre la cabeza del huésped.** Para la floja puede durar meses: es un cartel permanente de «no has corrido».
  - **Propuesta:** el bocadillo enseña el objeto con un candadito. Los km solo salen en la hoja al tocarlo. Ver también I4.
- **Menor: Bartolo pide correr de noche.** Es empujar a dos mujeres a salir solas de noche a cambio de un premio.
  - **Propuesta:** «una salida al amanecer o al atardecer» (± 45 min de la salida o la puesta de sol). Es igual de poética.

### I3. La economía aguanta con los perfiles del brief, pero las cifras no lo demuestran del todo
- **El saldo de 50-430** no demuestra el equilibrio: sale de la política de gasto del bot, que compra en cuanto puede pasar de un umbral (ropa a partir de 200, colección a partir de 300, con márgenes de 80-150). La señal útil son los **pendientes** y los **días ociosos**.
- **Si corren mucho, se dispara** por las 60 monedas por echar raíces (103 mudanzas son unas 6.000 monedas) y por las propinas de cortesía. Quitando las 60 (G3) queda controlado: saldo de diciembre de 361 y 0 días ociosos.
- **El diseño depende de 4 actualizaciones de contenido en 2027.** Sin ellas, la animada se queda sin catálogo en octubre. Es un compromiso de mantenimiento para David que hay que decir en voz alta.
  - **Propuesta:** el barrio (G3) es el sumidero que no necesita actualizaciones; las temporadas, el extra.
- **Las obras de 250 y 600** son la única meta cara. Con las 60 monedas quitadas, se pasan de 58 a 110 días de espera.
  - **Propuesta:** 200 y 450. La manitas sigue haciendo su descuento del 30 %.

### I4. El deseo bloqueado choca con «eliges estilo»
El bocadillo promete «se abre en el ojal de los 27 km», pero ese ojal deja **elegir** página: si se elige otro estilo, la promesa no se cumple. **Propuesta (lo que ya inclina la diseñadora, más esto):**
- solo se pide algo bloqueado si el ojal está a 2 salidas o menos;
- **ese ojal queda reservado** para la página de ese estilo (sale marcada: «Melchora la está esperando»);
- nunca hay más de un deseo bloqueado a la vez por posada.

### I5. La importación de carreras anteriores se come la primera salida
Hasta 15 km de regalo en el cordón abren la H2, la H3, la ropa y una página antes de correr. **Propuesta:**
- las carreras de diciembre van a una página del álbum, «Antes de las posadas», con sus km, y traen el huésped de bienvenida;
- **al cordón suman 0 km**;
- con la H2 a la primera salida (G2), el primer momento mágico queda garantizado.

### I6. Los días de lazo son raros y la colección no se acaba
Al año: 0 la floja, 6 la normal y 19 la animada. La colección llega hasta 28. **Propuesta:**
- la de la diseñadora (día de lazo y semana de lazo);
- umbrales **1, 2, 4, 6, 9, 12 y 16**;
- **«¿Corremos el jueves?»**: una invitación de un toque por el buzón, que la otra puede aceptar con un corazón.
  - Si las dos salen ese día, hay escena especial.
  - Si no, no pasa nada: ni recordatorio ni registro.
  - Convierte el lazo, que es azar, en un plan entre amigas, que es lo que hacen dos amigas a distancia. Cuesta poco: un tipo más en el buzón.

### I7. A los 12 meses no hay una segunda capa
La normal tiene el 86 % de encantados en junio y todas las obras a nivel 3 en diciembre: en verano el puzle está resuelto, y lo que queda es repetir con cada huésped nuevo y esperar contenido de temporada. El efecto de la gamificación cae hacia las semanas 6-14 (la investigación lo dice).
- **Propuesta:** el barrio (G3) como capa nueva en la v1.3, en verano, con los deseos de vecino y las casitas.
- Y las **cartas encadenadas**: dos huéspedes que se conocen y cuya historia solo avanza si viven pared con pared. Le da sentido a la adyacencia y no cuesta arte.

### I8. Huecos técnicos que hay que cerrar antes de programar
1. **Azar determinista.**
   - Especie, estilo, gusto y rasgo del huésped, sembrados con el `runId`.
   - Cada deseo, sembrado con `guestId` y el número de deseo.
   - Hace falta para que cualquier móvil calcule lo mismo y para que la otra vea tu posada al día. Si Mei no abre en 4 días, Cristina no ve sus deseos nuevos y no puede «regalar un deseo».
2. **Adyacencia de habitaciones.** «Tres alturas de dos»: ¿cuenta la de arriba y la de abajo? ¿Y el cuarto de la posadera? Sin esto, la cotilla, la musical y el anfitrión no se pueden programar.
3. **Lista de espera y unicidad de los ilustres** en `pairs/main`. Sacar a alguien de la lista exige quitar elementos, y que lleguen dos ilustres a la vez el mismo día exige una transacción. Las reglas dicen «solo incrementos y `arrayUnion`»: hay que corregirlo.
4. **La cama por estilo**: ¿cuenta como pieza de su estilo? Si cuenta, se suma dos veces con el papel.
5. **Legibilidad en 390 px.** Dos zapatillas con 6 cuartos en 2 columnas dejan cuartos de unos 80 px. La vista principal tiene que ser tu zapatilla grande, con la de la otra como silueta pequeña, y el cuarto se decora ampliado.

---

## 5. Problemas menores
- Los **sets** necesitan piezas de la página 2: en la v1 no existe «habitación con encanto», y la normal no tiene la primera hasta abril. No pasa nada, pero no hay que venderlo como parte del puzle del principio.
- La sección 1.3 dice «un deseo cada 5 días como mínimo», pero la golosa pide cada 3.
- Las **propinas de cortesía** (20) premian que no quepa nadie. Con el huésped de paso (G2) desaparecen.
- **Nieves** pide «5 km de una vez», que es rendimiento. Mejor «5 km en una semana».
- El **almacén** crece sin límite (101 piezas). Con el huésped de paso y los deseos abiertos se gasta; además, conviene agrupar las piezas iguales.
- **Colección de un ejemplar de cada diseño, teñidos incluidos** (unos 70). Roza el «hazte con todos». Que los teñidos no cuenten en ningún «te faltan».

---

## 6. Fallos de la simulación

| # | Dónde | Fallo | Efecto |
|---|---|---|---|
| S1 | `cumplir_deseo` (línea 832) y `puntos` (468-469) | Al cumplir el deseo, `g.deseo = None`, así que el +3 desaparece en el acto. El GDD dice que dura «mientras el objeto siga en el cuarto». | Infravalora la felicidad: los encantados de marzo son un 22 % y con la regla del GDD serían un 58 %. «La curva del puzle dura todo el año» sale en parte de este fallo. |
| S2 | `pendiente_compra` (839-849) y `medir` (858-863) | Cuentan los teñidos y los ejemplares de colección como pendientes. | «Días sin nada que hacer: 0» no puede salir de otra forma: la métrica está ciega. Habría que medir «algo que mejora la cara de un huésped o un deseo pagable». |
| S3 | `comprar` (723-822) | El saldo lo fija la política de gasto, con sus umbrales. | El «saldo entre 50 y 430» no demuestra equilibrio (I3). |
| S4 | `llega` (539-542) | Si la otra tiene un cuarto libre pero el banco lleno, añade igualmente: el banco pasa de 3. | Menor, pero oculta el atasco de G2. |
| S5 | Lazo (línea 1076) | Abu llega siempre a la posada de Mei (`A.llega`). | No es lo que dice el GDD («quien corrió antes»). |
| S6 | `echar_raices` (672) | Paga 60 monedas por mudanza. | Es el agujero con perfiles muy activos (I3). |
| S7 | `sumar_temporada` (939) | Una temporada pasada con 0 km no se rellena nunca. | Contradice «los km sobrantes llenan los caminos pasados». |
| S8 | `avanzar_cordon` y `abrir_paquete` (592-593 y 618) | El paquete vacío (la «cuenta de cristal») cuenta como novedad. | Infla la métrica de novedad de la animada al final del año. |
| S9 | Viajero (línea 1124) | El regalo de «mueble común» puede ser un teñido. | Menor. |
| S10 | No simulado | La importación de hasta 15 km, el desbordamiento preferente, los regalos de deseo, la adyacencia real y la noria. | La curva de las primeras semanas no es la real (I5). |
| S11 | Ritmo | `DIAS_CALMA_TULA = 10` con perfiles de 4 salidas al mes. | Tula llega en enero (G6). |

Lo bueno: el script es claro, reproducible y está bien parametrizado. Se ha podido parchear todo esto en memoria sin tocarlo.

---

## 7. Respuestas a las decisiones abiertas

1. **¿Echar raíces cumple «se quedan»?** Tal como está, no: es una mudanza semanal pagada. La permanencia en el cuarto sí hace falta (lo he probado: sin ella, la posada se vacía). Hay que mantenerla y cambiar la mudanza como en G3: sin monedas, se ofrecen ellos y el barrio se ve entero y es un sitio vivo. Compartir cuarto, no.
2. **¿Propina al llegar?** Sí, pero ligada a la decisión: **al instalarse paga la primera noche por adelantado, al doble de la cara del cuarto elegido** (12, 17 o 22). Así se nota «el cuarto que le gusta paga más» en el momento estrella, y hay un «+monedas» tras correr sin dar monedas por km. Si no hay cuarto, la propina es la del huésped de paso (G2).
3. **¿El tope del tarro castiga?** Un poco, a quien menos entra. Hay que mantener los 3 días, pero **lo que rebosa va a la hucha común** y se quita el aviso de «tarro lleno» (I2).
4. **¿6 habitaciones u 8?** 6. Lo que se queda corto con quien corre mucho es el dinero, no los cuartos, y eso se arregla con el barrio y quitando las 60 monedas. La buhardilla, el segundo año.
5. **¿La floja con pareja animada?** Sí al desbordamiento preferente, pero en forma de huésped de paso que «venía hacia aquí». Además: obras a 200 y 450, la ayuda agrupada en el resumen del domingo (I1) y nada de pagar la mitad de la obra a escondidas, que es contabilidad oculta y difícil de explicar si se descubre.
6. **¿Lazos raros?** La propuesta de dos niveles, más los umbrales 1, 2, 4, 6, 9, 12 y 16, y la invitación «¿Corremos el jueves?» (I6).
7. **¿Deseo bloqueado?** Sí, con la regla de 2 salidas, el ojal reservado para ese estilo, un solo deseo bloqueado por posada y los km fuera del bocadillo (I2 e I4).
8. **¿8 rasgos?** En la v1, ninguno (G1). En la v1.1, los 4 que no dependen de la adyacencia: **ventanera, presumida, golosa y dormilona**. Cotilla, musical, manitas y coleccionista, cuando la adyacencia esté definida y probada. Los rasgos casi no mueven la economía (±1,5 %) y su gracia está en el texto: no corren prisa.
9. **¿Melchora solo para Mei?** Sí a Gaspara para Cristina, que es un gesto bonito y barato (poses de común + corona). Si no hay tiempo de dibujarla, la alternativa sin arte: Melchora pasa el día 7 por la posada de Cristina, de visita en el recibidor, y le deja el roscón.
10. **¿Catálogo pendiente que crece?** Hay que separar «lo que piden» y «lo nuevo», como propone la diseñadora. Además, los teñidos fuera de todo contador y de las métricas (S2), y 1 teñido por diseño en lugar de 2 hasta que se demuestre que hacen falta.
11. **¿Zapatilla o no?** Zapatilla. Ningún otro objeto carga a la vez el correr, el par y el lazo. Lo que sí hay que hacer es separar los nombres: **tus cordones** para el progreso y **el lazo** para el hilo común (G3).
12. **¿Alcance de la v1?** No al bucle entero. La v1 es el bucle mínimo y pulido, y todos los contadores se guardan en silencio para entregar los premios con efecto retroactivo en la v1.1 (G1). Si sobra tiempo, lo primero que entra es el viajero en versión mínima (postal y un mueble), por la floja.

---

## 8. Lo que funciona bien (no tocar)
- **Cada salida trae a alguien, siempre.** Varía quién llega, nunca si llega alguien. Es la regla más sana del documento.
- **Correr no da monedas y el dinero depende de los huéspedes nuevos.** Probado: el mes sin correr baja un 25 % y nada se rompe. Lo de Walkr está resuelto.
- **La curva de habitaciones de la normal** (días 3, 13, 27, 64 y 107) es muy buena, y el techo de 6 más las obras es la estructura adecuada.
- **El 25 % de ayuda.** Con una compañera animada, la floja tiene la posada entera en unos 4-6 meses.
- **Tres caras y nunca tristes**, con la **cara en vivo al arrastrar un mueble** («pasaría a contento»). Es el mejor detalle de interfaz del GDD.
- **Sellos de semanas con salida que nunca se rompen**, y los **regalos envueltos de las fiestas**, que bajan la peor racha de la floja de 74 a 36 días.
- **Nada caduca**: ni los deseos, ni las temporadas, ni los km. «Llega en la próxima versión» para los ojales sin contenido.
- **Las monedas no se regalan y la hucha no dice quién ha puesto cuánto.** Sin contabilidad entre amigas.
- **Fiestas personales**: el Bando de la Huerta, las Cruces de Mayo para Cristina, San Isidro para Mei y el belén de Salzillo. Es lo que hace que esto sea suyo y no una app.
- **Estadísticas**: interruptores de «lo veo yo» y «lo ve la otra», calorías nunca compartidas y frases solo en positivo.
- **Lo técnico**: el buzón para no escribir en la posada ajena, el huésped `g_<runId>` idempotente y todo el `GameConfig` en un solo sitio.

---

## 9. Cambios de `GameConfig` propuestos (resumen)

| Clave | Ahora | Propuesta | Por qué |
|---|---|---|---|
| Ojal de la H2 / H3 / H4 | 3 / 10 / 22 km | 1.ª salida / 6 / 14 | G2 |
| Página de los 14 km | 14 | 10 | G2 |
| `BANCO_MAX` | 3 | 1 + huésped de paso | G2 |
| `REGALO_5_CORAZONES` | 60 | 0 (un recuerdo) | G3 e I3 |
| `COSTE_MEJORA` | 250 / 600 | 200 / 450 | I3 |
| Suelo de cara con el deseo en el cuarto | — | contento | G4 |
| `ESPERA_DESEO` | 5 | 1 para los dos primeros deseos y 5 después | G4 |
| Propina al instalarse | — | 2 × la tarifa de la cara (12 / 17 / 22) | Decisión 2 |
| Rebose del tarro | se pierde | va a la hucha | I2 |
| `PTS_SALUDO` | 1 por huésped y día | 0 | I2 |
| `DIAS_CALMA_TULA` | 10 (una vez) | 21, o 2 × el intervalo mediano (cada vez) | G6 |
| `LAZO_UMBRALES` | 1, 3, 6, 10, 15, 21, 28 | 1, 2, 4, 6, 9, 12, 16 | I6 |
| Proyectos | monedas + km + vecinos | monedas + vecinos | G5 |
| Km importados al cordón | hasta 15 | 0 (al álbum) | I5 |
| `VARIANTES_POR_DISENO` | 2 | 1 | Decisión 10 |

Después de aplicarlos, hay que volver a pasar la simulación, con S1, S2 y S4 corregidos y la métrica de atasco (`banco`) en la salida estándar.
