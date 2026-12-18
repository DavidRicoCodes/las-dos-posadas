# Lote 08: los personajes (posaderas, huéspedes comunes, Melchora y Tula)

**Lee antes:**
- `CONTRATO.md`;
- `GDD.md` §3 (los huéspedes), §3.8 (Tula) y §7.1 (la posadera);
- `ESTILO.md` §8;
- `app/src/main/java/posadas/app/ui/arte/Chibi.kt`, solo para leer cómo es hoy. No lo toques.

**Escribe solo en** `diseno-juego/arte/lote-08/`.

## Qué es
Los personajes son **lo que más se mira**: viven en los cuartos, piden deseos y ponen cara. Hoy son chibis provisionales hechos en código. Quiero que tengan tu mano, sin perder lo que funciona:
- **cuerpo de judía** compartido;
- cabeza un 10 % más ancha que alta;
- la especie se reconoce **por la silueta** (orejas, cola, hocico, púas);
- **la misma cara para todos**.

Nada de personajes de otros juegos o marcas: tienen que ser vuestros.

## Geometría (para que la ropa sirva a todos)
- `viewBox="0 0 56 64"`, grosor raíz 1,75.
- **Cabeza:** de x 11 a 45 y de y 15 a 44.
- **Cuello:** y 41-47.
- **Cuerpo:** hasta los pies, que apoyan en y = 62.
- **Ojos:** a la altura de y ≈ 30.

Puedes redibujar la judía a tu mano, pero sin salirte de esas cajas: la ropa del lote 09 va encima.

**Capas.** Cada personaje es un archivo con tres grupos:
- `<g id="detras">`: cola, oreja de atrás, alas plegadas;
- `<g id="cuerpo">`: la judía y la cabeza;
- `<g id="delante">`: hocico, manchas, bracitos, púas delanteras.

**La cara va aparte**, porque la pone la app.

**Pelaje.** Usa el color centinela **`#C8C8C8`** para la base y **`#A0A0A0`** para la sombra: la app los cambia por el pelaje elegido. Lo demás (narices, mofletes, picos, patas) va en colores reales de la paleta. En tus notas propón **3 pelajes por especie**, y **5 para las posaderas**.

## Piezas
| Archivo | Qué |
|---|---|
| `caras.svg` | Una cara común, con cinco grupos: `a_gusto`, `contento` y `encantado` (tres grados de felicidad, **ninguna triste**), `parpadeo` y `dormida` (para Tula). Ojos, boca y mofletes, centrados en x = 28 y y = 30 |
| `gata.svg`, `ardilla.svg` | Las posaderas: gata (Mei) y ardilla (Cristina) |
| `marca-antifaz.svg`, `marca-pecas.svg`, `marca-calcetines.svg` | Marcas de pelaje para las posaderas, en blanco roto, encima del cuerpo y bajo la cara |
| `gata-saluda.svg`, `ardilla-saluda.svg` | Segunda pose de las posaderas, con un brazo en alto |
| `erizo.svg`, `liebre.svg`, `raton.svg`, `rana.svg`, `topo.svg`, `oveja.svg`, `pato.svg`, `petirrojo.svg` | Los huéspedes comunes |
| `maleta.svg` | La maleta con la que llegan, con un hueco redondo para la pegatina de estilo (la pone la app) |
| `melchora.svg`, `melchora-corona.svg` | Melchora, la camella de Oriente, y su corona aparte. La camella puede salir del cuerpo de judía (cuello largo, joroba), pero sin salirse del lienzo |
| `tula-dormida.svg`, `tula-despierta.svg` | Tula, la lirona del lazo: dormida sobre la cuerda, tapada con una hoja, y estirándose al despertar. `viewBox="0 0 80 48"`; la cuerda pasa a y = 30 |

## La prueba
Los 12 personajes en fila, **sin color y a 32 px**: tienen que distinguirse todos por la silueta.

## Entrega
- Los SVG;
- `hoja.png`, con:
  - cada personaje con las 3 caras y sus 3 pelajes;
  - la fila en silueta;
  - dos personajes dentro de un cuarto de la bota, a 84 px;
- `NOTAS.md`, con los pelajes propuestos en hexadecimal.
