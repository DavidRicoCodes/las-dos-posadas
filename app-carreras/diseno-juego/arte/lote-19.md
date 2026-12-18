# Lote 19: huéspedes que no se repiten (especies, marcas, accesorios y pelajes raros)

**Lee antes:**
- `CONTRATO.md`;
- `lote-08.md` y tus `lote-08/NOTAS.md`: la geometría, las capas y los centinelas son los mismos;
- `lote-09.md`: las zonas de la ropa;
- `GDD.md` §3 (los huéspedes: estilo, gusto y rasgo);
- `juego/src/main/kotlin/posadas/juego/Contenido.kt`: `RASGOS` y `Gusto`. Solo para leer.

**Escribe solo en** `diseno-juego/arte/lote-19/`.

## Qué es
Hoy hay 11 especies con 3 pelajes: a las pocas semanas, los huéspedes se repiten. Queremos que **cada huésped sea único** y que la app lo monte al azar con piezas sueltas:

**especie × pelaje × marca × accesorios**

Con 20 especies, 4 pelajes, 8 marcas y 32 accesorios salen miles de huéspedes distintos.

**Regla del proyecto: cada pieza tiene que servir al juego.** Por eso los accesorios no son adorno suelto:
- **dicen el gusto del huésped**, así que se puede adivinar qué deseo pedirá antes de que lo pida;
- **dicen su rasgo** (ventanera, cotilla, musical…).

Así mirar a un huésped es información: «lleva gafas y un libro: le van a gustar las cosas de leer».

## A. Ocho especies nuevas
`zorro`, `tejon`, `nutria`, `buho`, `cabra`, `cerdita`, `tortuga` y `caracol`.

- Mismas reglas que el lote 08: `viewBox="0 0 56 64"`, cuerpo de judía y la cara común aparte.
- Capas `detras`, `cuerpo` y `delante`.
- Centinelas `#C8C8C8` (base) y `#A0A0A0` (sombra).
- **La prueba:** las 20 especies en fila, sin color y a 32 px, y que se distingan todas por la silueta. Si alguna no pasa, cámbiala por otra especie y dilo en las notas.

## B. Ocho marcas para cualquier especie
Ya hay `antifaz`, `pecas` y `calcetines` (lote 08). Añade **cinco**:
- `marca-babero` (pecho claro);
- `marca-ojo` (una mancha alrededor de un ojo);
- `marca-punta` (la punta de las orejas, o de la cabeza si no tiene);
- `marca-lunares` (tres o cuatro manchas grandes en el cuerpo);
- `marca-rayas` (rayas suaves en la cabeza y el lomo).

**Cómo va el color.** Las marcas van con un tercer centinela, **`#E6E6E6`**. La app lo cambia:
- por crema en los pelajes oscuros;
- por un tono más oscuro en los claros.

Se pintan encima del cuerpo y debajo de la ropa y de la cara. Tienen que caber en las cajas de cabeza y cuerpo de **todas** las especies. En las notas, di en cuáles no quedan bien (el caracol, la tortuga…) para que la app no las combine.

## C. 32 accesorios: el gusto y el rasgo a la vista
Son de huésped, no de posadera. Van en las mismas zonas que la ropa del lote 09:
- `CABEZA`;
- `CARA` (gafas);
- `CUELLO`;
- `MANO`: algo en brazos, en la capa `delante`;
- `ESPALDA`.

Cada archivo lleva su grupo `<g id="accesorio">` y, si hace falta, un `<g id="detras">`.

**Por gusto (4 de cada uno, 20 en total)**

| Gusto | Accesorios |
|---|---|
| luz | `farol_mano`, `vela_palmatoria`, `diadema_luciernaga`, `gorro_estrella` |
| textil | `gorro_lana`, `bufanda_rayas`, `ovillo_agujas`, `chal_ganchillo` |
| plantas | `flor_oreja`, `sombrero_flores`, `maceta_brazos`, `corona_hojas` |
| lectura | `gafas_redondas`, `libro_brazo`, `cartera_cuero`, `pluma_oreja` |
| golosinas | `cesta_magdalenas`, `piruleta`, `tarro_miel`, `cuchara_palo` |

**Por rasgo (uno de cada uno, 8 en total)**

| Rasgo | Accesorio |
|---|---|
| ventanera | `prismaticos` |
| cotilla | `carta_mano` |
| musical | `flautilla` |
| golosa | `babero_cuadros` |
| coleccionista | `lupa` |
| presumida | `lazo_grande` |
| dormilona | `antifaz_dormir` (subido a la frente) |
| manitas | `martillo_madera` |

**Cuatro accesorios de viaje**, para que no todos vayan cargados: `mochila`, `bolsa_tela`, `sombrero_paja` y `paraguas`.

**Que se lean a 32 px.** Si un accesorio no se entiende a ese tamaño, simplifícalo o propón otro.

## D. Pelajes raros
El raro es la pieza de colección del álbum: uno de cada 20 huéspedes, más o menos.
- En las notas, **un cuarto pelaje por especie**, más vistoso pero dentro de la paleta.
- Además, **tres motivos raros** que valgan para cualquier cuerpo:
  - `raro-estrellitas`;
  - `raro-motas`;
  - `raro-degradado`. Ojo: el contrato no deja usar degradados de verdad, así que hazlo con dos o tres bandas planas.

Los motivos van con el centinela `#E6E6E6`, como las marcas.

## E. Las reglas de la mezcla (en tus notas)
Escribe las reglas para que la app nunca monte algo feo:
- cuántos accesorios lleva un huésped: propón uno, a veces dos y nunca tres;
- qué zonas no se juntan;
- qué especies no llevan qué (el caracol no lleva bufanda, el búho no lleva sombrero de ala…);
- qué marcas no van con qué especies.

## Hoja de muestra (`lote-19/hoja.png`)
- Las 20 especies en silueta, a 32 px.
- Las 8 marcas puestas en tres especies distintas.
- Los 32 accesorios en la ardilla y en el erizo.
- **La prueba de los 24:** 24 huéspedes montados al azar con tus reglas, en una cuadrícula de 6 × 4, a 84 px. Que no haya dos iguales y que **en cada uno se adivine el gusto**. Pon debajo de cada uno lo que crees que le gusta.

## Entrega
- Los SVG;
- la hoja;
- `NOTAS.md`, con los pelajes (incluido el raro) en hexadecimal, las reglas de la mezcla y lo que no pasa la prueba.
