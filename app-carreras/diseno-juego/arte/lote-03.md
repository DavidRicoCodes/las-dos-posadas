# Lote 03: muebles nuevos de bosque, dulce y básicos

**Lee antes:**
- `diseno-juego/arte/CONTRATO.md`;
- `diseno-juego/catalogo-c2.md`, para saber por qué existe cada pieza;
- la tabla «Cómo se dibuja cada pieza» de `diseno-juego/arte/lote-02.md`: los mismos huecos, la misma base y la misma sombra. Sirve aquí igual.

**Referencia de estilo:** tus lotes 0, 01 y 02.

**Escribe solo en** `diseno-juego/arte/lote-03/`.

## Por qué este lote
El juego pasa de 45 a 110 muebles para que en cada hueco haya al menos 3 opciones por estilo. Este lote trae las piezas que faltan de **bosque** y de **dulce**, y unas pocas **básicas**: las que se tienen desde el principio, sin estilo, y que tienen que gustar a cualquiera.

Cada pieza tiene un **gusto** (lo que piden los deseos) y tiene que leerse en pequeño:
- una lámpara tiene que verse luz;
- un tarro, golosina;
- una planta, planta;
- un libro, lectura;
- algo de tela, textil.

Si una pieza puede confundirse con otro gusto, exagera el rasgo que la define.

## Bosque (11), de la familia de tus helechos, el musgo y el pinar
| id | Nombre | Sitio | Gusto | Qué tiene que evocar |
|---|---|---|---|---|
| `guirnalda_bellotas` | Guirnalda de bellotas | techo | golosinas | bellotas con su capuchón, colgadas de un cordel en guirnalda corta |
| `movil_hojas` | Móvil de hojas secas | techo | plantas | un aro de rama del que cuelgan hojas de otoño |
| `tapiz_bosque` | Tapiz del bosque | pared | textil | tapiz tejido colgado de un palo, con un helecho y una seta bordados |
| `aplique_luciernagas` | Aplique de luciérnagas | pared | luz | una rama en la pared con un frasquito de luciérnagas que brillan (puntos de miel) |
| `terrario_musgo` | Terrario de musgo | ventana | plantas | campana de cristal con musgo y una setita dentro |
| `tarro_moras` | Tarro de moras | ventana | golosinas | tarro de mermelada de moras con tapa de cuadros verdes |
| `cortina_hojas` | Cortina de hojas | ventana | textil | **como la cortina de lino**: enmarca la ventana entera, de (40, 24) a (156, 132), sin tapar el cristal. Tela verde con hojas estampadas |
| `libro_setas` | Libro de setas | mesa | lectura | libro abierto de setas, con una seta dibujada en la página y una lupa |
| `bizcocho_castanas` | Bizcocho de castañas | mesa | golosinas | bizcocho en su plato, con castañas al lado |
| `tocon_cojin` | Tocón con cojín | suelo | textil | un tocón usado de taburete, con un cojín de cuadros verdes encima |
| `farol_tronco` | Farol de tronco | suelo | luz | un tronquito hueco con una lucecita dentro que sale por agujeros |

## Dulce (8), de la familia de tus fresas, el damero y el dosel
| id | Nombre | Sitio | Gusto | Qué tiene que evocar |
|---|---|---|---|---|
| `banderines_tela` | Banderines de tela | techo | textil | guirnalda corta de banderines de tela rosa y crema |
| `pinata_fresa` | Piñata de fresa | techo | golosinas | una piñata con forma de fresa, con flecos de papel |
| `espejo_lazo` | Espejo con lazo | pared | luz | espejo ovalado con marco blanco y un lazo rosa arriba, con un reflejo en dos planos |
| `corona_azucar` | Corona de flores de azúcar | pared | plantas | corona de flores de colores pastel, como de azúcar |
| `tarro_caramelos` | Tarro de caramelos | ventana | golosinas | tarro de cristal con caramelos de colores y tapa rosa |
| `geranio_rosa` | Geranio rosa | ventana | plantas | geranio con flores rosas en maceta de barro pintada |
| `visillo_encaje` | Visillo de encaje | ventana | textil | **como la cortina de lino**: enmarca la ventana, sin tapar el cristal. Visillo blanco con el borde de ondas del toldo de tu pastelería |
| `recetario` | Recetario de la abuela | mesa | lectura | libro de recetas gordo, con marcapáginas y una cuchara de madera |

## Básicas (6): sencillas y bonitas, para cualquier cuarto
| id | Nombre | Sitio | Gusto | Qué tiene que evocar |
|---|---|---|---|---|
| `guirnalda_luces` | Guirnalda de luces | techo | luz | guirnalda corta de bombillitas redondas color miel |
| `espejo_redondo` | Espejo redondo | pared | luz | espejo redondo con marco de madera |
| `estante_sencillo` | Estante sencillo | pared | lectura | balda de madera con escuadras, dos libros y una plantita |
| `cactus` | Cactus en maceta | ventana | plantas | cactus redondito con una flor, en maceta de barro |
| `tarro_mermelada` | Tarro de mermelada | ventana | golosinas | tarro de mermelada de fresa con tapa de tela y etiqueta (sin texto) |
| `cesta_mimbre` | Cesta de mimbre con mantas | suelo | textil | cesta de mimbre con mantas dobladas que asoman |

## Papeles (2), con la lección de lejos (motivos grandes, espaciados y suaves)
| id | Nombre | Estilo | Qué tiene que evocar |
|---|---|---|---|
| `papel_bellotas` | Papel de bellotas | bosque | bellotas y hojas de roble sueltas, sobre crema verdoso |
| `papel_tulipanes` | Papel de tulipanes | básico | tu motivo de tulipanes del lote 0, **rehecho para que de lejos no sea ruido**: menos tulipanes, más grandes y con menos contraste |

## Entrega
Escribe en `lote-03/`:
- un SVG por pieza (`id.svg`, con `<g id="pieza">`, o el `<pattern id="…">` en los papeles);
- `hoja.png`, con:
  - cada pieza de cerca y a 48 px;
  - un cuarto de bosque y otro de dulce, con sus piezas de los lotes 01, 02 y 03 juntas;
  - un cuarto solo con piezas básicas;
- `NOTAS.md`.
