# C3 · El jardín del lazo: reglas

Parte de `REVISION-1.md` §5.1, `estudio-economia.md` §3 (a), el arte del lote 06 (piezas) y del lote 11 (suelo), y el diseño de pantallas de Astra (lote 15, §3).

## Qué es
Una cuadrícula de **12 × 5 casillas** entre las dos botas:
- casillas de 25 de ancho y 26 de fondo;
- la fila 0 es la del fondo y la 4, la de delante;
- el suelo va de y = 316 a y = 446.

El jardín es **uno solo para las dos**: Mei y Cristina ven lo mismo en el mismo sitio.

## Cómo se juega
1. **Elegir:** desde el jardín, «Elegir para el jardín» abre la tienda del jardín: 25 piezas pagadas con la **hucha común**.
2. **Colocar:** se ve media cuadrícula (6 × 5) con casillas de 52 dp, y dos botones: «Primera mitad» y «Segunda mitad». Una pieza de 2 casillas ocupa la casilla tocada y la de su derecha.
3. **Plantar:** el botón dice el precio y el saldo que queda («380 − 40 = 340 en la hucha»).
4. **Mover:** se toca una pieza puesta y luego otra casilla. Mover es gratis.

La otra recibe el aviso: «Cristina ha plantado lavanda junto al banco».

## Reglas
- **Sitio:** las casillas no se pisan. Una pieza de 2 casillas no puede quedarse a medias fuera del borde.
- **Únicas:**
  - las 4 productivas y las 4 de función se compran una vez cada una;
  - las 17 de encanto se repiten: tiene sentido poner varios caminos, vallas o flores.
- **Con las dos conectadas,** plantar es una transacción en Firestore que, en un mismo paso:
  - comprueba el saldo de la hucha y que el sitio sigue libre;
  - cobra;
  - escribe el jardín.

  Si la otra acaba de ocupar la casilla, no se cobra y se pide otro sitio. Sin conexión no se planta: «El jardín se decora con conexión, para que las dos lo veáis igual». En la partida local (sin Firebase), todo pasa en el móvil.
- **El jardín de partida** es un regalo de David y ya está puesto el 6 de enero:
  - el **banco del lazo** en medio;
  - el **buzón**;
  - un **camino de losas** de tres tramos hacia el banco;
  - dos tramos de **valla**.

## Qué hace cada pieza (todas sirven al juego)
**Productivas** (colmena 150, limonero 250, gallinero 350, pozo 450):
- dan **1 moneda cada noche a cada tarro**, a los dos a la vez;
- dan **1,5** si la dueña del tarro ha corrido en los últimos 7 días: el jardín está **regado**;
- entran en el tarro y en su tope, y lo que rebosa va a la hucha, como siempre.

**De función:**
- **regadera:** llena si has corrido esta semana y vacía si no. Es la cara visible del riego: «corre y tu jardín rinde más», sin culpa, porque vacía sigue dando;
- **buzón:** con carta si la otra te ha dejado una pegatina en los últimos 2 días;
- **farolillos:** se encienden de noche (de 20 a 7 h) y los días de lazo (las dos habéis corrido hoy);
- **banco del lazo:** ver «Pendiente».

**De encanto** (de 20 a 150): suman el **encanto del jardín**, que se ve en la tienda del jardín y que en C5 contará para las estrellas de las dos posadas.

## Jugabilidad
- **La hucha por fin sirve para algo visible.** Hasta ahora el rebose y el 10 % se iban a un número. Ahora cada moneda que va a la hucha acaba en una flor que las dos ven. Esto le da sentido a recoger el tarro y a que rebose.
- **Las dos cuentan sin competir.** Corre una o corre la otra, la hucha es la misma, y lo que una planta le aparece a la otra con aviso. La que corre poco también aporta y también elige.
- **Correr despierta el jardín, pero no lo es todo.** El riego (×1,5) es un empujón pequeño, de 4 a 6 monedas al día con las 4 productivas, entre el 9 y el 14 % del ingreso. Si no corres, no pierdes nada: la regadera solo está vacía.
- **Decisión de verdad:**
  - una productiva cara rinde poco a poco y se amortiza despacio, de 75 a 225 días;
  - una de encanto es bonita ya;
  - las de función enseñan cosas.

  No hay una compra óptima evidente, que es lo que se busca.
- **Riesgo:** gastar la hucha en el jardín compite con nada, porque la hucha no tiene otro uso hasta C4 y C5. Cuando lleguen, el balance de la fase E tendrá que repartirla.

## Pendiente
- El **banco del lazo** tendrá a un huésped de casa tomando el sol. Hace falta elegirlo con las dos posadas y se deja para C5.
- El **encanto** contará en las estrellas (C5).
- Los proyectos del lazo (laguito, huerto…) llegan en la v1.1 con el lote 17.
