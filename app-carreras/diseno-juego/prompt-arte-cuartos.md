# Prompt para una primera pasada de arte de los cuartos (otro modelo)

> **Hecho (lote 0, en `cuarto-pinar/`).** Desde aquí, el arte se encarga por lotes con `diseno-juego/arte/CONTRATO.md` y `diseno-juego/arte/lote-NN.md`.

**Qué le toca a él y qué queda hecho.** Ya está hecho en la app (C1, 17 dic): el cuarto es un solo dibujo para la bota y el primer plano, el zoom es real, y la luz cambia con la hora. Lo que puede hacer mejor otro modelo es **el dibujo en sí**: la caja del cuarto (que hoy es plana y algo sosa), los papeles y suelos, la ventana y las piezas grandes (cama, mesilla). Cuando lo devuelva, lo paso a código y lo encajo en estas coordenadas.

Cópialo tal cual. Pide SVG, no imágenes: el SVG se puede pasar a código de Compose sin perder nada, y así lo que se entrega sigue dibujado a mano en código (nada de imágenes generadas dentro de la app).

---

Eres directora de arte de un juego cozy para móvil. Necesito el **arte de una habitación** de una posada, en **SVG**, para pasarlo después a código (Jetpack Compose Canvas). Nada de texto dentro del dibujo, nada de degradados, nada de sombras difusas ni de brillos: tinta y planos.

**El juego.** Dos amigas corren en la vida real y cada carrera trae huéspedes (animalitos: erizo, liebre, ratoncita, rana, oveja) a su posada. La posada es **una zapatilla de deporte vista en corte**, como una casa de muñecas: dentro hay seis habitaciones apiladas, de 84 × 65 unidades cada una (la misma proporción que el primer plano, 360 × 280). Al tocar una habitación, la cámara hace zoom hasta llenar la pantalla y se decora allí.

**Lo más importante:** la habitación tiene que **leerse igual de lejos (84 × 65) que de cerca (360 × 280)**. Es literalmente el mismo dibujo: la app lo escala y hace un zoom de verdad entre los dos tamaños. De lejos solo cambian dos cosas: la línea es el doble de gruesa (4,6 unidades en vez de 2,2, medidas sobre 360) y desaparece la tiza de los huecos libres. De lejos tienen que distinguirse de un vistazo el color de la pared, el suelo, la ventana con su vista, la cama, la lámpara y quién duerme ahí.

**Estilo (obligatorio):**
- Línea de tinta granate `#4A2832`, de grosor único (2,2 unidades a 360 de ancho) y con un temblor leve de dibujo a mano. Rellenos planos pastel.
- Paleta: papel `#FFF5E3`, bandeja `#F6E3C3`, miel `#EBB574` (sombra `#C4874D`), hierba `#A9D08A` (sombra `#7FB06A`), menta `#B5E3CC`, lavanda `#D4C6F0`, corazón `#EE6F87`, colorete `#F4A3A0`, melocotón `#FFB574`, cielo de tarde `#F7B9A1` → `#FCE0B8`.
- Referencias de sensación (no copiar nada concreto): ilustración de cuento para niños, casas de muñecas en corte, láminas de herbario, *cottagecore*. Que no parezca hecho por IA: nada de simetría perfecta, nada de brillo plástico, nada de estética de juego de móvil genérico.
- Prohibido: emojis, iconos de Material, arcoíris, soles con cara, caras tristes.

**Composición de cerca (viewBox `0 0 360 280`):**
- Caja de cuarto en perspectiva suave, frontal: techo hasta y=10, pared del fondo hasta y=196, paredes laterales de 26 de ancho que convergen, suelo en perspectiva de y=196 a y=280.
- Ventana: rectángulo (50, 38)–(146, 126), con alféizar debajo.
- Mesilla: (190, 178)–(226, 224).
- Cama: (232, 158)–(340, 228).
- Huésped (no lo dibujes, solo deja sitio): (98, 186)–(162, 262) de cerca; de lejos crece hasta (60, 84)–(196, 266) y su bocadillo de deseo ocupa (168, 18)–(262, 126).
- Huecos donde van muebles pequeños (deja el sitio libre, márcalo con tiza discontinua): lámpara de techo en (162, 22)–(198, 58); dos cuadros en la pared en (168, 68)–(214, 114) y (228, 68)–(274, 114); maceta en el alféizar en (80, 92)–(116, 128); algo sobre la mesilla en (188, 140)–(228, 180); un rincón del suelo en (34, 208)–(90, 264).
- La ventana tiene **luz según la hora** (ya está en la app, mejórala si quieres): por la mañana una mancha corta y clara en el suelo; por la tarde, larga y de miel; de noche el cuarto queda en penumbra azul y cada lámpara hace un corro de luz en escalones (sin degradados).

**Entrega:**
1. El cuarto de cerca **vacío** (solo la caja, la ventana sin vista y la mesilla) y el mismo **amueblado** (papel de flores, suelo de tablas, cama con colcha de retales, lámpara de papel, dos cuadros, maceta y alfombra).
2. Ese cuarto amueblado reducido a **84 × 65** con la línea de 4,6: comprueba que se lee y dime qué pieza se pierde (no se puede simplificar a parte: es el mismo dibujo).
3. La ventana con la **vista al pinar** a tres horas: **mañana**, **tarde** (dorada) y **noche** (azul, con farolillo encendido dentro del cuarto).
4. Tres papeles (flores, rayas, cuadros vichy) y tres suelos (tablas, baldosa hidráulica, alfombra de esparto), como motivos repetibles en `<pattern>`.

Cada pieza en un SVG aparte, con `viewBox` y coordenadas exactas como arriba, rellenos con los hex de la paleta y la línea como `stroke` (no como contorno convertido en relleno).
