# Lote 06: el jardín del lazo (25 piezas)

**Lee antes:**
- `diseno-juego/arte/CONTRATO.md`; las reglas de estilo valen todas, pero el jardín tiene su propia geometría, abajo;
- `REVISION-1.md` §5.1 (el jardín de las dos);
- `diseno-juego/estudio-economia.md` §3 (a), las piezas que dan dinero.

**Escribe solo en** `diseno-juego/arte/lote-06/`.

## Qué es el jardín
Entre la bota de Mei y la de Cristina hay un jardín que **decoran entre las dos** y que se paga con la hucha común. Lo que planta una, la otra lo ve aparecer en su móvil. Es «lo de las dos»: el sitio del juego donde más se nota que juegan juntas.

**Cada pieza tiene un papel en el juego** (es una regla del proyecto):
- **4 productivas:** dan una moneda al día a cada tarro, y una y media si su dueña ha corrido esa semana. Son las únicas que dan dinero.
- **4 con función:** enseñan algo del juego (si el jardín está regado, si hay carta en el buzón, si hoy es día de lazo).
- **17 de encanto:** suben el **encanto del jardín**, que cuenta en las estrellas de las dos posadas (el 30 % que no es de los cuartos). Además, entre todas forman el sitio donde los huéspedes de paso se quedan a esperar.

Por eso, **todas tienen que leerse de un vistazo desde lejos**: el jardín se ve pequeño en el mundo.

## Geometría del jardín (distinta del cuarto)
- `viewBox="0 0 120 120"` por pieza (excepción al contrato).
- **Vista:** de frente y un poco desde arriba, como la bota en el mundo. Nada de perspectiva isométrica.
- **Casilla:**
  - una casilla mide **48 de ancho**;
  - las piezas de 1 casilla se dibujan centradas en x = 60, de x = 36 a x = 84;
  - las de 2 casillas, de x = 12 a x = 108.
- **Suelo:** la pieza apoya en y = 108, con una sombra plana debajo (elipse de `#4A2832` al 12 %).
- **Alto:** de 20 (un camino) a 104 (un árbol).
- **Caminos y vallas:** baldosas que encajan con sus vecinas. Que el borde izquierdo y el derecho casen.
- **Tamaño en el móvil:** una casilla sale a unos **32 px** en el mundo alejado y a unos **60 px** de cerca. Siluetas claras, dos tonos y un detalle; el detalle fino se pierde.
- **Estados:** algunas piezas tienen dos dibujos, en dos archivos con sufijo (por ejemplo `regadera-llena.svg` y `regadera-vacia.svg`). Que la diferencia se vea **sin color** (prueba de la silueta).

## Las piezas

### Productivas (4)
| id | Nombre | Casillas | Estados | Qué tiene que evocar |
|---|---|---|---|---|
| `colmena` | Colmena de paja | 1 | — | colmena de paja trenzada en su peana, con dos o tres abejas |
| `limonero_grande` | Limonero del lazo | 2 | `-verde`, `-maduro` | limonero grande; los limones maduran con los días: de verdes a amarillos |
| `gallinero` | Gallinero pequeño | 2 | — | casita de gallinas de madera, con una gallina que asoma |
| `pozo` | Pozo de los deseos | 1 | — | pocito de piedra con tejadillo y cubo, y una moneda que brilla en el agua |

### Con función (4)
| id | Nombre | Casillas | Estados | Qué enseña |
|---|---|---|---|---|
| `buzon` | Buzón | 1 | `-vacio`, `-carta` | si hay pegatinas o notas de la otra: con carta, la banderita sube y asoma un sobre |
| `regadera` | Regadera | 1 | `-llena`, `-vacia` | si el jardín está regado (la dueña ha corrido esta semana): llena, con gotas; vacía, tumbada |
| `farolillos` | Farolillos del jardín | 2 | `-apagados`, `-encendidos` | una cuerda de farolillos entre dos postes; se encienden de noche y en día de lazo (las dos han corrido) |
| `banco_lazo` | Banco del lazo | 2 | — | banco de madera donde se sienta a esperar un huésped de paso, con un cojín menta y otro lavanda |

### De encanto (17)
| id | Nombre | Casillas | Qué tiene que evocar |
|---|---|---|---|
| `camino_losas` | Camino de losas | 1 | losas de piedra irregulares en la hierba, que casan con la vecina |
| `camino_grava` | Camino de grava | 1 | grava clara con borde de piedrecitas, que casa con la vecina |
| `pasarela` | Pasarela de madera | 1 | tablas de madera sobre la hierba, que casan con la vecina |
| `valla` | Valla de madera | 1 | valla baja de estacas, que casa con la vecina |
| `seto` | Seto de boj | 1 | seto redondeado y recortado |
| `arco_rosas` | Arco de rosas | 2 | arco de madera con un rosal trepador |
| `lavanda_macizo` | Macizo de lavanda | 1 | mata de lavanda en flor |
| `margaritas` | Margaritas | 1 | mata de margaritas |
| `girasoles` | Girasoles | 1 | tres girasoles de alturas distintas |
| `tomateras` | Tomateras | 1 | tomateras con cañas y tomates (la huerta murciana) |
| `calabazas` | Calabazas | 1 | dos calabazas naranjas con sus hojas |
| `setas_jardin` | Corro de setas | 1 | tres setas de sombrero rojo con puntos en la hierba |
| `fuente` | Fuente de los pájaros | 1 | pila de piedra con agua y un pajarito bebiendo |
| `espantapajaros` | Espantapájaros | 1 | espantapájaros simpático con sombrero de paja y bufanda, sin cara triste ni de miedo |
| `columpio_arbol` | Columpio del árbol | 2 | árbol con un columpio de tabla colgado de una rama |
| `caseta_pajaros` | Caseta de pájaros | 1 | casita de pájaros en un poste, con un pájaro en la entrada |
| `piedras_musgo` | Piedras con musgo | 1 | dos o tres piedras redondas con musgo y un trébol |

## Hoja de muestra (`lote-06/hoja.png`)
- Cada pieza a 120 y a 32 px, con sus estados uno al lado del otro.
- **Un jardín de ejemplo** de 6 × 3 casillas, con caminos que casan, una valla y piezas de cada grupo, a 360 de ancho y a 120 de ancho.

## En tus notas
Dime qué piezas no pasan la prueba de la silueta a 32 px. Si alguna pieza de encanto se parece demasiado a otra (setas y margaritas, seto y lavanda), propón un cambio: se puede cambiar el catálogo.
