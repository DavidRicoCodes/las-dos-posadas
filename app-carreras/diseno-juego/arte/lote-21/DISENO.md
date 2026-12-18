# La puerta de vuelta

Nueve escenas a 360 × 800. Una sola acción en la zona baja. Atrás conserva la partida y vuelve al punto de entrada. Los nombres, la fecha y el tipo de posadera de la muestra se sustituyen por los reales. En la app usar texto nativo y anunciar una vez el título y el estado. Las letras trazadas son propias de estas maquetas.

| Escena | Qué lee la jugadora | Acción | Gesto | Salida |
|---|---|---|---|---|
| pendiente | La puerta está abierta · Aún no vemos tu salida. Si está en Samsung Health, al sincronizarse llegará aquí. Tu huésped puede esperar. | Abrir Samsung Health | La gata deja una luz en la entrada. | Al volver, leer otra vez. Si sigue vacía la consulta, conservar la espera sin inventar una llegada. |
| permiso | Una llave para entrar · Health Connect. Para recibir tus carreras, dale a la posada permiso para leer ejercicio y distancia. | Dar permiso | La gata sostiene la llave del recibidor. | Abrir en un toque la petición del sistema. Con acceso, consultar. Si se cancela, volver al diario sin insistir. |
| sin-red | Lola ya está aquí · Guardada en este móvil. Tu carrera ya cuenta. Cuando vuelva la conexión, Cristina verá lo que compartas. | Recibir a Lola | Lola trae la maleta. La gata la saluda. | Abrir el banco local. Enviar los cambios al volver la red sin repetir la llegada. |
| contada | Ya tiene su página · Salida del jueves. Esta salida trajo a Lola. Su historia está guardada en tu diario de carreras. | Ver la salida | Lola hojea el libro que le pusiste. | Abrir el registro existente. No cambiar saldo, cordones, huéspedes ni reproducir otra fiesta. |
| breve | Una vuelta cortita · Esta vez sin visita. Para traer compañía basta con correr 1 km o pasar 10 minutos en movimiento. | Volver a la posada | La posadera se sienta junto a las flores. | Con ambas medidas por debajo del umbral, volver a la bota. Si el mismo registro se completa, reevaluar sin premiar dos veces. |
| otro-tipo | De paseo · Qué trae una visita. Los trayectos en bici o en coche quedan fuera. Aquí llegan las carreras al aire libre y en cinta. | Volver a la posada | Una bici descansa junto al banco. | Ayuda contextual. Volver a la bota. No afirmar que se ha detectado una bici ni un coche. |
| tardia | ¡Aquí viene Lola! · De tu salida de ayer. «Me he guardado el sitio junto a la puerta. ¡Hasta he aprendido a tocar el timbre!» | Recibir a Lola | Lola saluda junto al timbre con la maleta ya posada. | Asignar una sola vez a la salida original. Abrir la llegada vigente, sin adelantar noches de estancia. |
| lectura | Un momento más · Falta comprobar la salida. Hoy no hemos podido leer tus carreras. Puedes volver a mirar cuando quieras. | Volver a mirar | La gata abre el libro por la cinta. | Repetir la consulta local. Un error de lectura conserva el diario y la última lectura correcta. |
| buscar | Mis salidas · Última lectura correcta · Hoy a las 18.42 · ¿Acabas de volver? | Buscar mi salida | La gata mira el diario. | Comprobar permiso y consultar. |

## Decidir qué ha pasado

En el diario, mostrar la hora local del último éxito, nunca la de un intento fallido. Sin historial usar «Primera lectura pendiente». Durante la consulta conservar el foco en el botón y anunciar «Buscando tu salida».

1. Si existe un resultado local guardado para esa salida, mostrarlo incluso sin permisos actuales. El duplicado solo aparece al consultar esa carrera. Una búsqueda automática que no trae novedades no interrumpe a nadie.
2. En una búsqueda nueva distinguir Health Connect ausente, desactualizado y sin acceso. Para los dos primeros reutilizar la lámina de permiso con «Hace falta Health Connect para leer la salida» y una acción «Abrir ajustes» o «Actualizar». La muestra pide solo ejercicio y distancia. Salud.permisosAPedir agrupa también detalles y, cuando puede, segundo plano. Separarlos en la implementación para que el texto sea fiel.
3. Sincronizar.importar devuelve una lista vacía por varias causas. Proponer un resultado diferenciado para fallo, lectura correcta vacía, repetida, rechazada y nueva. Mostrar la espera únicamente tras lectura correcta y búsqueda explícita. Si Samsung Health no se puede abrir, ofrecer «Volver a mirar» en su lugar. No prometer que exista un registro remoto.
4. Salud solo trae carrera y cinta. Omite registros propios y distancias ausentes o inferiores a 100 m. Con distancia pendiente volver a consultar. Para el motor, 800 m en 11 minutos sí cuentan y 800 m en 8 minutos no. Si el ritmo es inferior a 3 min/km, usar «La duración y la distancia no encajan con una carrera de la posada» y «Ver la salida» si existe ficha. Nunca deducir el vehículo. Si ya hubo dos llegadas ese día, explicar «Las dos visitas de hoy ya están aquí» sin invitar a repetir el esfuerzo.
5. La red afecta a lo compartido. Solo mostrar sin-red tras confirmar el guardado local. Sin datos locales aún, predomina pendiente o lectura. Una llegada tardía sin red conserva su saludo y añade «Guardada aquí. Se compartirá al conectar». Usar ayer solo si corresponde en Europe/Madrid. Para más días, fecha original. Ordenar por inicio y comprobar el identificador de nuevo al guardar.

## Jugabilidad

El premio se aplica una vez antes de la animación. Mantener el límite del 15 de salida y ojal juntos, llegada, y una tercera escena especial si toca. La información de conexión sustituye al pie del resumen. Usar el guion de llegada del 12 de 2,14 s, saltable, o el cuadro final sin movimiento. Recibir abre banco, butaca o postal según el destino guardado. En el caso tardío no exigir que el cuarto de ayer siga libre. Si hay varias, abrir el resumen común, sin encadenar diálogos.

Prueba de integración pendiente en dos teléfonos. Importar sin red, cerrar antes del saludo, abrir al día siguiente y reconectar dos veces. Comprobar un identificador, un avance de cordones y una llegada, con los datos privados aún ocultos. Repetir denegando acceso, con una consulta interrumpida y con una salida ya guardada. Ningún fallo debe borrar la partida ni pedir que vuelva a correr.
