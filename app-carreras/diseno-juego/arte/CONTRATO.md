# Contrato de arte de «Las dos posadas»

Este documento es para el asistente de arte (GPT‑6.3 Astra). Lo mantiene Claude, que pasa el arte a la app.
Cada lote tiene su encargo en `diseno-juego/arte/lote-NN.md`. Este contrato vale para todos.

## Cómo trabajamos
1. **Lee primero** este contrato, el encargo del lote y lo que se cite como referencia.
2. **Escribe solo dentro de la carpeta del lote**, `diseno-juego/arte/lote-NN/`. No toques el código de la app (`app/`, `juego/`), ni otros documentos, ni otros lotes. Si algo de fuera te parece mal, dilo en tus notas.
3. Entrega:
   - **un SVG por pieza**, con el nombre que pida el encargo;
   - **una hoja de muestra en PNG** con todo el lote: cada pieza de cerca (360 de ancho) y a 84 px de ancho, que es como se ve en la bota;
   - un **`NOTAS.md`** con dudas, con lo que no te convence y con lo que propones cambiar.
4. Claude pasa los SVG a la app (`herramientas/svg_a_kotlin.py`), los prueba en el móvil y deja el resultado en `diseno-juego/arte/lote-NN/REVISION.md`. Si algo vuelve, se arregla en el mismo lote.

## El juego, en corto
Mei y Cristina corren en la vida real. Cada carrera trae huéspedes (animalitos chibi) a su posada, que es una **zapatilla vista en corte**, como una casa de muñecas. Cada cuarto se decora pieza a pieza: los muebles van en **huecos** (techo, pared, ventana, mesilla, cama, suelo) y hay tres **capas** (papel de la pared, suelo y vista de la ventana). Cada pieza sube el encanto del cuarto y puede ser justo lo que desea un huésped, así que **cada pieza tiene que reconocerse de un vistazo, incluso de lejos**.

## La regla de oro: el mismo dibujo de lejos y de cerca
El cuarto mide **360 × 280** unidades. En la bota se ve a **84 × 65 px** y, al tocarlo, crece con un zoom real hasta llenar la pantalla. Es el mismo dibujo; de lejos solo cambian dos cosas:
- la línea pasa de **2,2 a 4,6** (la app pone el grosor; no lo fijes por trazo);
- los motivos del papel bajan a un 45 % de intensidad.

De lejos tienen que leerse, por este orden: **quién duerme** (el huésped, que la app pinta encima), **su bocadillo de deseo**, la cama, la ventana con su vista, el color de la pared y el suelo, y la lámpara.

**Lección del lote 0.** El papel de tulipanes era precioso de cerca, pero de lejos se volvía ruido y competía con el huésped. Los motivos de pared tienen que ser **grandes, espaciados y de poco contraste con su fondo**: que de lejos se lea un color con algo de textura, no un estampado.

## Estilo
- **Tinta granate `#4A2832`**, de grosor único y con un temblor leve de dibujo a mano: líneas casi rectas que no lo son del todo, y nada de simetría perfecta.
- **Rellenos planos.** Nada de degradados, sombras difusas ni brillos. La sombra se hace con un plano de un tono más hondo.
- **Paleta.** Puedes usar tonos intermedios si hacen falta, pero que se note que son de esta familia:

  | Nombre | Hex | | Nombre | Hex |
  |---|---|---|---|---|
  | papel | `#FFF5E3` | | menta | `#B5E3CC` |
  | bandeja | `#F6E3C3` | | lavanda | `#D4C6F0` |
  | miel | `#EBB574` | | corazón | `#EE6F87` |
  | miel sombra | `#C4874D` | | colorete | `#F4A3A0` |
  | hierba | `#A9D08A` | | melocotón | `#FFB574` |
  | hierba sombra | `#7FB06A` | | cielo de tarde | `#F7B9A1` → `#FCE0B8` |
  | noche | `#414974` | | cielo de día | `#CFE4F3`, mar `#6F9FCF` |

- **Referencias de sensación** (no copies nada concreto): ilustración de cuento infantil, casas de muñecas en corte, láminas de herbario, *cottagecore* y *fairycore*, y la huerta murciana.
- **Prohibido:** texto dentro del dibujo, emojis, iconos de Material, arcoíris, soles o lunas con cara, caras tristes y el aspecto de juego de móvil genérico o de «hecho por IA».

## Técnica (lo que la app sabe leer)
- `viewBox="0 0 360 280"` siempre, en coordenadas del cuarto, aunque la pieza sea pequeña: se dibuja **en su hueco** (las medidas están abajo).
- Solo estos elementos:
  - `path`, `rect` (con `rx`), `ellipse`;
  - `g` con `id`, `opacity` y `transform` (solo `translate` y `rotate`);
  - `pattern` para los motivos que se repiten.
- **No** uses `text`, `image`, `use`/`symbol`, `mask`, `filter`, degradados, ni `transform` con `scale` o `matrix`.
- Cada forma lleva su `fill` (hex o `none`) y su `stroke` (`#4A2832` o `none`). El grosor va una sola vez en el `<svg>` raíz (`stroke-width="2.2"`).
- **Motivos** (papel, suelo): un `<pattern id="…" patternUnits="userSpaceOnUse">` con una baldosa de 24 a 160 de lado, que repita sin costura. **Su primer elemento es un `rect` de fondo que cubre la baldosa entera**: de lejos la app baja todo menos ese fondo.
- **Vistas**: un `<g id="vista">` dibujado dentro del cristal (55, 43)–(141, 121). Puede salirse; la app lo recorta. Una por hora: `-manana`, `-tarde` y `-noche`. De noche, el cielo es `#414974` o más hondo.
- **Piezas**: un `<g id="pieza">` dentro de su hueco. Que apoye donde tiene que apoyar (en el suelo, en la pared o colgando del techo) y que no se salga del hueco más de 4 unidades.

## Geometría del cuarto (360 × 280)
- Techo: viga hasta y = 10. Pared del fondo de (26, 10) a (334, 196). Paredes laterales de 26 de ancho. Suelo de y = 196 hacia delante, con la forma `M26 196H334L363 228V284H-3V228Z`.
- Ventana: marco de (50, 38) a (146, 126), cristal de (55, 43) a (141, 121), alféizar debajo.
- Mesilla: de (190, 178) a (226, 224), siempre presente.
- Huecos (los primeros son los que más se usan):
  - **techo**: (162, 22)–(198, 58), (252, 22)–(288, 58) y (84, 14)–(112, 42); la app pone el cordón desde la viga;
  - **pared**: (168, 68)–(214, 114), (228, 68)–(274, 114) y (288, 74)–(324, 110);
  - **ventana** (alféizar): (80, 92)–(116, 128), (40, 104)–(72, 136) y (124, 104)–(156, 136);
  - **mesa** (sobre la mesilla): (188, 140)–(228, 180), (150, 150)–(184, 184) y (44, 150)–(74, 180);
  - **cama**: (232, 158)–(340, 228); ya hay somier y cabecero (`cuarto-pinar/amueblado.svg`, grupo `cama`), y las colchas van encima;
  - **suelo**: (34, 208)–(90, 264), (166, 222)–(214, 270) y (290, 232)–(330, 272);
  - **huésped**: no lo dibujes, pero deja libre de (98, 186) a (162, 262).

## Referencias que ya están hechas
- `diseno-juego/cuarto-pinar/` (lote 0, tuyo): el cuarto, el pinar a tres horas, la mesilla, el somier, la colcha de retales y los motivos. **Es la referencia de estilo**: lo nuevo tiene que parecer de la misma mano.
- `diseno-juego/arte/referencia/`: capturas de cómo se ve tu arte dentro de la app, de cerca y en la bota.

## Cómo nos coordinamos (Claude y Astra trabajan a la vez)
- **Astra** escribe en las carpetas `lote-NN/` y en la columna de estado de `COLA.md`.
- **Claude** solo escribe el `REVISION.md` de cada carpeta y no edita los archivos de Astra.
- **Lo que entra en la app** lo decide la lista `herramientas/lotes-integrados.txt`, que mantiene Claude. Un lote que no está en esa lista no se lee, así que puedes trabajar tranquila en él.
- **Si corriges un lote ya integrado**, déjalo dicho en sus `NOTAS.md`: Claude volverá a pasar el conversor.
