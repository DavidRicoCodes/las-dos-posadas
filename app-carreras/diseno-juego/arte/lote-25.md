# Lote 25: la fachada que se decora, el andamio, las luces y el sillón

**Lee antes:**
- `CONTRATO.md`;
- `lote-07.md` y `lote-07/NOTAS.md`: la bota, sus etapas y las cajas de cada pieza;
- `estudio-economia.md`, la tabla de etapas;
- las capturas `referencia/c5-fachada-escena.png` y `referencia/c5-fachada-probar.png`;
- las capturas `referencia/c5-lejos-cerrada.png` (de lejos) y `referencia/c5-cerca-interior.png` (de cerca).

**Escribe solo en** `diseno-juego/arte/lote-25/`.

## Qué hay ya en la app
Cada etapa abre un sitio de la fachada, y cada sitio tiene 4 o 5 versiones que se compran.
- Hoy las versiones solo **cambian los colores** de tu arte del lote 07: las flores de las jardineras, las rayas del toldo, el cristal de la ventana redonda y los cuatro banderines de la puntera.
- El letrero del toldo lleva la inicial de la posadera, y la escribe la app.
- Funciona, pero las versiones se parecen demasiado entre sí. Este lote es para que cada una tenga su forma.

## 1. Las versiones de la fachada
Dibuja cada versión **en el lienzo de la bota (360 × 470)**, en la misma caja que la pieza del lote 07 a la que sustituye, para que la app la pinte encima sin mover nada.

| Sitio (etapa) | Archivo por versión | Versiones |
|---|---|---|
| Jardineras (2) | `jardinera_<id>.svg`: las 6 jardineras, como en `etapa-2` | geranios, claveles, margaritas, lavanda, azahar (con 2 naranjitas) |
| Toldo (3) | `toldo_<id>.svg`: el toldo y el letrero, sin la inicial | cereza, cielo, naranja, huerta (rayas verdes con una guindilla en el letrero) |
| Ventana redonda (4) | `ventana_<id>.svg`: solo la ventana de la buhardilla | cielo, ámbar, rosa, menta. Cada una con un dibujo distinto en el cristal: cruz, flor, luna y hoja |
| Banderines (5) | `banderines_<id>.svg`: los 4 de la puntera | dos (los de ahora), feria (con lunares), miel, huerta |

Los ids son los de `juego/Fachada.kt`: por ejemplo, `jardinera_lavanda` o `banderines_feria`.

## 2. El andamio de palillos
`andamio.svg`, en el lienzo de la bota. Se ve el día de la obra, antes del estreno: palillos atados con cordel y una lona a medio poner. Tiene que servir para las 4 etapas.

## 3. Una luz de noche por etapa
`luz-2.svg` a `luz-5.svg`, en el lienzo de la bota:
- etapa 2: farolillos en las jardineras;
- etapa 3: una bombilla bajo el toldo;
- etapa 4: la ventana redonda encendida;
- etapa 5: luciérnagas en los banderines.

Son solo los puntos de luz (con el halo en un color plano, sin degradados). La app los pinta de noche por encima.

## 4. El sillón de la posadera
`sillon.svg`: un sillón con cojín, a la izquierda del mostrador (lote 07). Ahí espera el ilustre que llega sin cuarto libre. Tiene que caberle un personaje de 56 × 64 sentado.

## 5. La bota cerrada, vista de lejos
De lejos ya no se ven los cuartos: la bota se ve **cerrada**, con su fachada y lo decorado; al acercarte, la fachada se quita y aparece el interior.
Hoy la app dibuja la fachada cerrada a mano, con ventanas sencillas sobre la lona (mira `c5-lejos-cerrada.png`). Dibújala tú, con piezas sueltas que la app coloca en su sitio:

| Archivo | Caja (en el lienzo de la bota) | Qué es |
|---|---|---|
| `ventana-cerrada.svg` | 30 × 32 | contraventanas de madera: el cuarto aún no está abierto |
| `ventana-vacia.svg` | 30 × 32 | cristal con su cruz: cuarto abierto, sin nadie |
| `ventana-huesped.svg` | 30 × 32 | visillos recogidos: alguien vive ahí |
| `ventana-huesped-noche.svg` | 30 × 32, más el halo | la misma, encendida de noche |
| `ventana-casa.svg` | 34 × 34 | las dos ventanas de la casa de la posadera, con una maceta |
| `escaparate.svg` | (226, 334) a (282, 372) | el escaparate del recibidor |
| `puerta.svg` | (296, 334) a (328, 410) | la puerta del recibidor, con su pomo y el felpudo |
| `pespunte.svg` | de x 28 a 196 | la costura entre pisos, para repetirla en cada uno |

Las jardineras de la etapa 2 caen justo bajo las ventanas: que encajen con ellas. Todo tiene que leerse a la escala del mundo, donde la bota mide unos 160 px de alto.

## Entrega
- los SVG;
- `hoja.png`, con las 4 etapas con cada versión, de día y de noche;
- `NOTAS.md`, con la caja de cada archivo y su apartado de **Jugabilidad**:
  - que cada versión se distinga en el zoom del mundo;
  - que la luz de noche no tape a los huéspedes.
