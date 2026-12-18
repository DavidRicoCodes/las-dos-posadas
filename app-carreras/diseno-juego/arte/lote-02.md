# Lote 02: los muebles que ya existen, en tu mano

**Lee antes** `diseno-juego/arte/CONTRATO.md` y tus lotes 0 y 01 (`diseno-juego/cuarto-pinar/`, `diseno-juego/arte/lote-01/`).
**Escribe solo en** `diseno-juego/arte/lote-02/`.

## Por qué este lote
El catálogo tiene 45 muebles. Las camas y las colchas las hiciste en el lote 01. Tuyos son ya el farolillo, la maceta, el cuadro de flores y la alfombra de Oriente. **Los otros 35 siguen dibujados por Claude, en otro estilo**, y en un cuarto con piezas tuyas y suyas se nota que son dos manos. Este lote los rehace todos en la tuya.

**Para qué sirven en el juego.** Cada mueble tiene un **gusto** (luz, textil, plantas, lectura o golosinas): es lo que piden los huéspedes en sus deseos, y desde la bota el jugador tiene que reconocer «eso es una lámpara» o «eso es un dulce» sin abrir el cuarto. Muchos tienen además un **estilo** (bosque, huerta, dulce, marinero o noche): las piezas de un estilo, juntas en un cuarto, dan más encanto, así que tienen que verse de la misma familia que tus papeles, suelos y vistas de ese estilo.

## Cómo se dibuja cada pieza
- Un SVG por pieza, `id.svg`, con un `<g id="pieza">` y el `viewBox` de siempre (0 0 360 280).
- Dibújala en el **primer hueco de su sitio**; la app la escala a los otros huecos y a las listas:

  | Sitio | Hueco donde se dibuja | Cómo apoya |
  |---|---|---|
  | techo | (162, 22)–(198, 58) | cuelga desde arriba; el cordón desde la viga lo pone la app, tú empieza en y = 22 |
  | pared | (168, 68)–(214, 114) | colgada en la pared, centrada |
  | ventana | (80, 92)–(116, 128) | apoyada en el alféizar, con la base en y = 128 |
  | mesa | (188, 140)–(228, 180) | encima de la mesilla, con la base en y = 180 |
  | suelo | (34, 208)–(90, 264) | en el suelo, con la base hacia y = 260 y una sombra plana debajo (una elipse de `#4A2832` al 12 %) |

- **Tiene que leerse en pequeño:** la pieza sale a unos 48 px en las listas de la tienda y más pequeña aún en la bota. Una silueta clara, dos tonos de relleno (color y sombra plana) y un solo detalle de textura (veta, cuadros o puntadas). Nada de detalle fino que de lejos se vuelva gris.
- Mira cómo quedan hoy en `diseno-juego/arte/referencia/` y en la app, pero **no copies mis dibujos**: rehazlos.

## Las piezas

### Techo (6)
| id | Nombre | Estilo | Gusto | Qué tiene que evocar |
|---|---|---|---|---|
| `bombilla` | Bombilla con tulipa | básica | luz | bombilla con una tulipa de cristal sencilla, la lámpara del primer día |
| `lampara_cesta` | Lámpara de cesta | bosque | luz | pantalla de mimbre trenzado, con una hojita |
| `nyoras` | Ristra de ñoras | huerta | golosinas | ristra de pimientos ñora secos, rojo oscuro, atados con cuerda |
| `lampara_magdalena` | Lámpara magdalena | dulce | luz | lámpara con forma de magdalena, con su papel rizado y una guinda |
| `farol_barco` | Farol de barca | marinero | luz | farol de barco de latón con su asa |
| `planta_colgante` | Planta colgante | básica | plantas | macetero colgante de cuerda con una planta que cae |

### Pared (3)
| id | Nombre | Estilo | Gusto | Qué tiene que evocar |
|---|---|---|---|---|
| `estante_rama` | Estantería de rama | bosque | lectura | balda de rama natural con dos o tres libros y una piña |
| `estante_caramelo` | Estantería de caramelo | dulce | lectura | balda rosa con remate de caramelo y libros de colores pastel |
| `azulejo` | Azulejo de la Fuensanta | huerta | (recuerdo) | un azulejo murciano grande de flores y limones, con un marco de madera. Nada de figuras religiosas: que evoque Murcia por los colores y el dibujo |

### Ventana (4)
| id | Nombre | Estilo | Gusto | Qué tiene que evocar |
|---|---|---|---|---|
| `cortina_lino` | Cortina de lino | básica | textil | **excepción:** enmarca la ventana entera, de (40, 24) a (156, 132), con una barra arriba y dos paños recogidos a los lados. **No tapes el cristal**, que la vista tiene que verse |
| `caracola` | Maceta caracola | marinero | plantas | una caracola de mar usada como maceta, con una suculenta. Hoy parece una ensaimada: que la espiral y la boca se lean como caracola |
| `farol_nieve` | Farolillo de nieve | noche | luz | farolillo de cristal con nieve en el tejadito y una vela dentro |
| `botijo` | Botijo | huerta | (recuerdo) | botijo de barro blanco con su pitorro y su asa arriba. Hoy parece una tetera: que se lea el pitorro corto y el asa en arco por encima |

### Mesa (13)
| id | Nombre | Estilo | Gusto | Qué tiene que evocar |
|---|---|---|---|---|
| `lamparita` | Lamparita de pinza | básica | luz | flexo pequeño de pinza, de metal pintado |
| `libros` | Pila de libros | básica | lectura | tres libros apilados, torcidos, de colores distintos |
| `galletas` | Tarro de galletas | básica | golosinas | tarro de cristal con galletas y tapa de tela atada |
| `globo` | Globo terráqueo | (del viajero) | lectura | globo terráqueo pequeño en su soporte, con los mares en menta |
| `farol_seta` | Farolillo de seta | bosque | luz | lamparita con forma de seta de sombrero rojo con puntos |
| `candil` | Candil de aceite | huerta | luz | candil de latón con su llamita |
| `mantel` | Mantel de cuadros | huerta | textil | mantel de cuadros que cae por el borde de la mesilla, con una jarrita encima |
| `belen` | Belén de barro | huerta | lectura | belén pequeño de barro murciano: un portal con tres figuritas sencillas, sin rasgos |
| `tarta` | Tarta de tres pisos | dulce | golosinas | tarta de tres pisos con nata y fresas |
| `roscon` | Roscón de Reyes | dulce | golosinas | roscón con frutas escarchadas y azúcar, en su plato |
| `vela` | Vela en palmatoria | noche | luz | vela en una palmatoria de asa, con la cera que cae |
| `leche_miel` | Leche con miel | noche | golosinas | taza de leche caliente con su vapor y un tarrito de miel con cazo |
| `atlas` | Atlas del cielo | noche | lectura | libro grande abierto con constelaciones, y un marcapáginas |

### Suelo (9)
| id | Nombre | Estilo | Gusto | Qué tiene que evocar |
|---|---|---|---|---|
| `cojin` | Cojín de retales | básica | textil | cojín grande de suelo hecho de retales, de la familia de tu colcha de retales |
| `alfombra` | Alfombra redonda | básica | textil | alfombra redonda trenzada, vista en perspectiva (una elipse) |
| `maleta_cuadro` | Maleta-mesilla | (del viajero) | lectura | maleta antigua de cuadros, cerrada y usada como mesita, con un libro encima |
| `helecho` | Helecho en tocón | bosque | plantas | un helecho grande plantado en un tocón hueco |
| `limonero` | Limonero en maceta | huerta | plantas | limonerito en maceta de barro, con limones |
| `camilla` | Mesa camilla con brasero | huerta | textil | mesa camilla con faldas de tela hasta el suelo; puede salirse del hueco hacia arriba, hasta y = 196 |
| `cojin_lazo` | Cojín con lazo | dulce | textil | cojín rosa con un lazo grande |
| `columpio_mini` | Columpio de dos | dulce | (recuerdo) | un columpio pequeño de dos asientos con cuerdas, colgado de un arquito de madera: es un recuerdo de las dos |
| `barreno` | Barreño de baño | marinero | (sin gusto) | barreño de zinc con espuma y un patito |

Las piezas «(recuerdo)» no tienen gusto: no las pide ningún deseo, pero suben el encanto. Son recuerdos de las dos (Murcia, el lazo, los viajes), así que pide que se vean especiales, con un detalle de cariño.

## Hoja de muestra (`lote-02/hoja.png`)
- Cada pieza de cerca y a 48 px, agrupadas por sitio.
- Un cuarto con una pieza en cada hueco, de cerca y a 84 px de ancho.
- **Un cuarto de cada estilo**, con tus papeles, suelos, vistas y camas del lote 01 y sus muebles de este lote, para ver la familia.

## En tus notas
Dime qué piezas te costó que se leyeran en pequeño, y si alguna te parece que no encaja en su estilo o en su gusto: se puede cambiar el catálogo.
