# Catálogo C2: de 45 a 110 muebles (y 10 papeles, 8 suelos)

Paso C2 de `REVISION-1.md`. El arte lo hace el asistente de arte por lotes (`diseno-juego/arte/lote-03` a `lote-05`). Los precios y las páginas exactas se fijan en la fase E; aquí va lo que decide el dibujo y el juego: **sitio, estilo y gusto**.

## La regla que reparte las piezas
Un cuarto tiene huecos de techo, pared, ventana, mesa, suelo y cama. Para que **haya elección en cada hueco**, cada estilo necesita **3 piezas por tipo de hueco** (REVISION-1 §7), y entre todas tienen que cubrir los **5 gustos**. Así, un huésped que desea «algo de luz» se puede contentar con piezas de cualquier estilo y en casi cualquier hueco.

Esta es la tabla de hoy, con las piezas que faltan entre paréntesis:

| Estilo | Techo | Pared | Ventana | Mesa | Suelo | Nuevas |
|---|---|---|---|---|---|---|
| Bosque | 1 (+2) | 1 (+2, +1 del lote 0) | 0 (+3) | 1 (+2) | 1 (+2) | 12 |
| Dulce | 1 (+2) | 1 (+2) | 0 (+3) | 2 (+1) | 3 | 8 |
| Huerta | 1 (+2) | 1 (+2) | 1 (+2) | 3 | 2 (+1) | 7 |
| Marinero | 1 (+2) | 0 (+3) | 1 (+2) | 0 (+3) | 1 (+2) | 12 |
| Noche | 0 (+3) | 0 (+3) | 1 (+2) | 3 | 0 (+3) | 11 |
| Básicas | 3 (+1) | 1 (+2) | 1 (+2) | 5 | 3 (+1) | 7 (con la colcha) |
| Temporada, lazo y viajero | | | | | | 8 |
| **Total** | | | | | | **65 → 110** |

## Las piezas nuevas

**Gusto:** L = luz, T = textil, P = plantas, Le = lectura, G = golosinas; «—» = recuerdo (sin gusto).

### Bosque (lote 03)
| id | Nombre | Sitio | Gusto |
|---|---|---|---|
| `guirnalda_bellotas` | Guirnalda de bellotas | techo | G |
| `movil_hojas` | Móvil de hojas secas | techo | P |
| `tapiz_bosque` | Tapiz del bosque | pared | T |
| `aplique_luciernagas` | Aplique de luciérnagas | pared | L |
| `cuadro_seta` | Cuadro de la seta (ya dibujado, lote 0) | pared | P |
| `terrario_musgo` | Terrario de musgo | ventana | P |
| `tarro_moras` | Tarro de moras | ventana | G |
| `cortina_hojas` | Cortina de hojas | ventana | T |
| `libro_setas` | Libro de setas | mesa | Le |
| `bizcocho_castanas` | Bizcocho de castañas | mesa | G |
| `tocon_cojin` | Tocón con cojín | suelo | T |
| `farol_tronco` | Farol de tronco | suelo | L |

### Dulce (lote 03)
| id | Nombre | Sitio | Gusto |
|---|---|---|---|
| `banderines_tela` | Banderines de tela | techo | T |
| `pinata_fresa` | Piñata de fresa | techo | G |
| `espejo_lazo` | Espejo con lazo | pared | L |
| `corona_azucar` | Corona de flores de azúcar | pared | P |
| `tarro_caramelos` | Tarro de caramelos | ventana | G |
| `geranio_rosa` | Geranio rosa | ventana | P |
| `visillo_encaje` | Visillo de encaje | ventana | T |
| `recetario` | Recetario de la abuela | mesa | Le |

### Básicas (lote 03)
| id | Nombre | Sitio | Gusto |
|---|---|---|---|
| `guirnalda_luces` | Guirnalda de luces | techo | L |
| `espejo_redondo` | Espejo redondo | pared | L |
| `estante_sencillo` | Estante sencillo | pared | Le |
| `cactus` | Cactus en maceta | ventana | P |
| `tarro_mermelada` | Tarro de mermelada | ventana | G |
| `cesta_mimbre` | Cesta de mimbre con mantas | suelo | T |
| `colcha_retales` | Colcha de retales (ya dibujada, lote 0) | cama | T |

### Huerta (lote 04)
| id | Nombre | Sitio | Gusto |
|---|---|---|---|
| `farol_forja` | Farol de forja | techo | L |
| `poleo_esparto` | Poleo en cesta de esparto | techo | P |
| `alacena_tarros` | Alacena de tarros | pared | G |
| `calendario_huerta` | Calendario de la huerta | pared | Le |
| `albahaca_lata` | Albahaca en lata | ventana | P |
| `cortina_ganchillo` | Cortina de ganchillo | ventana | T |
| `capazo_limones` | Capazo de limones | suelo | G |

### Marinero (lote 04)
| id | Nombre | Sitio | Gusto |
|---|---|---|---|
| `lampara_medusa` | Lámpara medusa | techo | L |
| `red_conchas` | Red con conchas | techo | T |
| `barco_botella` | Barco en botella | pared | Le |
| `ojo_buey` | Espejo ojo de buey | pared | L |
| `algas_prensadas` | Algas prensadas | pared | P |
| `caramelos_menta` | Bote de caramelos de menta | ventana | G |
| `catalejo` | Catalejo | ventana | Le |
| `lampara_faro` | Lámpara faro | mesa | L |
| `libro_nudos` | Libro de nudos | mesa | Le |
| `barquillos` | Cucurucho de barquillos | mesa | G |
| `baul_mantas` | Baúl de marinero con mantas | suelo | T |
| `nasa_plantas` | Nasa con plantas | suelo | P |

### Noche (lote 05)
| id | Nombre | Sitio | Gusto |
|---|---|---|---|
| `luna_papel` | Luna de papel | techo | L |
| `movil_estrellas` | Móvil de estrellas de fieltro | techo | T |
| `farol_granadino` | Farol granadino | techo | L |
| `mapa_constelaciones` | Mapa de constelaciones | pared | Le |
| `herbario_noche` | Herbario de la dama de noche | pared | P |
| `tapiz_luna` | Tapiz de luna | pared | T |
| `dama_noche` | Dama de noche en maceta | ventana | P |
| `tarro_luciernagas` | Tarro de luciérnagas | ventana | L |
| `telescopio` | Telescopio | suelo | Le |
| `puf_nube` | Puf de nube | suelo | T |
| `lavanda` | Lavanda en maceta | suelo | P |

### Temporada, lazo y viajero (lote 05)
| id | Nombre | Estilo | Sitio | Gusto | Página |
|---|---|---|---|---|---|
| `corona_acebo` | Corona de acebo | — | pared | P | invierno |
| `zapatillas_reyes` | Zapatillas para los Reyes | dulce | ventana | G | invierno (las de correr, con caramelos dentro: es el 6 de enero) |
| `arbol_luces` | Arbolito con luces | bosque | suelo | L | invierno |
| `foto_dos` | Foto de las dos | — | pared | — | lazo |
| `tazas_dos` | Dos tazas | — | mesa | — | lazo |
| `banco_dos` | Banco para dos | — | suelo | — | lazo |
| `postales_tres` | Postales de tres ciudades (Murcia, Granada y Madrid) | — | pared | Le | viajero |
| `farolillo_feria` | Farolillo de feria | — | techo | L | viajero |

### Capas nuevas
| id | Nombre | Estilo | Arte |
|---|---|---|---|
| `papel_tulipanes` | Papel de tulipanes | — | lote 0 (`flores`), con la lección de lejos aplicada en el lote 03 |
| `papel_vichy` | Papel de vichy | dulce | lote 0 |
| `papel_bellotas` | Papel de bellotas | bosque | lote 03 |
| `papel_olas` | Papel de olas | marinero | lote 04 |
| `papel_azulejo` | Papel de azulejo de la huerta | huerta | lote 04 |
| `piso_hidraulica` | Baldosa hidráulica | huerta | lote 0 |
| `piso_esparto` | Estera de esparto | — | lote 0 |

Con esto quedan 10 papeles y 8 suelos, como pide REVISION-1.

## Jugabilidad (la regla de David: cada pieza sirve al juego, o está justificado que no)
- **Cada mueble nuevo sirve tres veces:**
  1. **Llena un hueco**, y el encanto sube con los huecos llenos, hasta 30.
  2. **Suma coherencia** si es del mismo estilo que el resto del cuarto, hasta 20.
  3. **Cumple deseos** con su gusto. Con 3 piezas por hueco y estilo, cada deseo tiene varias respuestas en cada estilo: el jugador elige por gusto **y** por estética, que es la decisión que hace interesante decorar.
- **Los 6 recuerdos sin gusto** (los 3 del lazo, el azulejo, el botijo y el columpio) son a propósito. No los pide ningún deseo, pero llenan hueco y estilo, y son lo que hace la posada **vuestra**: los dan el lazo y las visitas, no se compran.
- **Temporada:** las 3 de invierno salen en la página de invierno (Reyes), para que el 6 de enero haya algo de ese día.
- **Lo que no se añade:** muebles sin hueco ni gusto que solo inflen el número. Si una pieza no tiene sitio claro en la tabla, no entra.
- **Pendiente para la fase E:** los precios (entre 25 y 180 según el estilo y la página) y si la página 3 de cada estilo hace falta o basta con repartir en las 2 que hay.
