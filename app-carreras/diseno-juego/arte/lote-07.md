# Lote 07: la bota por fuera, cómo crece y el recibidor

**Lee antes:**
- `CONTRATO.md`;
- `GDD.md` §7.4 («la zapatilla por fuera»);
- `REVISION-1.md` §4.3 y §5 (el recibidor y sus mejoras);
- las capturas `referencia/lote02-bota.png` y `referencia/bota-*.png`, para ver cómo es hoy.

**Escribe solo en** `diseno-juego/arte/lote-07/`.

## Qué es
Cada posada es una **zapatilla de correr gigante**:
- la de Mei, menta;
- la de Cristina, lavanda.

Por fuera es lo primero que se ve al abrir la app y lo que la otra ve de ti: tu **fachada**. Hoy la dibuja el código con formas planas; este lote la pone en tu mano.

## Geometría (no es la del cuarto)
- `viewBox="0 0 360 470"`, el mismo lienzo que la pantalla de la posada (`Escena.kt`). Grosor raíz: 2,2.
- **La silueta es fija**, porque la app mide encima. Usa estos caminos como guía exacta del contorno:
  - silueta: `M 20 418 L 20 70 C 20 44 34 34 56 32 L 170 28 C 196 27 206 38 206 60 L 208 232 C 208 246 216 252 230 256 L 300 280 C 336 292 350 318 350 352 L 350 418 Z`
  - cuello (la boca de la zapatilla): `M 22 70 C 22 48 36 38 56 36 L 170 32 C 194 31 203 41 204 60 L 204 80 L 22 88 Z`
  - puntera: `M 276 418 L 276 346 C 296 326 330 326 350 350 L 350 418 Z`
  - suela: `M 18 412 L 352 412 C 360 412 364 418 362 426 L 359 444 C 358 450 353 454 346 454 L 22 454 C 14 454 10 450 10 444 L 10 422 C 10 416 13 412 18 412 Z`
- **Huecos que pinta la app encima** (dibuja lo que quieras debajo, pero solo se verá el marco alrededor):
  - 6 cuartos de 84 × 65,3, en x = 26 y x = 114, con y = 98, 167,3 y 236,7;
  - el cuarto de la posadera: x 26-198, y 308-410;
  - el recibidor: x 212-340, y 300-410.
- **El color de la dueña:** usa el **color centinela `#C8C8C8`** para la lona principal y **`#A0A0A0`** para su sombra. La app los cambia por menta o lavanda. No uses esos dos grises para nada más.

## Piezas
| Archivo | Qué |
|---|---|
| `bota-base.svg` | La zapatilla entera: lona con su sombra, costuras de pespunte, ojales del cuello (sin cordón), lengüeta, talón reforzado, puntera de goma, suela con dibujo y unas marcas de uso amables. Sin marca comercial |
| `cordones-menta.svg`, `cordones-lavanda.svg` | Los cordones cruzados por los ojales, con la lazada. Solo los cordones |
| `parche-limon.svg`, `parche-estrella.svg` | Parches cosidos en la lona. **Tú eliges dónde**, sin tapar los huecos; di la caja en tus notas |
| `puntera-cereza.svg` | Una puntera pintada con cerezas, encima de la puntera |
| `veleta.svg` | Una veleta de hierro que sale de la boca de la zapatilla (puede ser una zapatilla con alas o una golondrina) |
| `etapa-2.svg` … `etapa-5.svg` | **Cómo crece la posada** (C5). Cada archivo trae **solo lo que añade** esa etapa, y se pintan acumuladas, en orden. Las etapas: 2, jardineras con flores bajo las ventanas de los cuartos; 3, un toldo de rayas sobre el recibidor y un farol en la puerta; 4, una buhardilla con ventanuco en la boca de la zapatilla; 5, de cuento: hiedra que sube por el talón, chimenea con humo en espiral, banderines y un nido. Cada etapa tiene que notarse **desde lejos**, porque es la meta de semanas |
| `recibidor-fondo.svg` | La pared y el suelo del recibidor (x 212-340, y 300-410), con su puerta de entrada |
| `mostrador.svg`, `mostrador-2.svg` | El mostrador de recepción, sencillo y mejorado (con campanita y libro de registro) |
| `banco.svg`, `banco-largo.svg` | El banco de espera, de 2 y de 4 sitios |
| `butaca.svg`, `butaca-2.svg` | La butaca del de paso, de 1 y de 2 plazas |
| `tarro-1-vacio.svg`, `tarro-1-medio.svg`, `tarro-1-lleno.svg` | El tarro de propinas en tres niveles |
| `tarro-2-*.svg` (los mismos 3 niveles) | La tinaja |
| `tarro-3-*.svg` (los mismos 3 niveles) | La tinaja con lazo |

Las piezas del recibidor van en coordenadas de la bota, cada una en su sitio dentro del recibidor. Propón tú la distribución, y que **quepan las mejores a la vez**: mostrador-2, banco largo, butaca-2 y tarro-3.

## Jugabilidad
- Las **etapas** son la recompensa visible de la progresión larga.
- Las **mejoras del recibidor** dan ventajas pequeñas: más huéspedes de paso y más propina. Cada una tiene que verse **mejor** que la anterior.
- El **exterior** es pura identidad: lo ve la otra.

## Entrega
- Los SVG;
- `hoja.png`, con:
  - la bota en menta y en lavanda, en las 5 etapas, de lejos (180 px de ancho) y de cerca;
  - todas las combinaciones del exterior;
  - el recibidor básico y el recibidor con todo mejorado;
- `NOTAS.md`, con las cajas de cada pieza.
