# Estados que faltan

Cada mensaje necesita la señal indicada. Las llaves representan datos que conoce la pantalla. Mostrar los avisos junto a la acción, conservar la pantalla que ya estaba abierta y anunciar una sola vez el cambio a TalkBack. Los mensajes de sincronización requieren una cuenta vinculada. En la posada de muestra basta con identificar la muestra.

## La vuelta de correr

| Cuándo sale | Texto | Dónde va |
|---|---|---|
| Primera consulta en curso con permiso básico | Buscando salidas en Health Connect… | Carreras, después de AvisoSalud, antes del resumen. Mantener el historial. |
| Falló la lectura de sesiones | No hemos podido consultar Health Connect. Tus salidas guardadas siguen aquí. | Carreras, en la misma franja, con «Volver a intentar». Sin historial, omitir la segunda frase. |
| Se leyó la sesión y falló la consulta de distancia | Nos falta la distancia de una salida. Volveremos a buscarla en la próxima consulta. | Carreras, junto al resultado de la importación. Para varias, «Falta la distancia de algunas salidas». |
| Consulta correcta, sin identificadores nuevos ni lecturas pendientes | Última consulta a las {hora}. Sin salidas nuevas. | Carreras, sobre el historial, hora local de la consulta. Si fue otro día, incluir la fecha. |
| Consulta correcta sin historial previo ni sesiones | Todavía no hay salidas. Cuando guardes una, podrás verla aquí. | Carreras → Mías, sustituye al mensaje anterior. Si falta permiso, dejar solo la tarjeta para conectar. |
| Hay sesión sin distancia registrada o con menos de 100 m | Para importar una salida necesitamos al menos 100 m registrados por la misma aplicación. | Carreras, ayuda «¿Falta una salida?». Reservar el aviso para una consulta explícita. |
| Hay registro descartado sin motivo reconocible | Esta salida está en el historial y no ha sumado al cordón. | Ficha y aviso de llegada. Cuando se conoce la razón, usar la fila del motor en CAMBIOS. |
| Tercera salida válida del día, con recuento confirmado | Ese día ya habían contado dos salidas. Esta queda en tu historial. | Ficha propia, bajo la fecha. Evitar inferir el motivo solo por kilómetros a cero. |
| Se alcanzó el máximo de kilómetros del día | Tu cordón ya había sumado 10 km ese día. | Ficha propia junto al resultado de la visita, solo si se ve la distancia. Usar el máximo configurado. |
| La salida ya está en el móvil y aún falta confirmación de envío | Tu salida está guardada en este móvil. Falta sincronizarla con la otra posada. | Carreras, bajo la fecha de esa salida. Acción «Sincronizar». Retirar al confirmarse esa versión. |
| Se concedió permiso adicional y no llegaron muestras | Esta salida aún no tiene datos para la gráfica. | Ficha propia, donde iría la gráfica solicitada. Ofrecer «Volver a consultar» si se puede releer la sesión. |

En Sincronizar.kt 24–37, la falta de permiso, la excepción y la consulta vacía terminan en la misma lista. Separar esos resultados y guardar la hora del último éxito. Salud.kt 117–126 también necesita distinguir error de distancia, falta de registros y distancia insuficiente. No repetir avisos de sesiones antiguas en cada apertura. Para completar una ficha tras conceder permisos, revisar Sincronizar.kt 58 y Carreras.kt 105. Hoy solo se reintenta si el detalle es nulo y Salud.kt 175 puede devolver un detalle con series vacías.

## Lo que ve cada una

| Cuándo sale | Texto | Dónde va |
|---|---|---|
| Se cambia una casilla y el móvil guarda el ajuste antes de sincronizar | Cambio guardado aquí. Falta actualizar la otra posada. | Carreras → Mis datos, al pie. Mantener mientras quede pendiente la actualización de la preferencia o de las salidas afectadas. |
| Se activa compartir parciales | Los parciales pueden mostrar tiempos, distancias y velocidades de cada tramo. | Mis datos, bajo «Parciales y velocidad», antes de confirmar. |
| Se quiere compartir el ritmo sin compartir tiempo o distancia | Para mostrar el ritmo hacen falta la distancia y el tiempo. | Bajo «Ritmo». Desactivar esa vista si faltan datos. Nunca activar otras casillas automáticamente. |
| Está oculta la distancia y consta que la salida sumó | Esta salida hizo avanzar el cordón. | Ficha, en lugar del detalle en kilómetros. Sin confirmación, dejar solo la visita o «Salida guardada». |
| Cuenta restaurada con mediciones ausentes | Faltan datos de esta salida en la copia. | Ficha propia recuperada, junto a la fecha. Excluir ceros de sustitución de gráficas y marcas. |
| Se abre la gráfica de pulso | Zona {n}, de {mínimo} a {máximo} pulsaciones por minuto, {duración}. | Graficas.kt, leyenda accesible. Usar «menos de» y «desde» en extremos abiertos. Identificar las zonas como estimaciones. |

Las confirmaciones de envío corresponden al contenido que se acaba de guardar. La conexión a internet o un intento de sincronización por sí solos no confirman la entrega. Comparar la versión filtrada de cada salida con la confirmada en Nube.kt y conservar el indicador si cambia durante el envío.

## En la posada

| Cuándo sale | Texto | Dónde va |
|---|---|---|
| Primera elección de personaje, hay opciones fuera de pantalla | Desliza para ver más opciones. Puedes dejar el detalle en blanco. | Onboarding, bajo la tira de detalles. Ocultar al desplazarla. |
| Primera compra que va al almacén | Ya está en el almacén. Toca un hueco de la habitación para colocarla. | Tienda, tras la compra. Si se instaló directamente, omitir. |
| Lista de residentes y banco vacía | Hoy no hay nadie en los cuartos ni en el banco. | Huéspedes, bajo el encabezado. Añadir «Tus cartas siguen en el álbum» solo si hay cartas. |
| Primera visita que espera sin cuarto | Toca a quien espera para ver dónde se queda. | PantallaPosada, bajo el recibidor. En la ficha indicar banco largo, butaca o sillón según el asiento. |
| La retirada o sustitución quita una pieza que satisface un deseo activo y no hay equivalente | Si guardas {pieza}, a {nombre} le faltará lo que pidió. ¿La guardas? | Decorar, antes de confirmar. Acciones «Dejarla» y «Guardar». No sugerir pérdida de corazones. |
| Tarro a cero antes de la primera noche | Aquí aparecerá lo que dejen las visitas después de pasar la noche. | Progreso, debajo del tarro. Si se acaba de recoger, «Ya has recogido las propinas». |
| Se puede probar una prenda aún sin comprar | Puedes ver cómo queda antes de decidir. | Armario, junto al espejo. Si está bloqueada y no se puede probar, mostrar el requisito. |
| Otra jugadora ocupó la casilla antes de confirmarse el cambio | Esa casilla acaba de ocuparse. Elige otra en el jardín. | Jardín, al volver de la transacción con conflicto confirmado. Actualizar el tablero y conservar la selección. |
| Pegatina guardada, sin confirmación y dentro del plazo de envío | Pegatina guardada en este móvil. Pendiente de enviar. | Visita, junto a la puerta. Retirar al confirmar el identificador de día y tipo. |
| La pegatina ya quedó fuera de los siete días de envío | Esta pegatina se quedó en el móvil. | Visita, al consultar el envío pendiente. Evitar ofrecer un reintento que Nube.kt 195–198 descartará. |

## Prueba de aceptación

Conservar dos salidas antiguas, retirar el permiso y volver a concederlo. Simular un fallo de lectura, una consulta sin novedades y otra con una nueva salida sin red. El historial debe seguir visible y la salida aparecer una sola vez. Cambiar una casilla y dejar una pegatina antes de reconectar. Comprobar cada confirmación por separado. Con la otra cuenta, revisar hora, ritmo, parciales y kilómetros del cordón. Probar también el primer uso sin historial, la posada de muestra y el conflicto en una casilla de dos espacios.
