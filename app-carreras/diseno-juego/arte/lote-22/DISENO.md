# El cuarto al alcance del pulgar

## Qué cambiaría primero

Inspección de PantallaDecorar, VistaCuarto, Zona y Opcion en Decorar.kt y de las capturas del cuarto, incluida lote03-vichy-cerca. La pantalla actual ya se maneja por toques. No encontré un gesto de arrastre. Mantendría tanto el dibujo fijo durante la prueba como la comparación de caras.

| Gravedad | Problema observado o riesgo | Cambio propuesto |
|---|---|---|
| Alta | El precio de almacén puede ocultar un impedimento. Opcion da por suficiente el saldo si la pieza es propia aunque haya obra. El rechazo se explica al probar. | Comparar saldo con compra pendiente más obra también en la fila. Con 42 y tarima propia, cambiar un suelo existente cuesta 60 y faltan 18. Ver 07. |
| Alta | Al poner o quitar se envía la acción y se borra la selección. No hay inversa visible. | Reservar el último cambio local hasta Listo. Deshacer restaura la situación anterior sin duplicar premios. |
| Alta | Techo y alféizar miden unas 34 dp de dibujo con 336 de ancho útil. El fondo de papel cubre todo. Ampliar rectángulos a ciegas crea solapamientos. | Dar prioridad al objeto y ofrecer los mismos destinos abajo con filas completas. Si dos áreas ampliadas coinciden, abrir la elección entre ambas sin aplicar cambios. |
| Media | Los rótulos de tiza usan 8,5 por el factor de escala y una línea. Dos sitios del mismo tipo pueden sonar iguales. | Usar la tiza como señal visual. Nombrar posición y contenido fuera del dibujo. |
| Media | La prueba y el botón Otro comparten fila en un panel desplazable. Atrás abandona todo el cuarto. | Acción principal fija abajo. Atrás descarta primero la prueba y luego la selección. Recuperar el foco de la pieza. |
| Media | Las entradas y salidas usan zoom de 440 y 340 ms. La activación de zonas depende de llegar al final. | Con movimiento reducido montar directamente el estado final interactivo. Evitar desplazamientos programados animados. |

## Antes y después

Las once maquetas de 360 × 800 usan texto de cuerpo de 21 unidades, aproximación de 16 sp a 1,3. Los nombres y valores de encanto son ejemplos. Las letras trazadas sirven para revisar las maquetas. En Compose usar texto nativo y el resultado real de cuartoSi, caraSi y opcionesDeseo.

- 01 a 03. Tocar los banderines selecciona el techo. El marco y la marca de selección tienen equivalencia en el título. Nada cambia de dueño.
- 01 a 02 a 03. Con el pulgar abajo, Elegir hueco abre una lista por páginas. Tocar Techo llega al mismo selector. Más huecos avanza tres filas, con Anteriores a partir de la segunda página. Se puede desplazar la lista. Ninguna acción exige arrastre, pulsación larga ni alcanzar el borde superior.
- 03 a 04. Tocar la lámpara del almacén la prueba. Otra devuelve a 03. Si se prueba un artículo de tienda, mostrar precio y saldo resultante antes de habilitar «Comprar y poner». La fila del objeto actual ofrece «Quitar al almacén» cuando se permita.
- 04 a 05. Poner lámpara cambia el diorama. Listo guarda y regresa a 01 con la nueva pieza. Deshacer lleva a 06 y deja la lámpara disponible una vez. No hay cuenta atrás. Para quitar una pieza o colocar en un sitio vacío se sigue el mismo recorrido.
- 07 parte de otro cuarto con suelo previo. El dibujo muestra la prueba de tarima. Si hay saldo suficiente, la acción indica el total. La primera capa no cobra obra. Cambiar una vista previa cuesta 120 de obra. No ofrecer quitar suelo o vista cuando el motor no lo permita.
- 03 a 08. Mismo selector con el foco en la primera fila. El borde azul y la transcripción inferior ilustran el foco del lector, sin añadir un botón ni duplicar el anuncio.

## Dos pruebas sin compra

09 muestra otra situación de 04. Si la pieza era el último pedido, enseñar la transición de caras calculada y nombrar la hojita que se apaga. Volver conserva el objeto. Cambiar lleva a 05 antes de guardar. La amistad obtenida permanece.

10 y 11 parten de 04 tocando el rincón con la primera prueba activa. Mantener la lámpara en su sitio al elegir una segunda pieza de otro hueco. En la lista de huecos ofrecer «Probar también aquí». Una pieza del mismo hueco sustituye la prueba. En 11 Quitar retira la segunda y Revisar las dos presenta el total de 45, qué vuelve al almacén y el efecto conjunto recalculado. Si el motor solo acepta cambios individuales, mantener esta pareja como idea local, confirmar de uno en uno con nuevo precio y cara y deshacer únicamente el último. Nunca prometer una compra conjunta parcial. Un tercer hueco pide resolver o retirar una prueba antes de abrir otra. Anunciar «Primera prueba, lámpara, almacén» y «Segunda prueba, alfombra redonda, tienda, 45 monedas». La comparación no ocupa inventario.

## Guardado y deshacer

Propuesta de una sola edición pendiente por cuarto. En 05 conservar id de cuarto, sitio y ordinal, pieza original con tinte, nueva, origen, coste, inventario y versión de partida. Es una vista local reversible. Guardar borrador si se cierra la app. Aplazar cobro, obra, propina, foto, amistad y publicación hasta Listo. Deshacer o Atrás descartan el borrador sin escribir sobre la partida actual. Si se intenta salir con un cambio pendiente, ofrecer «Guardar cambio» o «Descartar». Un cierre del proceso recupera el borrador con ambas opciones. Al confirmar, comprobar de nuevo saldo, hueco, deseo y existencias. Si cambió otra cosa, recalcular y pedir confirmación. Bloquear doble toque durante la escritura. Un cambio confirmado cierra esta oportunidad de deshacer.

## Lectura y acciones

Orden de foco al entrar, título y huésped, Volver, resumen de encanto y deseo, Elegir hueco, destinos del dibujo. Si se abre la lista, esconder del lector los destinos equivalentes del dibujo. Foco en el encabezado y después filas, Anteriores, Más huecos y Cerrar. Tras elegir, leer sitio, contenido y efecto, almacén antes de tienda, prueba, alternativa y confirmación. Después de cambiar, anunciar resultado una vez y enfocar Deshacer. Al restaurar, volver al hueco original. Cada fila es un botón único. El icono y el dibujo no vuelven a hablar.

| Orden de lista | Nombre anunciado · ejemplo | Acción de doble toque |
|---|---|---|
| 1 | Techo, banderines de tela | Elegir luz o adorno |
| 2 | Pared izquierda, cuadro de flores | Cambiar cuadro |
| 3 | Pared derecha, cuadro de la seta | Cambiar cuadro |
| 4 | Alféizar central, maceta de barro | Cambiar pieza |
| 5 | Alféizar izquierdo, libre | Elegir pieza |
| 6 | Mesilla derecha, libre | Elegir pieza |
| 7 | Mesilla izquierda, libre | Elegir pieza |
| 8 | Cama, colcha de retales | Elegir cama o colcha |
| 9 | Rincón izquierdo, alfombra de flecos | Cambiar pieza |
| 10 | Rincón central, libre | Elegir pieza |
| 11 | Papel de pared, flores | Elegir papel |
| 12 | Suelo del cuarto, tarima de pino | Probar otro suelo |
| 13 | Vista de la ventana, pinar | Probar otra vista |

Emitir solo huecos disponibles según huecosVisibles. En nivel 1 hay un sitio de cada tipo, en 2 se suman pared y rincón, en 3 mesilla y alféizar. En nuevos huecos usar posición real, y si coincide, ordinal. Añadir «seleccionado» mediante estado semántico. No confundir rincón con suelo ni vista con alféizar.

Para cada mueble generar en este orden nombre de catálogo incluyendo tinte, ubicación o procedencia, precio más obra, saldo que falta, estilo y gusto disponibles, efecto en el deseo y cara resultante, estado de prueba y acción. Omitir campos vacíos y gustos aún secretos. Ejemplos completos para la bandeja:

- «Lámpara magdalena. Almacén, sin coste. Dulce, luz. Lola seguiría contenta. Probar».
- «Bombilla con tulipa. Tienda, 30 monedas. Luz. Probar». Si falta saldo, anunciar cuánto y permitir la prueba.
- «Banderines de tela. En el techo. Dulce, textil. Quitar al almacén».
- «Tarima de pino. Almacén. Obra de 60 monedas. Faltan 18. Probar». Explicar el rechazo junto al total.

## Jugabilidad

Se puede probar una pieza sin gastar y ver qué vuelve al almacén. Si sale el último objeto pedido, anticipar la pérdida de la hojita y la cara prevista antes de confirmar. Una prueba no completa deseos. En un cuarto vacío omitir la cara y mantener el cambio de encanto. Sustituir la orden de correr cuando no hay opciones por «Aquí cabrán las piezas de las próximas páginas».

## Comprobación pendiente en dispositivo

En 360 dp con fuente 1,3, texto largo y navegación por gestos, permitir dos líneas por fila y desplazar la bandeja por encima de la acción fija. Su altura mínima es 48 dp más el margen del sistema. Si no caben dos botones, apilarlos. Con menos altura reducir primero el diorama conservando proporción. Verificar en ambas manos la misma secuencia para un hueco libre y otro ocupado. Repetir con movimiento reducido y TalkBack, incluida restauración tras giro, sin perder foco. Estas láminas son una revisión estática.
