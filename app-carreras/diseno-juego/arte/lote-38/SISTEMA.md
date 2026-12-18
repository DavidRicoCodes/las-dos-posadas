# Entre líneas

Un álbum de sobremesa. Los sobres abren y cierran el recorrido. La estrella de cuatro puntas es el sello de cada página. El resto alterna papeles recortados, objetos de casa y dos escenas nocturnas. Los recortes se giran unos grados y la letra de lectura permanece horizontal. Todo es plano, sin sombras, marcas comerciales ni recursos del sistema.

## Papeles y tintas

| Muestra | Uso |
|---|---|
| #23203C | Tinta de berenjena, fondos nocturnos y contorno |
| #FFF4DA | Marfil, reversos y letra sobre noche |
| #EE523F | Bermellón, corazones y acento |
| #FFB9C1 | Rosa, sobre y páginas personales |
| #BCAAFB | Lila, luna y pegatinas |
| #BDD85F | Lima, ritmos y gatos |
| #99D5DD | Agua, desayunos y calendario |
| #FFC054 | Maíz, fechas y detalles |

Usar tinta oscura en papeles claros y marfil en fondos de tinta. Conservar cifras y etiquetas además del color. La leyenda del calendario cuenta mensajes diarios. Para lectores de pantalla exponer el día y la cantidad en una lista equivalente.

## Letra y medidas

- [Fraunces](https://fonts.google.com/specimen/Fraunces), peso 660, ejes opsz 80 y SOFT 60. Cifras y titulares con aire de revista. [Licencia SIL OFL 1.1 en Google Fonts](https://github.com/google/fonts/blob/main/ofl/fraunces/OFL.txt).
- [DM Sans](https://fonts.google.com/specimen/DM+Sans), peso 600 y opsz 22. Pies, leyendas y navegación. [Licencia SIL OFL 1.1 en Google Fonts](https://github.com/google/fonts/blob/main/ofl/dmsans/OFL.txt).

Las muestras llevan las letras dibujadas como curvas. Para la versión dinámica, componer el texto real como texto web con fuentes locales y conservar las licencias si se distribuyen los archivos. Dar al dibujo decorativo una descripción vacía si la leyenda ya contiene el dato. Mantener el valor completo en la lectura accesible.

Lienzo de 1080 × 1920. Margen lateral de 80, cabecera a 151 y filete en 193. Antetítulo a 335, titular a 555. Tamaños de referencia de 35, 53 y 165 respectivamente. La cifra principal puede crecer hasta 232. Recortes entre 690 y 1500 y pie de 59 con interlínea 74 a partir de 1603. Trazo de 8. Última estrella a 1790. Mantener la relación 9 a 16 al adaptar la pantalla. Prolongar el papel si sobra alto. Dejar las zonas del sistema fuera del contenido. Si una frase no cabe, partirla en dos líneas antes de reducir la letra.

## Movimiento y lectura

Cada SVG separa papel, titular, recorte y pie. El papel está quieto. Las duraciones de cada fila son consecutivas en milisegundos. Para el prototipo se pueden animar los tres grupos principales. Para mover piezas por separado, agrupar las formas de cada objeto en la implementación. Desplazamientos de 20 a 48 unidades, giro de hasta 6 grados desde la posición final, salida suave. Las cifras se muestran completas. Las animaciones no dictan cuánto dura la lectura.

| Página | Titular | Recorte | Pie | Total |
|---|---|---|---|---|
| 01 | Aparece en 220 | El sobre sube y se asienta en 440 | Entra en 180 | 840 |
| 02 | Cifra en 200 | Dos sobres se separan en 400 | Entra en 180 | 780 |
| 03 | Fecha en 200 | La hoja gira sobre las anillas en 360 | Entra en 180 | 740 |
| 04 | Hora en 250 | Se descubre la luna y después el hilo en 500 | Entra en 200 | 950 |
| 05 | Recuento en 180 | Las dos tazas se acercan en 380 | Entra en 180 | 740 |
| 06 | Cabecera en 160 | Las cinco etiquetas se posan en 500, repartidas en el tiempo | Entra en 180 | 840 |
| 07 | Título en 180 | Se pegan las tres figuras en 420 | Entra en 160 | 760 |
| 08 | Duración en 200 | Aparece la rueda por sectores en 480 | Entra en 200 | 880 |
| 09 | Título en 200 | Asoman los dos gatos desde lados opuestos en 400 | Nombres y pie en 180 | 780 |
| 10 | Cabecera en 180 | Las cuatro barras se revelan desde la izquierda en 420 | Entra en 180 | 780 |
| 11 | Mes en 200 | Aparecen las semanas de arriba abajo en 500 | Resumen en 180 | 880 |
| 12 | Título en 220 | El hilo une las fechas en 540 | Entra en 180 | 940 |
| 13 | Título en 240 | Se posa el papel y aparece la frase en 520 | Entra en 220 | 980 |
| 14 | Pregunta en 260 | El sobre se cierra con el corazón en 500 | Despedida en 240 | 1000 |

Avance manual al tocar los lados, con botones Anterior y Siguiente de al menos 48 px CSS y flechas de teclado. No pasar página al mantener pulsado ni iniciar audio. Con movimiento reducido pintar la composición final de inmediato. Al retroceder conservar el estado final. Acabar con una opción de volver al principio.
