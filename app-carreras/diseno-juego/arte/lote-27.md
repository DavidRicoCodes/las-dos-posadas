# Lote 27: la posadera a tu gusto

**Lee antes:**
- `CONTRATO.md`;
- `lote-08.md` y `lote-08/NOTAS.md`: las posaderas y los centinelas de pelaje;
- `lote-09.md`: las prendas;
- `lote-15/DISENO.md`, apartado del onboarding;
- `lote-18/BIBLIA.md`.

**Escribe solo en** `diseno-juego/arte/lote-27/`.

## El problema
Lo primero que ven Mei y Cristina el 6 de enero es «Tu posadera». Hoy esa pantalla tiene:
- **tres gatas** que solo cambian de color (crema, naranja y gris);
- un nombre;
- tres estilos favoritos (bosque, huerta y dulce).

David dice, con razón, que se queda pocha: no hay casi nada que elegir y nada que personalizar. Es la primera impresión del regalo.

## Lo que quiero
Una posadera que se sienta **suya**, sin convertirse en un editor de avatares. Como mucho, **tres decisiones visibles**, cada una con opciones que se distingan de un vistazo:

### 1. Quién es: 6 especies
La gata se queda y es la primera opción. Añade **5 especies más**: perra, zorra, mapache, panda roja y ardilla.
- Ninguna puede ser huésped. Los huéspedes son erizo, liebre, ratón, rana, topo, oveja, pato, petirrojo y los ilustres.
- La ardilla, el zorro y el tejón ya existen como dibujos sueltos del lote 08. Puedes rehacerlos o tomarlos como base.
- Cada especie, en las mismas poses que la gata: de pie (`<especie>.svg`), saludando (`<especie>-saluda.svg`) y asomada (`asoma-<especie>.svg`, como en el lote 26).
- **Con los centinelas de pelaje**, para que la app las tiña.

### 2. Su pelaje: 6 por especie
Que no sean solo cambios de color. Para la gata, por ejemplo: crema, naranja atigrada, gris, carey, blanca y negra con calcetines, y siamesa.
- Los dibujos del pelaje (rayas, manchas, máscara, calcetines) van en **capas aparte**, `marca-<especie>-<id>.svg`, encima del cuerpo y debajo de la ropa.
- Pon los colores en `PELAJES.md`, en una tabla con especie, id, base, sombra y marca.

### 3. Un detalle: 8 complementos
Una sola pieza, que lleva siempre puesta:
- pañuelo al cuello, lazo en la oreja, gafas redondas, flor tras la oreja, boina, delantal, bufanda corta y diadema de hojas;
- cada uno en **3 colores** de la paleta, para que Mei y Cristina puedan ir a juego o no;
- `complemento-<id>.svg`, que encaje en las 6 especies. Si alguno no encaja en alguna, dilo en las notas.

### La pantalla
Maqueta de «Tu posadera» a 1080 × 2400 (`pantalla-posadera.svg` y `.png`):
- la posadera grande arriba, que **reacciona** cuando eliges algo: saluda, parpadea o se mira la flor;
- tres filas que se deslizan a los lados: especie, pelaje y complemento;
- el nombre;
- el estilo favorito.

Que no parezca un formulario. Inspírate en un probador o en un tocador de la posada, nunca en el creador de personajes de un juego concreto.

## Entrega
- los SVG;
- `hoja.png`: las 6 especies con sus 6 pelajes, a 360 y a 84 px de ancho, y una fila con los 8 complementos sobre la gata;
- `PELAJES.md`;
- `NOTAS.md`, con su **Jugabilidad**: por qué cada opción se distingue de lejos, en la bota y en las escenas de lazo, donde las dos posaderas salen juntas.
