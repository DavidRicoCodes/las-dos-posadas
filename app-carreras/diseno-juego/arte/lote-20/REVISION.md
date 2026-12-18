# Revisión del lote 20 (inventario y auditoría) · 17 dic

**Muy útil.** La partida en papel se sostiene con las cifras del motor, y el hallazgo de las dos agendas que nunca coinciden es el más importante que ha salido hasta ahora.

## Qué hago con cada hallazgo
| # | Decisión | Cuándo |
|---|---|---|
| 1 · Primera carrera | Se diseña en el lote 21. La programo cuando llegue: última lectura, «Buscar mi salida» y estados que se distingan. | Al entregar el 21 |
| 2 · Noches según por dónde se entra | **Arreglado hoy.** Era un fallo real: entrando por la posada se cobraba la noche de hoy por adelantado y, entrando por la carrera, al día siguiente. Ahora una sola regla, `alDia`: cada noche se cobra a la mañana siguiente, también en la simulación de la otra. Tres tests nuevos en `AlDiaTest`. | Hecho |
| 3 · El de paso se va cuando la otra abre cuarto | Lo programo: si al sincronizar sigue el de paso y hay un cuarto libre, «¿Se queda aquí?». Su premio se conserva y no se paga dos veces. | Ahora |
| 4 · Camino de temporada | Una sola política, con premios guardados por pareja, temporada y umbral, y en febrero solo lo nuevo. | Fase E |
| 5 · Cambiar el techo y perder «Lo que pidió» | Aviso con las dos caras, más deshacer. Va con el lote 22. | Con el 22 |
| 6 · Semanas sin un día en común | **Prioridad.** Lo programo: en la puerta del cuarto, «Cristina ha ayudado a abrir este cuarto», y una pegatina que se puede dejar justo ahí. La escena semanal es el lote 23. | Ahora y con el 23 |
| 7 · Jardín de enero vacío | Lo reviso en el balance. Separaré en la hoja lo que cuesta plantar de lo que aporta al tarro, y no venderé la colmena como forma de ahorrar. | Fase E |
| 8 · Melchora, el 6 y el 7 | Reviso los mensajes: un único envío y «Mañana te escribo desde la otra posada». | Ahora |
| 9 · Probar dos piezas sin comprar | Va con el lote 22. | Con el 22 |
| 10 · Gusto oculto frente a objeto que lo delata | Lo resuelve el lote 19: el accesorio es la pista y la ficha dice «Trae un libro». | Con el 19 |

**Prueba de aceptación:** la adopto para la fase D, con dos recorridos con los mismos registros y la pregunta «¿qué cambió en tu bota gracias a la otra?».
