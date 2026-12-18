# Lote 26: la vista de lejos

**Lee antes:**
- `CONTRATO.md`;
- `lote-11.md` y `lote-11/NOTAS.md`: el mundo y sus capas;
- `lote-25.md`, apartado 5: la bota cerrada. No llegó en tu entrega, así que pasa a este lote;
- las capturas `referencia/c5-lejos-cerrada.png`, `c5-lejos-asomados.png` y `c5-cerca-interior.png`.

**Escribe solo en** `diseno-juego/arte/lote-26/`.

## Qué ha cambiado
Desde el 17 de diciembre, la vista de lejos y la de cerca son distintas:
- **De lejos**, las dos botas se ven cerradas: lona, ventanas y lo que se ha decorado por fuera.
- **De cerca** se quita la fachada y se ve el interior.

David dice que de lejos se siente vacía, por dos motivos:
1. **las ventanas están vacías;**
2. **arriba sobra mucho cielo y abajo, mucho césped.**

El 17 de diciembre Claude metió versiones provisionales, dibujadas en código, de los asomados (2), la cometa (3) y el camino con sus viajeros (4). Míralas en `referencia/c5-lejos-asomados.png` y `c5-lejos-ventanas.png`. Este lote es para sustituirlas por arte de verdad.

Lo que se añada tiene que **servir al juego**: decir algo que la jugadora quiera saber. No basta con rellenar. Y no puede quedar amontonado.

## 1. La bota cerrada
Las piezas del apartado 5 del lote 25, con los mismos nombres y cajas:
- `ventana-cerrada.svg`, `ventana-vacia.svg`, `ventana-huesped.svg` y `ventana-huesped-noche.svg`, de 30 × 32;
- `ventana-casa.svg`, de 34 × 34;
- `escaparate.svg`, `puerta.svg` y `pespunte.svg`.

Las ventanas de cuarto van centradas en x 68 y 156, con la parte de arriba en y 108, 177 y 247. Las de la casa de la posadera, en x 69 y 155, y 16 unidades bajo el techo de su casa. Mide sobre `c5-lejos-cerrada.png`.

## 2. Los que se asoman
Ahora la app asoma a cada huésped en su ventana. Para salir del paso, recorta la cabeza de su chibi, y de lejos se lee como una mancha de color.

Quiero un **asomado por especie**: la cabeza, las orejas y las dos patitas apoyadas en el alféizar, dentro de la caja de 30 × 32. Tiene que leerse a **13 px de alto**, que es lo que mide la ventana en el mundo.

| Archivo | Quién |
|---|---|
| `asoma-<especie>.svg` | los 8 comunes: erizo, liebre, raton, rana, topo, oveja, pato, petirrojo |
| `asoma-<ilustre>.svg` | los 6 ilustres: melchora, bartolo, cayetano, nieves, abu, candida |
| `asoma-gata.svg` | la posadera, para una de las ventanas de su casa |
| `asoma-sombra.svg` | una silueta tras el visillo, para quien duerme: de noche, y la mitad de los huéspedes de día, para que no se asomen todos a la vez |

- **Tinta y pelaje:** usa los centinelas de pelaje de siempre (base y sombra), para que la app los tiña con el pelaje de cada huésped.
- **Prueba de lectura:** a 13 px se reconocen la especie, por la silueta de las orejas o el pico, y el color del pelaje. Los ojos pueden quedarse en dos puntos.

## 3. El cielo: la cometa de la semana
Propuesta de Claude, que puedes discutir en tus notas: una **cometa compartida** vuela sobre el jardín, atada al banco del lazo. Su cola son **siete lacitos**, uno por día de la semana, de lunes a domingo:
- **sin color** si ese día no ha corrido nadie;
- **menta** si corrió Mei, **lavanda** si corrió Cristina;
- **mitad y mitad, con un corazón**, si corrieron las dos (día de lazo).

El lunes la cola empieza en blanco. No es un marcador: no compara a una con otra y descansar no se castiga, solo queda un lazo sin color.

| Archivo | Qué |
|---|---|
| `cometa.svg` | la cometa, unos 70 × 80, en papel y colores de las dos, con un nudo abajo donde nace la cola |
| `cola-lazo-vacio.svg`, `cola-lazo-mei.svg`, `cola-lazo-cristina.svg`, `cola-lazo-dos.svg` | los lacitos, unos 16 × 12 |
| `cometa-hilo.md` | cómo cae el hilo: una curva de la cometa al banco, más floja en un día tranquilo |

Añade además **2 nubes nuevas** y **una bandada de 3 pájaros** muy simple, para que el cielo respire sin llenarse.

## 4. El césped: el camino
- Un **camino de tierra** cruza el césped por debajo de los letreros, de bota a bota, pasando por la entrada del jardín: `camino.svg`, a lo ancho del mundo (1020).
- Por ese camino **llegan los que vienen de paso o esperan cuarto**: la app los pone de pie en el camino, delante de su bota. Dibuja `maleta.svg`, una maletita (14 × 12) que llevan al lado, para que se lea que están de viaje.
- Bordes del camino: `mata-1.svg` a `mata-3.svg`, `flores-camino.svg` y `piedra.svg`. Pocas piezas y pequeñas.

## Entrega
- los SVG;
- `hoja.png`: el mundo entero a 1080 × 2400, de día y de noche, con una semana de ejemplo (L Mei, M nadie, X las dos, J Cristina…), dos asomados, una sombra y un viajero en el camino;
- `NOTAS.md`, con las cajas y su **Jugabilidad**: qué se lee de lejos, y por qué no queda amontonado.
