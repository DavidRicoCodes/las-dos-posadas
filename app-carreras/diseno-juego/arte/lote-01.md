# Lote 01: las capas y las camas

**Lee antes** `diseno-juego/arte/CONTRATO.md`, tu lote 0 (`diseno-juego/cuarto-pinar/`) y las capturas de `diseno-juego/arte/referencia/`.
**Escribe solo en** `diseno-juego/arte/lote-01/`.

## Por qué este lote
Las capas (papel, suelo y vista) y la cama son lo que más espacio ocupa en cada cuarto: deciden cómo se ve la bota entera de lejos. Hoy son lo más pobre de la app, porque las dibujó Claude con formas de muestra. Tu tarimas, la ventana al pinar, la mesilla y el somier ya están dentro.

**Para qué sirven en el juego.** Cada pieza pertenece a un **estilo** (bosque, huerta, dulce, marinero, noche, o ninguno si es básica). Un cuarto con varias piezas del mismo estilo encanta más, así que **las piezas de un estilo tienen que verse de la misma familia**: mismos tonos dominantes y el mismo tipo de motivo. Las camas además son **textiles**, que es uno de los gustos de los huéspedes.

## Qué hay que dibujar

### Papeles de pared (`<pattern>`; recuerda la lección del contrato: de lejos, color con textura)
| Archivo | Pieza | Estilo | Qué tiene que evocar |
|---|---|---|---|
| `papel_bosque.svg` | Papel de helechos | bosque | hojas de helecho grandes y sueltas, verde suave sobre verde claro |
| `papel_huerta.svg` | Papel de limones | huerta | limones con su hoja, sobre crema o amarillo muy claro |
| `papel_dulce.svg` | Papel de fresas | dulce | fresitas espaciadas sobre rosa muy pálido |
| `papel_noche.svg` | Papel de estrellas | noche | estrellas pequeñas y alguna luna, sobre azul lavanda claro (que de día no parezca de noche) |
| `papel_marinero.svg` | Papel de rayas | marinero | rayas de colchón de marinero, azul y crema; ahora uso tus rayas lavanda teñidas de azul, mejóralo |

### Suelos (`<pattern>`; el suelo va plano, sin perspectiva, como tus tablas)
| Archivo | Pieza | Estilo | Qué tiene que evocar |
|---|---|---|---|
| `piso_musgo.svg` | Alfombra de musgo | bosque | musgo mullido con algún trébol |
| `piso_barro.svg` | Baldosa de barro | huerta | baldosa de barro cocido murciana, con juntas |
| `piso_damero.svg` | Damero rosa | dulce | damero de dos rosas, como un mantel de pastelería |
| `piso_cubierta.svg` | Tablones de cubierta | marinero | tablas de barco, con clavos y junta oscura |
| `piso_noche.svg` | Moqueta azul noche | noche | moqueta azul con estrellitas tejidas |

### Vistas (`<g id="vista">`, tres horas cada una: `-manana`, `-tarde`, `-noche`)
| Archivo base | Pieza | Estilo | Qué tiene que evocar |
|---|---|---|---|
| `vista_tejados` | Ventana a los tejados | básica (es la primera que se tiene) | tejados de teja de un pueblo, con un campanario |
| `vista_huerta` | Ventana a la huerta | huerta | bancales, un limonero y una acequia, con la sierra al fondo |
| `vista_pasteleria` | Ventana a la pastelería | dulce | la pastelería de enfrente, con toldo a rayas y escaparate |
| `vista_mar` | Ventana al mar | marinero | el mar con un velero y una gaviota pequeña |
| `vista_estrellas` | Ventana a las estrellas | noche | de mañana, cielo pálido con la luna que se va; de tarde, las primeras estrellas; de noche, cielo lleno |

De noche, que se vean ventanitas encendidas (en tejados y pastelería) o el reflejo de la luna (en el mar). Así la noche no es solo «más oscura».

### Camas (`<g id="pieza">` en el hueco de la cama, (232, 158)–(340, 228))
| Archivo | Pieza | Estilo | Cómo va |
|---|---|---|---|
| `cama_hierro.svg` | Cama de hierro | básica | **cama entera**, que sustituye al somier. Es la que tienen casi todos los cuartos al empezar, así que tiene que ser bonita y sencilla: barrotes blancos, colcha lisa y almohada |
| `cama_dosel.svg` | Cama con dosel | dulce | cama entera; el dosel puede subir por la pared hasta y = 120 y no más (encima van los cuadros) |
| `hamaca.svg` | Hamaca de red | marinero | cama entera: una hamaca colgada entre dos postes, dentro del hueco |
| `colcha_ganchillo.svg` | Colcha de ganchillo | huerta | solo la colcha, **sobre tu somier**, en el mismo sitio que tu colcha de retales |
| `manta_hojas.svg` | Manta de hojas | bosque | solo la manta, sobre el somier |
| `edredon.svg` | Edredón de estrellas | noche | solo el edredón, sobre el somier |

## Hoja de muestra (`lote-01/hoja.png`)
Por cada capa y cada cama, el cuarto de cerca y a 84 px, con tu caja del lote 0. Pon también **un cuarto de cada estilo con todas sus piezas juntas** (papel, suelo, vista y cama), para ver si se nota la familia.

## No hace falta
Tus motivos del lote 0 que aún no tienen pieza (tulipanes, vichy, hidráulica y esparto) entrarán como piezas nuevas en el catálogo más adelante. No los rehagas.
