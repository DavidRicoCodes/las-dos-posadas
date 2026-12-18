# Lote 11: el mundo (cielo, loma, lazo y jardín)

**Lee antes:**
- `CONTRATO.md`;
- `REVISION-1.md` §4.1 (el mundo: bota · jardín · bota);
- `app/src/main/java/posadas/app/ui/posada/Mundo.kt` y `Jardin.kt`, solo para leer;
- `referencia/bota-*.png`.

**Escribe solo en** `diseno-juego/arte/lote-11/`.

## Qué es
De lejos se ven **las dos zapatillas y el jardín en medio**, con un lazo de cuerda que las une por arriba y banderines menta y lavanda colgando. Es la primera imagen de la app cada día.

## Geometría
- El mundo mide **1020 × 470**:
  - la bota de Mei, de x 0 a 360;
  - el jardín, de x 360 a 660;
  - la bota de Cristina, de x 660 a 1020.
- El suelo está en y = 446.
- **Prohibido el degradado** (como en todo): el cielo va en 3-4 bandas planas con borde a mano.

## Piezas
| Archivo | Qué |
|---|---|
| `cielo-manana.svg`, `cielo-tarde.svg`, `cielo-noche.svg` | El fondo, de 1020 × 470, con sus bandas. La noche, con estrellas fijas |
| `sol.svg`, `luna.svg` | **Sin cara.** Un sol de papel recortado y una luna creciente |
| `nube-1.svg`, `nube-2.svg`, `nube-3.svg` | Nubes sueltas (hasta 140 × 60), que se mueven despacio |
| `loma.svg` | La loma de hierba de 1020 de ancho, del y = 400 al 470: borde dibujado, briznas y alguna flor |
| `jardin-suelo.svg` | El suelo del jardín, de 300 × 470 en sus coordenadas: hierba con borde, para la cuadrícula de 12 × 5 casillas (sin dibujar la cuadrícula) |
| `lazo-cuerda.svg` | La cuerda de 1020 de ancho, que va de la boca de una bota a la de la otra (de (60, 40) a (960, 40), colgando hasta y = 110 en el centro) |
| `lazo-nudo.svg` | El nudo del centro, grande y bonito: es el símbolo de las dos |
| `banderin-menta.svg`, `banderin-lavanda.svg` | Banderines de 24 × 30, para colgar a lo largo de la cuerda |
| `letrero.svg` | Una tablilla de madera de 100 × 30, sin texto (el nombre lo escribe la app) |
| `luciernagas.svg` | 5 o 6 puntitos de luz sueltos para la noche |
| `pajaros.svg` | Una bandada lejana de 3 pájaros en uve, para la mañana |

## Jugabilidad
El mundo es decorado, pero **cuenta cosas**:
- la hora del día (cielo, sol o luna, luciérnagas);
- el lazo, que de noche, en día de lazo, enciende los farolillos del jardín (lote 06).

## Entrega
- Los SVG;
- `hoja.png`, con el mundo completo a las 3 horas, a 1020 y a 360 de ancho (como se ve en el móvil), con dos botas de relleno;
- `NOTAS.md`.
